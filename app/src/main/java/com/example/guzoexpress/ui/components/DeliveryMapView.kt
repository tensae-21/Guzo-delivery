package com.example.guzoexpress.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

@Composable
fun DeliveryMapView(
    modifier: Modifier = Modifier,
    latitude: Double = 6.4083,  // Dilla, Ethiopia Latitude
    longitude: Double = 38.3106, // Dilla, Ethiopia Longitude
    title: String = "Delivery Location Pin",
    snippet: String = "Dilla, Ethiopia"
) {
    DeliveryMapView(
        latitude = latitude,
        longitude = longitude,
        title = title,
        snippet = snippet,
        zoomLevel = 15.5,
        interactive = true,
        modifier = modifier
    )
}

@Composable
fun DeliveryMapView(
    latitude: Double?,
    longitude: Double?,
    title: String,
    snippet: String,
    zoomLevel: Double = 15.5,
    interactive: Boolean = true,
    onZoomIn: () -> Unit = {},
    onZoomOut: () -> Unit = {},
    onMapTapped: (lat: Double, lon: Double) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val lat = latitude ?: 6.4083
    val lon = longitude ?: 38.3106
    val targetLatLng = LatLng(lat, lon)

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(targetLatLng, zoomLevel.toFloat())
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(RoundedCornerShape(20.dp))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(
                    isMyLocationEnabled = false,
                    mapType = MapType.NORMAL
                ),
                uiSettings = MapUiSettings(
                    zoomControlsEnabled = false,
                    myLocationButtonEnabled = false,
                    scrollGesturesEnabled = interactive,
                    zoomGesturesEnabled = interactive
                ),
                onMapClick = { newLatLng ->
                    if (interactive) {
                        onMapTapped(newLatLng.latitude, newLatLng.longitude)
                    }
                }
            ) {
                Marker(
                    state = MarkerState(position = targetLatLng),
                    title = title,
                    snippet = snippet
                )
            }
        }
    }
}
