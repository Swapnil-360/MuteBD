package com.swap.mutebd.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import android.util.Log
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.tasks.CancellationToken
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.TaskCompletionSource
import kotlinx.coroutines.tasks.await

object LocationUtils {
    /**
     * Check if location permissions are granted
     */
    fun hasLocationPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED && ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Get last known location
     */
    @androidx.annotation.RequiresPermission(anyOf = [
        android.Manifest.permission.ACCESS_FINE_LOCATION,
        android.Manifest.permission.ACCESS_COARSE_LOCATION
    ])
    suspend fun getLastKnownLocation(context: Context): LatLng? {
        if (!hasLocationPermission(context)) return null

        return try {
            val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
            val location = if (context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                fusedLocationClient.lastLocation.await()
            } else {
                null
            }
            location?.let { LatLng(it.latitude, it.longitude) }
        } catch (e: SecurityException) {
            Log.e("LocationUtils", "SecurityException when getting last known location", e)
            null
        } catch (e: Exception) {
            Log.e("LocationUtils", "Error getting last known location", e)
            null
        }
    }

    /**
     * Get current location with a callback
     */
    @androidx.annotation.RequiresPermission(anyOf = [
        android.Manifest.permission.ACCESS_FINE_LOCATION,
        android.Manifest.permission.ACCESS_COARSE_LOCATION
    ])
    fun getCurrentLocation(
        context: Context,
        onSuccess: (LatLng) -> Unit,
        onFailure: (Exception) -> Unit = {}
    ) {
        if (!hasLocationPermission(context)) {
            onFailure(SecurityException("Location permission not granted"))
            return
        }

        try {
            val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
            
            if (context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                
                val locationTask = fusedLocationClient.lastLocation
                
                locationTask.addOnSuccessListener { location ->
                    location?.let {
                        onSuccess(LatLng(it.latitude, it.longitude))
                    } ?: run {
                        onFailure(Exception("Location not available"))
                    }
                }
                
                locationTask.addOnFailureListener { exception ->
                    onFailure(exception)
                }
            } else {
                onFailure(SecurityException("Location permission not granted"))
            }
        } catch (e: SecurityException) {
            Log.e("LocationUtils", "SecurityException when getting current location", e)
            onFailure(e)
        } catch (e: Exception) {
            Log.e("LocationUtils", "Error getting current location", e)
            onFailure(e)
        }
    }
}
