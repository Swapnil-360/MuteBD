package com.swap.mutebd.geofence

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.swap.mutebd.R

object Notifier {
    private const val CHANNEL_ID = "mutebd_geofence"

    private fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(CHANNEL_ID, "MuteBD Alerts", NotificationManager.IMPORTANCE_DEFAULT)
            mgr.createNotificationChannel(channel)
        }
    }

    @androidx.annotation.RequiresPermission(android.Manifest.permission.POST_NOTIFICATIONS)
    fun notify(context: Context, title: String, text: String) {
        try {
            ensureChannel(context)
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(text)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .build()
            
            val notificationManager = NotificationManagerCompat.from(context)
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                if (context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) == 
                    android.content.pm.PackageManager.PERMISSION_GRANTED) {
                    notificationManager.notify((System.currentTimeMillis() % 100000).toInt(), notification)
                }
            } else {
                notificationManager.notify((System.currentTimeMillis() % 100000).toInt(), notification)
            }
        } catch (e: SecurityException) {
            android.util.Log.e("Notifier", "Failed to show notification: ${e.message}")
        } catch (e: Exception) {
            android.util.Log.e("Notifier", "Error showing notification: ${e.message}")
        }
    }
}


