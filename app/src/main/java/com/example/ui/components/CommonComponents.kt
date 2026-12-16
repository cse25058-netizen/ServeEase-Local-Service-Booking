package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

fun categoryIcon(category: String): ImageVector = when (category) {
    ServiceCategory.ELECTRICIAN.name -> Icons.Rounded.ElectricBolt
    ServiceCategory.PLUMBER.name -> Icons.Rounded.Plumbing
    ServiceCategory.CLEANER.name -> Icons.Rounded.CleaningServices
    ServiceCategory.APPLIANCE.name -> Icons.Rounded.HomeRepairService
    else -> Icons.Rounded.Build
}

fun categoryColor(category: String): Color = when (category) {
    ServiceCategory.ELECTRICIAN.name -> Color(0xFFD97706)
    ServiceCategory.PLUMBER.name -> Color(0xFF0284C7)
    ServiceCategory.CLEANER.name -> Color(0xFF0D9488)
    ServiceCategory.APPLIANCE.name -> Color(0xFF4F46E5)
    else -> BrandTeal
}

fun statusColors(status: String): Pair<Color, Color> = when (status) {
    BookingStatus.REQUESTED.name -> StatusRequestedBg to StatusRequestedFg
    BookingStatus.ACCEPTED.name -> StatusAcceptedBg to StatusAcceptedFg
    BookingStatus.IN_PROGRESS.name -> StatusInProgressBg to StatusInProgressFg
    BookingStatus.COMPLETED.name -> StatusCompletedBg to StatusCompletedFg
    BookingStatus.REJECTED.name -> StatusRejectedBg to StatusRejectedFg
    else -> StatusCancelledBg to StatusCancelledFg
}

fun complaintColors(status: String): Pair<Color, Color> = when (status) {
    ComplaintStatus.OPEN.name -> StatusRejectedBg to StatusRejectedFg
    ComplaintStatus.IN_REVIEW.name -> StatusRequestedBg to StatusRequestedFg
    else -> StatusCompletedBg to StatusCompletedFg
}

fun formatTimeAgo(timestamp: Long): String {
    val diff = (System.currentTimeMillis() - timestamp).coerceAtLeast(0)
    val mins = diff / 60_000
    val hours = mins / 60
    val days = hours / 24
    return when {
        mins < 1 -> "Just now"
        mins < 60 -> "${mins}m ago"
        hours < 24 -> "${hours}h ago"
        days < 7 -> "${days}d ago"
        else -> SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(timestamp))
    }
}

@Composable
fun StatusPill(
    label: String,
    bgColor: Color,
    fgColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = fgColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun RoleSwitcherBar(
    activeRole: UserRole,
    onSelectRole: (UserRole) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            UserRole.entries.forEach { role ->
                val selected = role == activeRole
                val icon = when (role) {
                    UserRole.CUSTOMER -> Icons.Rounded.Person
                    UserRole.PROVIDER -> Icons.Rounded.Engineering
                    UserRole.ADMIN -> Icons.Rounded.AdminPanelSettings
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) BrandNavy else Color.Transparent)
                        .clickable { onSelectRole(role) }
                        .testTag("role_switch_${role.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = "${role.label} role",
                            tint = if (selected) BrandTealBright else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = role.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun EmptyStateView(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(26.dp)
                )
            }
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun BookingStatusStepper(status: String, modifier: Modifier = Modifier) {
    val bookingStatus = runCatching { BookingStatus.valueOf(status) }.getOrDefault(BookingStatus.REQUESTED)
    if (bookingStatus == BookingStatus.REJECTED || bookingStatus == BookingStatus.CANCELLED) {
        val (bg, fg) = statusColors(status)
        Row(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(bg)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (bookingStatus == BookingStatus.REJECTED) Icons.Rounded.Block else Icons.Rounded.Cancel,
                contentDescription = bookingStatus.label,
                tint = fg,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = if (bookingStatus == BookingStatus.REJECTED)
                    "Booking closed — Rejected (slot conflict guard or provider declined)"
                else
                    "Booking closed — Cancelled (slot released if previously accepted)",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = fg
            )
        }
        return
    }

    val steps = listOf(
        BookingStatus.REQUESTED to "Requested",
        BookingStatus.ACCEPTED to "Accepted",
        BookingStatus.IN_PROGRESS to "In Progress",
        BookingStatus.COMPLETED to "Completed"
    )
    val activeIdx = steps.indexOfFirst { it.first == bookingStatus }.coerceAtLeast(0)

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { idx, (_, label) ->
            val reached = idx <= activeIdx
            val current = idx == activeIdx
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .background(
                                when {
                                    idx == 0 -> Color.Transparent
                                    idx <= activeIdx -> BrandTeal
                                    else -> MaterialTheme.colorScheme.outline
                                }
                            )
                    )
                    Box(
                        modifier = Modifier
                            .size(if (current) 18.dp else 14.dp)
                            .clip(CircleShape)
                            .background(if (reached) BrandTeal else MaterialTheme.colorScheme.surface)
                            .border(
                                width = 2.dp,
                                color = if (reached) BrandTeal else MaterialTheme.colorScheme.outline,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (idx < activeIdx || bookingStatus == BookingStatus.COMPLETED) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Done",
                                tint = Color.White,
                                modifier = Modifier.size(10.dp)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .background(
                                when {
                                    idx == steps.lastIndex -> Color.Transparent
                                    idx < activeIdx -> BrandTeal
                                    else -> MaterialTheme.colorScheme.outline
                                }
                            )
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (current) FontWeight.Bold else FontWeight.Normal,
                    color = if (reached) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}
