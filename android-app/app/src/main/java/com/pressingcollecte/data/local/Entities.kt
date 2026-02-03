package com.pressingcollecte.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pickup_requests")
data class PickupRequestEntity(
    @PrimaryKey val id: String,
    val status: String,
    val createdAt: String,
    val pickupDate: String,
    val addressLabel: String?,
    val city: String?,
    val postalCode: String?,
    val country: String?,
    val latitude: Double?,
    val longitude: Double?
)

@Entity(tableName = "inventory_items")
data class InventoryItemEntity(
    @PrimaryKey(autoGenerate = true) val localId: Long = 0,
    val requestId: String,
    val type: String,
    val quantity: Int,
    val treatment: String,
    val notes: String?
)
