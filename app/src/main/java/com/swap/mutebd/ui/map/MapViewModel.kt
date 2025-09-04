package com.swap.mutebd.ui.map

import android.content.Context
import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng
import com.swap.mutebd.location.LocationUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class MapUiState {
    object Loading : MapUiState()
    data class Error(val message: String) : MapUiState()
    object Success : MapUiState()
}

class MapViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<MapUiState>(MapUiState.Loading)
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    private val _currentLocation = MutableStateFlow<LatLng?>(null)
    val currentLocation = _currentLocation.asStateFlow()

    private val _selectedLocation = MutableStateFlow<LatLng?>(null)
    val selectedLocation = _selectedLocation.asStateFlow()

    private val _geofenceRadius = MutableStateFlow(100f) // Default 100 meters
    val geofenceRadius = _geofenceRadius.asStateFlow()

    private var fusedLocationClient: FusedLocationProviderClient? = null
    private var lastKnownLocation: Location? = null

    fun loadCurrentLocation(context: Context) {
        viewModelScope.launch {
            _uiState.value = MapUiState.Loading
            try {
                if (LocationUtils.hasLocationPermission(context)) {
                    if (fusedLocationClient == null) {
                        fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
                    }
                    
                    try {
                        if (context.checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED ||
                            context.checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                            
                            val locationResult = fusedLocationClient?.lastLocation
                            locationResult?.addOnSuccessListener { location: Location? ->
                                location?.let {
                                    lastKnownLocation = it
                                    val latLng = LatLng(it.latitude, it.longitude)
                                    _currentLocation.value = latLng
                                    _uiState.value = MapUiState.Success
                                } ?: run {
                                    _uiState.value = MapUiState.Error("Location unavailable")
                                }
                            }?.addOnFailureListener { exception ->
                                _uiState.value = MapUiState.Error("Error getting location: ${exception.message}")
                            }
                        } else {
                            _uiState.value = MapUiState.Error("Location permission not granted")
                        }
                    } catch (e: SecurityException) {
                        _uiState.value = MapUiState.Error("Security error: ${e.message}")
                    }
                } else {
                    _uiState.value = MapUiState.Error("Location permission not granted")
                }
            } catch (e: Exception) {
                _uiState.value = MapUiState.Error("Error: ${e.message}")
            }
        }
    }

    fun updateSelectedLocation(location: LatLng) {
        _selectedLocation.value = location
    }

    fun updateGeofenceRadius(radius: Float) {
        _geofenceRadius.value = radius
    }

    fun addGeofence() {
        val location = _selectedLocation.value
        val radius = _geofenceRadius.value
        
        if (location != null) {
            // TODO: Implement actual geofence addition logic
            println("Adding geofence at $location with radius $radius meters")
        }
    }
    
    fun getLastKnownLocation(): Location? {
        return lastKnownLocation
    }
}
