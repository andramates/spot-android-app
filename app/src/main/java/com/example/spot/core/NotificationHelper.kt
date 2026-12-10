package com.example.spot.core

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat

object NotificationHelper {
    fun synced(context: Context, count: Int) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel("spot-sync", "Spot synchronization",
            NotificationManager.IMPORTANCE_DEFAULT))
        if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED) return
        manager.notify(1, NotificationCompat.Builder(context, "spot-sync")
            .setSmallIcon(android.R.drawable.stat_notify_sync)
            .setContentTitle("Synchronization complete")
            .setContentText("$count spots are up to date.")
            .setAutoCancel(true).build())
    }
}
