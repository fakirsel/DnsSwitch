package com.example.dnsswitch

import android.content.Context
import android.provider.Settings
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Dns {
    fun prefs(c: Context) = c.getSharedPreferences("p", Context.MODE_PRIVATE)

    fun log(c: Context, msg: String) {
        val p = prefs(c)
        val t = SimpleDateFormat("dd.MM HH:mm", Locale.getDefault()).format(Date())
        val old = p.getString("hist", "")!!.split("\n").filter { it.isNotBlank() }
        p.edit().putString("hist", (listOf("$t  $msg") + old).take(30).joinToString("\n")).apply()
    }

    /** Sistem Private DNS ayarını açar/kapatır. WRITE_SECURE_SETTINGS izni yoksa false döner. */
    fun set(c: Context, enable: Boolean, offReason: String? = null): Boolean {
        return try {
            val r = c.contentResolver
            val host = prefs(c).getString("dns", "dns.adguard.com")!!.trim().ifEmpty { "dns.adguard.com" }
            val mode = if (enable) "hostname" else "off"
            if (enable && Settings.Global.getString(r, "private_dns_specifier") != host)
                Settings.Global.putString(r, "private_dns_specifier", host)
            if (Settings.Global.getString(r, "private_dns_mode") != mode) {
                Settings.Global.putString(r, "private_dns_mode", mode)
                log(c, if (enable) c.getString(R.string.log_on, host) else offReason ?: c.getString(R.string.log_off))
            }
            true
        } catch (e: SecurityException) { false }
    }
}
