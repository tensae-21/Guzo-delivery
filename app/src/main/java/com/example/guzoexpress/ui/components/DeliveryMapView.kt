package com.example.guzoexpress.ui.components

import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.guzoexpress.ui.theme.DarkBrown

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
        tomTomApiKey = "",
        zoomLevel = 15.0,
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
    tomTomApiKey: String = "",
    zoomLevel: Double = 15.0,
    interactive: Boolean = true,
    onZoomIn: () -> Unit = {},
    onZoomOut: () -> Unit = {},
    onMapTapped: (lat: Double, lon: Double) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    var currentZoom by remember { mutableDoubleStateOf(zoomLevel) }
    val lat = latitude ?: 6.4083
    val lon = longitude ?: 38.3106

    val safeTitle = title.replace("\\", "\\\\").replace("\"", "\\\"").replace("'", "\\'")
    val safeSnippet = snippet.replace("\\", "\\\\").replace("\"", "\\\"").replace("'", "\\'")

    // Clean, High-Definition Vector Map Engine (No Watermark, 100% Free & Reliable)
    val htmlContent = """
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset="utf-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
            <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" />
            <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
            <style>
                html, body, #map { margin: 0; padding: 0; width: 100%; height: 100%; background: #E5E3DF; }
                .leaflet-popup-content-wrapper { border-radius: 12px; font-family: sans-serif; font-size: 12px; }
            </style>
        </head>
        <body>
            <div id="map"></div>
            <script>
                var map = L.map('map', { zoomControl: false }).setView([$lat, $lon], ${currentZoom.toInt()});
                
                // High-resolution World Street Map tiles with place & street names
                L.tileLayer('https://server.arcgisonline.com/ArcGIS/rest/services/World_Street_Map/MapServer/tile/{z}/{y}/{x}', {
                    maxZoom: 19,
                    attribution: '© Esri / GuzoExpress'
                }).addTo(map);

                // Customer Delivery Marker with Place Name Popup
                var customerMarker = L.marker([$lat, $lon]).addTo(map);
                customerMarker.bindPopup("<div style='text-align:center;'><b>$safeTitle</b><br/><span>$safeSnippet</span></div>").openPopup();

                // Restaurant Marker (Ayele Degu Hotel & Kitchen)
                L.marker([6.4095, 38.3120]).addTo(map)
                    .bindPopup("<div style='text-align:center;'><b>Ayele Degu Restaurant</b><br/><span>Kitchen & Pickup</span></div>");

                // Interactive Map Click
                map.on('click', function(e) {
                    var newLat = e.latlng.lat;
                    var newLng = e.latlng.lng;
                    customerMarker.setLatLng([newLat, newLng]);
                });
            </script>
        </body>
        </html>
    """.trimIndent()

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
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        webViewClient = WebViewClient()
                        webChromeClient = WebChromeClient()
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.allowFileAccess = true
                        settings.allowContentAccess = true
                        settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                        settings.userAgentString = "GuzoExpressDeliveryApp/1.0 (Android)"
                        loadDataWithBaseURL("https://server.arcgisonline.com", htmlContent, "text/html", "UTF-8", null)
                    }
                },
                update = { webView ->
                    webView.loadDataWithBaseURL("https://server.arcgisonline.com", htmlContent, "text/html", "UTF-8", null)
                }
            )

            // Clean Zoom Controls (+/-)
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 10.dp)
            ) {
                SmallFloatingActionButton(
                    onClick = {
                        currentZoom = (currentZoom + 1.0).coerceAtMost(19.0)
                        onZoomIn()
                    },
                    containerColor = Color.White,
                    contentColor = DarkBrown,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Zoom In", modifier = Modifier.size(18.dp))
                }
                SmallFloatingActionButton(
                    onClick = {
                        currentZoom = (currentZoom - 1.0).coerceAtLeast(3.0)
                        onZoomOut()
                    },
                    containerColor = Color.White,
                    contentColor = DarkBrown,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Zoom Out", modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
