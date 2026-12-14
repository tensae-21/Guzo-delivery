package com.example.guzoexpress.ui.components

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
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
import com.example.guzoexpress.BuildConfig
import com.example.guzoexpress.ui.theme.DarkBrown

private fun hasInternetConnection(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
    val network = cm.activeNetwork ?: return false
    val caps = cm.getNetworkCapabilities(network) ?: return false
    return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}

@Composable
fun TomTomMapView(
    modifier: Modifier = Modifier,
    latitude: Double = 6.4083,  // Dilla, Ethiopia Latitude
    longitude: Double = 38.3106, // Dilla, Ethiopia Longitude
    title: String = "Delivery Location Pin",
    snippet: String = "Dilla, Ethiopia"
) {
    var currentZoom by remember { mutableDoubleStateOf(15.0) }
    val apiKey = BuildConfig.TOMTOM_API_KEY.ifEmpty { "PUiZXxOG7XEa74V1t36hVS53e1Avnbu2" }

    val safeTitle = title.replace("\\", "\\\\").replace("\"", "\\\"").replace("'", "\\'")
    val safeSnippet = snippet.replace("\\", "\\\\").replace("\"", "\\\"").replace("'", "\\'")

    val htmlContent = """
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset="utf-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
            <link rel="stylesheet" type="text/css" href="https://api.tomtom.com/maps/sdk/forweb/5.86.0/tomtom.css"/>
            <script src="https://api.tomtom.com/maps/sdk/forweb/5.86.0/tomtom.min.js"></script>
            <style>
                html, body, #map { margin: 0; padding: 0; width: 100%; height: 100%; background: #E5E3DF; }
                .tt-popup-content { font-family: sans-serif; font-size: 12px; }
            </style>
        </head>
        <body>
            <div id="map"></div>
            <script>
                var map;
                try {
                    map = tt.map({
                        key: '$apiKey',
                        container: 'map',
                        center: [$longitude, $latitude],
                        zoom: ${currentZoom.toInt()}
                    });

                    var customerMarker = new tt.Marker({ color: '#FF8A00' })
                        .setLngLat([$longitude, $latitude])
                        .setPopup(new tt.Popup({offset: 30}).setHTML("<div style='text-align:center;'><b>$safeTitle</b><br/><span>$safeSnippet</span></div>"))
                        .addTo(map);
                    customerMarker.togglePopup();

                    new tt.Marker({ color: '#E53935' })
                        .setLngLat([38.3120, 6.4095])
                        .setPopup(new tt.Popup({offset: 30}).setHTML("<b>Ayele Degu Restaurant</b>"))
                        .addTo(map);
                } catch(e) {
                    console.error("TomTom Map Error: " + e.message);
                }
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
                        loadDataWithBaseURL("https://api.tomtom.com", htmlContent, "text/html", "UTF-8", null)
                    }
                },
                update = { webView ->
                    webView.loadDataWithBaseURL("https://api.tomtom.com", htmlContent, "text/html", "UTF-8", null)
                }
            )

            // Zoom-in and zoom-out floating action buttons
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 10.dp)
            ) {
                SmallFloatingActionButton(
                    onClick = {
                        currentZoom = (currentZoom + 1.0).coerceAtMost(19.0)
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
