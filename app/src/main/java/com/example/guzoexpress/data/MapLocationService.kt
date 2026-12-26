package com.example.guzoexpress.data

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale

data class DillaLocationResult(
    val addressName: String,
    val latitude: Double,
    val longitude: Double,
    val city: String = "Dilla",
    val country: String = "Ethiopia"
)

object MapLocationService {
    private const val TAG = "MapLocationService"

    // Default Dilla Landmarks Map (Origin: Delight Hotel Dilla)
    val dillaLandmarks = listOf(
        DillaLocationResult("Delight Hotel, Dilla, Ethiopia", 6.4095, 38.3120),
        DillaLocationResult("Dilla University Main Campus, Dilla, Ethiopia", 6.4083, 38.3106),
        DillaLocationResult("Ayele Degu Hotel & Restaurant, Dilla, Ethiopia", 6.4095, 38.3120),
        DillaLocationResult("Dilla Bus Station Area, Dilla, Ethiopia", 6.4050, 38.3080),
        DillaLocationResult("Dilla Referral Hospital, Dilla, Ethiopia", 6.4120, 38.3150),
        DillaLocationResult("Guzo Express Central Kitchen, Dilla, Ethiopia", 6.4070, 38.3095)
    )

    /**
     * Convert Latitude & Longitude to Human Readable Street Address with City & Country (Reverse Geocoding)
     */
    suspend fun reverseGeocodeLocation(
        context: Context,
        lat: Double,
        lng: Double
    ): String = withContext(Dispatchers.IO) {
        try {
            if (Geocoder.isPresent()) {
                val geocoder = Geocoder(context, Locale.getDefault())
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocation(lat, lng, 1)
                if (!addresses.isNullOrEmpty()) {
                    val address: Address = addresses[0]
                    val featureName = address.featureName ?: ""
                    val thoroughfare = address.thoroughfare ?: ""
                    val subLocality = address.subLocality ?: ""
                    val locality = address.locality ?: "Dilla"
                    val countryName = address.countryName ?: "Ethiopia"

                    val addressParts = listOf(featureName, thoroughfare, subLocality, locality, countryName)
                        .filter { it.isNotBlank() && !it.equals("Unnamed", ignoreCase = true) }
                        .distinct()

                    val fullAddress = addressParts.joinToString(", ")

                    if (fullAddress.isNotBlank()) {
                        return@withContext if (!fullAddress.contains("Ethiopia", ignoreCase = true)) "$fullAddress, Ethiopia" else fullAddress
                    }
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Native Android Geocoder error: ${e.message}")
        }

        // OpenStreetMap Nominatim Reverse Geocode API Fallback
        return@withContext fetchNominatimReverseAddress(lat, lng)
    }

    /**
     * Search Dilla Locations by Name via Nominatim API / Local Landmarks
     */
    suspend fun searchDillaLocations(
        query: String
    ): List<DillaLocationResult> = withContext(Dispatchers.IO) {
        val cleanQuery = query.trim().lowercase()
        if (cleanQuery.isBlank()) return@withContext dillaLandmarks

        val matchedLocal = dillaLandmarks.filter {
            it.addressName.lowercase().contains(cleanQuery)
        }

        if (matchedLocal.isNotEmpty()) {
            return@withContext matchedLocal
        }

        // Query Nominatim OpenStreetMap Search API
        fetchNominatimSearch(cleanQuery)
    }

    private fun fetchNominatimReverseAddress(lat: Double, lng: Double): String {
        return try {
            val url = URL("https://nominatim.openstreetmap.org/reverse?format=json&lat=$lat&lon=$lng&zoom=18&addressdetails=1")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 5000
                readTimeout = 5000
                setRequestProperty("User-Agent", "GuzoExpress-DeliveryApp/1.0 (Android)")
            }

            if (conn.responseCode == 200) {
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val displayName = Regex("\"display_name\"\\s*:\\s*\"([^\"]*)\"").find(body)?.groupValues?.get(1)
                if (!displayName.isNullOrBlank()) {
                    val parts = displayName.split(",").map { it.trim() }.filter { it.isNotBlank() }
                    val shortName = parts.take(3).joinToString(", ")
                    return if (!shortName.contains("Ethiopia", ignoreCase = true)) "$shortName, Ethiopia" else shortName
                }
            }
            "Dilla University Area, Dilla, Ethiopia"
        } catch (e: Exception) {
            "Dilla University Area, Dilla, Ethiopia"
        }
    }

    private fun fetchNominatimSearch(query: String): List<DillaLocationResult> {
        return try {
            val encodedQuery = URLEncoder.encode("$query Dilla Ethiopia", "UTF-8")
            val url = URL("https://nominatim.openstreetmap.org/search?format=json&q=$encodedQuery&limit=5")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 5000
                readTimeout = 5000
                setRequestProperty("User-Agent", "GuzoExpress-DeliveryApp/1.0 (Android)")
            }

            if (conn.responseCode == 200) {
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val matches = mutableListOf<DillaLocationResult>()

                val nameMatches = Regex("\"display_name\"\\s*:\\s*\"([^\"]*)\"").findAll(body).toList()
                val latMatches = Regex("\"lat\"\\s*:\\s*\"([^\"]*)\"").findAll(body).toList()
                val lonMatches = Regex("\"lon\"\\s*:\\s*\"([^\"]*)\"").findAll(body).toList()

                for (i in nameMatches.indices) {
                    val rawName = nameMatches[i].groupValues[1]
                    val parts = rawName.split(",").map { it.trim() }
                    val name = parts.take(3).joinToString(", ")
                    val fullName = if (!name.contains("Ethiopia", ignoreCase = true)) "$name, Ethiopia" else name
                    val lat = latMatches.getOrNull(i)?.groupValues?.get(1)?.toDoubleOrNull() ?: 6.4083
                    val lon = lonMatches.getOrNull(i)?.groupValues?.get(1)?.toDoubleOrNull() ?: 38.3106
                    matches.add(DillaLocationResult(fullName, lat, lon))
                }

                if (matches.isNotEmpty()) return matches
            }
            dillaLandmarks
        } catch (e: Exception) {
            dillaLandmarks
        }
    }
}
