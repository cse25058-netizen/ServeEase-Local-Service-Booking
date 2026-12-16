package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
fun DashboardScreen(
    uiState: ServeEaseUiState,
    onSelectRole: (UserRole) -> Unit,
    onUpdateProviderApproval: (String, ApprovalStatus) -> Unit,
    onToggleUserActive: (String, Boolean) -> Unit,
    onToggleSlot: (AvailabilitySlotEntity) -> Unit,
    onAddService: (ServiceCategory, String, String, Int, Int) -> Unit,
    onResolveComplaint: (ComplaintEntity, ComplaintStatus, String) -> Unit,
    onMarkNotificationsRead: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddServiceDialog by remember { mutableStateOf(false) }
    var resolvingComplaint by remember { mutableStateOf<ComplaintEntity?>(null) }

    val roleNotifications = remember(uiState.notifications, uiState.activeRole) {
        uiState.notifications.filter {
            it.recipientRole == uiState.activeRole.name || it.recipientRole == "ALL"
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${uiState.activeRole.label} Dashboard",
                    style = MaterialTheme.typography.headlineMedium
                )
                RoleSwitcherBar(
                    activeRole = uiState.activeRole,
                    onSelectRole = onSelectRole
                )
            }
        }

        when (uiState.activeRole) {
            UserRole.CUSTOMER -> {
                val myBookings = uiState.bookings.filter { it.customerId == "u_cust_1" }
                val completed = myBookings.count { it.status == BookingStatus.COMPLETED.name }
                val active = myBookings.count { it.status in listOf(BookingStatus.REQUESTED.name, BookingStatus.ACCEPTED.name, BookingStatus.IN_PROGRESS.name) }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MetricCard("Active Requests", "$active", Icons.Rounded.PendingActions, InfoBlue, Modifier.weight(1f))
                        MetricCard("Completed", "$completed", Icons.Rounded.TaskAlt, SuccessGreen, Modifier.weight(1f))
                        MetricCard("Reviews Left", "${uiState.reviews.count { it.customerId == "u_cust_1" }}", Icons.Rounded.Star, RatingAmber, Modifier.weight(1f))
                    }
                }
            }

            UserRole.PROVIDER -> {
                val myProvider = uiState.providers.find { it.id == "p_1" }
                val myServices = uiState.services.filter { it.providerId == "p_1" }
                val mySlots = uiState.slots.filter { it.providerId == "p_1" }
                val pendingReq = uiState.bookings.count { it.providerId == "p_1" && it.status == BookingStatus.REQUESTED.name }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MetricCard("Pending", "$pendingReq", Icons.Rounded.NotificationsActive, RatingAmber, Modifier.weight(1f))
                        MetricCard("Jobs Done", "${myProvider?.completedJobs ?: 0}", Icons.Rounded.DoneAll, SuccessGreen, Modifier.weight(1f))
                        MetricCard("Rating", "${myProvider?.ratingAvg ?: 0.0}★", Icons.Rounded.Star, BrandTeal, Modifier.weight(1f))
                    }
                }

                item {
                    BookingAnalyticsChart(bookings = uiState.bookings.filter { it.providerId == "p_1" })
                }

                // My Services Management
                item {
                    SectionHeader(
                        title = "My Services & Pricing",
                        subtitle = "VoltCraft Electrical",
                        actionLabel = "+ Add Service",
                        onAction = { showAddServiceDialog = true }
                    )
                }

                items(myServices, key = { it.id }) { svc ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(svc.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${svc.durationMinutes} min • ${svc.category}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                "$${svc.fixedPrice}",
                                style = MaterialTheme.typography.titleLarge,
                                color = BrandTeal
                            )
                        }
                    }
                }

                // Fixed Slot Management
                item {
                    SectionHeader(
                        title = "Time Slot Availability",
                        subtitle = "Tap open slots to block/unblock • Locked slots are protected"
                    )
                }

                items(mySlots, key = { it.id }) { slot ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(slot.dateLabel, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    slot.timeWindow,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (slot.bookedByBookingId != null) {
                                StatusPill("Locked by Job", StatusAcceptedBg, StatusAcceptedFg)
                            } else {
                                FilterChip(
                                    selected = !slot.isBooked,
                                    onClick = { onToggleSlot(slot) },
                                    label = { Text(if (slot.isBooked) "Blocked" else "Open") },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                    }
                }
            }

            UserRole.ADMIN -> {
                val pendingProviders = uiState.providers.filter { it.approvalStatus == ApprovalStatus.PENDING.name }
                val openComplaints = uiState.complaints.count { it.status != ComplaintStatus.RESOLVED.name }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MetricCard("Users", "${uiState.users.size}", Icons.Rounded.Group, InfoBlue, Modifier.weight(1f))
                        MetricCard("Approvals", "${pendingProviders.size}", Icons.Rounded.VerifiedUser, RatingAmber, Modifier.weight(1f))
                        MetricCard("Complaints", "$openComplaints", Icons.Rounded.ReportProblem, DangerRed, Modifier.weight(1f))
                    }
                }

                item {
                    BookingAnalyticsChart(bookings = uiState.bookings)
                }

                // Provider Approvals Queue
                item {
                    SectionHeader(
                        title = "Provider Approvals",
                        subtitle = "Approve or suspend local service providers"
                    )
                }

                items(uiState.providers, key = { it.id }) { provider ->
                    val statusColor = when (provider.approvalStatus) {
                        ApprovalStatus.APPROVED.name -> StatusCompletedBg to StatusCompletedFg
                        ApprovalStatus.PENDING.name -> StatusRequestedBg to StatusRequestedFg
                        else -> StatusRejectedBg to StatusRejectedFg
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(provider.businessName, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${provider.ownerName} • ${provider.category} • ${provider.serviceArea}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                StatusPill(provider.approvalStatus, statusColor.first, statusColor.second)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (provider.approvalStatus != ApprovalStatus.APPROVED.name) {
                                    Button(
                                        onClick = { onUpdateProviderApproval(provider.id, ApprovalStatus.APPROVED) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("approve_provider_${provider.id}"),
                                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                        shape = RoundedCornerShape(10.dp)
                                    ) { Text("Approve") }
                                }
                                if (provider.approvalStatus != ApprovalStatus.SUSPENDED.name) {
                                    OutlinedButton(
                                        onClick = { onUpdateProviderApproval(provider.id, ApprovalStatus.SUSPENDED) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.5f))
                                    ) { Text("Suspend", color = DangerRed) }
                                }
                            }
                        }
                    }
                }

                // Complaint Resolution Center
                item {
                    SectionHeader(
                        title = "Customer Complaints",
                        subtitle = "Track and resolve escalations"
                    )
                }

                items(uiState.complaints, key = { it.id }) { complaint ->
                    val (cBg, cFg) = complaintColors(complaint.status)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "${complaint.bookingCode} • ${complaint.subject}",
                                    style = MaterialTheme.typography.titleSmall,
                                    modifier = Modifier.weight(1f)
                                )
                                StatusPill(complaint.status, cBg, cFg)
                            }
                            Text(
                                "${complaint.customerName} vs ${complaint.providerName}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                complaint.description,
                                style = MaterialTheme.typography.bodySmall
                            )
                            if (complaint.resolutionNote.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(StatusCompletedBg)
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        "Resolution: ${complaint.resolutionNote}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = StatusCompletedFg
                                    )
                                }
                            } else {
                                Button(
                                    onClick = { resolvingComplaint = complaint },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandNavy),
                                    shape = RoundedCornerShape(10.dp)
                                ) { Text("Resolve Complaint") }
                            }
                        }
                    }
                }

                // Service Categories Overview
                item {
                    SectionHeader(
                        title = "Service Categories (${ServiceCategory.entries.size})",
                        subtitle = "Active marketplace categories"
                    )
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ServiceCategory.entries.forEach { cat ->
                            val count = uiState.services.count { it.category == cat.name }
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(categoryIcon(cat.name), cat.label, tint = categoryColor(cat.name), modifier = Modifier.size(18.dp))
                                    Text(cat.shortLabel, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, maxLines = 1)
                                    Text("$count svc", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }

                // User Management Directory
                item {
                    SectionHeader(
                        title = "User Management (${uiState.users.size})",
                        subtitle = "Suspend or reactivate platform accounts"
                    )
                }
                items(uiState.users, key = { it.id }) { user ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(user.name, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${user.role} • ${user.email}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (user.role != UserRole.ADMIN.name) {
                                FilterChip(
                                    selected = user.isActive,
                                    onClick = { onToggleUserActive(user.id, !user.isActive) },
                                    label = { Text(if (user.isActive) "Active" else "Suspended") },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            } else {
                                StatusPill("ADMIN", BrandTealSoft, BrandTealDark)
                            }
                        }
                    }
                }
            }
        }

        // In-App Notifications Section (all roles)
        item {
            SectionHeader(
                title = "Notifications (${roleNotifications.size})",
                subtitle = "Real-time booking & system updates",
                actionLabel = if (roleNotifications.any { !it.isRead }) "Mark all read" else null,
                onAction = onMarkNotificationsRead
            )
        }

        if (roleNotifications.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Rounded.NotificationsNone,
                    title = "All caught up",
                    message = "No notifications for the ${uiState.activeRole.label} role."
                )
            }
        } else {
            items(roleNotifications, key = { it.id }) { notif ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (notif.isRead) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (notif.isRead) MaterialTheme.colorScheme.surfaceVariant else BrandTeal),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.Notifications,
                                contentDescription = null,
                                tint = if (notif.isRead) MaterialTheme.colorScheme.onSurfaceVariant else Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    notif.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = if (notif.isRead) FontWeight.Medium else FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    formatTimeAgo(notif.createdAt),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                notif.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }

    if (showAddServiceDialog) {
        AddServiceDialog(
            onDismiss = { showAddServiceDialog = false },
            onAdd = { cat, title, desc, price, duration ->
                onAddService(cat, title, desc, price, duration)
                showAddServiceDialog = false
            }
        )
    }

    resolvingComplaint?.let { comp ->
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { resolvingComplaint = null },
            title = { Text("Resolve ${comp.bookingCode}") },
            text = {
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Resolution note") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResolveComplaint(
                            comp,
                            ComplaintStatus.RESOLVED,
                            note.ifBlank { "Reviewed and closed by Admin team." }
                        )
                        resolvingComplaint = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                ) { Text("Mark Resolved") }
            },
            dismissButton = {
                TextButton(onClick = { resolvingComplaint = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun AddServiceDialog(
    onDismiss: () -> Unit,
    onAdd: (ServiceCategory, String, String, Int, Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("85") }
    var durationText by remember { mutableStateOf("60") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Publish New Service") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Service Title *") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    maxLines = 2
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it.filter(Char::isDigit) },
                        label = { Text("Price ($)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = durationText,
                        onValueChange = { durationText = it.filter(Char::isDigit) },
                        label = { Text("Mins") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onAdd(
                            ServiceCategory.ELECTRICIAN,
                            title,
                            description.ifBlank { "Professional residential service." },
                            priceText.toIntOrNull() ?: 80,
                            durationText.toIntOrNull() ?: 60
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrandTeal)
            ) { Text("Publish") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
