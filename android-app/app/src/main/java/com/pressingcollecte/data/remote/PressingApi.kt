package com.pressingcollecte.data.remote

import com.pressingcollecte.data.AuthRequest
import com.pressingcollecte.data.AuthResponse
import com.pressingcollecte.data.PickupRequestPayload
import com.pressingcollecte.data.PickupRequestSummary
import com.pressingcollecte.data.RegisterRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface PressingApi {
    @POST("/auth/register")
    suspend fun register(@Body payload: RegisterRequest): AuthResponse

    @POST("/auth/login")
    suspend fun login(@Body payload: AuthRequest): AuthResponse

    @POST("/requests")
    suspend fun createRequest(
        @Header("Authorization") token: String,
        @Body payload: PickupRequestPayload
    ): PickupRequestSummary

    @GET("/requests")
    suspend fun getRequests(@Header("Authorization") token: String): List<PickupRequestSummary>
}
