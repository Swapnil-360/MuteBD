package com.swap.mutebd.geofence

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingEvent

class GeofenceReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val event = GeofencingEvent.fromIntent(intent) ?: return
        if (event.hasError()) return
        val transition = event.geofenceTransition
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        
        try {
            when (transition) {
                Geofence.GEOFENCE_TRANSITION_ENTER -> {
                    audio.ringerMode = AudioManager.RINGER_MODE_SILENT
                    try {
                        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.TIRAMISU ||
                            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) == 
                            android.content.pm.PackageManager.PERMISSION_GRANTED) {
                            Notifier.notify(context, title = "Silent Zone Alert", 
                                text = "Your phone is muted automatically for uninterrupted focus.")
                        }
                    } catch (e: SecurityException) {
                        android.util.Log.e("GeofenceReceiver", "Failed to show notification: ${e.message}")
                    }
                }
                Geofence.GEOFENCE_TRANSITION_EXIT -> {
                    audio.ringerMode = AudioManager.RINGER_MODE_NORMAL
                    try {
                        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.TIRAMISU ||
                            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) == 
                            android.content.pm.PackageManager.PERMISSION_GRANTED) {
                            Notifier.notify(context, title = "Silent Zone Alert", 
                                text = "You exited a silent zone. Ringer restored.")
                        }
                    } catch (e: SecurityException) {
                        android.util.Log.e("GeofenceReceiver", "Failed to show notification: ${e.message}")
                    }
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("GeofenceReceiver", "Error in geofence handling: ${e.message}")
        }
    }
}


