package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*

private data class ArchLayerDetail(
    val id: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val color: Color
)

@Composable
fun SystemArchitectureDiagram() {
    var selectedId by remember { mutableStateOf("api") }
    val details = remember {
        mapOf(
            "ui" to ArchLayerDetail(
                "ui",
                "Presentation Layer (3 Role Interfaces)",
                "Customer • Service Provider • Admin",
                "Responsive role-based dashboards (React + Tailwind CSS on web; Jetpack Compose on Android). Validates inputs, shows loading/empty/error states, and routes requests securely via HTTPS.",
                BrandNavy
            ),
            "api" to ArchLayerDetail(
                "api",
                "API Gateway, JWT Auth & RBAC Middleware",
                "Express.js REST API + Role/Ownership Checks",
                "Verifies bcrypt password hashes on login, issues signed JWTs, enforces role-based access control (CUSTOMER / PROVIDER / ADMIN), and verifies resource ownership before every protected mutation.",
                BrandTeal
            ),
            "services" to ArchLayerDetail(
                "services",
                "Core Domain Services & Conflict Guard",
                "Booking Engine • Slot Lock • Notifications",
                "Runs atomic DB transactions when accepting bookings to prevent double-booking even on simultaneous requests. Enforces valid status transitions and triggers in-app notification logs.",
                InfoBlue
            ),
            "db" to ArchLayerDetail(
                "db",
                "Primary Relational Database",
                "PostgreSQL (Web) / Room SQLite (Android)",
                "Stores normalized entities with UNIQUE constraints on email, booking code, (provider_id, date, time_window), and review.booking_id. Guarantees ACID transactions.",
                SuccessGreen
            ),
            "notify" to ArchLayerDetail(
                "notify",
                "Notifications & Media Storage",
                "In-App Alerts • Optional File Storage (S3/Cloud)",
                "Delivers status history updates, approval alerts, and complaint resolutions. Optional object storage handles provider verification IDs and job completion photos.",
                RatingAmber
            )
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            "Tap any layer below to inspect responsibilities for Friday's review.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Layer 1: Role Interfaces
        ArchLayerBox(
            title = "CLIENT / FRONTEND INTERFACES",
            selected = selectedId == "ui",
            accent = BrandNavy,
            onClick = { selectedId = "ui" }
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                MiniArchNode("Customer", Icons.Rounded.Person, BrandNavy, Modifier.weight(1f))
                MiniArchNode("Provider", Icons.Rounded.Engineering, BrandNavy, Modifier.weight(1f))
                MiniArchNode("Admin", Icons.Rounded.AdminPanelSettings, BrandNavy, Modifier.weight(1f))
            }
        }

        FlowArrow(label = "HTTPS / JSON + Bearer JWT")

        // Layer 2: Backend API + Auth
        ArchLayerBox(
            title = "BACKEND API & SECURITY GATEWAY",
            selected = selectedId == "api",
            accent = BrandTeal,
            onClick = { selectedId = "api" }
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                MiniArchNode("REST APIs", Icons.Rounded.Api, BrandTealDark, Modifier.weight(1f))
                MiniArchNode("JWT Auth", Icons.Rounded.Key, BrandTealDark, Modifier.weight(1f))
                MiniArchNode("RBAC Checks", Icons.Rounded.Security, BrandTealDark, Modifier.weight(1f))
            }
        }

        FlowArrow(label = "Validated Requests + Ownership Guard")

        // Layer 3: Domain Services
        ArchLayerBox(
            title = "BUSINESS LOGIC & TRANSACTIONS",
            selected = selectedId == "services",
            accent = InfoBlue,
            onClick = { selectedId = "services" }
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                MiniArchNode("Discovery", Icons.Rounded.Search, InfoBlue, Modifier.weight(1f))
                MiniArchNode("Slot Lock", Icons.Rounded.Lock, InfoBlue, Modifier.weight(1f))
                MiniArchNode("Lifecycle", Icons.Rounded.SyncAlt, InfoBlue, Modifier.weight(1f))
            }
        }

        FlowArrow(label = "ACID Transactions & Events")

        // Layer 4: DB + Notifications/Storage side-by-side
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ArchLayerBox(
                title = "DATABASE",
                selected = selectedId == "db",
                accent = SuccessGreen,
                onClick = { selectedId = "db" },
                modifier = Modifier.weight(1.3f)
            ) {
                MiniArchNode("PostgreSQL / Room\n9 Tables • FK + UNIQUE", Icons.Rounded.Storage, SuccessGreen, Modifier.fillMaxWidth())
            }
            ArchLayerBox(
                title = "ASYNC / FILES",
                selected = selectedId == "notify",
                accent = RatingAmber,
                onClick = { selectedId = "notify" },
                modifier = Modifier.weight(1f)
            ) {
                MiniArchNode("Alerts &\nStorage", Icons.Rounded.NotificationsActive, RatingAmber, Modifier.fillMaxWidth())
            }
        }

        // Inspector card
        val active = details[selectedId] ?: details.getValue("api")
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = active.color.copy(alpha = 0.08f),
            border = BorderStroke(1.dp, active.color.copy(alpha = 0.4f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(active.title, style = MaterialTheme.typography.titleSmall, color = active.color)
                Text(active.subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(2.dp))
                Text(active.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
private fun ArchLayerBox(
    title: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) accent.copy(alpha = 0.06f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) accent else MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = accent
            )
            content()
        }
    }
}

@Composable
private fun MiniArchNode(
    label: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(tint.copy(alpha = 0.1f))
            .padding(horizontal = 6.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(18.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun FlowArrow(label: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.ArrowDownward, contentDescription = null, tint = BrandTeal, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.width(6.dp))
        Icon(Icons.Rounded.ArrowUpward, contentDescription = null, tint = BrandTeal, modifier = Modifier.size(16.dp))
    }
}

private data class ErEntitySpec(
    val name: String,
    val fields: List<Pair<String, String>>, // Badge (PK/FK/UQ) -> "col: type"
    val color: Color
)

@Composable
fun DatabaseErDiagram() {
    val entities = remember {
        listOf(
            ErEntitySpec(
                "users",
                listOf("PK" to "id: uuid", "UQ" to "email: varchar", "" to "password_hash: text", "" to "role: ENUM(CUST,PROV,ADMIN)", "" to "is_active: bool"),
                BrandNavy
            ),
            ErEntitySpec(
                "provider_profiles",
                listOf("PK" to "id: uuid", "FK" to "user_id → users.id (1:1)", "" to "business_name: varchar", "" to "service_area: varchar", "" to "approval_status: ENUM", "" to "rating_avg: decimal"),
                BrandTeal
            ),
            ErEntitySpec(
                "services",
                listOf("PK" to "id: uuid", "FK" to "provider_id → provider (1:N)", "" to "category: ENUM", "" to "title: varchar", "" to "fixed_price: int", "" to "duration_min: int"),
                InfoBlue
            ),
            ErEntitySpec(
                "availability_slots",
                listOf("PK" to "id: uuid", "FK" to "provider_id → provider (1:N)", "UQ" to "(provider,date,window)", "" to "is_booked: bool", "FK" to "booked_by_booking_id"),
                Color(0xFF7C3AED)
            ),
            ErEntitySpec(
                "bookings",
                listOf("PK" to "id: uuid", "UQ" to "code: varchar (SE-XXXX)", "FK" to "customer_id → users.id", "FK" to "provider_id → provider.id", "FK" to "service_id → services.id", "FK" to "slot_id → slots.id", "" to "status: ENUM(6 states)"),
                SuccessGreen
            ),
            ErEntitySpec(
                "booking_status_history",
                listOf("PK" to "id: bigint", "FK" to "booking_id → bookings (1:N)", "" to "from_status: ENUM", "" to "to_status: ENUM", "" to "changed_by_role: varchar", "" to "timestamp: timestamptz"),
                Color(0xFF0891B2)
            ),
            ErEntitySpec(
                "reviews",
                listOf("PK" to "id: uuid", "UQ" to "booking_id → bookings (1:1)", "FK" to "customer_id → users.id", "FK" to "provider_id → provider.id", "" to "rating: int (1..5)", "" to "comment: text"),
                RatingAmber
            ),
            ErEntitySpec(
                "notifications & complaints",
                listOf("PK" to "id: uuid", "FK" to "recipient_role / user_id", "FK" to "booking_code (nullable)", "" to "status: OPEN/REVIEW/RESOLVED", "" to "resolution_note: text"),
                DangerRed
            )
        )
    }

    val relationships = listOf(
        "users (1) ── (0..1) provider_profiles",
        "provider_profiles (1) ── (N) services",
        "provider_profiles (1) ── (N) availability_slots",
        "users/customer (1) ── (N) bookings",
        "availability_slots (1) ── (0..1 active) bookings",
        "bookings (1) ── (N) booking_status_history",
        "bookings (1) ── (0..1 UNIQUE) reviews",
        "bookings (1) ── (N) complaints / notifications"
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Relationship Summary Banner
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = BrandNavy,
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "ENTITY RELATIONSHIPS & CARDINALITIES",
                    style = MaterialTheme.typography.labelSmall,
                    color = BrandTealBright,
                    fontWeight = FontWeight.Bold
                )
                relationships.forEach { rel ->
                    Text(
                        text = "• $rel",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFE2E8F0)
                    )
                }
            }
        }

        // Entity Cards
        entities.forEach { entity ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, entity.color.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(entity.color)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.TableChart, null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Text(
                            entity.name,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        entity.fields.forEach { (badge, col) ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(34.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(
                                            when (badge) {
                                                "PK" -> RatingAmber.copy(alpha = 0.2f)
                                                "FK" -> InfoBlue.copy(alpha = 0.16f)
                                                "UQ" -> BrandTeal.copy(alpha = 0.18f)
                                                else -> Color.Transparent
                                            }
                                        )
                                        .padding(vertical = 1.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = badge,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = when (badge) {
                                            "PK" -> StatusRequestedFg
                                            "FK" -> InfoBlue
                                            "UQ" -> BrandTealDark
                                            else -> Color.Transparent
                                        }
                                    )
                                }
                                Text(col, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BookingWorkflowDiagram() {
    val happyPath = listOf(
        Triple("1. Search & Select", "Customer picks 1 service & fixed slot", BrandNavy),
        Triple("2. REQUESTED", "Booking created • Pay After Service", StatusRequestedFg),
        Triple("3. ACCEPTED", "Provider accepts → Atomic Slot Lock", StatusAcceptedFg),
        Triple("4. IN_PROGRESS", "Technician starts on-site work", StatusInProgressFg),
        Triple("5. COMPLETED", "Paid after service → 1 Review unlocked", SuccessGreen)
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        happyPath.forEachIndexed { idx, (title, desc, color) ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = color.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, color.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.titleSmall, color = color)
                        Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            if (idx < happyPath.lastIndex) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Rounded.ArrowDownward, null, tint = color, modifier = Modifier.size(18.dp))
                }
            }
        }

        // Branch exits
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                color = StatusRejectedBg,
                border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("REJECTED", style = MaterialTheme.typography.titleSmall, color = StatusRejectedFg)
                    Text(
                        "From REQUESTED only. Triggered by provider decline or auto conflict guard.",
                        style = MaterialTheme.typography.bodySmall,
                        color = StatusRejectedFg
                    )
                }
            }
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                color = StatusCancelledBg,
                border = BorderStroke(1.dp, StatusCancelledFg.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("CANCELLED", style = MaterialTheme.typography.titleSmall, color = StatusCancelledFg)
                    Text(
                        "From REQUESTED or ACCEPTED. Frees the locked slot automatically.",
                        style = MaterialTheme.typography.bodySmall,
                        color = StatusCancelledFg
                    )
                }
            }
        }

        // Concurrency Guard highlight
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = BrandNavy
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("SIMULTANEOUS ACCEPTANCE GUARD", style = MaterialTheme.typography.labelSmall, color = BrandTealBright)
                Text(
                    "Inside a DB transaction: check if slot already has an ACCEPTED/IN_PROGRESS booking → if free, lock slot (is_booked = true) → auto-reject competing REQUESTED bookings on the same slot → write status history & notify both customers.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFE2E8F0)
                )
            }
        }
    }
}
