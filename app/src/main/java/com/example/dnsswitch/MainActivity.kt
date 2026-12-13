package com.example.dnsswitch

import android.Manifest
import android.app.Activity
import android.app.Dialog
import android.content.ClipData
import android.content.ClipboardManager
import android.graphics.drawable.ColorDrawable
import android.view.Window
import android.view.WindowManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.Bundle
import android.content.res.Configuration
import android.provider.Settings
import android.telephony.SubscriptionManager
import android.telephony.TelephonyManager
import java.util.Locale
import android.view.Gravity
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.*

class MainActivity : Activity() {
    private val saved = linkedSetOf<String>()
    private val disabled = mutableSetOf<String>()
    private var dnsOn = true
    private var auto = false
    private var mobileOff = false
    private val mobileSlots = mutableSetOf<String>()
    private var nearOpen = false
    private var mobileOpen = false
    private var selOpen = false
    private var permissionsOpen = false
    private val prefListener = SharedPreferences.OnSharedPreferenceChangeListener { _, k ->
        if (k == "paused" || k == "pausedBy") runOnUiThread { render() }
    }
    private var dnsHost = "dns.adguard.com"
    private var known = listOf<String>()
    private var current: String? = null
    private lateinit var content: LinearLayout
    private var rootPermissionRequestPending = false

    private val cBgTop = Color.parseColor("#0A1128")
    private val cBgBottom = Color.parseColor("#0F1D42")
    private val cCard = Color.parseColor("#141D3A")
    private val cStroke = Color.parseColor("#2A3764")
    private val cRow = Color.parseColor("#1A2549")
    private val cSub = Color.parseColor("#9AA6C7")
    private val cGreen = Color.parseColor("#0FF5B7")
    private val cSwitchMainOn = Color.parseColor("#16D39A")
    private val cSwitchRuleOn = Color.parseColor("#F59E0B")
    private val cSwitchOff = Color.parseColor("#33416B")
    private val cOffAccent = Color.parseColor("#8C9CC4")
    private val cBlue = Color.parseColor("#397BFF")
    private val cIcon = Color.parseColor("#3B9BFF")
    private val cWarn = Color.parseColor("#FFC456")

    /** Cihaz dili desteklenenler arasındaysa (tr/en/es/de) onu, değilse İngilizceyi varsayılan seçer. */
    private fun defaultLang(c: Context): String {
        val sys = c.resources.configuration.locales[0]?.language ?: "en"
        return if (sys in setOf("tr", "en", "es", "de")) sys else "en"
    }

    override fun attachBaseContext(base: Context) {
        val tag = base.getSharedPreferences("p", Context.MODE_PRIVATE).getString("lang", null) ?: defaultLang(base)
        if (tag.isEmpty()) super.attachBaseContext(base) else {
            val cfg = Configuration(base.resources.configuration)
            cfg.setLocale(Locale.forLanguageTag(tag))
            super.attachBaseContext(base.createConfigurationContext(cfg))
        }
    }

    private fun prefs() = getSharedPreferences("p", Context.MODE_PRIVATE)
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun hasPhone() = checkSelfPermission(Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED
    private fun hasLoc() = checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

    // ---------- küçük yardımcılar ----------
    private fun rounded(fill: Int, stroke: Int, r: Int = 20) = GradientDrawable().apply {
        setColor(fill); cornerRadius = dp(r).toFloat(); setStroke(dp(1), stroke)
    }
    private fun lin(horizontal: Boolean) = LinearLayout(this).apply {
        orientation = if (horizontal) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
        if (horizontal) gravity = Gravity.CENTER_VERTICAL
    }
    private fun tv(t: String, sp: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
        text = t; textSize = sp; setTextColor(color); if (bold) setTypeface(typeface, Typeface.BOLD)
    }
    private fun icon(res: Int, color: Int, size: Int = 24) = ImageView(this).apply {
        setImageResource(res); setColorFilter(color); layoutParams = LinearLayout.LayoutParams(dp(size), dp(size))
    }
    private fun lp(top: Int = 0) = LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { topMargin = dp(top) }
    private fun weight() = LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f)
    private fun style(sw: Switch, onColor: Int) {
        val st = arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf())
        // Kapalı anahtarlar nötr koyu gri; açık renk göreve göre (yeşil/mavi/amber) ayrışır
        sw.thumbTintList = ColorStateList(st, intArrayOf(Color.WHITE, Color.WHITE))
        sw.trackTintList = ColorStateList(st, intArrayOf(onColor, cSwitchOff))
    }
    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_LONG).show()

    // ---------- veri ----------
    private fun load() {
        val p = prefs()
        val savedSet = p.getStringSet("saved", null)
        if (savedSet != null) {
            saved += savedSet
            disabled += p.getStringSet("disabled", emptySet())!!
        } else {
            // Yeni kurulumlarda varsayılan ağ yok (boş liste)
            saved += p.getStringSet("ssids", null) ?: p.getString("ssid", null)?.let { setOf(it) } ?: emptySet()
        }
        dnsOn = p.getBoolean("dnsOn", true)
        auto = p.getBoolean("auto", p.getBoolean("on", false))
        mobileOff = p.getBoolean("mobileOff", false)
        mobileSlots += p.getStringSet("mobileOffSlots", emptySet())!!
        dnsHost = p.getString("dns", "dns.adguard.com")!!
    }

    private fun save() {
        val enabled = saved.filter { it !in disabled }.toSet()
        prefs().edit()
            .putStringSet("saved", HashSet(saved)).putStringSet("disabled", HashSet(disabled))
            .putStringSet("ssids", HashSet(enabled))
            .putString("dns", dnsHost).putBoolean("dnsOn", dnsOn).putBoolean("auto", auto).putBoolean("mobileOff", mobileOff).putStringSet("mobileOffSlots", HashSet(mobileSlots)).apply()
        val i = Intent(this, DnsService::class.java)
        if (auto) startForegroundService(i) else stopService(i)
    }

    /** Otomatik geçiş kapalıyken üstteki anahtar/DNS değişikliğini doğrudan uygular. */
    private fun applyManual() {
        if (auto) return // servis uygular
        if (!Dns.set(this, dnsOn, getString(R.string.log_off_manual))) toast(getString(R.string.toast_no_write))
    }

    /** Şu an bağlı olunan Wi-Fi adı (konum izni yoksa veya Wi-Fi'da değilse null). */
    @Suppress("DEPRECATION")
    private fun currentSsid(): String? {
        if (!hasLoc()) return null
        val wm = applicationContext.getSystemService(WifiManager::class.java)
        val ssid = runCatching { wm.connectionInfo?.ssid }.getOrNull()?.trim('"') ?: return null
        return if (ssid.isBlank() || ssid == "<unknown ssid>") null else ssid
    }

    /** Daha önce bağlanılan ağlar (uygulama/servis bağlantıları görüp kaydeder) + şu an bağlı olan. */
    private fun readKnown() {
        val p = prefs()
        val seen = p.getStringSet("seen", emptySet())!!.toMutableSet()
        val cur = currentSsid()
        if (cur != null && seen.add(cur)) p.edit().putStringSet("seen", HashSet(seen)).apply()
        current = cur
        known = seen.filter { it !in saved }
            .sortedWith(compareByDescending<String> { it == cur }.thenBy { it.lowercase() })
    }

    // ---------- ekran ----------
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        window.statusBarColor = cBgTop
        window.navigationBarColor = cBgBottom
        load()
        if (!hasLoc()) rootPermissionRequestPending = true

        val root = lin(false).apply {
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(cBgTop, cBgBottom))
            setPadding(dp(16), dp(12), dp(16), dp(12))
        }
        val header = lin(true).apply { setPadding(dp(4), dp(4), dp(4), dp(8)) }
        header.addView(icon(R.drawable.ic_wifi, cIcon, 36))
        header.addView(tv("DNS Switch", 26f, Color.WHITE, true).apply { setPadding(dp(14), 0, 0, 0) }, weight())
        header.addView(icon(R.drawable.ic_info, Color.WHITE, 22).apply {
            setPadding(dp(8), dp(8), dp(8), dp(8))
            layoutParams = LinearLayout.LayoutParams(dp(40), dp(40))
            background = rounded(Color.parseColor("#1E2B5E"), cStroke, 20)
            setOnClickListener { showInfo() }
        })
        root.addView(header, lp())

        content = lin(false)
        root.addView(ScrollView(this).apply { addView(content); isVerticalScrollBarEnabled = false },
            LinearLayout.LayoutParams(MATCH_PARENT, 0, 1f))

        val bar = lin(true).apply { background = rounded(cCard, cStroke, 28) }
        bar.addView(navItem(R.drawable.ic_history, getString(R.string.history)) { showHistory() }, weight())
        bar.addView(View(this).apply { setBackgroundColor(cStroke) }, LinearLayout.LayoutParams(dp(1), dp(40)))
        bar.addView(navItem(R.drawable.ic_settings, getString(R.string.settings)) { showSettings() }, weight())
        root.addView(bar, lp(10))
        setContentView(root)
        if (rootPermissionRequestPending) root.post { requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.POST_NOTIFICATIONS), 1) }
    }

    private fun navItem(res: Int, label: String, click: () -> Unit): View = lin(false).apply {
        gravity = Gravity.CENTER
        setPadding(0, dp(10), 0, dp(10))
        contentDescription = label
        addView(icon(res, Color.WHITE, 22))
        addView(tv(label, 11f, Color.parseColor("#C8D3EE"), true).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(4), 0, 0)
        }, LinearLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT))
        setOnClickListener { click() }
    }

    override fun onResume() {
        super.onResume()
        prefs().registerOnSharedPreferenceChangeListener(prefListener)
        readKnown(); render()
    }

    override fun onPause() {
        super.onPause()
        prefs().unregisterOnSharedPreferenceChangeListener(prefListener)
    }

    override fun onRequestPermissionsResult(code: Int, perms: Array<out String>, res: IntArray) {
        super.onRequestPermissionsResult(code, perms, res)
        readKnown(); render()
    }

    private fun render() {
        content.removeAllViews()

        // DNS Sunucusu: 3 net durum (Aktif / Duraklatıldı / Elle Kapalı)
        val paused = auto && dnsOn && prefs().getBoolean("paused", false)
        val pausedBy = prefs().getString("pausedBy", "").orEmpty()
        val accent = when {
            !dnsOn -> cOffAccent
            paused -> cSwitchRuleOn
            else -> cGreen
        }
        val cardColors = when {
            !dnsOn -> intArrayOf(Color.parseColor("#1B2340"), Color.parseColor("#13182B"))
            paused -> intArrayOf(Color.parseColor("#35250B"), Color.parseColor("#161822"))
            else -> intArrayOf(Color.parseColor("#0F3229"), Color.parseColor("#14171E"))
        }
        val iconFill = when {
            !dnsOn -> Color.parseColor("#1C2545")
            paused -> Color.parseColor("#3B290C")
            else -> Color.parseColor("#102A2C")
        }
        val topLabel = when {
            !dnsOn -> getString(R.string.status_off)
            paused -> getString(R.string.status_paused)
            else -> getString(R.string.dns_server)
        }
        val subText = if (paused) {
            if (pausedBy.isNotBlank()) getString(R.string.status_paused_sub, pausedBy)
            else getString(R.string.status_paused_sub_generic)
        } else dnsHost
        val subTextColor = if (paused) Color.parseColor("#FCD34D") else cSub

        val card = lin(true).apply {
            setPadding(dp(18), dp(20), dp(18), dp(20))
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, cardColors).apply {
                cornerRadius = dp(24).toFloat(); setStroke(dp(1), accent)
            }
        }
        card.addView(icon(R.drawable.ic_shield, accent, 34).apply {
            setPadding(dp(14), dp(14), dp(14), dp(14))
            layoutParams = LinearLayout.LayoutParams(dp(64), dp(64))
            background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(iconFill); setStroke(dp(1), accent) }
        })
        val col = lin(false).apply { setPadding(dp(16), 0, dp(8), 0) }
        col.addView(tv(topLabel, 13f, accent, true))
        col.addView(tv(dnsName(dnsHost), 20f, Color.WHITE, true))
        col.addView(tv(subText, 13f, subTextColor))
        col.setOnClickListener { showDnsEditor() }
        card.addView(col, weight())
        card.addView(icon(R.drawable.ic_edit, cSub, 20).apply {
            setPadding(dp(6), dp(6), dp(6), dp(6))
            layoutParams = LinearLayout.LayoutParams(dp(32), dp(32))
            setOnClickListener { showDnsEditor() }
        })
        val master = Switch(this).apply { isChecked = dnsOn; style(this, cSwitchMainOn) }
        master.setOnCheckedChangeListener { _, c -> dnsOn = c; save(); applyManual(); content.post { render() } }
        card.addView(master)
        content.addView(card, lp(4))

        // Eksik kurulum uyarısı
        val missing = checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) != PackageManager.PERMISSION_GRANTED ||
            !hasLoc() || checkSelfPermission(Manifest.permission.ACCESS_BACKGROUND_LOCATION) != PackageManager.PERMISSION_GRANTED
        if (missing) content.addView(tv(getString(R.string.setup_warn), 13f, cWarn).apply {
            setPadding(dp(6), dp(8), dp(6), 0); setOnClickListener { showSettings() }
        }, lp(6))

        // Otomatik geçiş: ana ekranda kompakt tek satır
        val autoCard = lin(true).apply {
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = rounded(cCard, if (auto) Color.parseColor("#2D488A") else cStroke, 18)
        }
        autoCard.addView(icon(R.drawable.ic_bolt, if (auto) cBlue else Color.parseColor("#6F7EA8"), 22))
        val autoText = lin(false).apply { setPadding(dp(12), 0, dp(8), 0) }
        autoText.addView(tv(getString(R.string.auto_switch), 15f, Color.WHITE, true))
        autoText.addView(tv(getString(if (auto) R.string.auto_on_short else R.string.auto_off_short), 12f, if (auto) cSub else cWarn))
        autoCard.addView(autoText, weight())
        val autoSw = Switch(this).apply { isChecked = auto; style(this, cBlue) }
        autoSw.setOnCheckedChangeListener { _, c ->
            auto = c
            save()
            if (!c) applyManual()
            content.post { render() }
        }
        autoCard.addView(autoSw)
        content.addView(autoCard, lp(12))

        fun chev(open: Boolean) = icon(if (open) R.drawable.ic_expand_less else R.drawable.ic_expand_more, cSub)

        // Seçili Ağlar (en sık kullanılan kart üstte)
        val sel = moduleCard()
        val sh = moduleHeader(R.drawable.ic_list, getString(R.string.selected_nets),
            getString(R.string.selected_sub), cSub, chev(selOpen))
        sh.setOnClickListener { selOpen = !selOpen; render() }
        sel.addView(sh)
        if (selOpen) {
            if (saved.isEmpty()) sel.addView(tv(getString(R.string.no_selected), 14f, cSub).apply { setPadding(dp(4), dp(4), 0, dp(4)) }, lp(10))
            for (s in saved.sortedBy { it.lowercase() }) sel.addView(savedRow(s), lp(8))
        }
        content.addView(sel, lp(12))

        // Mobil Ağlar
        val mob = moduleCard()
        val mh = moduleHeader(R.drawable.ic_signal, getString(R.string.mobile_nets),
            getString(R.string.mobile_sub), cSub, chev(mobileOpen))
        mh.setOnClickListener { mobileOpen = !mobileOpen; render() }
        mob.addView(mh)
        if (mobileOpen) {
            val simList = sims()
            for (sim in simList) {
                val sub = if (sim.isData) getString(R.string.sim_data) + (if (sim.roaming) " · " + getString(R.string.roaming) else "")
                    else getString(R.string.sim_idle)
                mob.addView(mobileRow(sim.name, sub, sim.slot.toString() in mobileSlots) { c ->
                    if (c) mobileSlots += sim.slot.toString() else mobileSlots -= sim.slot.toString()
                    save()
                }, lp(10))
            }
            if (!hasPhone()) mob.addView(tv(getString(R.string.sim_hint), 12f, cWarn).apply {
                setPadding(dp(4), dp(10), 0, 0)
                setOnClickListener { requestPermissions(arrayOf(Manifest.permission.READ_PHONE_STATE), 2) }
            })
        }
        content.addView(mob, lp(12))

        // Bağlanılan Wi-Fi Ağları (uygulama/servis bağlanılan ağları burada biriktirir)
        val near = moduleCard()
        val nh = moduleHeader(R.drawable.ic_wifi, getString(R.string.avail_nets), getString(R.string.avail_sub), cSub, chev(nearOpen))
        nh.setOnClickListener { nearOpen = !nearOpen; render() }
        near.addView(nh)
        if (nearOpen) {
            val pick = lin(true).apply {
                setPadding(dp(14), dp(14), dp(14), dp(14))
                background = rounded(Color.parseColor("#26397F"), Color.parseColor("#4F6BD8"), 14)
                setOnClickListener { addManually() }
            }
            pick.addView(icon(R.drawable.ic_wifi, Color.WHITE, 26))
            pick.addView(tv(getString(R.string.pick_net), 16f, Color.WHITE, true).apply { setPadding(dp(14), 0, 0, 0) }, weight())
            near.addView(pick, lp(14))
            if (known.isEmpty()) near.addView(tv(getString(R.string.refresh_hint), 13f, cSub).apply { setPadding(dp(4), dp(10), 0, dp(4)) })
            for (s in known) near.addView(knownRow(s, s == current), lp(6))
        }
        content.addView(near, lp(12))
    }

    private data class Sim(val slot: Int, val name: String, val isData: Boolean, val roaming: Boolean)

    /** Her zaman SIM 1 ve SIM 2 satırlarını gösterir; operatör adını yuvaya göre alır. */
    private fun sims(): List<Sim> {
        val active = if (hasPhone()) runCatching {
            getSystemService(SubscriptionManager::class.java).activeSubscriptionInfoList.orEmpty()
        }.getOrDefault(emptyList()) else emptyList()
        val dataId = runCatching { SubscriptionManager.getDefaultDataSubscriptionId() }.getOrDefault(-1)
        val tm = getSystemService(TelephonyManager::class.java)
        return (0..1).map { slot ->
            val info = active.firstOrNull { it.simSlotIndex == slot }
            val operator = if (info != null && hasPhone()) runCatching {
                tm.createForSubscriptionId(info.subscriptionId).networkOperatorName
            }.getOrDefault("") else if (slot == 0 && !hasPhone()) runCatching {
                tm.networkOperatorName
            }.getOrDefault("") else ""
            val provider = operator.ifBlank { info?.carrierName?.toString().orEmpty() }
                .ifBlank { getString(R.string.no_provider) }
            val slotName = getString(if (slot == 0) R.string.sim1 else R.string.sim2)
            val roaming = info?.let {
                runCatching { tm.createForSubscriptionId(it.subscriptionId).isNetworkRoaming }.getOrDefault(false)
            } ?: false
            Sim(slot, "$slotName - $provider", info != null && info.subscriptionId == dataId, roaming)
        }
    }

    private fun mobileRow(title: String, sub: String?, checked: Boolean, onChange: (Boolean) -> Unit): View {
        val r = lin(true).apply { setPadding(dp(14), dp(12), dp(14), dp(12)); background = rounded(cRow, cStroke, 14) }
        r.addView(icon(R.drawable.ic_signal, cIcon, 26))
        val t = lin(false).apply { setPadding(dp(14), 0, dp(8), 0) }
        t.addView(tv(title, 16f, Color.WHITE, true))
        if (sub != null) t.addView(tv(sub, 12f, cSub))
        r.addView(t, weight())
        val sw = Switch(this).apply { isChecked = checked; style(this, cSwitchRuleOn) }
        sw.setOnCheckedChangeListener { _, c -> onChange(c) }
        r.addView(sw)
        return r
    }

    private fun moduleCard() = lin(false).apply {
        setPadding(dp(14), dp(14), dp(14), dp(14)); background = rounded(cCard, cStroke)
    }

    private fun moduleHeader(iconRes: Int, title: String, sub: String, subColor: Int, trailing: View?): LinearLayout {
        val h = lin(true)
        h.addView(icon(iconRes, cIcon, 28))
        val c = lin(false).apply { setPadding(dp(16), 0, dp(8), 0) }
        c.addView(tv(title, 17f, Color.WHITE, true))
        if (sub.isNotBlank()) c.addView(tv(sub, 12f, subColor))
        h.addView(c, weight())
        if (trailing != null) h.addView(trailing)
        return h
    }

    private fun confirmRemove(s: String) {
        sheet(getString(R.string.remove_title), tv(getString(R.string.remove_msg, s), 15f, Color.WHITE),
            getString(R.string.cancel), null, getString(R.string.remove), Color.parseColor("#E5484D")) {
            saved.remove(s); disabled.remove(s); save(); readKnown(); render()
        }
    }

    private fun savedRow(s: String): View {
        val r = lin(true).apply { setPadding(dp(14), dp(12), dp(14), dp(12)); background = rounded(cRow, cStroke, 14) }
        r.addView(icon(R.drawable.ic_wifi, cIcon, 26))
        val t = lin(false).apply { setPadding(dp(12), 0, dp(8), 0) }
        t.addView(tv(s, 16f, Color.WHITE, true))
        r.addView(t, weight())
        val del = icon(R.drawable.ic_delete, Color.parseColor("#F87171"), 18).apply {
            setPadding(dp(7), dp(7), dp(7), dp(7))
            layoutParams = LinearLayout.LayoutParams(dp(32), dp(32)).apply { rightMargin = dp(8) }
            background = rounded(Color.parseColor("#2A1B2E"), Color.TRANSPARENT, 10)
            contentDescription = getString(R.string.remove)
            setOnClickListener { confirmRemove(s) }
        }
        r.addView(del)
        val sw = Switch(this).apply { isChecked = s !in disabled; style(this, cSwitchRuleOn) }
        sw.setOnCheckedChangeListener { _, c ->
            if (c) disabled.remove(s) else disabled.add(s)
            save(); content.post { render() }
        }
        r.addView(sw)
        r.setOnLongClickListener { confirmRemove(s); true }
        return r
    }

    private fun knownRow(s: String, isCurrent: Boolean): View {
        val r = lin(true).apply { setPadding(dp(14), dp(10), dp(14), dp(10)) }
        r.addView(icon(R.drawable.ic_wifi, if (isCurrent) Color.WHITE else cSub, 28))
        val t = lin(false).apply { setPadding(dp(14), 0, 0, 0) }
        t.addView(tv(s, 16f, Color.WHITE, true))
        if (isCurrent) t.addView(tv(getString(R.string.connected_now), 12f, cGreen))
        r.addView(t, weight())
        r.addView(tv(getString(R.string.save), 14f, Color.WHITE).apply {
            setPadding(dp(16), dp(8), dp(16), dp(8)); background = rounded(Color.parseColor("#2A3660"), cStroke, 18)
            setOnClickListener { saved += s; disabled.remove(s); save(); readKnown(); render() }
        })
        // Uzun basınca bu ağı önerilerden kaldır
        r.setOnLongClickListener {
            val seen = prefs().getStringSet("seen", emptySet())!!.toMutableSet()
            seen.remove(s); prefs().edit().putStringSet("seen", HashSet(seen)).apply()
            readKnown(); render(); true
        }
        return r
    }

    // ---------- pencereler (aynı tasarım dili) ----------
    private fun pill(t: String, fill: Int, sp: Float = 15f, ph: Int = dp(18), pv: Int = dp(12), click: () -> Unit) =
        tv(t, sp, Color.WHITE, true).apply {
            gravity = Gravity.CENTER; setPadding(ph, pv, ph, pv)
            background = rounded(fill, Color.TRANSPARENT, 20)
            setOnClickListener { click() }
        }

    private fun input(text: String, hintText: String) = EditText(this).apply {
        setText(text); hint = hintText; setSingleLine(); setTextColor(Color.WHITE); setHintTextColor(cSub); textSize = 16f
        setPadding(dp(14), dp(12), dp(14), dp(12)); background = rounded(cRow, cStroke, 14)
    }

    private fun sheet(title: String, body: View, leftText: String?, onLeft: (() -> Unit)?,
                      rightText: String, rightColor: Int, onRight: (() -> Unit)?): Dialog {
        val d = Dialog(this)
        d.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val box = lin(false).apply {
            setPadding(dp(20), dp(18), dp(20), dp(20))
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(Color.parseColor("#141F45"), Color.parseColor("#0E1A3D"))).apply {
                cornerRadius = dp(28).toFloat(); setStroke(dp(1), cStroke)
            }
        }
        val head = lin(true)
        head.addView(tv(title, 20f, Color.WHITE, true), weight())
        head.addView(icon(R.drawable.ic_close, cSub, 22).apply { setOnClickListener { d.dismiss() } })
        box.addView(head)
        box.addView(body, lp(14))
        val btns = lin(true)
        if (leftText != null) btns.addView(pill(leftText, Color.parseColor("#2A3660")) { d.dismiss(); onLeft?.invoke() },
            LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f).apply { rightMargin = dp(10) })
        btns.addView(pill(rightText, rightColor) { d.dismiss(); onRight?.invoke() }, LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f))
        box.addView(btns, lp(18))
        d.setContentView(ScrollView(this).apply { addView(box); isVerticalScrollBarEnabled = false })
        d.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setLayout((resources.displayMetrics.widthPixels * 0.92).toInt(), WRAP_CONTENT)
            setDimAmount(0.65f)
            setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        }
        d.show()
        return d
    }

    private fun addManually() {
        val et = input("", getString(R.string.ssid_hint))
        sheet(getString(R.string.add_network), et, getString(R.string.cancel), null, getString(R.string.add), cBlue) {
            val s = et.text.toString().trim()
            if (s.isNotEmpty()) { saved += s; disabled.remove(s); save(); readKnown(); render() }
        }
    }

    private val presets = listOf("AdGuard" to "dns.adguard.com", "Cloudflare" to "one.one.one.one",
        "Google" to "dns.google", "Quad9" to "dns.quad9.net")

    private fun dnsName(h: String) =
        presets.firstOrNull { it.second.equals(h, true) }?.let { "${it.first} DNS" } ?: getString(R.string.custom_dns)

    private fun showDnsEditor() {
        val body = lin(false)
        val et = input(dnsHost, getString(R.string.dns_hint))
        et.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_URI
        body.addView(et)
        body.addView(tv(getString(R.string.quick_pick), 12f, cSub), lp(14))
        for (row in presets.chunked(2)) {
            val r = lin(true)
            row.forEachIndexed { i, (name, host) ->
                r.addView(pill(name, Color.parseColor("#2A3660"), 14f, dp(10), dp(10)) { et.setText(host); et.setSelection(host.length) },
                    LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f).apply { if (i == 0) rightMargin = dp(8) })
            }
            body.addView(r, lp(8))
        }
        sheet("Private DNS", body, getString(R.string.cancel), null, getString(R.string.save), Color.parseColor("#1FA974")) {
            dnsHost = et.text.toString().trim().removePrefix("https://").removePrefix("http://").trimEnd('/')
                .ifEmpty { "dns.adguard.com" }
            save(); applyManual(); render()
        }
    }

    private fun showInfo() {
        sheet(getString(R.string.info_title), tv(getString(R.string.info_body), 15f, Color.WHITE)
            .apply { setLineSpacing(dp(3).toFloat(), 1f) },
            null, null, getString(R.string.ok), cBlue, null)
    }

    private fun showHistory() {
        val h = prefs().getString("hist", "")!!.trim()
        val body = tv(if (h.isEmpty()) getString(R.string.no_history) else h, 14f, if (h.isEmpty()) cSub else Color.WHITE)
            .apply { setLineSpacing(dp(6).toFloat(), 1f) }
        sheet(getString(R.string.history), body, if (h.isEmpty()) null else getString(R.string.clear), { prefs().edit().remove("hist").apply() }, getString(R.string.close), cBlue, null)
    }

    private fun permRow(ok: Boolean, title: String, desc: String, action: String?, onAction: (() -> Unit)?): View {
        val r = lin(true).apply { setPadding(dp(14), dp(12), dp(14), dp(12)); background = rounded(cRow, cStroke, 14) }
        r.addView(icon(if (ok) R.drawable.ic_check else R.drawable.ic_warning, if (ok) cGreen else cWarn, 22))
        val t = lin(false).apply { setPadding(dp(12), 0, dp(8), 0) }
        t.addView(tv(title, 15f, Color.WHITE, true))
        t.addView(tv(desc, 12f, cSub))
        r.addView(t, weight())
        if (!ok && action != null) r.addView(pill(action, Color.parseColor("#2A3660"), 13f, dp(14), dp(8)) { onAction?.invoke() })
        return r
    }

    private fun showLanguagePicker(current: String) {
        val tags = arrayOf("tr", "en", "es", "de")
        val labels = arrayOf("🇹🇷  Türkçe", "🇬🇧  English", "🇪🇸  Español", "🇩🇪  Deutsch")
        val body = lin(false)
        tags.forEachIndexed { i, tag ->
            val row = lin(true).apply {
                setPadding(dp(14), dp(12), dp(14), dp(12))
                background = rounded(if (tag == current) Color.parseColor("#1F2D66") else cRow, cStroke, 14)
                addView(tv(labels[i], 16f, Color.WHITE, tag == current), weight())
                if (tag == current) addView(icon(R.drawable.ic_check, cGreen, 22))
                setOnClickListener {
                    prefs().edit().putString("lang", tag).apply()
                    recreate()
                }
            }
            body.addView(row, lp(6))
        }
        sheet(getString(R.string.language), body, getString(R.string.cancel), null, getString(R.string.ok), cBlue, null)
    }

    private fun showSettings() {
        val secure = checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED
        val bgLoc = checkSelfPermission(Manifest.permission.ACCESS_BACKGROUND_LOCATION) == PackageManager.PERMISSION_GRANTED
        var dref: Dialog? = null
        val body = lin(false)

        // Dil seçimi: bayrak + dil adı içeren liste
        val langCard = moduleCard()
        val curLang = prefs().getString("lang", null) ?: defaultLang(this)
        val langNames = mapOf("tr" to "🇹🇷  Türkçe", "en" to "🇬🇧  English",
            "es" to "🇪🇸  Español", "de" to "🇩🇪  Deutsch")
        val langRow = lin(true).apply {
            setPadding(dp(4), dp(10), dp(4), dp(10))
            isClickable = true
            setOnClickListener { showLanguagePicker(curLang) }
        }
        langRow.addView(tv(getString(R.string.language), 15f, Color.WHITE, true), weight())
        langRow.addView(tv(langNames[curLang] ?: langNames["en"]!!, 15f, cSub))
        langRow.addView(icon(R.drawable.ic_expand_more, cSub, 22).apply {
            setPadding(dp(8), 0, 0, 0)
        })
        langCard.addView(langRow)
        langCard.setOnClickListener { showLanguagePicker(curLang) }
        body.addView(langCard)

        // Açılır-kapanır İzinler kartı (diğer modüllerle aynı yapı)
        val permCard = moduleCard()
        val permContent = lin(false).apply { visibility = if (permissionsOpen) View.VISIBLE else View.GONE }
        val permHeader = moduleHeader(R.drawable.ic_shield, getString(R.string.perm_title), "", cSub,
            icon(if (permissionsOpen) R.drawable.ic_expand_less else R.drawable.ic_expand_more, cSub))
        val permChevron = permHeader.getChildAt(permHeader.childCount - 1) as ImageView
        permHeader.setOnClickListener {
            permissionsOpen = !permissionsOpen
            permContent.visibility = if (permissionsOpen) View.VISIBLE else View.GONE
            permChevron.setImageResource(if (permissionsOpen) R.drawable.ic_expand_less else R.drawable.ic_expand_more)
        }
        permCard.addView(permHeader)
        permContent.addView(permRow(secure, getString(R.string.perm_secure),
            if (secure) getString(R.string.perm_granted) else getString(R.string.perm_secure_need), null, null), lp(8))
        if (!secure) {
            val cmd = "adb shell pm grant $packageName android.permission.WRITE_SECURE_SETTINGS"
            val cr = lin(true).apply {
                setPadding(dp(12), dp(10), dp(8), dp(10)); background = rounded(Color.parseColor("#0B1230"), cStroke, 12)
            }
            cr.addView(tv(cmd, 11f, cGreen).apply { typeface = Typeface.MONOSPACE; setTextIsSelectable(true) }, weight())
            cr.addView(icon(R.drawable.ic_copy, cSub, 24).apply {
                setPadding(dp(2), dp(2), dp(2), dp(2))
                setOnClickListener {
                    getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("adb", cmd))
                    toast(getString(R.string.copied))
                }
            })
            permContent.addView(cr, lp(6))
        }
        permContent.addView(permRow(hasLoc(), getString(R.string.perm_loc),
            if (hasLoc()) getString(R.string.perm_granted) else getString(R.string.perm_loc_need), getString(R.string.give)) {
            dref?.dismiss()
            requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.POST_NOTIFICATIONS), 1)
        }, lp(8))
        permContent.addView(permRow(bgLoc, getString(R.string.perm_bg),
            if (bgLoc) getString(R.string.perm_granted) else getString(R.string.perm_bg_need), getString(R.string.open)) {
            dref?.dismiss()
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
        }, lp(8))
        permContent.addView(permRow(hasPhone(), getString(R.string.perm_phone),
            if (hasPhone()) getString(R.string.perm_granted) else getString(R.string.perm_phone_need), getString(R.string.give)) {
            dref?.dismiss()
            requestPermissions(arrayOf(Manifest.permission.READ_PHONE_STATE), 2)
        }, lp(8))
        permCard.addView(permContent)
        body.addView(permCard, lp(12))

        dref = sheet(getString(R.string.settings), body, null, null, getString(R.string.ok), cBlue, null)
    }
}
