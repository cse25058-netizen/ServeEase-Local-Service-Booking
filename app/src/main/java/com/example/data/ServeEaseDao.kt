package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ServeEaseDao {
    // Users
    @Query("SELECT * FROM users ORDER BY role, name")
    fun observeUsers(): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<UserEntity>)

    @Query("UPDATE users SET isActive = :isActive WHERE id = :userId")
    suspend fun updateUserActive(userId: String, isActive: Boolean)

    // Providers
    @Query("SELECT * FROM provider_profiles ORDER BY approvalStatus, ratingAvg DESC")
    fun observeProviders(): Flow<List<ProviderProfileEntity>>

    @Query("SELECT * FROM provider_profiles WHERE id = :id LIMIT 1")
    suspend fun getProviderById(id: String): ProviderProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProviders(providers: List<ProviderProfileEntity>)

    @Query("UPDATE provider_profiles SET approvalStatus = :status, verifiedBadge = :verified WHERE id = :providerId")
    suspend fun updateProviderApproval(providerId: String, status: String, verified: Boolean)

    @Query("UPDATE provider_profiles SET ratingAvg = :avg, totalReviews = :total WHERE id = :providerId")
    suspend fun updateProviderRating(providerId: String, avg: Double, total: Int)

    @Query("UPDATE provider_profiles SET completedJobs = completedJobs + 1 WHERE id = :providerId")
    suspend fun incrementCompletedJobs(providerId: String)

    // Services
    @Query("SELECT * FROM services ORDER BY category, fixedPrice")
    fun observeServices(): Flow<List<ServiceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServices(services: List<ServiceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertService(service: ServiceEntity)

    @Query("UPDATE services SET fixedPrice = :price, isAvailable = :isAvailable WHERE id = :serviceId")
    suspend fun updateService(serviceId: String, price: Int, isAvailable: Boolean)

    // Slots
    @Query("SELECT * FROM availability_slots ORDER BY providerId, dateLabel, timeWindow")
    fun observeSlots(): Flow<List<AvailabilitySlotEntity>>

    @Query("SELECT * FROM availability_slots WHERE id = :slotId LIMIT 1")
    suspend fun getSlotById(slotId: String): AvailabilitySlotEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSlots(slots: List<AvailabilitySlotEntity>)

    @Query("UPDATE availability_slots SET isBooked = :isBooked, bookedByBookingId = :bookingId WHERE id = :slotId")
    suspend fun updateSlotBooking(slotId: String, isBooked: Boolean, bookingId: String?)

    // Bookings
    @Query("SELECT * FROM bookings ORDER BY updatedAt DESC")
    fun observeBookings(): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE id = :id LIMIT 1")
    suspend fun getBookingById(id: String): BookingEntity?

    @Query("SELECT * FROM bookings WHERE slotId = :slotId AND status IN ('ACCEPTED', 'IN_PROGRESS') LIMIT 1")
    suspend fun findActiveBookingForSlot(slotId: String): BookingEntity?

    @Query("SELECT * FROM bookings WHERE slotId = :slotId AND id != :excludeBookingId AND status = 'REQUESTED'")
    suspend fun findCompetingRequestsForSlot(slotId: String, excludeBookingId: String): List<BookingEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: BookingEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookings(bookings: List<BookingEntity>)

    @Query("UPDATE bookings SET status = :status, updatedAt = :updatedAt WHERE id = :bookingId")
    suspend fun updateBookingStatus(bookingId: String, status: String, updatedAt: Long)

    // Status History
    @Query("SELECT * FROM booking_status_history ORDER BY timestamp DESC")
    fun observeAllStatusHistory(): Flow<List<BookingStatusHistoryEntity>>

    @Insert
    suspend fun insertHistory(entry: BookingStatusHistoryEntity)

    @Insert
    suspend fun insertHistories(entries: List<BookingStatusHistoryEntity>)

    // Reviews
    @Query("SELECT * FROM reviews ORDER BY createdAt DESC")
    fun observeReviews(): Flow<List<ReviewEntity>>

    @Query("SELECT * FROM reviews WHERE bookingId = :bookingId LIMIT 1")
    suspend fun getReviewForBooking(bookingId: String): ReviewEntity?

    @Query("SELECT * FROM reviews WHERE providerId = :providerId")
    suspend fun getReviewsForProvider(providerId: String): List<ReviewEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertReview(review: ReviewEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReviews(reviews: List<ReviewEntity>)

    // Notifications
    @Query("SELECT * FROM notifications ORDER BY createdAt DESC")
    fun observeNotifications(): Flow<List<NotificationEntity>>

    @Insert
    suspend fun insertNotification(notification: NotificationEntity)

    @Insert
    suspend fun insertNotifications(notifications: List<NotificationEntity>)

    @Query("UPDATE notifications SET isRead = 1 WHERE recipientRole = :role OR recipientRole = 'ALL'")
    suspend fun markAllReadForRole(role: String)

    // Complaints
    @Query("SELECT * FROM complaints ORDER BY createdAt DESC")
    fun observeComplaints(): Flow<List<ComplaintEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComplaint(complaint: ComplaintEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComplaints(complaints: List<ComplaintEntity>)

    @Update
    suspend fun updateComplaint(complaint: ComplaintEntity)

    @Query("SELECT COUNT(*) FROM users")
    suspend fun countUsers(): Int
}
