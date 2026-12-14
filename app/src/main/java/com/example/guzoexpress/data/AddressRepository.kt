package com.example.guzoexpress.data

import android.content.Context
import android.util.Log
import com.example.guzoexpress.model.DeliveryAddress
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestore
import java.util.UUID

object AddressRepository {
    private const val TAG = "AddressRepository"
    private const val PREFS_NAME = "guzo_saved_addresses"
    private const val KEY_LAST_ADDRESS = "last_saved_address"

    private val isFirebaseInitialized: Boolean
        get() = try {
            FirebaseApp.getApps(FirebaseApp.getInstance().applicationContext).isNotEmpty()
        } catch (e: Exception) {
            false
        }

    private fun getCurrentUserId(): String {
        val user = FirebaseAuth.getInstance().currentUser
        return user?.uid ?: "guest_user"
    }

    /**
     * Save Delivery Address to Cloud Firestore (users/{userId}/addresses/{addressId})
     */
    fun saveAddress(
        context: Context,
        address: DeliveryAddress,
        onSuccess: (DeliveryAddress) -> Unit,
        onError: (String) -> Unit
    ) {
        val userId = getCurrentUserId()
        val addressId = if (address.id.isNotBlank()) address.id else UUID.randomUUID().toString()
        val finalAddress = address.copy(
            id = addressId,
            userId = userId,
            updatedAt = System.currentTimeMillis()
        )

        // Save locally to SharedPreferences first for instant availability
        try {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit()
                .putString(KEY_LAST_ADDRESS, finalAddress.getFullSummary())
                .apply()
        } catch (e: Exception) {
            Log.e(TAG, "Error saving address locally: ${e.message}")
        }

        if (!isFirebaseInitialized) {
            Log.w(TAG, "Firestore not initialized, address saved locally.")
            onSuccess(finalAddress)
            return
        }

        try {
            val addressMap = hashMapOf(
                "id" to finalAddress.id,
                "userId" to finalAddress.userId,
                "addressType" to finalAddress.addressType,
                "buildingName" to finalAddress.buildingName,
                "apartmentNumber" to finalAddress.apartmentNumber,
                "floor" to finalAddress.floor,
                "street" to finalAddress.street,
                "houseNumber" to finalAddress.houseNumber,
                "recipientName" to finalAddress.recipientName,
                "phoneNumber" to finalAddress.phoneNumber,
                "landmark" to finalAddress.landmark,
                "deliveryInstructions" to finalAddress.deliveryInstructions,
                "latitude" to finalAddress.latitude,
                "longitude" to finalAddress.longitude,
                "formattedAddress" to finalAddress.formattedAddress,
                "isDefault" to finalAddress.isDefault,
                "createdAt" to finalAddress.createdAt,
                "updatedAt" to finalAddress.updatedAt
            )

            Firebase.firestore.collection("users")
                .document(userId)
                .collection("addresses")
                .document(addressId)
                .set(addressMap, SetOptions.merge())
                .addOnSuccessListener {
                    Log.d(TAG, "Address saved to Cloud Firestore successfully: $addressId")
                    onSuccess(finalAddress)
                }
                .addOnFailureListener { e ->
                    Log.e(TAG, "Failed saving address to Firestore: ${e.message}")
                    // Return local address anyway so user experience is not blocked
                    onSuccess(finalAddress)
                }
        } catch (e: Exception) {
            Log.e(TAG, "Exception saving address: ${e.message}")
            onSuccess(finalAddress)
        }
    }

    /**
     * Fetch All Saved Addresses for the Current User
     */
    fun fetchSavedAddresses(
        context: Context,
        onSuccess: (List<DeliveryAddress>) -> Unit,
        onError: (String) -> Unit
    ) {
        val userId = getCurrentUserId()

        if (!isFirebaseInitialized) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val savedSummary = prefs.getString(KEY_LAST_ADDRESS, "") ?: ""
            if (savedSummary.isNotBlank()) {
                onSuccess(listOf(DeliveryAddress(formattedAddress = savedSummary, isDefault = true)))
            } else {
                onSuccess(emptyList())
            }
            return
        }

        try {
            Firebase.firestore.collection("users")
                .document(userId)
                .collection("addresses")
                .get()
                .addOnSuccessListener { snapshot ->
                    if (snapshot != null && !snapshot.isEmpty) {
                        val list = snapshot.documents.mapNotNull { doc ->
                            try {
                                DeliveryAddress(
                                    id = doc.getString("id") ?: doc.id,
                                    userId = doc.getString("userId") ?: userId,
                                    addressType = doc.getString("addressType") ?: "Apartment",
                                    buildingName = doc.getString("buildingName") ?: "",
                                    apartmentNumber = doc.getString("apartmentNumber") ?: "",
                                    floor = doc.getString("floor") ?: "",
                                    street = doc.getString("street") ?: "",
                                    houseNumber = doc.getString("houseNumber") ?: "",
                                    recipientName = doc.getString("recipientName") ?: "",
                                    phoneNumber = doc.getString("phoneNumber") ?: "",
                                    landmark = doc.getString("landmark") ?: "",
                                    deliveryInstructions = doc.getString("deliveryInstructions") ?: "",
                                    latitude = doc.getDouble("latitude") ?: 6.4083,
                                    longitude = doc.getDouble("longitude") ?: 38.3106,
                                    formattedAddress = doc.getString("formattedAddress") ?: "Dilla, Ethiopia",
                                    isDefault = doc.getBoolean("isDefault") ?: false
                                )
                            } catch (e: Exception) {
                                null
                            }
                        }
                        onSuccess(list)
                    } else {
                        onSuccess(emptyList())
                    }
                }
                .addOnFailureListener { e ->
                    Log.e(TAG, "Error fetching addresses: ${e.message}")
                    onSuccess(emptyList())
                }
        } catch (e: Exception) {
            onSuccess(emptyList())
        }
    }

    /**
     * Delete Saved Address from Cloud Firestore
     */
    fun deleteAddress(
        addressId: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val userId = getCurrentUserId()
        if (!isFirebaseInitialized) {
            onSuccess()
            return
        }

        try {
            Firebase.firestore.collection("users")
                .document(userId)
                .collection("addresses")
                .document(addressId)
                .delete()
                .addOnSuccessListener { onSuccess() }
                .addOnFailureListener { e -> onError(e.message ?: "Failed deleting address") }
        } catch (e: Exception) {
            onSuccess()
        }
    }
}
