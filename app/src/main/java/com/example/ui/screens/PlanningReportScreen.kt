package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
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
import com.example.ui.components.StatusPill
import com.example.ui.theme.*

@Composable
fun PlanningReportScreen(modifier: Modifier = Modifier) {
    val sections = remember {
        listOf(
            "01 Objective",
            "02 Approach",
            "03 Tech Stack",
            "04 Architecture",
            "05 ER Diagram",
            "06 User Roles",
            "07 Workflow",
            "08 Plan & Tests"
        )
    }
    var selectedSection by remember { mutableIntStateOf(0) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Report Header Banner
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = BrandNavy
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        "DEVNEST.CODE • PROJECT PLANNING REPORT",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrandTealBright
                    )
                    Text(
                        "ServeEase Blueprint",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Text(
                        "Complete 8-section review deck with labelled System Architecture Diagram, Database ER Diagram, Booking State Machine, APIs & Testing Matrix.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFCBD5E1)
                    )
                }
            }
        }

        // Section Selector Pills
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(sections) { idx, label ->
                    FilterChip(
                        selected = selectedSection == idx,
                        onClick = { selectedSection = idx },
                        label = { Text(label) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("report_section_$idx")
                    )
                }
            }
        }

        // Content for selected section
        item {
            when (selectedSection) {
                0 -> Section01Objective()
                1 -> Section02Approach()
                2 -> Section03TechStack()
                3 -> ReportCard("04 / Labelled System Architecture Diagram", "Shows all 3 UIs, Backend APIs, JWT/RBAC, Database, Notifications & Storage") {
                    SystemArchitectureDiagram()
                }
                4 -> ReportCard("05 / Database ER Diagram & Relationships", "Core entities, PK/FK/UNIQUE constraints, and cardinalities") {
                    DatabaseErDiagram()
                }
                5 -> Section06UserRoles()
                6 -> ReportCard("07 / Booking Workflow & Lifecycle Diagram", "Fixed-slot booking process, 6 valid statuses & simultaneous conflict guard") {
                    BookingWorkflowDiagram()
                }
                7 -> Section08PlanAndTesting()
            }
        }

        // Prev / Next navigation row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(
                    onClick = { if (selectedSection > 0) selectedSection-- },
                    enabled = selectedSection > 0,
                    modifier = Modifier.heightIn(min = 48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Previous")
                }
                Button(
                    onClick = { if (selectedSection < sections.lastIndex) selectedSection++ },
                    enabled = selectedSection < sections.lastIndex,
                    modifier = Modifier.heightIn(min = 48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandTeal)
                ) {
                    Text(if (selectedSection < sections.lastIndex) "Next Section" else "Done")
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun ReportCard(
    title: String,
    subtitle: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            content()
        }
    }
}

@Composable
private fun InfoRowItem(label: String, body: String, accent: Color = BrandTeal) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 5.dp)
                    .size(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(accent)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(label, style = MaterialTheme.typography.titleSmall)
                Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun Section01Objective() {
    ReportCard(
        "01 / Project Objective & Problem Statement",
        "Why ServeEase exists and who it serves"
    ) {
        InfoRowItem(
            "The Problem",
            "Local home service booking (electricians, plumbers, cleaners, appliance repair) relies on fragmented phone calls, unclear pricing, double-booked schedules, and zero status tracking."
        )
        InfoRowItem(
            "Project Objective",
            "Connect customers and verified service providers through one role-based platform with transparent fixed pricing, conflict-safe appointment slots, lifecycle tracking, and verified post-service reviews."
        )
        InfoRowItem(
            "Target Users",
            "1) Homeowners/renters needing fast reliable repairs, 2) Skilled local technicians managing daily slots, and 3) Operations admins vetting providers and resolving complaints."
        )
    }
}

@Composable
private fun Section02Approach() {
    ReportCard(
        "02 / Proposed Approach & Functionality",
        "MVP scope, booking rules & cancellation policy"
    ) {
        InfoRowItem("MVP Scope Decisions", "One service per booking, fixed 2-hour appointment slots, and Pay After Service to keep checkout frictionless and reduce payment failure risk.")
        InfoRowItem("6 Core Product Modules", "Auth & RBAC • Service Discovery & Search/Filters • Fixed-Slot Conflict-Safe Booking • 6-State Booking Lifecycle • Reviews (1 per completed job) & In-App Notifications • Admin Approvals & Complaints.")
        InfoRowItem("Cancellation Policy", "Customers may cancel while REQUESTED or ACCEPTED; cancelling an ACCEPTED booking immediately releases the slot. IN_PROGRESS and terminal states cannot be cancelled.")
        InfoRowItem("Future Extensions", "Online payment gateway (Stripe/Razorpay), live technician GPS tracking, and cloud photo proof uploads.", InfoBlue)
    }
}

@Composable
private fun Section03TechStack() {
    val stack = listOf(
        Triple("Frontend (Web Brief)", "React + Tailwind CSS", "Component reuse, fast responsive role dashboards, clean utility styling."),
        Triple("Frontend (This Android App)", "Kotlin + Jetpack Compose + M3", "Declarative UI, reactive StateFlow, edge-to-edge adaptive layouts."),
        Triple("Backend APIs", "Node.js + Express.js", "Lightweight REST APIs, clear middleware pipeline for JWT & RBAC checks."),
        Triple("Database (Web / Mobile)", "PostgreSQL / Room SQLite", "ACID transactions for slot locking, strict FK & UNIQUE constraints."),
        Triple("Auth & Security", "JWT + bcrypt / Role Ownership", "Hashed passwords, stateless signed tokens, backend ownership checks."),
        Triple("API & Quality Testing", "Postman + Unit/Conflict Tests", "Repeatable endpoint tests, concurrent slot acceptance & RBAC assertions.")
    )
    ReportCard(
        "03 / Technology Stack & Rationale",
        "Why each tool was chosen for ServeEase"
    ) {
        stack.forEach { (layer, tech, reason) ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(layer, style = MaterialTheme.typography.labelSmall, color = BrandTealDark, fontWeight = FontWeight.Bold)
                        StatusPill(tech, BrandTealSoft, BrandTealDark)
                    }
                    Text(reason, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun Section06UserRoles() {
    ReportCard(
        "06 / Three User Roles & Permissions Matrix",
        "Strict Role-Based Access Control (RBAC)"
    ) {
        InfoRowItem("01 • Customer", "Search & filter services, view provider profiles, request 1 fixed-slot booking, track live status history, cancel pre-work bookings, leave 1 review per completed job, file complaints.", BrandNavy)
        InfoRowItem("02 • Service Provider", "Manage service catalog & fixed prices, configure available time slots, accept/reject incoming requests (conflict-safe), advance Accepted → In Progress → Completed.", BrandTeal)
        InfoRowItem("03 • Admin", "Approve or suspend provider accounts, manage users & categories, monitor all bookings across the platform, investigate and resolve customer complaints.", RatingAmber)

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Text("RBAC Quick Matrix", style = MaterialTheme.typography.titleSmall)
        val matrix = listOf(
            "Book fixed slot" to "Customer ✓ | Provider ✗ | Admin ✗",
            "Accept / Reject request" to "Customer ✗ | Provider (Owner) ✓ | Admin ✓",
            "Mark In Progress / Done" to "Customer ✗ | Provider (Owner) ✓ | Admin ✓",
            "Post review (1/job)" to "Customer (Owner) ✓ | Provider ✗ | Admin ✗",
            "Approve providers" to "Customer ✗ | Provider ✗ | Admin ✓",
            "Resolve complaints" to "Customer ✗ | Provider ✗ | Admin ✓"
        )
        matrix.forEach { (action, rule) ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(action, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Text(rule, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun Section08PlanAndTesting() {
    ReportCard(
        "08 / Development Plan, APIs & Testing",
        "Milestones, REST endpoint contract & test matrix"
    ) {
        Text("Implementation Milestones", style = MaterialTheme.typography.titleSmall)
        InfoRowItem("Phase 1 — Foundation", "Schema migrations, auth (bcrypt + JWT), RBAC middleware, seed data.")
        InfoRowItem("Phase 2 — Discovery & Booking", "Categories, search/filters, provider profiles, fixed-slot conflict-safe transactions.")
        InfoRowItem("Phase 3 — Dashboards & Ops", "6-state booking lifecycle, status history, reviews, in-app notifications, admin panel.")
        InfoRowItem("Phase 4 — Testing & Demo", "Postman suite, concurrent accept tests, UI polish, final presentation.")

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Text("Core REST API Endpoints", style = MaterialTheme.typography.titleSmall)
        val apis = listOf(
            "POST /api/auth/register & login" to "Public",
            "GET  /api/services?category&q&page" to "Public",
            "POST /api/bookings" to "CUSTOMER",
            "PATCH /api/bookings/:id/accept" to "PROVIDER (Owner)",
            "PATCH /api/bookings/:id/status" to "PROVIDER / ADMIN",
            "POST /api/bookings/:id/review" to "CUSTOMER (Completed)",
            "PATCH /api/admin/providers/:id" to "ADMIN",
            "POST /api/complaints & PATCH resolve" to "CUST / ADMIN"
        )
        apis.forEach { (endpoint, role) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(endpoint, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                StatusPill(role, BrandNavy.copy(alpha = 0.08f), BrandNavy)
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Text("Key Testing Scenarios", style = MaterialTheme.typography.titleSmall)
        InfoRowItem("Concurrency Conflict Test", "Two requests target same slot (e.g., SE-1042 & SE-1043 in Bookings tab). Accepting one must lock slot & auto-reject the other.", DangerRed)
        InfoRowItem("Invalid Transition Test", "Ensure Completed/Rejected/Cancelled cannot revert; Customers cannot mark jobs Completed.", InfoBlue)
        InfoRowItem("Duplicate Review Guard", "Enforce UNIQUE(booking_id) on reviews table so a customer can rate a completed job only once.", SuccessGreen)

        com.example.ui.components.ConcurrencySimulatorCard()

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Text("Complete Full-Stack Server Package (/backend)", style = MaterialTheme.typography.titleSmall)
        InfoRowItem(
            "Express Server & Auth",
            "backend/src/server.js, db.js, middleware/auth.js (JWT + RBAC), routes/auth.js (bcrypt), services.js, bookings.js (SELECT FOR UPDATE), admin.js.",
            BrandNavy
        )
        InfoRowItem(
            "PostgreSQL Schema, Postman & Tests",
            "backend/schema.sql (9 tables + uq_one_active_booking_per_slot index), seed.sql, postman/ServeEase_API.postman_collection.json, tests/lifecycle.test.js & root README.md.",
            BrandTeal
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Text("Deployment Plan & Expected Challenges", style = MaterialTheme.typography.titleSmall)
        InfoRowItem(
            "Deployment Pipeline",
            "Host PostgreSQL (Neon/Supabase/Render), deploy Express API (Render/Railway with env secrets), deploy web frontend (Vercel/Netlify), and distribute Android APK/AAB.",
            InfoBlue
        )
        InfoRowItem(
            "Key Challenges & Mitigations",
            "Race-condition double bookings → SELECT FOR UPDATE + partial UNIQUE index. Unauthorized access → JWT + strict role & ownership checks on every mutation. Time-zone drift → store UTC TIMESTAMPTZ.",
            RatingAmber
        )
    }
}
