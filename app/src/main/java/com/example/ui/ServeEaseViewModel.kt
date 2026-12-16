package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ServeEaseUiState(
    val activeRole: UserRole = UserRole.CUSTOMER,
    val activeTab: AppTab = AppTab.EXPLORE,
    val searchQuery: String = "",
    val selectedCategory: ServiceCategory? = null,
    val users: List<UserEntity> = emptyList(),
    val providers: List<ProviderProfileEntity> = emptyList(),
    val services: List<ServiceEntity> = emptyList(),
    val slots: List<AvailabilitySlotEntity> = emptyList(),
    val bookings: List<BookingEntity> = emptyList(),
    val statusHistory: List<BookingStatusHistoryEntity> = emptyList(),
    val reviews: List<ReviewEntity> = emptyList(),
    val notifications: List<NotificationEntity> = emptyList(),
    val complaints: List<ComplaintEntity> = emptyList(),
    val selectedServiceDetail: ServiceWithProvider? = null,
    val snackbarMessage: String? = null,
    val snackbarIsError: Boolean = false
) {
    val approvedListings: List<ServiceWithProvider>
        get() {
            val approvedProviders = providers
                .filter { it.approvalStatus == ApprovalStatus.APPROVED.name }
                .associateBy { it.id }
            return services.mapNotNull { service ->
                val provider = approvedProviders[service.providerId] ?: return@mapNotNull null
                val openSlots = slots.count { it.providerId == provider.id && !it.isBooked }
                ServiceWithProvider(service, provider, openSlots)
            }.filter { item ->
                val matchesCat = selectedCategory == null || item.service.category == selectedCategory.name
                val q = searchQuery.trim().lowercase()
                val matchesQuery = q.isEmpty() ||
                    item.service.title.lowercase().contains(q) ||
                    item.provider.businessName.lowercase().contains(q) ||
                    item.provider.serviceArea.lowercase().contains(q) ||
                    item.service.category.lowercase().contains(q)
                matchesCat && matchesQuery
            }
        }

    val unreadCountForActiveRole: Int
        get() = notifications.count {
            !it.isRead && (it.recipientRole == activeRole.name || it.recipientRole == "ALL")
        }

    val reviewedBookingIds: Set<String>
        get() = reviews.map { it.bookingId }.toSet()
}

class ServeEaseViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ServeEaseRepository(ServeEaseDatabase.getInstance(application))

    private val _activeRole = MutableStateFlow(UserRole.CUSTOMER)
    private val _activeTab = MutableStateFlow(AppTab.EXPLORE)
    private val _searchQuery = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow<ServiceCategory?>(null)
    private val _selectedServiceDetail = MutableStateFlow<ServiceWithProvider?>(null)
    private val _snackbar = MutableStateFlow<Pair<String, Boolean>?>(null)

    private val dbFlow = combine(
        repository.users,
        repository.providers,
        repository.services,
        repository.slots,
        repository.bookings
    ) { users, providers, services, slots, bookings ->
        Tuple5(users, providers, services, slots, bookings)
    }

    private val secondaryDbFlow = combine(
        repository.statusHistory,
        repository.reviews,
        repository.notifications,
        repository.complaints
    ) { history, reviews, notifications, complaints ->
        Tuple4(history, reviews, notifications, complaints)
    }

    val uiState: StateFlow<ServeEaseUiState> = combine(
        dbFlow,
        secondaryDbFlow,
        combine(_activeRole, _activeTab, _searchQuery, _selectedCategory) { r, t, q, c -> Tuple4(r, t, q, c) },
        _selectedServiceDetail,
        _snackbar
    ) { db1, db2, nav, detail, snack ->
        ServeEaseUiState(
            activeRole = nav.a,
            activeTab = nav.b,
            searchQuery = nav.c,
            selectedCategory = nav.d,
            users = db1.a,
            providers = db1.b,
            services = db1.c,
            slots = db1.d,
            bookings = db1.e,
            statusHistory = db2.a,
            reviews = db2.b,
            notifications = db2.c,
            complaints = db2.d,
            selectedServiceDetail = detail,
            snackbarMessage = snack?.first,
            snackbarIsError = snack?.second ?: false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ServeEaseUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun selectRole(role: UserRole) {
        _activeRole.value = role
    }

    fun selectTab(tab: AppTab) {
        _activeTab.value = tab
    }

    fun updateSearch(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: ServiceCategory?) {
        _selectedCategory.value = category
    }

    fun openServiceDetail(item: ServiceWithProvider?) {
        _selectedServiceDetail.value = item
    }

    fun clearSnackbar() {
        _snackbar.value = null
    }

    private fun handleResult(result: ActionResult) {
        _snackbar.value = when (result) {
            is ActionResult.Success -> result.message to false
            is ActionResult.Conflict -> result.message to true
            is ActionResult.Error -> result.message to true
        }
    }

    fun createBooking(
        service: ServiceEntity,
        provider: ProviderProfileEntity,
        slot: AvailabilitySlotEntity,
        address: String,
        notes: String
    ) {
        viewModelScope.launch {
            val result = repository.createBooking(service, provider, slot, address, notes)
            handleResult(result)
            if (result is ActionResult.Success) {
                _selectedServiceDetail.value = null
                _activeTab.value = AppTab.BOOKINGS
            }
        }
    }

    fun updateBookingStatus(bookingId: String, nextStatus: BookingStatus, note: String = "") {
        viewModelScope.launch {
            handleResult(
                repository.transitionBookingStatus(bookingId, nextStatus, _activeRole.value, note)
            )
        }
    }

    fun submitReview(booking: BookingEntity, rating: Int, comment: String) {
        viewModelScope.launch {
            handleResult(repository.submitReview(booking, rating, comment))
        }
    }

    fun updateProviderApproval(providerId: String, status: ApprovalStatus) {
        viewModelScope.launch {
            handleResult(repository.updateProviderApproval(providerId, status))
        }
    }

    fun toggleUserActive(userId: String, isActive: Boolean) {
        viewModelScope.launch {
            handleResult(repository.toggleUserActive(userId, isActive))
        }
    }

    fun updateService(serviceId: String, price: Int, isAvailable: Boolean) {
        viewModelScope.launch {
            handleResult(repository.updateService(serviceId, price, isAvailable))
        }
    }

    fun addService(category: ServiceCategory, title: String, description: String, price: Int, duration: Int) {
        viewModelScope.launch {
            handleResult(repository.addService("p_1", category, title, description, price, duration))
        }
    }

    fun toggleSlot(slot: AvailabilitySlotEntity) {
        viewModelScope.launch {
            handleResult(repository.toggleSlotAvailability(slot))
        }
    }

    fun submitComplaint(booking: BookingEntity, subject: String, description: String) {
        viewModelScope.launch {
            handleResult(repository.submitComplaint(booking, subject, description))
        }
    }

    fun resolveComplaint(complaint: ComplaintEntity, status: ComplaintStatus, note: String) {
        viewModelScope.launch {
            handleResult(repository.resolveComplaint(complaint, status, note))
        }
    }

    fun markNotificationsRead() {
        viewModelScope.launch {
            repository.markNotificationsRead(_activeRole.value)
        }
    }

    private data class Tuple4<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
    private data class Tuple5<A, B, C, D, E>(val a: A, val b: B, val c: C, val d: D, val e: E)
}
