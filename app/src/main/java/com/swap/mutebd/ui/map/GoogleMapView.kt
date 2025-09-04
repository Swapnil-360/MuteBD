package com.swap.mutebd.ui.map

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

@Composable
fun GoogleMapView(
    modifier: Modifier = Modifier,
    initialLocation: LatLng = LatLng(23.8103, 90.4125), // Default to Dhaka, Bangladesh
    initialZoom: Float = 12f,
    onMapClick: (LatLng) -> Unit = {}
) {
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(initialLocation, initialZoom)
    }

    // Properties for the Google Map
    val mapProperties = MapProperties(
        isMyLocationEnabled = true,
        mapType = MapType.NORMAL,
        isTrafficEnabled = false
    )

    // UI Settings for the Google Map
    val mapUiSettings = MapUiSettings(
        zoomControlsEnabled = true,
        compassEnabled = true,
        myLocationButtonEnabled = true,
        mapToolbarEnabled = true
    )

    // The actual Google Map composable
    GoogleMap(
        modifier = modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState,
        properties = mapProperties,
        uiSettings = mapUiSettings,
        onMapClick = onMapClick
    )
}
