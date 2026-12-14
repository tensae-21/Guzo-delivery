package com.example.guzoexpress.model

data class DeliveryLocation(
    val addressLine: String = "Dilla University Computer Science Department, Dilla, Ethiopia",
    val latitude: Double = 6.4083,
    val longitude: Double = 38.3106,
    val addressType: String = "Home",
    val buildingName: String = "Computer Science Department",
    val apartmentNumber: String = "",
    val floor: String = "1st Floor",
    val street: String = "Main Campus Road",
    val landmark: String = "Near Main Library",
    val deliveryInstructions: String = ""
)
