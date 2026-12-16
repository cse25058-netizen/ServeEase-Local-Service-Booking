package com.example.data.remote

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.*

data class AuthLoginRequest(val email: String, val password: String)
data class AuthRegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val role: String = "CUSTOMER",
    val phone: String = "",
    val neighborhood: String = ""
)

data class RemoteUserDto(
    val id: String,
    val name: String,
    val email: String,
    val role: String
)

data class AuthResponse(val user: RemoteUserDto, val token: String)

data class CreateBookingRequest(
    val service_id: String,
    val slot_id: String,
    val address: String,
    val notes: String = ""
)

data class StatusUpdateRequest(val status: String, val note: String = "")
data class ReviewRequest(val rating: Int, val comment: String = "")
data class ApprovalRequest(val approval_status: String)
data class ResolveComplaintRequest(val status: String = "RESOLVED", val resolution_note: String = "")

data class HealthResponse(
    val service: String,
    val status: String,
    val version: String,
    val timestamp: String
)

/**
 * Retrofit contract matching the Node.js + Express.js + PostgreSQL server in /backend/.
 */
interface ServeEaseApi {
    @GET("api/health")
    suspend fun healthCheck(): Response<HealthResponse>

    @POST("api/auth/register")
    suspend fun register(@Body body: AuthRegisterRequest): Response<AuthResponse>

    @POST("api/auth/login")
    suspend fun login(@Body body: AuthLoginRequest): Response<AuthResponse>

    @GET("api/services")
    suspend fun listServices(
        @Query("category") category: String? = null,
        @Query("q") query: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<Map<String, Any>>

    @POST("api/bookings")
    suspend fun createBooking(
        @Header("Authorization") bearerToken: String,
        @Body body: CreateBookingRequest
    ): Response<Map<String, Any>>

    @PATCH("api/bookings/{id}/accept")
    suspend fun acceptBooking(
        @Header("Authorization") bearerToken: String,
        @Path("id") bookingId: String
    ): Response<Map<String, Any>>

    @PATCH("api/bookings/{id}/status")
    suspend fun updateBookingStatus(
        @Header("Authorization") bearerToken: String,
        @Path("id") bookingId: String,
        @Body body: StatusUpdateRequest
    ): Response<Map<String, Any>>

    @POST("api/bookings/{id}/review")
    suspend fun submitReview(
        @Header("Authorization") bearerToken: String,
        @Path("id") bookingId: String,
        @Body body: ReviewRequest
    ): Response<Map<String, Any>>

    @PATCH("api/admin/providers/{id}/approval")
    suspend fun updateProviderApproval(
        @Header("Authorization") bearerToken: String,
        @Path("id") providerId: String,
        @Body body: ApprovalRequest
    ): Response<Map<String, Any>>

    @PATCH("api/admin/complaints/{id}/resolve")
    suspend fun resolveComplaint(
        @Header("Authorization") bearerToken: String,
        @Path("id") complaintId: String,
        @Body body: ResolveComplaintRequest
    ): Response<Map<String, Any>>

    companion object {
        fun create(baseUrl: String = "http://10.0.2.2:4000/"): ServeEaseApi {
            return Retrofit.Builder()
                .baseUrl(baseUrl)
                .addConverterFactory(MoshiConverterFactory.create())
                .build()
                .create(ServeEaseApi::class.java)
        }
    }
}
