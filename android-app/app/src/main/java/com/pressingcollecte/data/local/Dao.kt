package com.pressingcollecte.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface PickupRequestDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: PickupRequestEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<InventoryItemEntity>)

    @Query("SELECT * FROM pickup_requests ORDER BY createdAt DESC")
    suspend fun getRequests(): List<PickupRequestEntity>

    @Query("SELECT * FROM inventory_items WHERE requestId = :requestId")
    suspend fun getItemsForRequest(requestId: String): List<InventoryItemEntity>
}
