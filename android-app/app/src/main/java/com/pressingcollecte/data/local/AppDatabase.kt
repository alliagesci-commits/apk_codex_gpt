package com.pressingcollecte.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [PickupRequestEntity::class, InventoryItemEntity::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun pickupRequestDao(): PickupRequestDao
}
