package com.example.guzoexpress.ui.components

import android.webkit.WebView
import android.webkit.WebViewClient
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
import androidx.compose.ui.viewinterop.AndroidView

const val TOMTOM_API_KEY = "PUiZXxOG7XEa74V1t36hVS53e1Avnbu2"

@Composable
fun DeliveryMapView(
    modifier: Modifier = Modifier,
    latitude: Double = 6.4083,
    longitude: Double = 38.3106,
    title: String = "GuzoExpress Driver",
    snippet: String = "Live Delivery Pin (Dilla, Ethiopia)"
) {
    val htmlContent = """
        <!DOCTYPE html>
        <html>
        <head>
            <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
            <link rel='stylesheet' type='text/css' href='https://api.tomtom.com/maps/sdk/forweb/5.86.0/tomtom.css'/>
            <script src='https://api.tomtom.com/maps/sdk/forweb/5.86.0/tomtom.min.js'></script>
            <style>
                body, html, #map { margin: 0; padding: 0; width: 100%; height: 100%; }
            </style>
        </head>
        <body>
            <div id='map'></div>
            <script>
                var map = tt.map({
                    key: '$TOMTOM_API_KEY',
                    container: 'map',
                    center: [$longitude, $latitude],
                    zoom: 15
                });
                var marker = new tt.Marker()
                    .setLngLat([$longitude, $latitude])
                    .setPopup(new tt.Popup({offset: 35}).setHTML('<b>$title</b><br/>$snippet'))
                    .addTo(map);
                marker.togglePopup();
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
            .height(220.dp)
            .clip(RoundedCornerShape(20.dp))
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                WebView(context).apply {
                    webViewClient = WebViewClient()
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    loadDataWithBaseURL("https://api.tomtom.com", htmlContent, "text/html", "UTF-8", null)
                }
            }
        )
    }
}
