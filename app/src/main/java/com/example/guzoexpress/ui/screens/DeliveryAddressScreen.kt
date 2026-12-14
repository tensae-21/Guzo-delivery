package com.example.guzoexpress.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Domain
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Signpost
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.guzoexpress.data.TomTomLocationManager
import com.example.guzoexpress.model.AppLanguage
import com.example.guzoexpress.ui.components.DeliveryMapView
import com.example.guzoexpress.ui.theme.DarkBrown
import com.example.guzoexpress.ui.theme.HotelOrange
import com.example.guzoexpress.ui.theme.TextPrimaryDark
import com.example.guzoexpress.ui.theme.TextSecondaryDark
import kotlinx.coroutines.launch
import java.util.Locale

private val ScreenGradientBg = Brush.verticalGradient(
    colors = listOf(Color(0xFFFFFBF5), Color(0xFFF6F7F9))
)
private val SoftOrangeBadge = Color(0xFFFFF1E0)
private val ErrorRed = Color(0xFFD32F2F)
private val ErrorBg = Color(0xFFFFEBEE)

enum class AddressType(val label: String, val labelAm: String, val icon: ImageVector) {
    HOME("Home", "ቤት", Icons.Default.Home),
    APARTMENT("Apartment", "አፓርታማ", Icons.Default.Apartment),
    OFFICE("Office", "ቢሮ", Icons.Default.Business),
    OTHER("Other", "ሌላ", Icons.Default.Category)
}

data class DeliveryAddressDetails(
    val addressLine: String = "Dilla University Computer Science Department, Dilla, Ethiopia",
    val latitude: Double = 6.4083,
    val longitude: Double = 38.3106,
    val addressType: AddressType = AddressType.HOME,
    val buildingName: String = "Computer Science Department",
    val apartmentNumber: String = "",
    val floor: String = "1st Floor",
    val street: String = "Main Campus Road",
    val deliveryInstructions: String = ""
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DeliveryAddressScreen(
    initialAddress: DeliveryAddressDetails = DeliveryAddressDetails(),
    currentLanguage: AppLanguage = AppLanguage.ENGLISH,
    onBackClick: () -> Unit = {},
    onSaveAddress: (DeliveryAddressDetails) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf(initialAddress.addressLine) }
    var addressLine by remember { mutableStateOf(initialAddress.addressLine) }
    var lat by remember { mutableDoubleStateOf(initialAddress.latitude) }
    var lon by remember { mutableDoubleStateOf(initialAddress.longitude) }
    var addressType by remember { mutableStateOf(initialAddress.addressType) }
    var buildingName by remember { mutableStateOf(initialAddress.buildingName) }
    var apartmentNumber by remember { mutableStateOf(initialAddress.apartmentNumber) }
    var floor by remember { mutableStateOf(initialAddress.floor) }
    var street by remember { mutableStateOf(initialAddress.street) }
    var deliveryInstructions by remember { mutableStateOf(initialAddress.deliveryInstructions) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isGeocodingLoading by remember { mutableStateOf(false) }

    fun updateCoordinatesAndReverseGeocode(newLat: Double, newLon: Double) {
        lat = newLat
        lon = newLon
        isGeocodingLoading = true
        scope.launch {
            val result = TomTomLocationManager.reverseGeocode(newLat, newLon)
            isGeocodingLoading = false
            result.onSuccess { resolvedAddr ->
                addressLine = resolvedAddr
                searchQuery = resolvedAddr
                errorMessage = null
            }.onFailure {
                addressLine = "Dilla, Ethiopia (${String.format(Locale.US, "%.4f", newLat)}, ${String.format(Locale.US, "%.4f", newLon)})"
            }
        }
    }

    fun detectGpsLocation() {
        isGeocodingLoading = true
        TomTomLocationManager.getCurrentGpsLocation(
            context,
            onSuccess = { newLat, newLon ->
                updateCoordinatesAndReverseGeocode(newLat, newLon)
            },
            onError = {
                isGeocodingLoading = false
                Toast.makeText(context, "Location detection failed. Defaulting to Dilla.", Toast.LENGTH_SHORT).show()
                updateCoordinatesAndReverseGeocode(6.4083, 38.3106)
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ScreenGradientBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp)
        ) {
            // HEADER BAR WITH ICON BADGE
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 2.dp
                ) {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = HotelOrange
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                IconBadge(icon = Icons.Default.LocationOn)

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Text(
                        text = if (currentLanguage == AppLanguage.AMHARIC) "የማድረሻ አድራሻ ይምረጡ" else "Select Delivery Address",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = DarkBrown
                    )
                    Text(
                        text = "Search, pin on map, and add building details",
                        fontSize = 11.sp,
                        color = TextSecondaryDark
                    )
                }
            }

            // SEARCH, GPS & MAP CARD
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(icon = Icons.Default.Map)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Location & Map Pin",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DarkBrown
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // ADDRESS SEARCH BAR
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = {
                            searchQuery = it
                            addressLine = it
                            errorMessage = null
                        },
                        label = { Text("Search address or landmark") },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = "Search", tint = HotelOrange)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear", tint = Color.Gray)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = HotelOrange,
                            focusedLabelColor = HotelOrange,
                            unfocusedBorderColor = Color(0xFFE6E6E6)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // GPS BUTTON & COORDINATES READOUT
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { detectGpsLocation() },
                            enabled = !isGeocodingLoading,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, HotelOrange),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = SoftOrangeBadge)
                        ) {
                            if (isGeocodingLoading) {
                                CircularProgressIndicator(color = HotelOrange, modifier = Modifier.size(16.dp))
                            } else {
                                Icon(
                                    imageVector = Icons.Default.MyLocation,
                                    contentDescription = "GPS",
                                    tint = HotelOrange,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isGeocodingLoading) "Detecting GPS..." else "Use Current GPS",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = HotelOrange
                            )
                        }

                        Surface(
                            color = Color(0xFFF4F5F7),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "${String.format(Locale.US, "%.4f", lat)}, ${String.format(Locale.US, "%.4f", lon)}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextSecondaryDark,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // INTERACTIVE TOMTOM MAP VIEW WITH REVERSE GEOCODING
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color(0xFFECECEC)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        DeliveryMapView(
                            latitude = lat,
                            longitude = lon,
                            title = addressLine,
                            snippet = "Lat: ${String.format(Locale.US, "%.4f", lat)}, Lon: ${String.format(Locale.US, "%.4f", lon)}",
                            onMapTapped = { newLat, newLon ->
                                updateCoordinatesAndReverseGeocode(newLat, newLon)
                            },
                            onZoomIn = { },
                            onZoomOut = { },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(210.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Place,
                            contentDescription = null,
                            tint = HotelOrange,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = addressLine,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkBrown,
                            maxLines = 2
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // DYNAMIC ADDRESS TYPE & BUILDING DETAILS CARD
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(icon = addressType.icon)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Address Type & Details (${addressType.label})",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DarkBrown
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AddressType.entries.forEach { type ->
                            val selected = addressType == type
                            FilterChip(
                                selected = selected,
                                onClick = { addressType = type },
                                label = {
                                    Text(
                                        text = if (currentLanguage == AppLanguage.AMHARIC) type.labelAm else type.label,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (selected) Icons.Default.CheckCircle else type.icon,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = HotelOrange,
                                    selectedLabelColor = Color.White,
                                    selectedLeadingIconColor = Color.White
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // DYNAMIC FORM FIELDS BASED ON ADDRESS TYPE
                    when (addressType) {
                        AddressType.APARTMENT -> {
                            // APARTMENT FIELDS: Building Name, Apartment Number, Floor, Street
                            OutlinedTextField(
                                value = buildingName,
                                onValueChange = { buildingName = it },
                                label = { Text("Apartment / Building Name *") },
                                leadingIcon = {
                                    Icon(Icons.Default.Domain, contentDescription = null, tint = HotelOrange)
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = HotelOrange,
                                    focusedLabelColor = HotelOrange,
                                    unfocusedBorderColor = Color(0xFFE6E6E6)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = apartmentNumber,
                                    onValueChange = { apartmentNumber = it },
                                    label = { Text("Apt / Unit No. *") },
                                    leadingIcon = {
                                        Icon(Icons.Default.Apartment, contentDescription = null, tint = HotelOrange)
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = HotelOrange,
                                        focusedLabelColor = HotelOrange,
                                        unfocusedBorderColor = Color(0xFFE6E6E6)
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = floor,
                                    onValueChange = { floor = it },
                                    label = { Text("Floor No.") },
                                    leadingIcon = {
                                        Icon(Icons.Default.Layers, contentDescription = null, tint = HotelOrange)
                                    },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = HotelOrange,
                                        focusedLabelColor = HotelOrange,
                                        unfocusedBorderColor = Color(0xFFE6E6E6)
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = street,
                                onValueChange = { street = it },
                                label = { Text("Street Name / Block") },
                                leadingIcon = {
                                    Icon(Icons.Default.Signpost, contentDescription = null, tint = HotelOrange)
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = HotelOrange,
                                    focusedLabelColor = HotelOrange,
                                    unfocusedBorderColor = Color(0xFFE6E6E6)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        AddressType.OFFICE -> {
                            // OFFICE FIELDS: Company/Office Name, Building, Floor, Office Number
                            OutlinedTextField(
                                value = buildingName,
                                onValueChange = { buildingName = it },
                                label = { Text("Company / Office Building Name *") },
                                leadingIcon = {
                                    Icon(Icons.Default.Business, contentDescription = null, tint = HotelOrange)
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = HotelOrange,
                                    focusedLabelColor = HotelOrange,
                                    unfocusedBorderColor = Color(0xFFE6E6E6)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = apartmentNumber,
                                    onValueChange = { apartmentNumber = it },
                                    label = { Text("Office / Suite No. *") },
                                    leadingIcon = {
                                        Icon(Icons.Default.Domain, contentDescription = null, tint = HotelOrange)
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = HotelOrange,
                                        focusedLabelColor = HotelOrange,
                                        unfocusedBorderColor = Color(0xFFE6E6E6)
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = floor,
                                    onValueChange = { floor = it },
                                    label = { Text("Floor No.") },
                                    leadingIcon = {
                                        Icon(Icons.Default.Layers, contentDescription = null, tint = HotelOrange)
                                    },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = HotelOrange,
                                        focusedLabelColor = HotelOrange,
                                        unfocusedBorderColor = Color(0xFFE6E6E6)
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = street,
                                onValueChange = { street = it },
                                label = { Text("Street Name / Area") },
                                leadingIcon = {
                                    Icon(Icons.Default.Signpost, contentDescription = null, tint = HotelOrange)
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = HotelOrange,
                                    focusedLabelColor = HotelOrange,
                                    unfocusedBorderColor = Color(0xFFE6E6E6)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        AddressType.HOME, AddressType.OTHER -> {
                            // HOME / OTHER FIELDS: House Number, Street Name, Building/Landmark
                            OutlinedTextField(
                                value = buildingName,
                                onValueChange = { buildingName = it },
                                label = { Text("House / Compound / Landmark Name") },
                                leadingIcon = {
                                    Icon(Icons.Default.Home, contentDescription = null, tint = HotelOrange)
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = HotelOrange,
                                    focusedLabelColor = HotelOrange,
                                    unfocusedBorderColor = Color(0xFFE6E6E6)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = street,
                                onValueChange = { street = it },
                                label = { Text("Street Name / Neighborhood") },
                                leadingIcon = {
                                    Icon(Icons.Default.Signpost, contentDescription = null, tint = HotelOrange)
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = HotelOrange,
                                    focusedLabelColor = HotelOrange,
                                    unfocusedBorderColor = Color(0xFFE6E6E6)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = deliveryInstructions,
                        onValueChange = { deliveryInstructions = it },
                        label = { Text("Delivery Instructions / Notes for Courier") },
                        leadingIcon = {
                            Icon(Icons.Default.Description, contentDescription = null, tint = HotelOrange)
                        },
                        maxLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = HotelOrange,
                            focusedLabelColor = HotelOrange,
                            unfocusedBorderColor = Color(0xFFE6E6E6)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (errorMessage != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            color = ErrorBg,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage!!,
                                color = ErrorRed,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }

        // ELEVATED SAVE ADDRESS BAR
        Surface(
            color = Color.White,
            shadowElevation = 14.dp,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                Button(
                    onClick = {
                        if (addressLine.isBlank()) {
                            errorMessage = "Please select or enter a delivery address."
                            return@Button
                        }
                        onSaveAddress(
                            DeliveryAddressDetails(
                                addressLine = addressLine.trim(),
                                latitude = lat,
                                longitude = lon,
                                addressType = addressType,
                                buildingName = buildingName.trim(),
                                apartmentNumber = apartmentNumber.trim(),
                                floor = floor.trim(),
                                street = street.trim(),
                                deliveryInstructions = deliveryInstructions.trim()
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HotelOrange,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(18.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Save,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (currentLanguage == AppLanguage.AMHARIC) "አድራሻ ያረጋግጡ" else "Confirm Delivery Location",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}

@Composable
private fun IconBadge(icon: ImageVector) {
    Surface(
        color = SoftOrangeBadge,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.size(36.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = HotelOrange,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
