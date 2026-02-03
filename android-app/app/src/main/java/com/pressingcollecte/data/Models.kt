package com.pressingcollecte.data

data class AuthRequest(val email: String, val password: String)

data class RegisterRequest(
    val name: String,
    val phone: String,
    val email: String,
    val password: String
)

data class AuthResponse(val token: String, val userId: String)

data class GeoLocation(val latitude: Double, val longitude: Double)

data class Address(val label: String, val city: String, val postalCode: String, val country: String)

data class InventoryItem(
    val type: String,
    val quantity: Int,
    val treatment: String,
    val notes: String? = null
)

data class PickupRequestPayload(
    val location: GeoLocation?,
    val address: Address?,
    val items: List<InventoryItem>,
    val pickupDate: String
)

data class PickupRequestSummary(
    val id: String,
    val customerId: String,
    val status: String,
    val createdAt: String,
    val location: GeoLocation?,
    val address: Address?,
    val items: List<InventoryItem>,
    val pickupDate: String
)
