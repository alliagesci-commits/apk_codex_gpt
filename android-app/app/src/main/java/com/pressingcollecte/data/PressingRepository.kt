package com.pressingcollecte.data

import com.pressingcollecte.data.local.InventoryItemEntity
import com.pressingcollecte.data.local.PickupRequestDao
import com.pressingcollecte.data.local.PickupRequestEntity
import com.pressingcollecte.data.remote.PressingApi

class PressingRepository(
    private val api: PressingApi,
    private val dao: PickupRequestDao
) {
    suspend fun register(payload: RegisterRequest): AuthResponse = api.register(payload)

    suspend fun login(payload: AuthRequest): AuthResponse = api.login(payload)

    suspend fun submitPickup(token: String, payload: PickupRequestPayload): PickupRequestSummary {
        val response = api.createRequest(token, payload)
        cacheRequest(response)
        return response
    }

    suspend fun refreshRequests(token: String): List<PickupRequestSummary> {
        val response = api.getRequests(token)
        response.forEach { cacheRequest(it) }
        return response
    }

    suspend fun getCachedRequests(): List<PickupRequestEntity> = dao.getRequests()

    private suspend fun cacheRequest(summary: PickupRequestSummary) {
        dao.insertRequest(
            PickupRequestEntity(
                id = summary.id,
                status = summary.status,
                createdAt = summary.createdAt,
                pickupDate = summary.pickupDate,
                addressLabel = summary.address?.label,
                city = summary.address?.city,
                postalCode = summary.address?.postalCode,
                country = summary.address?.country,
                latitude = summary.location?.latitude,
                longitude = summary.location?.longitude
            )
        )
        dao.insertItems(
            summary.items.map {
                InventoryItemEntity(
                    requestId = summary.id,
                    type = it.type,
                    quantity = it.quantity,
                    treatment = it.treatment,
                    notes = it.notes
                )
            }
        )
    }
}
