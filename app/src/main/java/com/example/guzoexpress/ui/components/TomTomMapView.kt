package com.example.guzoexpress.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun TomTomMapView(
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
        modifier = modifier
    )
}
