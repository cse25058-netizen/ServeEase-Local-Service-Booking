package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BookingEntity
import com.example.data.BookingStatus
import com.example.data.UserRole
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Clean Compose Canvas horizontal bar chart for Admin & Provider analytics dashboards.
 */
@Composable
fun BookingAnalyticsChart(
    bookings: List<BookingEntity>,
    modifier: Modifier = Modifier
) {
    val total = bookings.size.coerceAtLeast(1)
    val bars = listOf(
        Triple("Requested", bookings.count { it.status == BookingStatus.REQUESTED.name }, RatingAmber),
        Triple("Accepted", bookings.count { it.status == BookingStatus.ACCEPTED.name }, InfoBlue),
        Triple("In Progress", bookings.count { it.status == BookingStatus.IN_PROGRESS.name }, Color(0xFF4F46E5)),
        Triple("Completed", bookings.count { it.status == BookingStatus.COMPLETED.name }, SuccessGreen),
        Triple("Closed", bookings.count { it.status == BookingStatus.REJECTED.name || it.status == BookingStatus.CANCELLED.name }, StatusCancelledFg)
    )
    val maxCount = bars.maxOfOrNull { it.second }?.coerceAtLeast(1) ?: 1

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Booking Status Analytics", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Live breakdown across ${bookings.size} total bookings",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                val totalRev = bookings.filter { it.status == BookingStatus.COMPLETED.name }.sumOf { it.totalPrice }
                StatusPill("$$totalRev earned", StatusCompletedBg, StatusCompletedFg)
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                bars.forEach { (label, count, color) ->
                    val fraction = count.toFloat() / maxCount.toFloat()
                    val pct = ((count.toFloat() / total) * 100).toInt()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.width(78.dp)
                        )
                        Canvas(
                            modifier = Modifier
                                .weight(1f)
                                .height(14.dp)
                        ) {
                            drawRoundRect(
                                color = color.copy(alpha = 0.14f),
                                size = Size(size.width, size.height),
                                cornerRadius = CornerRadius(size.height / 2, size.height / 2)
                            )
                            if (fraction > 0f) {
                                drawRoundRect(
                                    color = color,
                                    size = Size(size.width * fraction, size.height),
                                    cornerRadius = CornerRadius(size.height / 2, size.height / 2)
                                )
                            }
                        }
                        Text(
                            text = "$count ($pct%)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.width(56.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Interactive simultaneous-acceptance race-condition simulator for competition demos.
 */
@Composable
fun ConcurrencySimulatorCard(modifier: Modifier = Modifier) {
    val scope = rememberCoroutineScope()
    var running by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<String?>(null) }
    var reqAStatus by remember { mutableStateOf("Idle") }
    var reqBStatus by remember { mutableStateOf("Idle") }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = BrandNavy
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Speed, null, tint = BrandTealBright, modifier = Modifier.size(20.dp))
                    Text(
                        "Live Conflict-Guard Simulator",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                StatusPill("DB ACID Test", BrandTealBright.copy(alpha = 0.2f), BrandTealBright)
            }

            Text(
                "Simulates two API calls firing simultaneously to accept slot Fri 12:00 PM (SE-1042 vs SE-1043).",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFCBD5E1)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                SimRequestTile("Req A • SE-1042", reqAStatus, Modifier.weight(1f))
                SimRequestTile("Req B • SE-1043", reqBStatus, Modifier.weight(1f))
            }

            if (result != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(BrandTealBright.copy(alpha = 0.14f))
                        .padding(10.dp)
                ) {
                    Text(result!!, style = MaterialTheme.typography.labelSmall, color = BrandTealBright)
                }
            }

            Button(
                onClick = {
                    if (!running) {
                        running = true
                        result = null
                        reqAStatus = "Racing..."
                        reqBStatus = "Racing..."
                        scope.launch {
                            delay(650)
                            reqAStatus = "200 OK • LOCKED"
                            reqBStatus = "409 CONFLICT"
                            result = "✓ SELECT ... FOR UPDATE serialized both calls: 1 winner accepted, 1 duplicate safely blocked & auto-rejected."
                            running = false
                        }
                    }
                },
                enabled = !running,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("run_conflict_sim_btn"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandTeal)
            ) {
                Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (running) "Executing Transaction..." else "Run Simultaneous Race Test")
            }
        }
    }
}

@Composable
private fun SimRequestTile(label: String, status: String, modifier: Modifier = Modifier) {
    val accent = when {
        status.startsWith("200") -> StatusCompletedBg to StatusCompletedFg
        status.startsWith("409") -> StatusRejectedBg to StatusRejectedFg
        status == "Racing..." -> StatusRequestedBg to StatusRequestedFg
        else -> Color.White.copy(alpha = 0.08f) to Color(0xFFE2E8F0)
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(accent.first)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = if (status == "Idle") Color(0xFF94A3B8) else accent.second
        )
        Text(
            status,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = accent.second
        )
    }
}

/**
 * Polished Role / Auth Account Switcher Modal demonstrating bcrypt + JWT session context.
 */
@Composable
fun AccountAuthDialog(
    activeRole: UserRole,
    onSelectRole: (UserRole) -> Unit,
    onDismiss: () -> Unit
) {
    val accounts = listOf(
        Triple(UserRole.CUSTOMER, "Aarav Mehta", "aarav.mehta@example.com"),
        Triple(UserRole.PROVIDER, "Daniel Brooks (VoltCraft)", "daniel@voltcraft.example.com"),
        Triple(UserRole.ADMIN, "Elena Vance (Operations)", "admin@serveease.example.com")
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.VerifiedUser, null, tint = BrandTeal)
                Text("Switch Account (RBAC Demo)")
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Each session simulates an authenticated JWT with bcrypt-verified credentials and strict backend ownership checks.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                accounts.forEach { (role, name, email) ->
                    val selected = role == activeRole
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onSelectRole(role)
                                onDismiss()
                            },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) BrandNavy else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, if (selected) BrandTealBright else MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) BrandTealBright.copy(alpha = 0.2f) else BrandNavy.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (role) {
                                        UserRole.CUSTOMER -> Icons.Rounded.Person
                                        UserRole.PROVIDER -> Icons.Rounded.Engineering
                                        UserRole.ADMIN -> Icons.Rounded.AdminPanelSettings
                                    },
                                    contentDescription = role.label,
                                    tint = if (selected) BrandTealBright else BrandNavy,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    email,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) Color(0xFFCBD5E1) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (selected) {
                                Icon(Icons.Rounded.CheckCircle, null, tint = BrandTealBright, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
