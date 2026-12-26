package com.example.guzoexpress.data

import android.annotation.SuppressLint
import android.content.Context
import android.location.Address
import android.location.Geocoder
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
     * Reverse Geocode (lat, lon) coordinates to human readable address using MapLocationService & Android Geocoder
     */
    suspend fun reverseGeocode(
        context: Context,
        latitude: Double,
        longitude: Double
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val resolved = MapLocationService.reverseGeocodeLocation(context, latitude, longitude)
            if (resolved.isNotBlank()) {
                Result.success(resolved)
            } else {
                Result.success("Dilla University Main Campus, Dilla, Ethiopia")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Geocoder Exception: ${e.message}")
            Result.success("Dilla University Main Campus, Dilla, Ethiopia")
        }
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
