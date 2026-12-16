package com.example.dnsswitch

import android.Manifest
import android.app.*
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.net.*
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.os.IBinder
import android.telephony.SubscriptionManager

class DnsService : Service() {
    private lateinit var cm: ConnectivityManager
    private var cb: ConnectivityManager.NetworkCallback? = null
    private var cellCb: ConnectivityManager.NetworkCallback? = null

    override fun onBind(i: Intent?): IBinder? = null

    override fun onStartCommand(i: Intent?, f: Int, id: Int): Int {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel("dns", "DNS Switch", NotificationManager.IMPORTANCE_MIN))
        val n = Notification.Builder(this, "dns")
            .setSmallIcon(android.R.drawable.ic_menu_manage)
            .setContentTitle(getString(R.string.notif_title)).build()
        startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        cm = getSystemService(ConnectivityManager::class.java)
        register()
        return START_STICKY
    }

    private fun register() {
        cb?.let { runCatching { cm.unregisterNetworkCallback(it) } }
        val c = object : ConnectivityManager.NetworkCallback(FLAG_INCLUDE_LOCATION_INFO) {
            override fun onCapabilitiesChanged(n: Network, caps: NetworkCapabilities) {
                val p = Dns.prefs(this@DnsService)
                if (!p.getBoolean("dnsOn", true)) {
                    apply(false, null)
                    return
                }
                val wi = caps.transportInfo as? WifiInfo
                val ssid = cleanSsid(wi?.ssid) ?: fallbackWifiSsid() ?: return // konum izni yok, karar verme
                val seen = p.getStringSet("seen", emptySet())!!
                if (ssid !in seen) p.edit().putStringSet("seen", HashSet(seen + ssid)).apply()
                // Yeni kurulumlarda varsayılan ağ yok (boş liste)
                val targets = p.getStringSet("ssids", null)
                    ?: p.getString("ssid", null)?.let { setOf(it) }
                    ?: emptySet()
                apply(targets.any { it.trim().equals(ssid, ignoreCase = true) }, ssid)
            }
            override fun onLost(n: Network) {
                // Başka bir aktif Wi-Fi kalmadıysa mobil veri / Wi-Fi yok durumuna geç
                if (!hasOtherWifi(n)) onNoWifi()
            }
        }
        cb = c
        cm.registerNetworkCallback(NetworkRequest.Builder().addTransportType(NetworkCapabilities.TRANSPORT_WIFI).build(), c)
        cellCb?.let { runCatching { cm.unregisterNetworkCallback(it) } }
        val cc = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(n: Network) { if (!hasWifi()) onNoWifi() }
        }
        cellCb = cc
        cm.registerNetworkCallback(NetworkRequest.Builder().addTransportType(NetworkCapabilities.TRANSPORT_CELLULAR).build(), cc)
        if (!hasWifi()) onNoWifi()
    }

    private fun cleanSsid(raw: String?): String? {
        val s = raw?.trim()?.trim('"') ?: return null
        return if (s.isBlank() || s == "<unknown ssid>") null else s
    }

    @Suppress("DEPRECATION")
    private fun fallbackWifiSsid(): String? {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) return null
        val wm = applicationContext.getSystemService(WifiManager::class.java)
        return cleanSsid(runCatching { wm.connectionInfo?.ssid }.getOrNull())
    }

    @Suppress("DEPRECATION")
    private fun hasWifi() = cm.allNetworks.any { cm.getNetworkCapabilities(it)?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true }

    @Suppress("DEPRECATION")
    private fun hasOtherWifi(lost: Network) = cm.allNetworks.any {
        it != lost && cm.getNetworkCapabilities(it)?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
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

    private fun apply(onTargetWifi: Boolean, ssid: String?) {
        val p = Dns.prefs(this)
        val dnsOn = p.getBoolean("dnsOn", true)
        val isPaused = dnsOn && onTargetWifi
        val ed = p.edit().putBoolean("paused", isPaused)
        if (isPaused && !ssid.isNullOrBlank()) ed.putString("pausedBy", ssid) else ed.remove("pausedBy")
        ed.apply()
        when {
            !dnsOn -> Dns.set(this, false, getString(R.string.log_off_manual))
            onTargetWifi -> Dns.set(this, false, getString(R.string.log_off_net, ssid))
            else -> Dns.set(this, true)
        }
    }

    override fun onDestroy() {
        cb?.let { runCatching { cm.unregisterNetworkCallback(it) } }
        cellCb?.let { runCatching { cm.unregisterNetworkCallback(it) } }
        Dns.prefs(this).edit().putBoolean("paused", false).remove("pausedBy").apply()
        super.onDestroy()
    }
}
