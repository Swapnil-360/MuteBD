package com.swap.mutebd.ui.map

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import kotlinx.coroutines.launch
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.swap.mutebd.location.LocationUtils
import com.swap.mutebd.ui.theme.Purple40

import com.google.accompanist.permissions.ExperimentalPermissionsApi

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun MapScreen(
    viewModel: MapViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val currentLocation by viewModel.currentLocation.collectAsState()
    val selectedLocation by viewModel.selectedLocation.collectAsState()
    @Suppress("UNUSED_VARIABLE")
    val geofenceRadius by viewModel.geofenceRadius.collectAsState() // TODO: Use this for geofence radius UI controls

    // Camera position state
    val cameraPositionState = rememberCameraPositionState()

    // Check and request location permissions
    val locationPermissions = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.entries.all { it.value }
        if (allGranted) {
            viewModel.loadCurrentLocation(context)
        }
    }

    // Check permissions when the screen is first displayed
    LaunchedEffect(Unit) {
        val hasPermissions = locationPermissions.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
        
        if (hasPermissions) {
            viewModel.loadCurrentLocation(context)
        } else {
            launcher.launch(locationPermissions)
        }
    }

    // Animate camera to current location when it's available
    LaunchedEffect(currentLocation) {
        currentLocation?.let { location ->
            val latLng = LatLng(location.latitude, location.longitude)
            try {
                cameraPositionState.animate(
                    update = CameraUpdateFactory.newLatLngZoom(latLng, 15f),
                    durationMs = 1000
                )
            } catch (e: Exception) {
                // Handle any animation errors
                Log.e("MapScreen", "Error animating camera: ${e.message}")
            }
        }
    }

    // Show the map with the current location
    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(
                isMyLocationEnabled = true,
                mapType = MapType.NORMAL
            ),
            uiSettings = MapUiSettings(
                zoomControlsEnabled = true,
                myLocationButtonEnabled = true,
                mapToolbarEnabled = true
            ),
            onMapClick = { latLng ->
                viewModel.updateSelectedLocation(latLng)
            }
        )

        // Floating action button to center on current location
        val coroutineScope = rememberCoroutineScope()
        FloatingActionButton(
            onClick = {
                currentLocation?.let { location ->
                    coroutineScope.launch {
                        try {
                            cameraPositionState.animate(
                                update = CameraUpdateFactory.newLatLngZoom(
                                    location,
                                    15f
                                )
                            )
                        } catch (e: Exception) {
                            Log.e("MapScreen", "Error animating camera: ${e.message}")
                        }
                    }
                }
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = "My Location"
            )
        }

        // Show a button to add a geofence at the selected location
        if (selectedLocation != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 80.dp)
            ) {
                Button(
                    onClick = { viewModel.addGeofence() },
                    colors = ButtonDefaults.buttonColors(containerColor = Purple40)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Geofence",
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add Geofence")
                }
            }
        }

        // Show loading or error states
        when (uiState) {
            is MapUiState.Loading -> {
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(48.dp)
                )
            }
            is MapUiState.Error -> {
                // Show error message
                Text(
                    text = (uiState as MapUiState.Error).message,
                    color = Color.Red,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            else -> { /* Do nothing */ }
        }
    }
}
