package com.fefe.volumeturbo

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.audiofx.LoudnessEnhancer
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.widget.Toast

class BoostService : Service() {
    private var enhancer: LoudnessEnhancer? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val gain = intent?.getIntExtra("gain", 0) ?: 0
        goForeground()
        try {
            if (enhancer == null) enhancer = LoudnessEnhancer(0)
            enhancer?.setTargetGain(gain)
            enhancer?.enabled = gain > 0
        } catch (e: Exception) {
            Handler(Looper.getMainLooper()).post {
                Toast.makeText(this, "Seu celular não permite reforço global de volume", Toast.LENGTH_LONG).show()
            }
            stopSelf()
        }
        return START_STICKY
    }

    private fun goForeground() {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel("boost", "Volume Turbo", NotificationManager.IMPORTANCE_LOW)
        )
        val n = Notification.Builder(this, "boost")
            .setContentTitle("Volume Turbo ativo")
            .setSmallIcon(android.R.drawable.ic_lock_silent_mode_off)
            .build()
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        } else {
            startForeground(1, n)
        }
    }

    override fun onDestroy() {
        enhancer?.release()
        enhancer = null
        super.onDestroy()
    }
}
