package com.example.guzoexpress.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.guzoexpress.data.DillaLocationResult
import com.example.guzoexpress.data.MapLocationService
import com.example.guzoexpress.model.AppLanguage
import com.example.guzoexpress.ui.theme.DarkBrown
import com.example.guzoexpress.ui.theme.HotelOrange
import com.example.guzoexpress.ui.theme.TextPrimaryDark
import com.example.guzoexpress.ui.theme.TextSecondaryDark
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

// Dilla City Center GPS Coordinates (Origin: Delight Hotel Dilla)
val DillaLatLngCenter = LatLng(6.4095, 38.3120)

@Composable
fun DillaMapPicker(
    currentLanguage: AppLanguage,
    onLocationSelected: (address: String, lat: Double, lng: Double) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var selectedLatLng by remember { mutableStateOf(DillaLatLngCenter) }
    var selectedLocationName by remember { mutableStateOf("Delight Hotel, Dilla, Ethiopia") }
    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<DillaLocationResult>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    var isSatelliteView by remember { mutableStateOf(false) }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(DillaLatLngCenter, 16.5f)
    }

    // Perform live location search as query changes
    LaunchedEffect(searchQuery) {
        if (searchQuery.isNotBlank()) {
            searchResults = MapLocationService.searchDillaLocations(searchQuery)
            isSearching = searchResults.isNotEmpty()
        } else {
            searchResults = emptyList()
            isSearching = false
        }
    }

    // Reverse geocode when selectedLatLng changes
    LaunchedEffect(selectedLatLng) {
        val resolvedAddress = MapLocationService.reverseGeocodeLocation(
            context = context,
            lat = selectedLatLng.latitude,
            lng = selectedLatLng.longitude
        )
        if (resolvedAddress.isNotBlank()) {
            selectedLocationName = resolvedAddress
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Official Google Maps View
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(
                isMyLocationEnabled = false,
                mapType = if (isSatelliteView) MapType.HYBRID else MapType.NORMAL
            ),
            uiSettings = MapUiSettings(
                zoomControlsEnabled = false,
                myLocationButtonEnabled = false
            ),
            onMapClick = { newLatLng ->
                selectedLatLng = newLatLng
                isSearching = false
            }
        ) {
            Marker(
                state = MarkerState(position = selectedLatLng),
                title = "Dilla City, Ethiopia",
                snippet = selectedLocationName
            )
        }

        // Top Action Bar & Search Input Box
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
        ) {
            Surface(
                color = Color.White.copy(alpha = 0.96f),
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = HotelOrange,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (currentLanguage == AppLanguage.AMHARIC) "የዲላ ካርታ (Google Maps)" else "Dilla City Google Map",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                color = DarkBrown
                            )
                        }

                        // Satellite / Normal Mode Toggle Chip
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSatelliteView) Color(0xFF1B5E20) else HotelOrange,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { isSatelliteView = !isSatelliteView }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Layers,
                                    contentDescription = "Map Style",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isSatelliteView) "🛰️ Satellite" else "🗺️ Normal",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = TextPrimaryDark
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // LOCATION SEARCH BAR (e.g. "Delight Hotel Dilla")
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                text = if (currentLanguage == AppLanguage.AMHARIC) "የዲላ ቦታ ይፈልጉ (ምሳሌ፡ Delight Hotel)..." else "Search Dilla place (e.g. Delight Hotel)...",
                                fontSize = 12.sp,
                                color = TextSecondaryDark
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = "Search", tint = HotelOrange)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { searchQuery = ""; isSearching = false }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Color.Gray)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = HotelOrange,
                            unfocusedBorderColor = Color(0xFFE0E0E0)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Search Results Dropdown List
            AnimatedVisibility(visible = isSearching && searchResults.isNotEmpty()) {
                Surface(
                    color = Color.White,
                    shadowElevation = 8.dp,
                    shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier.height(180.dp)
                    ) {
                        items(searchResults) { result ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        val newLatLng = LatLng(result.latitude, result.longitude)
                                        selectedLatLng = newLatLng
                                        selectedLocationName = result.addressName
                                        searchQuery = result.addressName
                                        isSearching = false
                                        cameraPositionState.move(
                                            CameraUpdateFactory.newLatLngZoom(newLatLng, 16.5f)
                                        )
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = HotelOrange,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = result.addressName,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimaryDark
                                )
                            }
                            HorizontalDivider(color = Color(0xFFF0F0F0))
                        }
                    }
                }
            }
        }

        // Bottom Selected Address & Confirm Card
        Card(
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = CircleShape,
                        color = HotelOrange.copy(alpha = 0.12f),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = HotelOrange,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (currentLanguage == AppLanguage.AMHARIC) "የተመረጠ የማድረሻ ቦታ" else "Selected Delivery Address",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondaryDark
                        )
                        Text(
                            text = selectedLocationName,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            color = TextPrimaryDark,
                            maxLines = 2
                        )
                    }

                    // Reset to Dilla Center (Delight Hotel Origin) Button
                    IconButton(
                        onClick = {
                            selectedLatLng = DillaLatLngCenter
                            selectedLocationName = "Delight Hotel, Dilla, Ethiopia"
                            cameraPositionState.move(CameraUpdateFactory.newLatLngZoom(DillaLatLngCenter, 16.5f))
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.MyLocation,
                            contentDescription = "My Location",
                            tint = HotelOrange,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        onLocationSelected(selectedLocationName, selectedLatLng.latitude, selectedLatLng.longitude)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HotelOrange,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (currentLanguage == AppLanguage.AMHARIC) "አድራሻውን አረጋግጥ (Confirm Location)" else "Confirm Location",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
