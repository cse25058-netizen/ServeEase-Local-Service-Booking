package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)]
)
data class UserEntity(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    val role: String, // CUSTOMER, PROVIDER, ADMIN
    val phone: String,
    val neighborhood: String,
    val isActive: Boolean = true
)

@Entity(
    tableName = "provider_profiles",
    indices = [Index(value = ["userId"], unique = true)]
)
data class ProviderProfileEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val businessName: String,
    val ownerName: String,
    val category: String,
    val bio: String,
    val serviceArea: String,
    val yearsExperience: Int,
    val approvalStatus: String, // PENDING, APPROVED, SUSPENDED
    val ratingAvg: Double,
    val totalReviews: Int,
    val completedJobs: Int,
    val responseTime: String,
    val verifiedBadge: Boolean
)

@Entity(
    tableName = "services",
    indices = [Index(value = ["providerId"])]
)
data class ServiceEntity(
    @PrimaryKey val id: String,
    val providerId: String,
    val category: String, // ELECTRICIAN, PLUMBER, CLEANER, APPLIANCE
    val title: String,
    val description: String,
    val fixedPrice: Int, // USD
    val durationMinutes: Int,
    val isAvailable: Boolean = true
)

@Entity(
    tableName = "availability_slots",
    indices = [Index(value = ["providerId", "dateLabel", "timeWindow"], unique = true)]
)
data class AvailabilitySlotEntity(
    @PrimaryKey val id: String,
    val providerId: String,
    val dateLabel: String,
    val timeWindow: String,
    val isBooked: Boolean = false,
    val bookedByBookingId: String? = null
)

@Entity(
    tableName = "bookings",
    indices = [
        Index(value = ["code"], unique = true),
        Index(value = ["providerId", "slotId"])
    ]
)
data class BookingEntity(
    @PrimaryKey val id: String,
    val code: String,
    val customerId: String,
    val customerName: String,
    val providerId: String,
    val providerName: String,
    val serviceId: String,
    val serviceTitle: String,
    val category: String,
    val slotId: String,
    val dateLabel: String,
    val timeWindow: String,
    val address: String,
    val notes: String,
    val totalPrice: Int,
    val paymentMethod: String = "Pay After Service",
    val status: String, // REQUESTED, ACCEPTED, IN_PROGRESS, COMPLETED, REJECTED, CANCELLED
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(
    tableName = "booking_status_history",
    indices = [Index(value = ["bookingId"])]
)
data class BookingStatusHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bookingId: String,
    val fromStatus: String,
    val toStatus: String,
    val changedByRole: String,
    val note: String,
    val timestamp: Long
)

@Entity(
    tableName = "reviews",
    indices = [Index(value = ["bookingId"], unique = true)]
)
data class ReviewEntity(
    @PrimaryKey val id: String,
    val bookingId: String,
    val customerId: String,
    val customerName: String,
    val providerId: String,
    val rating: Int,
    val comment: String,
    val createdAt: Long
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val recipientRole: String, // CUSTOMER, PROVIDER, ADMIN, ALL
    val title: String,
    val message: String,
    val relatedBookingCode: String?,
    val isRead: Boolean = false,
    val createdAt: Long
)

@Entity(tableName = "complaints")
data class ComplaintEntity(
    @PrimaryKey val id: String,
    val bookingCode: String,
    val customerName: String,
    val providerName: String,
    val subject: String,
    val description: String,
    val status: String, // OPEN, IN_REVIEW, RESOLVED
    val resolutionNote: String = "",
    val createdAt: Long
)
