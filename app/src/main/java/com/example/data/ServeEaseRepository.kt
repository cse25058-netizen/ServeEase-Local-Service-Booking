package com.example.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import kotlin.math.roundToInt

class ServeEaseRepository(private val db: ServeEaseDatabase) {
    private val dao = db.dao()

    val users: Flow<List<UserEntity>> = dao.observeUsers()
    val providers: Flow<List<ProviderProfileEntity>> = dao.observeProviders()
    val services: Flow<List<ServiceEntity>> = dao.observeServices()
    val slots: Flow<List<AvailabilitySlotEntity>> = dao.observeSlots()
    val bookings: Flow<List<BookingEntity>> = dao.observeBookings()
    val statusHistory: Flow<List<BookingStatusHistoryEntity>> = dao.observeAllStatusHistory()
    val reviews: Flow<List<ReviewEntity>> = dao.observeReviews()
    val notifications: Flow<List<NotificationEntity>> = dao.observeNotifications()
    val complaints: Flow<List<ComplaintEntity>> = dao.observeComplaints()

    suspend fun ensureSeeded() {
        if (dao.countUsers() == 0) {
            db.withTransaction {
                dao.insertUsers(SeedData.users)
                dao.insertProviders(SeedData.providers)
                dao.insertServices(SeedData.services)
                dao.insertSlots(SeedData.slots)
                dao.insertBookings(SeedData.bookings)
                dao.insertHistories(SeedData.histories)
                dao.insertReviews(SeedData.reviews)
                dao.insertNotifications(SeedData.notifications)
                dao.insertComplaints(SeedData.complaints)
            }
        }
    }

    suspend fun createBooking(
        service: ServiceEntity,
        provider: ProviderProfileEntity,
        slot: AvailabilitySlotEntity,
        address: String,
        notes: String
    ): ActionResult = db.withTransaction {
        val freshSlot = dao.getSlotById(slot.id)
            ?: return@withTransaction ActionResult.Error("Selected slot no longer exists.")

        val existingAccepted = dao.findActiveBookingForSlot(slot.id)
        if (freshSlot.isBooked || existingAccepted != null) {
            return@withTransaction ActionResult.Conflict(
                "This time slot (${slot.dateLabel}, ${slot.timeWindow}) is already booked. Please choose another slot."
            )
        }

        val now = System.currentTimeMillis()
        val id = "b_${UUID.randomUUID().toString().take(8)}"
        val code = "SE-${(1045..9999).random()}"
        val booking = BookingEntity(
            id = id,
            code = code,
            customerId = "u_cust_1",
            customerName = "Aarav Mehta",
            providerId = provider.id,
            providerName = provider.businessName,
            serviceId = service.id,
            serviceTitle = service.title,
            category = service.category,
            slotId = slot.id,
            dateLabel = slot.dateLabel,
            timeWindow = slot.timeWindow,
            address = address.trim(),
            notes = notes.trim().ifEmpty { "Standard visit requested." },
            totalPrice = service.fixedPrice,
            paymentMethod = "Pay After Service",
            status = BookingStatus.REQUESTED.name,
            createdAt = now,
            updatedAt = now
        )
        dao.insertBooking(booking)
        dao.insertHistory(
            BookingStatusHistoryEntity(
                bookingId = id,
                fromStatus = "NEW",
                toStatus = BookingStatus.REQUESTED.name,
                changedByRole = UserRole.CUSTOMER.name,
                note = "Requested slot ${slot.dateLabel} • ${slot.timeWindow}",
                timestamp = now
            )
        )
        dao.insertNotification(
            NotificationEntity(
                recipientRole = UserRole.PROVIDER.name,
                title = "New booking request ($code)",
                message = "Aarav Mehta requested ${service.title} on ${slot.dateLabel} (${slot.timeWindow}).",
                relatedBookingCode = code,
                createdAt = now
            )
        )
        dao.insertNotification(
            NotificationEntity(
                recipientRole = UserRole.CUSTOMER.name,
                title = "Request submitted ($code)",
                message = "Waiting for ${provider.businessName} to confirm your slot. Pay after service.",
                relatedBookingCode = code,
                createdAt = now
            )
        )
        ActionResult.Success("Booking $code submitted! Waiting for provider acceptance.")
    }

    suspend fun transitionBookingStatus(
        bookingId: String,
        nextStatus: BookingStatus,
        actor: UserRole,
        note: String = ""
    ): ActionResult = db.withTransaction {
        val booking = dao.getBookingById(bookingId)
            ?: return@withTransaction ActionResult.Error("Booking not found.")
        val currentStatus = BookingStatus.valueOf(booking.status)

        if (nextStatus !in currentStatus.allowedNextStatuses(actor)) {
            return@withTransaction ActionResult.Error(
                "Invalid transition: ${actor.label} cannot move ${currentStatus.label} → ${nextStatus.label}."
            )
        }

        val now = System.currentTimeMillis()
        var conflictMessage = ""

        if (nextStatus == BookingStatus.ACCEPTED) {
            val activeForSlot = dao.findActiveBookingForSlot(booking.slotId)
            if (activeForSlot != null && activeForSlot.id != booking.id) {
                return@withTransaction ActionResult.Conflict(
                    "Slot conflict blocked! ${activeForSlot.code} already holds ${booking.dateLabel} (${booking.timeWindow})."
                )
            }
            // Atomically lock the slot
            dao.updateSlotBooking(booking.slotId, isBooked = true, bookingId = booking.id)

            // Auto-reject competing REQUESTED bookings for the exact same slot
            val competing = dao.findCompetingRequestsForSlot(booking.slotId, booking.id)
            competing.forEach { other ->
                dao.updateBookingStatus(other.id, BookingStatus.REJECTED.name, now)
                dao.insertHistory(
                    BookingStatusHistoryEntity(
                        bookingId = other.id,
                        fromStatus = other.status,
                        toStatus = BookingStatus.REJECTED.name,
                        changedByRole = "SYSTEM",
                        note = "Auto-rejected: slot locked by ${booking.code} (conflict guard)",
                        timestamp = now
                    )
                )
                dao.insertNotification(
                    NotificationEntity(
                        recipientRole = UserRole.CUSTOMER.name,
                        title = "Slot unavailable (${other.code})",
                        message = "Another booking was accepted for ${other.dateLabel} (${other.timeWindow}). Please pick a new slot.",
                        relatedBookingCode = other.code,
                        createdAt = now
                    )
                )
            }
            if (competing.isNotEmpty()) {
                conflictMessage = " Conflict guard auto-rejected ${competing.size} competing request(s)."
            }
        }

        if (nextStatus == BookingStatus.CANCELLED && currentStatus == BookingStatus.ACCEPTED) {
            dao.updateSlotBooking(booking.slotId, isBooked = false, bookingId = null)
        }

        if (nextStatus == BookingStatus.COMPLETED) {
            dao.incrementCompletedJobs(booking.providerId)
        }

        dao.updateBookingStatus(booking.id, nextStatus.name, now)
        dao.insertHistory(
            BookingStatusHistoryEntity(
                bookingId = booking.id,
                fromStatus = currentStatus.name,
                toStatus = nextStatus.name,
                changedByRole = actor.name,
                note = note.ifBlank { "Updated to ${nextStatus.label} by ${actor.label}" },
                timestamp = now
            )
        )
        val recipient = when (actor) {
            UserRole.PROVIDER -> UserRole.CUSTOMER.name
            UserRole.CUSTOMER -> UserRole.PROVIDER.name
            UserRole.ADMIN -> "ALL"
        }
        dao.insertNotification(
            NotificationEntity(
                recipientRole = recipient,
                title = "Booking ${nextStatus.label} (${booking.code})",
                message = "${booking.serviceTitle} moved from ${currentStatus.label} to ${nextStatus.label}.",
                relatedBookingCode = booking.code,
                createdAt = now
            )
        )
        ActionResult.Success("Booking ${booking.code} → ${nextStatus.label}.$conflictMessage")
    }

    suspend fun submitReview(
        booking: BookingEntity,
        rating: Int,
        comment: String
    ): ActionResult = db.withTransaction {
        if (booking.status != BookingStatus.COMPLETED.name) {
            return@withTransaction ActionResult.Error("Reviews are only allowed for completed bookings.")
        }
        val existing = dao.getReviewForBooking(booking.id)
        if (existing != null) {
            return@withTransaction ActionResult.Conflict("You have already reviewed booking ${booking.code}.")
        }
        val review = ReviewEntity(
            id = "r_${UUID.randomUUID().toString().take(8)}",
            bookingId = booking.id,
            customerId = booking.customerId,
            customerName = booking.customerName,
            providerId = booking.providerId,
            rating = rating.coerceIn(1, 5),
            comment = comment.trim(),
            createdAt = System.currentTimeMillis()
        )
        dao.insertReview(review)

        val allReviews = dao.getReviewsForProvider(booking.providerId)
        val avg = if (allReviews.isEmpty()) 0.0 else {
            ((allReviews.map { it.rating }.average()) * 10).roundToInt() / 10.0
        }
        dao.updateProviderRating(booking.providerId, avg, allReviews.size)
        dao.insertNotification(
            NotificationEntity(
                recipientRole = UserRole.PROVIDER.name,
                title = "New $rating★ review (${booking.code})",
                message = "${booking.customerName}: \"${comment.trim().take(80)}\"",
                relatedBookingCode = booking.code,
                createdAt = System.currentTimeMillis()
            )
        )
        ActionResult.Success("Review posted for ${booking.providerName}!")
    }

    suspend fun updateProviderApproval(providerId: String, status: ApprovalStatus): ActionResult {
        val verified = status == ApprovalStatus.APPROVED
        dao.updateProviderApproval(providerId, status.name, verified)
        dao.insertNotification(
            NotificationEntity(
                recipientRole = UserRole.PROVIDER.name,
                title = "Profile ${status.label}",
                message = "Admin updated your provider account status to ${status.label}.",
                relatedBookingCode = null,
                createdAt = System.currentTimeMillis()
            )
        )
        return ActionResult.Success("Provider status updated to ${status.label}.")
    }

    suspend fun toggleUserActive(userId: String, isActive: Boolean): ActionResult {
        dao.updateUserActive(userId, isActive)
        return ActionResult.Success(if (isActive) "User account reactivated." else "User account suspended.")
    }

    suspend fun updateService(serviceId: String, price: Int, isAvailable: Boolean): ActionResult {
        dao.updateService(serviceId, price.coerceAtLeast(15), isAvailable)
        return ActionResult.Success("Service updated successfully.")
    }

    suspend fun toggleSlotAvailability(slot: AvailabilitySlotEntity): ActionResult {
        if (slot.bookedByBookingId != null) {
            return ActionResult.Conflict("Cannot free a slot locked by an active booking.")
        }
        dao.updateSlotBooking(slot.id, isBooked = !slot.isBooked, bookingId = null)
        return ActionResult.Success(
            if (!slot.isBooked) "Slot marked unavailable." else "Slot opened for booking."
        )
    }

    suspend fun submitComplaint(
        booking: BookingEntity,
        subject: String,
        description: String
    ): ActionResult {
        val now = System.currentTimeMillis()
        dao.insertComplaint(
            ComplaintEntity(
                id = "c_${UUID.randomUUID().toString().take(8)}",
                bookingCode = booking.code,
                customerName = booking.customerName,
                providerName = booking.providerName,
                subject = subject.trim(),
                description = description.trim(),
                status = ComplaintStatus.OPEN.name,
                createdAt = now
            )
        )
        dao.insertNotification(
            NotificationEntity(
                recipientRole = UserRole.ADMIN.name,
                title = "New complaint (${booking.code})",
                message = subject.trim(),
                relatedBookingCode = booking.code,
                createdAt = now
            )
        )
        return ActionResult.Success("Complaint logged for Admin review.")
    }

    suspend fun resolveComplaint(complaint: ComplaintEntity, status: ComplaintStatus, note: String): ActionResult {
        dao.updateComplaint(complaint.copy(status = status.name, resolutionNote = note.trim()))
        dao.insertNotification(
            NotificationEntity(
                recipientRole = UserRole.CUSTOMER.name,
                title = "Complaint ${status.label} (${complaint.bookingCode})",
                message = note.trim().ifEmpty { "Status updated by Admin." },
                relatedBookingCode = complaint.bookingCode,
                createdAt = System.currentTimeMillis()
            )
        )
        return ActionResult.Success("Complaint marked ${status.label}.")
    }

    suspend fun markNotificationsRead(role: UserRole) {
        dao.markAllReadForRole(role.name)
    }

    suspend fun addService(
        providerId: String,
        category: ServiceCategory,
        title: String,
        description: String,
        price: Int,
        durationMinutes: Int
    ): ActionResult {
        val id = "s_${UUID.randomUUID().toString().take(8)}"
        dao.insertService(
            ServiceEntity(
                id = id,
                providerId = providerId,
                category = category.name,
                title = title.trim(),
                description = description.trim(),
                fixedPrice = price.coerceAtLeast(15),
                durationMinutes = durationMinutes.coerceAtLeast(30),
                isAvailable = true
            )
        )
        return ActionResult.Success("New service \"$title\" published.")
    }
}
