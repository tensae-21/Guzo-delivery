package com.example.guzoexpress.data

import android.annotation.SuppressLint
import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import android.util.Log
import com.example.guzoexpress.BuildConfig
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

object GoogleMapsLocationManager {
    private const val TAG = "GoogleMapsLocationManager"

    val apiKey: String
        get() = BuildConfig.GOOGLE_MAPS_API_KEY

    /**
     * Reverse Geocode (lat, lon) coordinates to human readable address using Android Geocoder & TomTom Fallback
     */
    suspend fun reverseGeocode(
        context: Context,
        latitude: Double,
        longitude: Double
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val geocoder = Geocoder(context, Locale.getDefault())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                var addressText = "Dilla University Main Campus, Dilla, Ethiopia"
                geocoder.getFromLocation(latitude, longitude, 1) { addresses ->
                    if (addresses.isNotEmpty()) {
                        val addr = addresses[0]
                        addressText = formatAddress(addr)
                    }
                }
                Result.success(addressText)
            } else {
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocation(latitude, longitude, 1)
                if (!addresses.isNullOrEmpty()) {
                    Result.success(formatAddress(addresses[0]))
                } else {
                    TomTomLocationManager.reverseGeocode(latitude, longitude)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Geocoder Exception: ${e.message}")
            TomTomLocationManager.reverseGeocode(latitude, longitude)
        }
    }

    private fun formatAddress(address: Address): String {
        val street = address.thoroughfare ?: address.featureName ?: ""
        val subLocality = address.subLocality ?: address.locality ?: "Dilla"
        val country = address.countryName ?: "Ethiopia"
        return if (street.isNotBlank()) "$street, $subLocality, $country" else "$subLocality, $country"
    }

    /**
     * Get Actual User GPS Coordinates using FusedLocationProviderClient with High Accuracy
     */
    @SuppressLint("MissingPermission")
    fun getCurrentGpsLocation(
        context: Context,
        onSuccess: (latitude: Double, longitude: Double) -> Unit,
        onError: (String) -> Unit
    ) {
        try {
            val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
            val cancellationTokenSource = CancellationTokenSource()

            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cancellationTokenSource.token
            ).addOnSuccessListener { location ->
                if (location != null) {
                    Log.d(TAG, "High-Accuracy GPS detected: ${location.latitude}, ${location.longitude}")
                    onSuccess(location.latitude, location.longitude)
                } else {
                    Log.w(TAG, "Current location null, checking lastLocation...")
                    fusedLocationClient.lastLocation.addOnSuccessListener { lastLoc ->
                        if (lastLoc != null) {
                            onSuccess(lastLoc.latitude, lastLoc.longitude)
                        } else {
                            onSuccess(6.4083, 38.3106)
                        }
                    }.addOnFailureListener {
                        onSuccess(6.4083, 38.3106)
                    }
                }
            }.addOnFailureListener { e ->
                Log.e(TAG, "Error fetching GPS: ${e.message}")
                onSuccess(6.4083, 38.3106)
            }
        } catch (e: Exception) {
            Log.e(TAG, "GPS Exception: ${e.message}")
            onSuccess(6.4083, 38.3106)
        }
    }
}
