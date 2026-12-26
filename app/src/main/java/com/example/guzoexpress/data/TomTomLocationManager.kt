package com.example.guzoexpress.data

import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource

data class TomTomSearchPoiResult(
    val title: String,
    val address: String,
    val latitude: Double,
    val longitude: Double
)

object TomTomLocationManager {

    suspend fun reverseGeocode(
        latitude: Double,
        longitude: Double
    ): Result<String> {
        return Result.success("Dilla University Main Campus, Dilla, Ethiopia")
    }

    suspend fun searchLocationInEthiopia(
        query: String
    ): Result<List<TomTomSearchPoiResult>> {
        val landmarks = MapLocationService.dillaLandmarks.map {
            TomTomSearchPoiResult(it.addressName, it.addressName, it.latitude, it.longitude)
        }
        return Result.success(landmarks)
    }

    @SuppressLint("MissingPermission")
    fun getCurrentGpsLocation(
        context: Context,
        onSuccess: (latitude: Double, longitude: Double) -> Unit,
        onError: (String) -> Unit
    ) {
        try {
            val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
            val cancellationToken = CancellationTokenSource()

            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cancellationToken.token
            ).addOnSuccessListener { location ->
                if (location != null) {
                    onSuccess(location.latitude, location.longitude)
                } else {
                    onSuccess(6.4083, 38.3106)
                }
            }.addOnFailureListener {
                onSuccess(6.4083, 38.3106)
            }
        } catch (e: Exception) {
            onSuccess(6.4083, 38.3106)
        }
    }
}
