package com.example.guzoexpress.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

@Composable
fun GoogleMapView(
    modifier: Modifier = Modifier,
    latitude: Double = 6.4083,  // Dilla, Ethiopia Latitude
    longitude: Double = 38.3106, // Dilla, Ethiopia Longitude
    title: String = "Delivery Location Pin",
    snippet: String = "Dilla, Ethiopia"
) {
    val customerLocation = LatLng(latitude, longitude)
    val restaurantLocation = LatLng(6.4095, 38.3120) // Ayele Degu Hotel & Restaurant Coords
    val driverLocation = LatLng(6.4088, 38.3112)     // Delivery Runner Coords

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(customerLocation, 15f)
    }

    LaunchedEffect(latitude, longitude) {
        cameraPositionState.animate(
            com.google.android.gms.maps.CameraUpdateFactory.newCameraPosition(
                CameraPosition.fromLatLngZoom(customerLocation, 15f)
            ),
            1000
        )
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(230.dp)
            .clip(RoundedCornerShape(20.dp))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                uiSettings = MapUiSettings(
                    zoomControlsEnabled = true,
                    myLocationButtonEnabled = true,
                    compassEnabled = true
                ),
                properties = MapProperties(
                    isMyLocationEnabled = false
                )
            ) {
                // 1. CUSTOMER LOCATION MARKER (Orange Pin)
                Marker(
                    state = MarkerState(position = customerLocation),
                    title = "Customer: $title",
                    snippet = snippet,
                    icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_ORANGE)
                )

                // 2. RESTAURANT LOCATION MARKER (Ayele Degu Hotel & Kitchen - Red Pin)
                Marker(
                    state = MarkerState(position = restaurantLocation),
                    title = "Ayele Degu Hotel & Restaurant",
                    snippet = "Kitchen & Pickup Location",
                    icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)
                )

                // 3. DRIVER LOCATION MARKER (Delivery Express Runner - Azure Pin)
                Marker(
                    state = MarkerState(position = driverLocation),
                    title = "Express Runner Driver",
                    snippet = "En route to delivery",
                    icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)
                )
            }
        }
    }
}
