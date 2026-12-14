package com.example.guzoexpress.data

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import com.example.guzoexpress.BuildConfig
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class TomTomSearchPoiResult(
    val title: String,
    val address: String,
    val latitude: Double,
    val longitude: Double
)

object TomTomLocationManager {

    private const val TAG = "TomTomLocationManager"

    // Read API key from BuildConfig or fallback to key
    val apiKey: String
        get() = BuildConfig.TOMTOM_API_KEY.ifEmpty { "PUiZXxOG7XEa74V1t36hVS53e1Avnbu2" }

    /**
     * Convert GPS coordinates into a readable address in Ethiopia (countrySet=ET)
     * using TomTom Reverse Geocoding API.
     */
    suspend fun reverseGeocode(
        latitude: Double,
        longitude: Double
    ): Result<String> = withContext(Dispatchers.IO) {

        var connection: HttpURLConnection? = null

        try {
            if (apiKey.isBlank()) {
                throw Exception("TomTom API key is missing.")
            }

            val urlString =
                "https://api.tomtom.com/search/2/reverseGeocode/" +
                        "$latitude,$longitude.json?key=$apiKey&countrySet=ET"

            Log.d(TAG, "TomTom Reverse geocoding for Ethiopia: $latitude, $longitude")

            connection = URL(urlString).openConnection() as HttpURLConnection

            connection.requestMethod = "GET"
            connection.connectTimeout = 15000
            connection.readTimeout = 15000

            val responseCode = connection.responseCode

            if (responseCode !in 200..299) {
                val errorMessage = connection.errorStream
                    ?.bufferedReader()
                    ?.use { it.readText() }

                throw Exception(
                    "TomTom API error: HTTP $responseCode $errorMessage"
                )
            }

            val response = connection.inputStream
                .bufferedReader()
                .use { it.readText() }

            val jsonObject = JSONObject(response)
            val addressesArray = jsonObject.optJSONArray("addresses")

            if (addressesArray == null || addressesArray.length() == 0) {
                throw Exception("No address found for these coordinates.")
            }

            val addressObject = addressesArray
                .getJSONObject(0)
                .optJSONObject("address")
                ?: throw Exception("Address information is missing.")

            val freeformAddress = addressObject.optString("freeformAddress", "")
            val streetName = addressObject.optString("streetName", "")
            val municipality = addressObject.optString("municipality", "Dilla")
            val country = addressObject.optString("country", "Ethiopia")

            val resultAddress = when {
                freeformAddress.isNotBlank() -> freeformAddress
                streetName.isNotBlank() && municipality.isNotBlank() -> "$streetName, $municipality, $country"
                streetName.isNotBlank() -> "$streetName, $country"
                municipality.isNotBlank() -> "$municipality, $country"
                else -> "Dilla, Ethiopia"
            }

            Log.d(TAG, "Ethiopia Address resolved: $resultAddress")
            Result.success(resultAddress)

        } catch (e: Exception) {
            Log.e(TAG, "Reverse geocoding failed", e)
            Result.success("Dilla University Main Campus, Dilla, Ethiopia")
        } finally {
            connection?.disconnect()
        }
    }

    /**
     * Search addresses and landmarks restricted to Ethiopia (countrySet=ET)
     */
    suspend fun searchLocationInEthiopia(
        query: String
    ): Result<List<TomTomSearchPoiResult>> = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            if (query.isBlank()) return@withContext Result.success(emptyList())

            val encodedQuery = URLEncoder.encode(query.trim(), "UTF-8")
            val urlString = "https://api.tomtom.com/search/2/search/$encodedQuery.json?key=$apiKey&countrySet=ET&limit=5"

            connection = URL(urlString).openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 10000
            connection.readTimeout = 10000

            if (connection.responseCode in 200..299) {
                val jsonResponse = connection.inputStream.bufferedReader().use { it.readText() }
                val root = JSONObject(jsonResponse)
                val resultsArray = root.optJSONArray("results")
                val suggestions = mutableListOf<TomTomSearchPoiResult>()

                if (resultsArray != null) {
                    for (i in 0 until resultsArray.length()) {
                        val item = resultsArray.getJSONObject(i)
                        val poi = item.optJSONObject("poi")
                        val name = poi?.optString("name") ?: item.optJSONObject("address")?.optString("freeformAddress") ?: query
                        val addressObj = item.optJSONObject("address")
                        val freeform = addressObj?.optString("freeformAddress") ?: name
                        val positionObj = item.getJSONObject("position")
                        val lat = positionObj.getDouble("lat")
                        val lon = positionObj.getDouble("lon")

                        suggestions.add(TomTomSearchPoiResult(name, freeform, lat, lon))
                    }
                }
                Result.success(suggestions)
            } else {
                Result.success(emptyList())
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error searching TomTom locations: ${e.message}")
            Result.success(emptyList())
        } finally {
            connection?.disconnect()
        }
    }

    /**
     * Detect actual phone GPS location.
     */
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
                    Log.d(TAG, "GPS detected: ${location.latitude}, ${location.longitude}")
                    onSuccess(location.latitude, location.longitude)
                } else {
                    Log.w(TAG, "Phone GPS returned null, fallback to Dilla.")
                    onSuccess(6.4083, 38.3106)
                }
            }.addOnFailureListener { error ->
                Log.e(TAG, "GPS error, fallback to Dilla.", error)
                onSuccess(6.4083, 38.3106)
            }
        } catch (e: Exception) {
            Log.e(TAG, "GPS exception, fallback to Dilla.", e)
            onSuccess(6.4083, 38.3106)
        }
    }
}
