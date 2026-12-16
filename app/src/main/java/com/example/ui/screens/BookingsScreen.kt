package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.ServeEaseUiState
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun BookingsScreen(
    uiState: ServeEaseUiState,
    onSelectRole: (UserRole) -> Unit,
    onUpdateStatus: (String, BookingStatus, String) -> Unit,
    onSubmitReview: (BookingEntity, Int, String) -> Unit,
    onSubmitComplaint: (BookingEntity, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var statusFilter by remember { mutableStateOf("ALL") }
    var reviewTarget by remember { mutableStateOf<BookingEntity?>(null) }
    var complaintTarget by remember { mutableStateOf<BookingEntity?>(null) }

    val roleBookings = remember(uiState.bookings, uiState.activeRole) {
        when (uiState.activeRole) {
            UserRole.CUSTOMER -> uiState.bookings.filter { it.customerId == "u_cust_1" }
            UserRole.PROVIDER -> uiState.bookings.filter { it.providerId == "p_1" }
            UserRole.ADMIN -> uiState.bookings
        }
    }

    val filteredBookings = remember(roleBookings, statusFilter) {
        when (statusFilter) {
            "REQUESTED" -> roleBookings.filter { it.status == BookingStatus.REQUESTED.name }
            "ACTIVE" -> roleBookings.filter { it.status in listOf(BookingStatus.ACCEPTED.name, BookingStatus.IN_PROGRESS.name) }
            "COMPLETED" -> roleBookings.filter { it.status == BookingStatus.COMPLETED.name }
            "CLOSED" -> roleBookings.filter { it.status in listOf(BookingStatus.REJECTED.name, BookingStatus.CANCELLED.name) }
            else -> roleBookings
        }
    }

    // Detect competing REQUESTED bookings sharing the same slotId
    val competingSlots = remember(uiState.bookings) {
        uiState.bookings
            .filter { it.status == BookingStatus.REQUESTED.name }
            .groupBy { it.slotId }
            .filter { it.value.size > 1 }
            .keys
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Bookings & Lifecycle",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Switch roles to test Customer tracking, Provider conflict-safe acceptance, and Admin oversight.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                RoleSwitcherBar(
                    activeRole = uiState.activeRole,
                    onSelectRole = onSelectRole
                )
            }
        }

        if (competingSlots.isNotEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = StatusRequestedBg,
                    border = BorderStroke(1.dp, RatingAmber.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Rounded.WarningAmber,
                            contentDescription = "Conflict guard active",
                            tint = StatusRequestedFg,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Conflict Guard Ready (Demo)",
                                style = MaterialTheme.typography.titleSmall,
                                color = StatusRequestedFg
                            )
                            Text(
                                text = if (uiState.activeRole == UserRole.PROVIDER)
                                    "Two requests compete for Fri 12:00 PM. Accepting one atomically locks the slot and auto-rejects the other."
                                else
                                    "Switch to Provider role to test simultaneous slot acceptance protection on SE-1042 / SE-1043.",
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusRequestedFg
                            )
                        }
                    }
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val filters = listOf(
                    "ALL" to "All (${roleBookings.size})",
                    "REQUESTED" to "Requested",
                    "ACTIVE" to "Active",
                    "COMPLETED" to "Completed",
                    "CLOSED" to "Closed"
                )
                items(filters) { (key, label) ->
                    FilterChip(
                        selected = statusFilter == key,
                        onClick = { statusFilter = key },
                        label = { Text(label) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("booking_filter_${key.lowercase()}")
                    )
                }
            }
        }

        if (filteredBookings.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Rounded.EventBusy,
                    title = "No bookings here",
                    message = "No ${uiState.activeRole.label.lowercase()} bookings match this filter right now."
                )
            }
        } else {
            items(filteredBookings, key = { it.id }) { booking ->
                val history = uiState.statusHistory.filter { it.bookingId == booking.id }
                val hasReview = booking.id in uiState.reviewedBookingIds
                val isCompeting = booking.status == BookingStatus.REQUESTED.name && booking.slotId in competingSlots
                BookingLifecycleCard(
                    booking = booking,
                    activeRole = uiState.activeRole,
                    history = history,
                    hasReview = hasReview,
                    isCompetingSlot = isCompeting,
                    onUpdateStatus = { next -> onUpdateStatus(booking.id, next, "") },
                    onReviewClick = { reviewTarget = booking },
                    onComplaintClick = { complaintTarget = booking }
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }

    reviewTarget?.let { target ->
        ReviewDialog(
            booking = target,
            onDismiss = { reviewTarget = null },
            onSubmit = { rating, comment ->
                onSubmitReview(target, rating, comment)
                reviewTarget = null
            }
        )
    }

    complaintTarget?.let { target ->
        ComplaintDialog(
            booking = target,
            onDismiss = { complaintTarget = null },
            onSubmit = { subject, desc ->
                onSubmitComplaint(target, subject, desc)
                complaintTarget = null
            }
        )
    }
}

@Composable
private fun BookingLifecycleCard(
    booking: BookingEntity,
    activeRole: UserRole,
    history: List<BookingStatusHistoryEntity>,
    hasReview: Boolean,
    isCompetingSlot: Boolean,
    onUpdateStatus: (BookingStatus) -> Unit,
    onReviewClick: () -> Unit,
    onComplaintClick: () -> Unit
) {
    var showHistory by remember { mutableStateOf(false) }
    val statusEnum = runCatching { BookingStatus.valueOf(booking.status) }.getOrDefault(BookingStatus.REQUESTED)
    val (bg, fg) = statusColors(booking.status)
    val allowedNext = statusEnum.allowedNextStatuses(activeRole)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("booking_card_${booking.code}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isCompetingSlot) 1.5.dp else 1.dp,
            color = if (isCompetingSlot) RatingAmber else MaterialTheme.colorScheme.outline
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top bar: Code + Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = booking.code,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (isCompetingSlot) {
                        StatusPill("Competing Slot", StatusRequestedBg, StatusRequestedFg)
                    }
                }
                StatusPill(statusEnum.label, bg, fg)
            }

            // Title & meta
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(booking.serviceTitle, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${booking.providerName} • Customer: ${booking.customerName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Slot & Price row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Schedule, null, modifier = Modifier.size(16.dp), tint = BrandTeal)
                    Text(
                        text = "${booking.dateLabel} • ${booking.timeWindow}",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Text(
                    text = "$${booking.totalPrice}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Text(
                text = "Address: ${booking.address}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Lifecycle Stepper
            BookingStatusStepper(status = booking.status)

            // Action Buttons (role-enforced)
            if (allowedNext.isNotEmpty() || (activeRole == UserRole.CUSTOMER && statusEnum == BookingStatus.COMPLETED)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    allowedNext.forEach { next ->
                        val isPositive = next == BookingStatus.ACCEPTED || next == BookingStatus.IN_PROGRESS || next == BookingStatus.COMPLETED
                        if (isPositive) {
                            Button(
                                onClick = { onUpdateStatus(next) },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("action_${booking.code}_${next.name.lowercase()}"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BrandTeal)
                            ) {
                                Text(
                                    when (next) {
                                        BookingStatus.ACCEPTED -> "Accept"
                                        BookingStatus.IN_PROGRESS -> "Start Job"
                                        BookingStatus.COMPLETED -> "Complete"
                                        else -> next.label
                                    }
                                )
                            }
                        } else {
                            OutlinedButton(
                                onClick = { onUpdateStatus(next) },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("action_${booking.code}_${next.name.lowercase()}"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    if (next == BookingStatus.REJECTED) "Reject" else "Cancel",
                                    color = DangerRed
                                )
                            }
                        }
                    }

                    if (activeRole == UserRole.CUSTOMER && statusEnum == BookingStatus.COMPLETED && !hasReview) {
                        Button(
                            onClick = onReviewClick,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("review_btn_${booking.code}"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandNavy)
                        ) {
                            Icon(Icons.Rounded.Star, null, modifier = Modifier.size(16.dp), tint = RatingAmber)
                            Spacer(Modifier.width(6.dp))
                            Text("Leave Review")
                        }
                    } else if (activeRole == UserRole.CUSTOMER && statusEnum == BookingStatus.COMPLETED && hasReview) {
                        StatusPill("Reviewed ✓", StatusCompletedBg, StatusCompletedFg)
                    }
                }
            }

            // Footer: History toggle + Complaint link
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showHistory = !showHistory }
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (showHistory) Icons.Rounded.ExpandLess else Icons.Rounded.History,
                        contentDescription = "Toggle history",
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (showHistory) "Hide History" else "Status History (${history.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (activeRole == UserRole.CUSTOMER) {
                    TextButton(onClick = onComplaintClick) {
                        Text("Report Issue", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            AnimatedVisibility(visible = showHistory) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (history.isEmpty()) {
                        Text("No status logs recorded yet.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        history.forEach { log ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${log.fromStatus} → ${log.toStatus}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${log.changedByRole}: ${log.note}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = formatTimeAgo(log.timestamp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewDialog(
    booking: BookingEntity,
    onDismiss: () -> Unit,
    onSubmit: (Int, String) -> Unit
) {
    var rating by remember { mutableIntStateOf(5) }
    var comment by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rate ${booking.providerName}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "One verified review is allowed per completed booking (${booking.code}).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    (1..5).forEach { star ->
                        IconButton(onClick = { rating = star }) {
                            Icon(
                                imageVector = if (star <= rating) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                contentDescription = "$star stars",
                                tint = RatingAmber,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("Share your experience") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(rating, comment.ifBlank { "Great service!" }) },
                colors = ButtonDefaults.buttonColors(containerColor = BrandTeal)
            ) {
                Text("Submit Review")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun ComplaintDialog(
    booking: BookingEntity,
    onDismiss: () -> Unit,
    onSubmit: (String, String) -> Unit
) {
    var subject by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Report Issue (${booking.code})") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = subject,
                    onValueChange = {
                        subject = it
                        error = false
                    },
                    label = { Text("Issue subject *") },
                    isError = error,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Details for Admin team") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (subject.isBlank()) error = true
                    else onSubmit(subject, description.ifBlank { "Customer requested Admin follow-up." })
                },
                colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
            ) {
                Text("Submit Complaint")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
