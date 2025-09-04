package com.swap.mutebd.geofence

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingClient
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.location.LocationServices
import com.swap.mutebd.data.SilentZone
import android.util.Log

class GeofenceManager(context: Context) {
    private val geofencingClient: GeofencingClient = LocationServices.getGeofencingClient(context)
    private val appContext = context.applicationContext

    private val geofencePendingIntent: PendingIntent by lazy {
        val intent = Intent(appContext, GeofenceReceiver::class.java)
        PendingIntent.getBroadcast(
            appContext,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    @androidx.annotation.RequiresPermission(anyOf = [
        android.Manifest.permission.ACCESS_FINE_LOCATION,
        android.Manifest.permission.ACCESS_COARSE_LOCATION
    ])
    fun addOrUpdate(zone: SilentZone) {
        try {
            val geofence = Geofence.Builder()
                .setRequestId(zone.id.ifBlank { zone.name })
                .setCircularRegion(zone.latitude, zone.longitude, zone.radiusMeters)
                .setExpirationDuration(Geofence.NEVER_EXPIRE)
                .setTransitionTypes(
                    Geofence.GEOFENCE_TRANSITION_ENTER or Geofence.GEOFENCE_TRANSITION_EXIT
                )
                .build()

            val request = GeofencingRequest.Builder()
                .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
                .addGeofence(geofence)
                .build()

            geofencingClient.addGeofences(request, geofencePendingIntent)
                .addOnSuccessListener {
                    // Geofence added successfully
                }
                .addOnFailureListener { exception ->
                    // Handle error
                    Log.e("GeofenceManager", "Error adding geofence: ${exception.message}")
                }
        } catch (e: SecurityException) {
            Log.e("GeofenceManager", "SecurityException: ${e.message}")
        }
    }

    fun remove(requestId: String) {
        geofencingClient.removeGeofences(listOf(requestId))
    }
}


