package com.example.dnsswitch

import android.Manifest
import android.app.*
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.net.*
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.os.Build
import android.os.IBinder
import android.telephony.SubscriptionManager

class DnsService : Service() {
    private lateinit var cm: ConnectivityManager
    private var defaultCb: ConnectivityManager.NetworkCallback? = null
    private var wifiStateReceiver: BroadcastReceiver? = null

    override fun onBind(i: Intent?): IBinder? = null

    override fun onStartCommand(i: Intent?, f: Int, id: Int): Int {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel("dns", "DNS Switch", NotificationManager.IMPORTANCE_MIN))
        val n = Notification.Builder(this, "dns")
            .setSmallIcon(android.R.drawable.ic_menu_manage)
            .setContentTitle(getString(R.string.notif_title)).build()
        startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        cm = getSystemService(ConnectivityManager::class.java)
        if (defaultCb == null) registerCallbacks()
        // Servis her tetiklendiğinde o anki aktif ağı anında yeniden değerlendir
        evaluateNow()
        return START_STICKY
    }

    /** Telefonun gerçekte kullandığı varsayılan ağı (activeNetwork) ve Wi-Fi kapanma olayını dinler. */
    private fun registerCallbacks() {
        val cb = object : ConnectivityManager.NetworkCallback(FLAG_INCLUDE_LOCATION_INFO) {
            override fun onAvailable(n: Network) {
                evaluate(cm.getNetworkCapabilities(n))
            }

            override fun onCapabilitiesChanged(n: Network, caps: NetworkCapabilities) {
                evaluate(caps)
            }

            override fun onLost(n: Network) {
                val active = cm.activeNetwork
                if (active == null || active == n) onNoWifi()
                else evaluate(cm.getNetworkCapabilities(active))
            }
        }
        defaultCb = cb
        cm.registerDefaultNetworkCallback(cb)

        // Wi-Fi elle kapatıldığında gecikmeden mobil/varsayılan duruma dön
        val rx = object : BroadcastReceiver() {
            override fun onReceive(c: Context, intent: Intent) {
                val st = intent.getIntExtra(WifiManager.EXTRA_WIFI_STATE, WifiManager.WIFI_STATE_UNKNOWN)
                if (st == WifiManager.WIFI_STATE_DISABLED || st == WifiManager.WIFI_STATE_DISABLING) {
                    onNoWifi()
                }
            }
        }
        wifiStateReceiver = rx
        val filter = IntentFilter(WifiManager.WIFI_STATE_CHANGED_ACTION)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(rx, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            registerReceiver(rx, filter)
        }
    }

    /** Şu anki varsayılan ağın durumunu okuyup DNS kuralını uygular. */
    private fun evaluateNow() {
        val active = cm.activeNetwork
        evaluate(if (active != null) cm.getNetworkCapabilities(active) else null)
    }

    private fun evaluate(caps: NetworkCapabilities?) {
        if (caps == null || !caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
            // Aktif internet ağı Wi-Fi değil (mobil veri, Wi-Fi+ geçişi veya bağlantı yok)
            onNoWifi()
            return
        }
        val wi = caps.transportInfo as? WifiInfo
        val ssid = extractValidSsid(wi?.ssid) ?: currentWifiManagerSsid() ?: return
        val p = Dns.prefs(this)
        val seen = p.getStringSet("seen", emptySet())!!
        if (ssid !in seen) p.edit().putStringSet("seen", HashSet(seen + ssid)).apply()
        val targets = p.getStringSet("ssids", null)
            ?: p.getString("ssid", null)?.let { setOf(it) }
            ?: emptySet()
        apply(targets.any { it.trim().equals(ssid, ignoreCase = true) }, ssid)
    }

    private fun extractValidSsid(raw: String?): String? {
        val clean = raw?.trim()?.trim('"') ?: return null
        return if (clean.isBlank() || clean == "<unknown ssid>") null else clean
    }

    /** Bazı cihazlarda NetworkCapabilities.transportInfo boş gelirse yedek olarak WifiManager'dan SSID okur. */
    @Suppress("DEPRECATION")
    private fun currentWifiManagerSsid(): String? {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) return null
        val wm = applicationContext.getSystemService(WifiManager::class.java)
        return extractValidSsid(runCatching { wm.connectionInfo?.ssid }.getOrNull())
    }

    /** Aktif mobil veri SIM'i için "Private DNS kapalı" seçili mi? */
    private fun mobileOff(): Boolean {
        val p = Dns.prefs(this)
        if (checkSelfPermission(Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED)
            return p.getBoolean("mobileOff", false)
        val slots = p.getStringSet("mobileOffSlots", emptySet())!!
        val slot = runCatching {
            getSystemService(SubscriptionManager::class.java)
                .getActiveSubscriptionInfo(SubscriptionManager.getDefaultDataSubscriptionId())?.simSlotIndex
        }.getOrNull()
        return slot != null && slot.toString() in slots
    }

    private fun onNoWifi() = apply(mobileOff(), getString(R.string.mobile_data))

    private fun apply(onTargetNet: Boolean, netName: String?) {
        val p = Dns.prefs(this)
        val dnsOn = p.getBoolean("dnsOn", true)
        val isPaused = dnsOn && onTargetNet
        val ed = p.edit().putBoolean("paused", isPaused)
        if (isPaused && !netName.isNullOrBlank()) ed.putString("pausedBy", netName) else ed.remove("pausedBy")
        ed.apply()
        when {
            !dnsOn -> Dns.set(this, false, getString(R.string.log_off_manual))
            onTargetNet -> Dns.set(this, false, getString(R.string.log_off_net, netName))
            else -> Dns.set(this, true)
        }
    }

    override fun onDestroy() {
        defaultCb?.let { runCatching { cm.unregisterNetworkCallback(it) } }
        defaultCb = null
        wifiStateReceiver?.let { runCatching { unregisterReceiver(it) } }
        wifiStateReceiver = null
        Dns.prefs(this).edit().putBoolean("paused", false).remove("pausedBy").apply()
        super.onDestroy()
    }
}
