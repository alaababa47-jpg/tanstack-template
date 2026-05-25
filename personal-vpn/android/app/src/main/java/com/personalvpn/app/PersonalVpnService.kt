package com.personalvpn.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.net.VpnService
import android.os.ParcelFileDescriptor
import android.util.Log
import androidx.core.app.NotificationCompat
import com.wireguard.android.backend.GoBackend
import com.wireguard.android.backend.Tunnel
import com.wireguard.config.Config
import java.io.StringReader

class PersonalVpnService : VpnService() {

    companion object {
        const val ACTION_CONNECT    = "com.personalvpn.CONNECT"
        const val ACTION_DISCONNECT = "com.personalvpn.DISCONNECT"
        const val CHANNEL_ID        = "vpn_channel"
        const val NOTIF_ID          = 1
        private const val TAG       = "PersonalVpnService"
    }

    private var backend: GoBackend? = null
    private var activeTunnel: Tunnel? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        backend = GoBackend(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_CONNECT    -> startTunnel()
            ACTION_DISCONNECT -> stopTunnel()
        }
        return START_STICKY
    }

    private fun startTunnel() {
        try {
            startForeground(NOTIF_ID, buildNotification("Connecting..."))

            val config = Config.parse(StringReader(VpnConfig.toWireGuardConf()))
            val tunnel = object : Tunnel {
                override fun getName(): String = "personal-vpn"
                override fun onStateChange(newState: Tunnel.State) {
                    Log.d(TAG, "Tunnel state: $newState")
                    broadcastState(newState)
                    val label = if (newState == Tunnel.State.UP) "Connected" else newState.name
                    updateNotification(label)
                }
            }

            backend?.setState(tunnel, Tunnel.State.UP, config)
            activeTunnel = tunnel
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start tunnel", e)
            broadcastError(e.message ?: "Unknown error")
            stopSelf()
        }
    }

    private fun stopTunnel() {
        try {
            activeTunnel?.let { backend?.setState(it, Tunnel.State.DOWN, null) }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to stop tunnel", e)
        } finally {
            activeTunnel = null
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    private fun broadcastState(state: Tunnel.State) {
        sendBroadcast(Intent("com.personalvpn.STATE_CHANGED").apply {
            putExtra("state", state.name)
        })
    }

    private fun broadcastError(message: String) {
        sendBroadcast(Intent("com.personalvpn.STATE_CHANGED").apply {
            putExtra("state", "ERROR")
            putExtra("error", message)
        })
    }

    private fun buildNotification(status: String): Notification {
        val openApp = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentTitle("Personal VPN")
            .setContentText(status)
            .setContentIntent(openApp)
            .setOngoing(true)
            .build()
    }

    private fun updateNotification(status: String) {
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIF_ID, buildNotification(status))
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID, "VPN Status", NotificationManager.IMPORTANCE_LOW
        ).apply { description = "Shows VPN connection status" }
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager)
            .createNotificationChannel(channel)
    }

    override fun onDestroy() {
        stopTunnel()
        super.onDestroy()
    }
}
