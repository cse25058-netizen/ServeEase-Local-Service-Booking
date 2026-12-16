package com.example.data

enum class UserRole(val label: String) {
    CUSTOMER("Customer"),
    PROVIDER("Provider"),
    ADMIN("Admin")
}

enum class ServiceCategory(val label: String, val shortLabel: String) {
    ELECTRICIAN("Electrician", "Electric"),
    PLUMBER("Plumber", "Plumbing"),
    CLEANER("Home Cleaner", "Cleaning"),
    APPLIANCE("Appliance Repair", "Appliance")
}

enum class ApprovalStatus(val label: String) {
    PENDING("Pending"),
    APPROVED("Approved"),
    SUSPENDED("Suspended")
}

enum class BookingStatus(val label: String) {
    REQUESTED("Requested"),
    ACCEPTED("Accepted"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed"),
    REJECTED("Rejected"),
    CANCELLED("Cancelled");

    fun allowedNextStatuses(actor: UserRole): List<BookingStatus> {
        return when (this) {
            REQUESTED -> when (actor) {
                UserRole.PROVIDER -> listOf(ACCEPTED, REJECTED)
                UserRole.CUSTOMER -> listOf(CANCELLED)
                UserRole.ADMIN -> listOf(ACCEPTED, REJECTED, CANCELLED)
            }
            ACCEPTED -> when (actor) {
                UserRole.PROVIDER -> listOf(IN_PROGRESS, CANCELLED)
                UserRole.CUSTOMER -> listOf(CANCELLED)
                UserRole.ADMIN -> listOf(IN_PROGRESS, CANCELLED)
            }
            IN_PROGRESS -> when (actor) {
                UserRole.PROVIDER, UserRole.ADMIN -> listOf(COMPLETED)
                UserRole.CUSTOMER -> emptyList()
            }
            COMPLETED, REJECTED, CANCELLED -> emptyList()
        }
    }

    val isTerminal: Boolean
        get() = this == COMPLETED || this == REJECTED || this == CANCELLED
}

enum class ComplaintStatus(val label: String) {
    OPEN("Open"),
    IN_REVIEW("In Review"),
    RESOLVED("Resolved")
}

enum class AppTab(val label: String) {
    EXPLORE("Explore"),
    BOOKINGS("Bookings"),
    DASHBOARD("Dashboard"),
    BLUEPRINT("Report")
}

data class ServiceWithProvider(
    val service: ServiceEntity,
    val provider: ProviderProfileEntity,
    val availableSlotCount: Int
)

sealed interface ActionResult {
    data class Success(val message: String) : ActionResult
    data class Conflict(val message: String) : ActionResult
    data class Error(val message: String) : ActionResult
}
