package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppTab
import com.example.ui.ServeEaseUiState
import com.example.ui.ServeEaseViewModel
import com.example.ui.screens.BookingsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.PlanningReportScreen
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {
    private val viewModel: ServeEaseViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ServeEaseTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                ServeEaseApp(
                    uiState = uiState,
                    viewModel = viewModel
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ServeEaseApp(
    uiState: ServeEaseUiState,
    viewModel: ServeEaseViewModel
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var showAuthDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(
                message = msg,
                duration = SnackbarDuration.Short
            )
            viewModel.clearSnackbar()
        }
    }

    // Handle back button from secondary tabs back to Explore
    BackHandler(enabled = uiState.activeTab != AppTab.EXPLORE) {
        viewModel.selectTab(AppTab.EXPLORE)
    }

    val navItems = listOf(
        Triple(AppTab.EXPLORE, Icons.Rounded.Explore, Icons.Outlined.Explore),
        Triple(AppTab.BOOKINGS, Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth),
        Triple(AppTab.DASHBOARD, Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
        Triple(AppTab.BLUEPRINT, Icons.Rounded.Architecture, Icons.Outlined.Architecture)
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val useRail = maxWidth >= 840.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = if (uiState.snackbarIsError) DangerRed else BrandNavy,
                        contentColor = Color.White,
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(BrandNavy),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Handyman,
                                    contentDescription = "ServeEase Logo",
                                    tint = BrandTealBright,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "ServeEase",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    },
                    actions = {
                        // Active Role / Auth Account Switcher Pill
                        Surface(
                            onClick = { showAuthDialog = true },
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("topbar_account_switcher")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = uiState.activeRole.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ArrowDropDown,
                                    contentDescription = "Switch account",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = { viewModel.selectTab(AppTab.DASHBOARD) },
                            modifier = Modifier.testTag("topbar_notifications_btn")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (uiState.unreadCountForActiveRole > 0) {
                                        Badge(containerColor = BrandTeal) {
                                            Text("${uiState.unreadCountForActiveRole}")
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Notifications,
                                    contentDescription = "Notifications"
                                )
                            }
                        }
                    }
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp
                    ) {
                        navItems.forEach { (tab, selectedIcon, unselectedIcon) ->
                            val selected = uiState.activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) selectedIcon else unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = BrandTealDark,
                                    selectedTextColor = BrandNavy,
                                    indicatorColor = BrandTealSoft
                                ),
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        Spacer(Modifier.height(12.dp))
                        navItems.forEach { (tab, selectedIcon, unselectedIcon) ->
                            val selected = uiState.activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) selectedIcon else unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val contentModifier = Modifier
                        .fillMaxHeight()
                        .widthIn(max = 720.dp)

                    when (uiState.activeTab) {
                        AppTab.EXPLORE -> ExploreScreen(
                            uiState = uiState,
                            onSearchChange = viewModel::updateSearch,
                            onCategorySelect = viewModel::selectCategory,
                            onOpenService = viewModel::openServiceDetail,
                            onDismissDetail = { viewModel.openServiceDetail(null) },
                            onConfirmBooking = viewModel::createBooking,
                            onOpenReport = { viewModel.selectTab(AppTab.BLUEPRINT) },
                            modifier = contentModifier
                        )

                        AppTab.BOOKINGS -> BookingsScreen(
                            uiState = uiState,
                            onSelectRole = viewModel::selectRole,
                            onUpdateStatus = viewModel::updateBookingStatus,
                            onSubmitReview = viewModel::submitReview,
                            onSubmitComplaint = viewModel::submitComplaint,
                            modifier = contentModifier
                        )

                        AppTab.DASHBOARD -> DashboardScreen(
                            uiState = uiState,
                            onSelectRole = viewModel::selectRole,
                            onUpdateProviderApproval = viewModel::updateProviderApproval,
                            onToggleUserActive = viewModel::toggleUserActive,
                            onToggleSlot = viewModel::toggleSlot,
                            onAddService = viewModel::addService,
                            onResolveComplaint = viewModel::resolveComplaint,
                            onMarkNotificationsRead = viewModel::markNotificationsRead,
                            modifier = contentModifier
                        )

                        AppTab.BLUEPRINT -> PlanningReportScreen(
                            modifier = contentModifier
                        )
                    }
                }
            }
        }
    }

    if (showAuthDialog) {
        com.example.ui.components.AccountAuthDialog(
            activeRole = uiState.activeRole,
            onSelectRole = viewModel::selectRole,
            onDismiss = { showAuthDialog = false }
        )
    }
}
