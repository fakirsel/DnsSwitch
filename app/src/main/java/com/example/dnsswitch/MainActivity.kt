package com.example.dnsswitch

import android.Manifest
import android.app.Activity
import android.app.Dialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.telephony.SubscriptionManager
import android.telephony.TelephonyManager
import android.view.Gravity
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.view.Window
import android.view.WindowInsetsController
import android.view.WindowManager
import android.widget.*
import java.util.Locale

class MainActivity : Activity() {

    /** Uygulamanın renk temasını tanımlayan renk paleti. */
    private data class Palette(
        val id: String,
        val isLight: Boolean,
        val previewHex: String,
        val bgTop: Int,
        val bgBottom: Int,
        val card: Int,
        val stroke: Int,
        val row: Int,
        val text: Int,
        val sub: Int,
        val green: Int,
        val switchMainOn: Int,
        val switchRuleOn: Int,
        val switchOff: Int,
        val offAccent: Int,
        val blue: Int,
        val btnBlue: Int,
        val btnGreen: Int,
        val pillBg: Int,
        val pillText: Int,
        val icon: Int,
        val barIcon: Int,
        val warn: Int,
        val infoBg: Int,
        val autoStroke: Int,
        val boltOff: Int,
        val addBg: Int,
        val addStroke: Int,
        val addText: Int,
        val delBg: Int,
        val delIcon: Int,
        val sheetTop: Int,
        val sheetBottom: Int,
        val selectedRowBg: Int,
        val codeBg: Int,
        val codeText: Int,
        val activeStart: Int,
        val activeEnd: Int,
        val activeIconBg: Int,
        val pausedStart: Int,
        val pausedEnd: Int,
        val pausedIconBg: Int,
        val pausedSub: Int,
        val offStart: Int,
        val offEnd: Int,
        val offIconBg: Int
    )

    private fun palette(id: String): Palette = when (id) {
        "obsidian" -> Palette(
            id = "obsidian", isLight = false, previewHex = "#090A0D",
            bgTop = Color.parseColor("#090A0D"), bgBottom = Color.parseColor("#0E1015"),
            card = Color.parseColor("#14171D"), stroke = Color.parseColor("#252A34"),
            row = Color.parseColor("#1B1F27"), text = Color.parseColor("#F4F4F5"),
            sub = Color.parseColor("#8E95A5"), green = Color.parseColor("#10B981"),
            switchMainOn = Color.parseColor("#10B981"), switchRuleOn = Color.parseColor("#F59E0B"),
            switchOff = Color.parseColor("#2C323F"), offAccent = Color.parseColor("#71717A"),
            blue = Color.parseColor("#3B82F6"), btnBlue = Color.parseColor("#2563EB"),
            btnGreen = Color.parseColor("#059669"), pillBg = Color.parseColor("#222732"),
            pillText = Color.parseColor("#F4F4F5"), icon = Color.parseColor("#A1A8B8"),
            barIcon = Color.parseColor("#E4E4E7"), warn = Color.parseColor("#F59E0B"),
            infoBg = Color.parseColor("#1D212A"), autoStroke = Color.parseColor("#2E3B52"),
            boltOff = Color.parseColor("#525866"), addBg = Color.parseColor("#1F293D"),
            addStroke = Color.parseColor("#33466B"), addText = Color.parseColor("#F4F4F5"),
            delBg = Color.parseColor("#2C1B20"), delIcon = Color.parseColor("#F87171"),
            sheetTop = Color.parseColor("#181C24"), sheetBottom = Color.parseColor("#111318"),
            selectedRowBg = Color.parseColor("#222938"), codeBg = Color.parseColor("#0B0D11"),
            codeText = Color.parseColor("#10B981"),
            activeStart = Color.parseColor("#0D221B"), activeEnd = Color.parseColor("#14171D"),
            activeIconBg = Color.parseColor("#0F2920"),
            pausedStart = Color.parseColor("#271D0C"), pausedEnd = Color.parseColor("#14171D"),
            pausedIconBg = Color.parseColor("#2E210C"), pausedSub = Color.parseColor("#FCD34D"),
            offStart = Color.parseColor("#181A20"), offEnd = Color.parseColor("#14171D"),
            offIconBg = Color.parseColor("#1F222A")
        )
        "light" -> Palette(
            id = "light", isLight = true, previewHex = "#F3F4F6",
            bgTop = Color.parseColor("#F3F4F6"), bgBottom = Color.parseColor("#EBEEF2"),
            card = Color.parseColor("#FFFFFF"), stroke = Color.parseColor("#E2E8F0"),
            row = Color.parseColor("#F8FAFC"), text = Color.parseColor("#0F172A"),
            sub = Color.parseColor("#64748B"), green = Color.parseColor("#059669"),
            switchMainOn = Color.parseColor("#10B981"), switchRuleOn = Color.parseColor("#D97706"),
            switchOff = Color.parseColor("#CBD5E1"), offAccent = Color.parseColor("#64748B"),
            blue = Color.parseColor("#2563EB"), btnBlue = Color.parseColor("#2563EB"),
            btnGreen = Color.parseColor("#059669"), pillBg = Color.parseColor("#E2E8F0"),
            pillText = Color.parseColor("#0F172A"), icon = Color.parseColor("#3B82F6"),
            barIcon = Color.parseColor("#1E293B"), warn = Color.parseColor("#D97706"),
            infoBg = Color.parseColor("#E2E8F0"), autoStroke = Color.parseColor("#BFDBFE"),
            boltOff = Color.parseColor("#94A3B8"), addBg = Color.parseColor("#EFF6FF"),
            addStroke = Color.parseColor("#BFDBFE"), addText = Color.parseColor("#1D4ED8"),
            delBg = Color.parseColor("#FEE2E2"), delIcon = Color.parseColor("#DC2626"),
            sheetTop = Color.parseColor("#FFFFFF"), sheetBottom = Color.parseColor("#F8FAFC"),
            selectedRowBg = Color.parseColor("#E0ECFF"), codeBg = Color.parseColor("#0F172A"),
            codeText = Color.parseColor("#34D399"),
            activeStart = Color.parseColor("#ECFDF5"), activeEnd = Color.parseColor("#FFFFFF"),
            activeIconBg = Color.parseColor("#D1FAE5"),
            pausedStart = Color.parseColor("#FFFBEB"), pausedEnd = Color.parseColor("#FFFFFF"),
            pausedIconBg = Color.parseColor("#FEF3C7"), pausedSub = Color.parseColor("#B45309"),
            offStart = Color.parseColor("#F1F5F9"), offEnd = Color.parseColor("#FFFFFF"),
            offIconBg = Color.parseColor("#E2E8F0")
        )
        else -> Palette(
            // Kuzey Grisi (Nordic Slate - varsayılan)
            id = "nordic", isLight = false, previewHex = "#1B2331",
            bgTop = Color.parseColor("#11161F"), bgBottom = Color.parseColor("#161D29"),
            card = Color.parseColor("#1B2331"), stroke = Color.parseColor("#2E3A4F"),
            row = Color.parseColor("#222C3D"), text = Color.parseColor("#F1F5F9"),
            sub = Color.parseColor("#94A3B8"), green = Color.parseColor("#34D399"),
            switchMainOn = Color.parseColor("#34D399"), switchRuleOn = Color.parseColor("#FBBF24"),
            switchOff = Color.parseColor("#364359"), offAccent = Color.parseColor("#94A3B8"),
            blue = Color.parseColor("#60A5FA"), btnBlue = Color.parseColor("#3B82F6"),
            btnGreen = Color.parseColor("#10B981"), pillBg = Color.parseColor("#27344A"),
            pillText = Color.parseColor("#F1F5F9"), icon = Color.parseColor("#7DD3FC"),
            barIcon = Color.parseColor("#E2E8F0"), warn = Color.parseColor("#FBBF24"),
            infoBg = Color.parseColor("#232E40"), autoStroke = Color.parseColor("#3D5680"),
            boltOff = Color.parseColor("#64748B"), addBg = Color.parseColor("#243B5E"),
            addStroke = Color.parseColor("#3B5E94"), addText = Color.parseColor("#F1F5F9"),
            delBg = Color.parseColor("#32232B"), delIcon = Color.parseColor("#FCA5A5"),
            sheetTop = Color.parseColor("#1C2535"), sheetBottom = Color.parseColor("#141B27"),
            selectedRowBg = Color.parseColor("#263550"), codeBg = Color.parseColor("#101620"),
            codeText = Color.parseColor("#34D399"),
            activeStart = Color.parseColor("#122B29"), activeEnd = Color.parseColor("#1B2331"),
            activeIconBg = Color.parseColor("#13332F"),
            pausedStart = Color.parseColor("#2D2614"), pausedEnd = Color.parseColor("#1B2331"),
            pausedIconBg = Color.parseColor("#362D16"), pausedSub = Color.parseColor("#FDE68A"),
            offStart = Color.parseColor("#1E2736"), offEnd = Color.parseColor("#1B2331"),
            offIconBg = Color.parseColor("#253042")
        )
    }

    private lateinit var th: Palette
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

    private fun themeLabel(id: String): String = when (id) {
        "obsidian" -> getString(R.string.theme_obsidian)
        "light" -> getString(R.string.theme_light)
        else -> getString(R.string.theme_nordic)
    }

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
        // Kapalı anahtarlar nötr; açık renk göreve göre (yeşil/mavi/amber) ayrışır
        sw.thumbTintList = ColorStateList(st, intArrayOf(Color.WHITE, Color.WHITE))
        sw.trackTintList = ColorStateList(st, intArrayOf(onColor, th.switchOff))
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
        th = palette(p.getString("theme", "nordic") ?: "nordic")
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
        load()
        window.statusBarColor = th.bgTop
        window.navigationBarColor = th.bgBottom
        if (!hasLoc()) rootPermissionRequestPending = true

        val root = lin(false).apply {
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(th.bgTop, th.bgBottom))
            setPadding(dp(16), dp(12), dp(16), dp(12))
        }
        val header = lin(true).apply { setPadding(dp(4), dp(4), dp(4), dp(8)) }
        header.addView(icon(R.drawable.ic_wifi, th.icon, 36))
        header.addView(tv("DNS Switch", 26f, th.text, true).apply { setPadding(dp(14), 0, 0, 0) }, weight())
        header.addView(icon(R.drawable.ic_info, th.text, 22).apply {
            setPadding(dp(8), dp(8), dp(8), dp(8))
            layoutParams = LinearLayout.LayoutParams(dp(40), dp(40))
            background = rounded(th.infoBg, th.stroke, 20)
            setOnClickListener { showInfo() }
        })
        root.addView(header, lp())

        content = lin(false)
        root.addView(ScrollView(this).apply { addView(content); isVerticalScrollBarEnabled = false },
            LinearLayout.LayoutParams(MATCH_PARENT, 0, 1f))

        val bar = lin(true).apply { background = rounded(th.card, th.stroke, 28) }
        bar.addView(navItem(R.drawable.ic_history, getString(R.string.history)) { showHistory() }, weight())
        bar.addView(View(this).apply { setBackgroundColor(th.stroke) }, LinearLayout.LayoutParams(dp(1), dp(40)))
        bar.addView(navItem(R.drawable.ic_settings, getString(R.string.settings)) { showSettings() }, weight())
        root.addView(bar, lp(10))
        setContentView(root)

        // Açık temada durum/gezinme çubuğu ikonlarını koyu, koyu temalarda açık yap
        window.decorView.post {
            val mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
            window.insetsController?.setSystemBarsAppearance(if (th.isLight) mask else 0, mask)
        }
        if (rootPermissionRequestPending) root.post { requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.POST_NOTIFICATIONS), 1) }
    }

    private fun navItem(res: Int, label: String, click: () -> Unit): View = lin(false).apply {
        gravity = Gravity.CENTER
        setPadding(0, dp(16), 0, dp(16))
        contentDescription = label
        addView(icon(res, th.barIcon, 26))
        setOnClickListener { click() }
    }

    override fun onResume() {
        super.onResume()
        prefs().registerOnSharedPreferenceChangeListener(prefListener)
        // Otomatik geçiş açıksa servisi canlı tut ve o anki aktif ağı anında senkronize et
        if (auto) startForegroundService(Intent(this, DnsService::class.java))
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
            !dnsOn -> th.offAccent
            paused -> th.switchRuleOn
            else -> th.green
        }
        val cardColors = when {
            !dnsOn -> intArrayOf(th.offStart, th.offEnd)
            paused -> intArrayOf(th.pausedStart, th.pausedEnd)
            else -> intArrayOf(th.activeStart, th.activeEnd)
        }
        val iconFill = when {
            !dnsOn -> th.offIconBg
            paused -> th.pausedIconBg
            else -> th.activeIconBg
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
        val subTextColor = if (paused) th.pausedSub else th.sub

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
        col.addView(tv(dnsName(dnsHost), 20f, th.text, true))
        col.addView(tv(subText, 13f, subTextColor))
        col.setOnClickListener { showDnsEditor() }
        card.addView(col, weight())
        card.addView(icon(R.drawable.ic_edit, th.sub, 20).apply {
            setPadding(dp(6), dp(6), dp(6), dp(6))
            layoutParams = LinearLayout.LayoutParams(dp(32), dp(32))
            setOnClickListener { showDnsEditor() }
        })
        val master = Switch(this).apply { isChecked = dnsOn; style(this, th.switchMainOn) }
        master.setOnCheckedChangeListener { _, c -> dnsOn = c; save(); applyManual(); content.post { render() } }
        card.addView(master)
        content.addView(card, lp(4))

        // Eksik kurulum uyarısı
        val missing = checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) != PackageManager.PERMISSION_GRANTED ||
            !hasLoc() || checkSelfPermission(Manifest.permission.ACCESS_BACKGROUND_LOCATION) != PackageManager.PERMISSION_GRANTED
        if (missing) content.addView(tv(getString(R.string.setup_warn), 13f, th.warn).apply {
            setPadding(dp(6), dp(8), dp(6), 0); setOnClickListener { showSettings() }
        }, lp(6))

        // Otomatik geçiş: ana ekranda kompakt tek satır
        val autoCard = lin(true).apply {
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = rounded(th.card, if (auto) th.autoStroke else th.stroke, 18)
        }
        autoCard.addView(icon(R.drawable.ic_bolt, if (auto) th.blue else th.boltOff, 22))
        val autoText = lin(false).apply { setPadding(dp(12), 0, dp(8), 0) }
        autoText.addView(tv(getString(R.string.auto_switch), 15f, th.text, true))
        autoText.addView(tv(getString(if (auto) R.string.auto_on_short else R.string.auto_off_short), 12f, if (auto) th.sub else th.warn))
        autoCard.addView(autoText, weight())
        val autoSw = Switch(this).apply { isChecked = auto; style(this, th.blue) }
        autoSw.setOnCheckedChangeListener { _, c ->
            auto = c
            save()
            if (!c) applyManual()
            content.post { render() }
        }
        autoCard.addView(autoSw)
        content.addView(autoCard, lp(12))

        fun chev(open: Boolean) = icon(if (open) R.drawable.ic_expand_less else R.drawable.ic_expand_more, th.sub)

        // Seçili Ağlar (en sık kullanılan kart üstte)
        val sel = moduleCard()
        val sh = moduleHeader(R.drawable.ic_list, getString(R.string.selected_nets),
            getString(R.string.selected_sub), th.sub, chev(selOpen))
        sh.setOnClickListener { selOpen = !selOpen; render() }
        sel.addView(sh)
        if (selOpen) {
            if (saved.isEmpty()) sel.addView(tv(getString(R.string.no_selected), 14f, th.sub).apply { setPadding(dp(4), dp(4), 0, dp(4)) }, lp(10))
            for (s in saved.sortedBy { it.lowercase() }) sel.addView(savedRow(s), lp(8))
        }
        content.addView(sel, lp(12))

        // Mobil Ağlar
        val mob = moduleCard()
        val mh = moduleHeader(R.drawable.ic_signal, getString(R.string.mobile_nets),
            getString(R.string.mobile_sub), th.sub, chev(mobileOpen))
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
            if (!hasPhone()) mob.addView(tv(getString(R.string.sim_hint), 12f, th.warn).apply {
                setPadding(dp(4), dp(10), 0, 0)
                setOnClickListener { requestPermissions(arrayOf(Manifest.permission.READ_PHONE_STATE), 2) }
            })
        }
        content.addView(mob, lp(12))

        // Bağlanılan Wi-Fi Ağları (uygulama/servis bağlanılan ağları burada biriktirir)
        val near = moduleCard()
        val nh = moduleHeader(R.drawable.ic_wifi, getString(R.string.avail_nets), getString(R.string.avail_sub), th.sub, chev(nearOpen))
        nh.setOnClickListener { nearOpen = !nearOpen; render() }
        near.addView(nh)
        if (nearOpen) {
            val pick = lin(true).apply {
                setPadding(dp(14), dp(14), dp(14), dp(14))
                background = rounded(th.addBg, th.addStroke, 14)
                setOnClickListener { addManually() }
            }
            pick.addView(icon(R.drawable.ic_wifi, th.addText, 26))
            pick.addView(tv(getString(R.string.pick_net), 16f, th.addText, true).apply { setPadding(dp(14), 0, 0, 0) }, weight())
            near.addView(pick, lp(14))
            if (known.isEmpty()) near.addView(tv(getString(R.string.refresh_hint), 13f, th.sub).apply { setPadding(dp(4), dp(10), 0, dp(4)) })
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
        val r = lin(true).apply { setPadding(dp(14), dp(12), dp(14), dp(12)); background = rounded(th.row, th.stroke, 14) }
        r.addView(icon(R.drawable.ic_signal, th.icon, 26))
        val t = lin(false).apply { setPadding(dp(14), 0, dp(8), 0) }
        t.addView(tv(title, 16f, th.text, true))
        if (sub != null) t.addView(tv(sub, 12f, th.sub))
        r.addView(t, weight())
        val sw = Switch(this).apply { isChecked = checked; style(this, th.switchRuleOn) }
        sw.setOnCheckedChangeListener { _, c -> onChange(c) }
        r.addView(sw)
        return r
    }

    private fun moduleCard() = lin(false).apply {
        setPadding(dp(14), dp(14), dp(14), dp(14)); background = rounded(th.card, th.stroke)
    }

    private fun moduleHeader(iconRes: Int, title: String, sub: String, subColor: Int, trailing: View?): LinearLayout {
        val h = lin(true)
        h.addView(icon(iconRes, th.icon, 28))
        val c = lin(false).apply { setPadding(dp(16), 0, dp(8), 0) }
        c.addView(tv(title, 17f, th.text, true))
        if (sub.isNotBlank()) c.addView(tv(sub, 12f, subColor))
        h.addView(c, weight())
        if (trailing != null) h.addView(trailing)
        return h
    }

    private fun confirmRemove(s: String) {
        sheet(getString(R.string.remove_title), tv(getString(R.string.remove_msg, s), 15f, th.text),
            getString(R.string.cancel), null, getString(R.string.remove), Color.parseColor("#E5484D")) {
            saved.remove(s); disabled.remove(s); save(); readKnown(); render()
        }
    }

    private fun savedRow(s: String): View {
        val r = lin(true).apply { setPadding(dp(14), dp(12), dp(14), dp(12)); background = rounded(th.row, th.stroke, 14) }
        r.addView(icon(R.drawable.ic_wifi, th.icon, 26))
        val t = lin(false).apply { setPadding(dp(12), 0, dp(8), 0) }
        t.addView(tv(s, 16f, th.text, true))
        r.addView(t, weight())
        val del = icon(R.drawable.ic_delete, th.delIcon, 18).apply {
            setPadding(dp(7), dp(7), dp(7), dp(7))
            layoutParams = LinearLayout.LayoutParams(dp(32), dp(32)).apply { rightMargin = dp(8) }
            background = rounded(th.delBg, Color.TRANSPARENT, 10)
            contentDescription = getString(R.string.remove)
            setOnClickListener { confirmRemove(s) }
        }
        r.addView(del)
        val sw = Switch(this).apply { isChecked = s !in disabled; style(this, th.switchRuleOn) }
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
        r.addView(icon(R.drawable.ic_wifi, if (isCurrent) th.text else th.sub, 28))
        val t = lin(false).apply { setPadding(dp(14), 0, 0, 0) }
        t.addView(tv(s, 16f, th.text, true))
        if (isCurrent) t.addView(tv(getString(R.string.connected_now), 12f, th.green))
        r.addView(t, weight())
        r.addView(tv(getString(R.string.save), 14f, th.pillText, true).apply {
            setPadding(dp(16), dp(8), dp(16), dp(8)); background = rounded(th.pillBg, th.stroke, 18)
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
    private fun pill(t: String, fill: Int, sp: Float = 15f, ph: Int = dp(18), pv: Int = dp(12), textColor: Int = Color.WHITE, click: () -> Unit) =
        tv(t, sp, textColor, true).apply {
            gravity = Gravity.CENTER; setPadding(ph, pv, ph, pv)
            background = rounded(fill, Color.TRANSPARENT, 20)
            setOnClickListener { click() }
        }

    private fun input(text: String, hintText: String) = EditText(this).apply {
        setText(text); hint = hintText; setSingleLine(); setTextColor(th.text); setHintTextColor(th.sub); textSize = 16f
        setPadding(dp(14), dp(12), dp(14), dp(12)); background = rounded(th.row, th.stroke, 14)
    }

    private fun sheet(title: String, body: View, leftText: String?, onLeft: (() -> Unit)?,
                      rightText: String, rightColor: Int, onRight: (() -> Unit)?): Dialog {
        val d = Dialog(this)
        d.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val box = lin(false).apply {
            setPadding(dp(20), dp(18), dp(20), dp(20))
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(th.sheetTop, th.sheetBottom)).apply {
                cornerRadius = dp(28).toFloat(); setStroke(dp(1), th.stroke)
            }
        }
        val head = lin(true)
        head.addView(tv(title, 20f, th.text, true), weight())
        head.addView(icon(R.drawable.ic_close, th.sub, 22).apply { setOnClickListener { d.dismiss() } })
        box.addView(head)
        box.addView(body, lp(14))
        val btns = lin(true)
        if (leftText != null) btns.addView(pill(leftText, th.pillBg, textColor = th.pillText) { d.dismiss(); onLeft?.invoke() },
            LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f).apply { rightMargin = dp(10) })
        btns.addView(pill(rightText, rightColor) { d.dismiss(); onRight?.invoke() }, LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f))
        box.addView(btns, lp(18))
        d.setContentView(ScrollView(this).apply { addView(box); isVerticalScrollBarEnabled = false })
        d.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setLayout((resources.displayMetrics.widthPixels * 0.92).toInt(), WRAP_CONTENT)
            setDimAmount(if (th.isLight) 0.45f else 0.65f)
            setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        }
        d.show()
        return d
    }

    private fun addManually() {
        val et = input("", getString(R.string.ssid_hint))
        sheet(getString(R.string.add_network), et, getString(R.string.cancel), null, getString(R.string.add), th.btnBlue) {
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
        body.addView(tv(getString(R.string.quick_pick), 12f, th.sub), lp(14))
        for (row in presets.chunked(2)) {
            val r = lin(true)
            row.forEachIndexed { i, (name, host) ->
                r.addView(pill(name, th.pillBg, 14f, dp(10), dp(10), th.pillText) { et.setText(host); et.setSelection(host.length) },
                    LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f).apply { if (i == 0) rightMargin = dp(8) })
            }
            body.addView(r, lp(8))
        }
        sheet("Private DNS", body, getString(R.string.cancel), null, getString(R.string.save), th.btnGreen) {
            dnsHost = et.text.toString().trim().removePrefix("https://").removePrefix("http://").trimEnd('/')
                .ifEmpty { "dns.adguard.com" }
            save(); applyManual(); render()
        }
    }

    private fun showInfo() {
        sheet(getString(R.string.info_title), tv(getString(R.string.info_body), 15f, th.text)
            .apply { setLineSpacing(dp(3).toFloat(), 1f) },
            null, null, getString(R.string.ok), th.btnBlue, null)
    }

    private fun showHistory() {
        val h = prefs().getString("hist", "")!!.trim()
        val body = tv(if (h.isEmpty()) getString(R.string.no_history) else h, 14f, if (h.isEmpty()) th.sub else th.text)
            .apply { setLineSpacing(dp(6).toFloat(), 1f) }
        sheet(getString(R.string.history), body, if (h.isEmpty()) null else getString(R.string.clear), { prefs().edit().remove("hist").apply() }, getString(R.string.close), th.btnBlue, null)
    }

    private fun permRow(ok: Boolean, title: String, desc: String, action: String?, onAction: (() -> Unit)?): View {
        val r = lin(true).apply { setPadding(dp(14), dp(12), dp(14), dp(12)); background = rounded(th.row, th.stroke, 14) }
        r.addView(icon(if (ok) R.drawable.ic_check else R.drawable.ic_warning, if (ok) th.green else th.warn, 22))
        val t = lin(false).apply { setPadding(dp(12), 0, dp(8), 0) }
        t.addView(tv(title, 15f, th.text, true))
        t.addView(tv(desc, 12f, th.sub))
        r.addView(t, weight())
        if (!ok && action != null) r.addView(pill(action, th.pillBg, 13f, dp(14), dp(8), th.pillText) { onAction?.invoke() })
        return r
    }

    private fun colorDot(hex: String): View = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(dp(18), dp(18)).apply { rightMargin = dp(12) }
        background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(Color.parseColor(hex))
            setStroke(dp(1), th.stroke)
        }
    }

    private fun showThemePicker(currentTheme: String, parentDialog: Dialog?) {
        val ids = arrayOf("nordic", "obsidian", "light")
        var picker: Dialog? = null
        val body = lin(false)
        ids.forEach { id ->
            val p = palette(id)
            val row = lin(true).apply {
                setPadding(dp(14), dp(12), dp(14), dp(12))
                background = rounded(if (id == currentTheme) th.selectedRowBg else th.row, th.stroke, 14)
                addView(colorDot(p.previewHex))
                addView(tv(themeLabel(id), 16f, th.text, id == currentTheme), weight())
                if (id == currentTheme) addView(icon(R.drawable.ic_check, th.green, 22))
                setOnClickListener {
                    prefs().edit().putString("theme", id).apply()
                    picker?.dismiss()
                    parentDialog?.dismiss()
                    recreate()
                }
            }
            body.addView(row, lp(6))
        }
        picker = sheet(getString(R.string.theme), body, getString(R.string.cancel), null, getString(R.string.ok), th.btnBlue, null)
    }

    private fun showLanguagePicker(current: String, parentDialog: Dialog?) {
        val tags = arrayOf("tr", "en", "es", "de")
        val labels = arrayOf("🇹🇷  Türkçe", "🇬🇧  English", "🇪🇸  Español", "🇩🇪  Deutsch")
        var picker: Dialog? = null
        val body = lin(false)
        tags.forEachIndexed { i, tag ->
            val row = lin(true).apply {
                setPadding(dp(14), dp(12), dp(14), dp(12))
                background = rounded(if (tag == current) th.selectedRowBg else th.row, th.stroke, 14)
                addView(tv(labels[i], 16f, th.text, tag == current), weight())
                if (tag == current) addView(icon(R.drawable.ic_check, th.green, 22))
                setOnClickListener {
                    prefs().edit().putString("lang", tag).apply()
                    picker?.dismiss()
                    parentDialog?.dismiss()
                    recreate()
                }
            }
            body.addView(row, lp(6))
        }
        picker = sheet(getString(R.string.language), body, getString(R.string.cancel), null, getString(R.string.ok), th.btnBlue, null)
    }

    private fun showSettings() {
        val secure = checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED
        val bgLoc = checkSelfPermission(Manifest.permission.ACCESS_BACKGROUND_LOCATION) == PackageManager.PERMISSION_GRANTED
        val batteryOk = getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(packageName)
        var dref: Dialog? = null
        val body = lin(false)

        // Tema seçimi: Kuzey Grisi / Obsidyen / Açık
        val themeCard = moduleCard()
        val curTheme = prefs().getString("theme", "nordic") ?: "nordic"
        val themeRow = lin(true).apply {
            setPadding(dp(4), dp(10), dp(4), dp(10))
            isClickable = true
            setOnClickListener { showThemePicker(curTheme, dref) }
        }
        themeRow.addView(tv(getString(R.string.theme), 15f, th.text, true), weight())
        themeRow.addView(colorDot(th.previewHex).apply {
            (layoutParams as LinearLayout.LayoutParams).rightMargin = dp(8)
        })
        themeRow.addView(tv(themeLabel(curTheme), 15f, th.sub))
        themeRow.addView(icon(R.drawable.ic_expand_more, th.sub, 22).apply {
            setPadding(dp(8), 0, 0, 0)
        })
        themeCard.addView(themeRow)
        themeCard.setOnClickListener { showThemePicker(curTheme, dref) }
        body.addView(themeCard)

        // Dil seçimi: bayrak + dil adı içeren liste
        val langCard = moduleCard()
        val curLang = prefs().getString("lang", null) ?: defaultLang(this)
        val langNames = mapOf("tr" to "🇹🇷  Türkçe", "en" to "🇬🇧  English",
            "es" to "🇪🇸  Español", "de" to "🇩🇪  Deutsch")
        val langRow = lin(true).apply {
            setPadding(dp(4), dp(10), dp(4), dp(10))
            isClickable = true
            setOnClickListener { showLanguagePicker(curLang, dref) }
        }
        langRow.addView(tv(getString(R.string.language), 15f, th.text, true), weight())
        langRow.addView(tv(langNames[curLang] ?: langNames["en"]!!, 15f, th.sub))
        langRow.addView(icon(R.drawable.ic_expand_more, th.sub, 22).apply {
            setPadding(dp(8), 0, 0, 0)
        })
        langCard.addView(langRow)
        langCard.setOnClickListener { showLanguagePicker(curLang, dref) }
        body.addView(langCard, lp(12))

        // Açılır-kapanır İzinler kartı (diğer modüllerle aynı yapı)
        val permCard = moduleCard()
        val permContent = lin(false).apply { visibility = if (permissionsOpen) View.VISIBLE else View.GONE }
        val permHeader = moduleHeader(R.drawable.ic_shield, getString(R.string.perm_title), "", th.sub,
            icon(if (permissionsOpen) R.drawable.ic_expand_less else R.drawable.ic_expand_more, th.sub))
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
                setPadding(dp(12), dp(10), dp(8), dp(10)); background = rounded(th.codeBg, th.stroke, 12)
            }
            cr.addView(tv(cmd, 11f, th.codeText).apply { typeface = Typeface.MONOSPACE; setTextIsSelectable(true) }, weight())
            cr.addView(icon(R.drawable.ic_copy, th.sub, 24).apply {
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
        permContent.addView(permRow(batteryOk, getString(R.string.perm_battery),
            if (batteryOk) getString(R.string.perm_battery_ok) else getString(R.string.perm_battery_need), getString(R.string.open)) {
            dref?.dismiss()
            runCatching { startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) }
                .onFailure { startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName"))) }
        }, lp(8))
        permCard.addView(permContent)
        body.addView(permCard, lp(12))

        dref = sheet(getString(R.string.settings), body, null, null, getString(R.string.ok), th.btnBlue, null)
    }
}
