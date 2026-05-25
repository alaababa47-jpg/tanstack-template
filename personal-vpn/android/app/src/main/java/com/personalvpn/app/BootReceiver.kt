package com.personalvpn.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED && VpnConfig.isConfigured()) {
            ContextCompat.startForegroundService(
                context,
                Intent(context, PersonalVpnService::class.java).apply {
                    action = PersonalVpnService.ACTION_CONNECT
                }
            )
        }
    }
}
