package com.swap.mutebd

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.google.firebase.auth.FirebaseAuth
import com.swap.mutebd.data.ZoneRepository
import com.swap.mutebd.geofence.GeofenceManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            val auth = FirebaseAuth.getInstance()
            if (auth.currentUser == null) return
            val repo = ZoneRepository()
            val geo = GeofenceManager(context)
            CoroutineScope(Dispatchers.IO).launch {
                repo.observeZones().collect { zones ->
                    zones.forEach { geo.addOrUpdate(it) }
                }
            }
        }
    }
}


