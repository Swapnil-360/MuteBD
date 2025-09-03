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
        when (transition) {
            Geofence.GEOFENCE_TRANSITION_ENTER -> {
                audio.ringerMode = AudioManager.RINGER_MODE_SILENT
                Notifier.notify(context, title = "Silent Zone Alert", text = "Your phone is muted automatically for uninterrupted focus.")
            }
            Geofence.GEOFENCE_TRANSITION_EXIT -> {
                audio.ringerMode = AudioManager.RINGER_MODE_NORMAL
                Notifier.notify(context, title = "Silent Zone Alert", text = "You exited a silent zone. Ringer restored.")
            }
        }
    }
}


