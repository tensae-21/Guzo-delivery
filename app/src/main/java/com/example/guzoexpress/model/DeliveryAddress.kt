package com.example.guzoexpress.model

data class DeliveryAddress(
    val id: String = "",
    val userId: String = "",
    val addressType: String = "Apartment", // "Apartment", "Building", "Office"
    val buildingName: String = "",
    val apartmentNumber: String = "",
    val floor: String = "",
    val street: String = "",
    val houseNumber: String = "",
    val recipientName: String = "",
    val phoneNumber: String = "",
    val landmark: String = "",
    val deliveryInstructions: String = "",
    val latitude: Double = 6.4083, // Default Dilla, Ethiopia Latitude
    val longitude: Double = 38.3106, // Default Dilla, Ethiopia Longitude
    val formattedAddress: String = "Dilla University Main Campus • Dilla, Ethiopia",
    val isDefault: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun getFullSummary(): String {
        val parts = mutableListOf<String>()
        if (buildingName.isNotBlank()) parts.add("Building: $buildingName")
        if (apartmentNumber.isNotBlank()) parts.add("Apt: $apartmentNumber")
        if (floor.isNotBlank()) parts.add("Floor: $floor")
        if (street.isNotBlank()) parts.add("Street: $street")
        if (landmark.isNotBlank()) parts.add("Near $landmark")

        val summary = if (parts.isNotEmpty()) parts.joinToString(" • ") else formattedAddress
        return "$addressType: $summary"
    }
}
