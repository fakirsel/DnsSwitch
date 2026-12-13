package com.example.dnsswitch

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        if (c.getSharedPreferences("p", Context.MODE_PRIVATE).getBoolean("auto", c.getSharedPreferences("p", Context.MODE_PRIVATE).getBoolean("on", false)))
            c.startForegroundService(Intent(c, DnsService::class.java))
    }
}
