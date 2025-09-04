package com.swap.mutebd

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.google.firebase.auth.FirebaseAuth
import com.swap.mutebd.data.ZoneRepository
import com.swap.mutebd.geofence.GeofenceManager
import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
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
            if (context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        repo.observeZones().collect { zones ->
                            zones.forEach { geo.addOrUpdate(it) }
                        }
                    } catch (e: Exception) {
                        Log.e("BootReceiver", "Error restoring geofences", e)
                    }
                }
            } else {
                Log.w("BootReceiver", "Location permission not granted, cannot restore geofences")
            }
        }
    }
}


