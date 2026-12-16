package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.ServeEaseUiState
import com.example.ui.components.*
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(
    uiState: ServeEaseUiState,
    onSearchChange: (String) -> Unit,
    onCategorySelect: (ServiceCategory?) -> Unit,
    onOpenService: (ServiceWithProvider) -> Unit,
    onDismissDetail: () -> Unit,
    onConfirmBooking: (ServiceEntity, ProviderProfileEntity, AvailabilitySlotEntity, String, String) -> Unit,
    onOpenReport: () -> Unit,
    modifier: Modifier = Modifier
) {
    var sortMode by remember { mutableStateOf("RATING") }
    val listings = remember(uiState.approvedListings, sortMode) {
        when (sortMode) {
            "PRICE" -> uiState.approvedListings.sortedBy { it.service.fixedPrice }
            "SLOTS" -> uiState.approvedListings.sortedByDescending { it.availableSlotCount }
            else -> uiState.approvedListings.sortedByDescending { it.provider.ratingAvg }
        }
    }
    val openSlotsTotal = uiState.slots.count { !it.isBooked }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Banner
        item {
            HeroBanner(
                providerCount = uiState.providers.count { it.approvalStatus == ApprovalStatus.APPROVED.name },
                serviceCount = uiState.services.size,
                openSlotsCount = openSlotsTotal,
                onOpenReport = onOpenReport
            )
        }

        // Search field
        item {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("explore_search_input"),
                placeholder = { Text("Search electricians, plumbers, areas...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search services"
                    )
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = BrandTeal,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )
        }

        // Category chips
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                item {
                    FilterChip(
                        selected = uiState.selectedCategory == null,
                        onClick = { onCategorySelect(null) },
                        label = { Text("All (${uiState.services.size})") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.GridView,
                                contentDescription = "All categories",
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("category_chip_all")
                    )
                }
                items(ServiceCategory.entries) { cat ->
                    FilterChip(
                        selected = uiState.selectedCategory == cat,
                        onClick = { onCategorySelect(if (uiState.selectedCategory == cat) null else cat) },
                        label = { Text(cat.shortLabel) },
                        leadingIcon = {
                            Icon(
                                imageVector = categoryIcon(cat.name),
                                contentDescription = cat.label,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("category_chip_${cat.name.lowercase()}")
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader(
                    title = "Verified Local Services",
                    subtitle = "${listings.size} fixed-price services • Pay after service"
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val sorts = listOf("RATING" to "Top Rated", "PRICE" to "Lowest Price", "SLOTS" to "Most Slots")
                    items(sorts) { (key, label) ->
                        AssistChip(
                            onClick = { sortMode = key },
                            label = { Text(label) },
                            leadingIcon = if (sortMode == key) {
                                { Icon(Icons.Rounded.Check, null, modifier = Modifier.size(16.dp), tint = BrandTeal) }
                            } else null,
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }
        }

        if (listings.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Rounded.SearchOff,
                    title = "No matching services",
                    message = "Try clearing your search term or switching service categories."
                )
            }
        } else {
            items(listings, key = { it.service.id }) { item ->
                ServiceListingCard(
                    item = item,
                    onClick = { onOpenService(item) }
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }

    // Service Detail & Slot Booking Bottom Sheet
    val detail = uiState.selectedServiceDetail
    if (detail != null) {
        val providerSlots = uiState.slots.filter { it.providerId == detail.provider.id }
        val providerReviews = uiState.reviews.filter { it.providerId == detail.provider.id }
        ModalBottomSheet(
            onDismissRequest = onDismissDetail,
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            BookingDetailSheet(
                item = detail,
                slots = providerSlots,
                reviews = providerReviews,
                onDismiss = onDismissDetail,
                onConfirm = onConfirmBooking
            )
        }
    }
}

@Composable
private fun HeroBanner(
    providerCount: Int,
    serviceCount: Int,
    openSlotsCount: Int,
    onOpenReport: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(BrandNavyDeep, BrandNavy, BrandNavyLight)
                )
            )
            .drawBehind {
                drawCircle(
                    color = BrandTealBright.copy(alpha = 0.16f),
                    radius = size.width * 0.42f,
                    center = Offset(size.width * 0.92f, size.height * 0.15f)
                )
                drawCircle(
                    color = BrandTeal.copy(alpha = 0.10f),
                    radius = size.width * 0.28f,
                    center = Offset(size.width * 0.12f, size.height * 0.95f)
                )
            }
            .padding(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(BrandTealBright.copy(alpha = 0.18f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "DISCOVER • BOOK • TRACK • REVIEW",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrandTealBright
                    )
                }
                TextButton(
                    onClick = onOpenReport,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("hero_open_report_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Architecture,
                        contentDescription = "View planning report",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Report",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            }

            Text(
                text = "Trusted home pros,\nfixed transparent slots.",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
            Text(
                text = "Book verified electricians, plumbers, cleaners, and appliance technicians with conflict-safe scheduling and pay after service.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFCBD5E1)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HeroStatChip("$providerCount", "Verified Pros", Modifier.weight(1f))
                HeroStatChip("$serviceCount", "Fixed Services", Modifier.weight(1f))
                HeroStatChip("$openSlotsCount", "Open Slots", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun HeroStatChip(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = BrandTealBright
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFE2E8F0),
            maxLines = 1
        )
    }
}

@Composable
private fun ServiceListingCard(
    item: ServiceWithProvider,
    onClick: () -> Unit
) {
    val accent = categoryColor(item.service.category)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("service_card_${item.service.id}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = categoryIcon(item.service.category),
                        contentDescription = item.service.category,
                        tint = accent,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = item.provider.businessName,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (item.provider.verifiedBadge) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = "Verified provider",
                                tint = BrandTeal,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                    Text(
                        text = item.service.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = item.service.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$${item.service.fixedPrice}",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${item.service.durationMinutes} min",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(
                            Icons.Rounded.Star,
                            contentDescription = "Rating",
                            tint = RatingAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${item.provider.ratingAvg} (${item.provider.totalReviews})",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(
                            Icons.Rounded.LocationOn,
                            contentDescription = "Service area",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = item.provider.serviceArea,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                StatusPill(
                    label = if (item.availableSlotCount > 0) "${item.availableSlotCount} slots open" else "Full",
                    bgColor = if (item.availableSlotCount > 0) StatusCompletedBg else StatusRejectedBg,
                    fgColor = if (item.availableSlotCount > 0) StatusCompletedFg else StatusRejectedFg
                )
            }
        }
    }
}

@Composable
private fun BookingDetailSheet(
    item: ServiceWithProvider,
    slots: List<AvailabilitySlotEntity>,
    reviews: List<ReviewEntity>,
    onDismiss: () -> Unit,
    onConfirm: (ServiceEntity, ProviderProfileEntity, AvailabilitySlotEntity, String, String) -> Unit
) {
    var selectedSlot by remember { mutableStateOf(slots.firstOrNull { !it.isBooked }) }
    var address by remember { mutableStateOf("412 Maple Ave, Apt 4B") }
    var notes by remember { mutableStateOf("") }
    var addressError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.service.title,
                    style = MaterialTheme.typography.headlineSmall
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "${item.provider.businessName} • ${item.provider.yearsExperience} yrs exp",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Icon(Icons.Rounded.Verified, null, tint = BrandTeal, modifier = Modifier.size(14.dp))
                }
            }
            Text(
                text = "$${item.service.fixedPrice}",
                style = MaterialTheme.typography.headlineMedium,
                color = BrandTeal
            )
        }

        Text(
            text = item.provider.bio,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Policy banner
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.Shield, null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(20.dp))
                Text(
                    text = "Fixed appointment slot • One service per booking • Pay After Service ($${item.service.fixedPrice}).",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        Text("Select Fixed Time Slot", style = MaterialTheme.typography.titleMedium)

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            slots.forEach { slot ->
                val isSelected = selectedSlot?.id == slot.id
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = !slot.isBooked) { selectedSlot = slot },
                    shape = RoundedCornerShape(12.dp),
                    color = when {
                        slot.isBooked -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                        isSelected -> BrandNavy
                        else -> MaterialTheme.colorScheme.surface
                    },
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) BrandTealBright else MaterialTheme.colorScheme.outline
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = slot.dateLabel,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = slot.timeWindow,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isSelected) Color(0xFFCBD5E1) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (slot.isBooked) {
                            StatusPill("Locked", StatusRejectedBg, StatusRejectedFg)
                        } else if (isSelected) {
                            Icon(Icons.Rounded.CheckCircle, "Selected slot", tint = BrandTealBright)
                        } else {
                            StatusPill("Available", StatusCompletedBg, StatusCompletedFg)
                        }
                    }
                }
            }
        }

        OutlinedTextField(
            value = address,
            onValueChange = {
                address = it
                addressError = false
            },
            label = { Text("Service Address *") },
            isError = addressError,
            supportingText = if (addressError) { { Text("Please enter your street address") } } else null,
            leadingIcon = { Icon(Icons.Rounded.LocationOn, null) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("booking_address_input"),
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )

        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Issue Details / Access Notes (Optional)") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("booking_notes_input"),
            shape = RoundedCornerShape(12.dp),
            maxLines = 3
        )

        if (reviews.isNotEmpty()) {
            Text("Customer Reviews (${reviews.size})", style = MaterialTheme.typography.titleMedium)
            reviews.take(2).forEach { rev ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(rev.customerName, style = MaterialTheme.typography.labelLarge)
                            Text("★".repeat(rev.rating), color = RatingAmber, style = MaterialTheme.typography.labelLarge)
                        }
                        Text(rev.comment, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Cancel")
            }
            Button(
                onClick = {
                    val slot = selectedSlot
                    if (address.isBlank()) {
                        addressError = true
                    } else if (slot != null) {
                        onConfirm(item.service, item.provider, slot, address, notes)
                    }
                },
                enabled = selectedSlot != null,
                modifier = Modifier
                    .weight(2f)
                    .heightIn(min = 50.dp)
                    .testTag("confirm_booking_btn"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandTeal)
            ) {
                Text("Request Booking • $${item.service.fixedPrice}")
            }
        }
    }
}
