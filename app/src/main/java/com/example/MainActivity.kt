package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.RaksDatabase
import com.example.data.model.BarberCatalog
import com.example.data.remote.AppointmentModel
import com.example.data.remote.RaksFirestoreRepository
import com.example.reminder.ReminderScheduler
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOutUser
import com.example.ui.components.ShopInfoBottomSheet
import com.example.ui.screens.AppointmentsScreen
import com.example.ui.screens.BookingScreen
import com.example.ui.screens.DateTimeScreen
import com.example.ui.screens.StaffScreen
import com.example.ui.screens.SuccessScreen
import com.example.ui.screens.SummaryScreen
import com.example.ui.theme.BrassGold
import com.example.ui.theme.MutedTaupe
import com.example.ui.theme.RaksTheme
import com.example.ui.theme.SandBackground
import com.example.ui.theme.SoftGoldSurface
import com.example.ui.theme.WarmBorder
import com.example.ui.viewmodel.RaksViewModel
import com.example.util.DateTimeUtils
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

object RaksRoutes {
    const val BOOKING = "booking"
    const val DATE_TIME = "date_time"
    const val SUMMARY = "summary"
    const val SUCCESS = "success"
    const val APPOINTMENTS = "appointments"
    const val STAFF = "staff"
}

private data class TopLevelTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ReminderScheduler.ensureNotificationChannel(this)
        setContent {
            RaksTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose {
            Firebase.auth.removeAuthStateListener(listener)
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = {
                currentUser = Firebase.auth.currentUser
            }
        )
    } else {
        val uid = user.uid
        key(uid) {
            val viewModel: RaksViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val dbId = app.getString(R.string.firestore_database_id)
                        val firestore = FirebaseFirestore.getInstance(dbId)
                        val localDb = RaksDatabase.getInstance(app)
                        val repo = RaksFirestoreRepository(
                            db = firestore,
                            reminderDao = localDb.reminderConfigDao(),
                            appContext = app.applicationContext
                        )
                        RaksViewModel(
                            repository = repo,
                            currentUserId = uid,
                            userDisplayName = user.displayName.orEmpty(),
                            appContext = app.applicationContext
                        )
                    }
                }
            )
            RaksApp(
                viewModel = viewModel,
                userEmail = user.email,
                onSignedOut = {
                    currentUser = null
                }
            )
        }
    }
}

@Composable
fun RaksApp(
    viewModel: RaksViewModel,
    userEmail: String?,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val draft by viewModel.draft.collectAsStateWithLifecycle()
    val staffUiState by viewModel.staffState.collectAsStateWithLifecycle()
    val staffList by viewModel.staffList.collectAsStateWithLifecycle()
    val activeStaff by viewModel.activeStaff.collectAsStateWithLifecycle()
    val appointmentsUiState by viewModel.appointmentsState.collectAsStateWithLifecycle()
    val allAppointments by viewModel.allAppointments.collectAsStateWithLifecycle()
    val bookedSlotsMap by viewModel.bookedSlotsForSelection.collectAsStateWithLifecycle()
    val blockedSlotsMap by viewModel.blockedSlotsForSelection.collectAsStateWithLifecycle()
    val dayOccupied by viewModel.dayOccupiedAppointments.collectAsStateWithLifecycle()
    val filteredAppointments by viewModel.filteredAppointments.collectAsStateWithLifecycle()
    val appointmentsFilter by viewModel.appointmentsFilter.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val lastBooked by viewModel.lastBookedAppointment.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val shopSettings by viewModel.shopSettings.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val remindersMap by viewModel.remindersMap.collectAsStateWithLifecycle()

    var showShopInfo by remember { mutableStateOf(false) }

    val todayIso = DateTimeUtils.todayIso()
    val todayBookingCount = remember(allAppointments, todayIso) {
        allAppointments.count {
            it.dateIso == todayIso && it.status == AppointmentModel.STATUS_CONFIRMED
        }
    }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    val topTabs = remember {
        listOf(
            TopLevelTab(
                route = RaksRoutes.BOOKING,
                label = "Randevu",
                selectedIcon = Icons.Filled.ContentCut,
                unselectedIcon = Icons.Outlined.ContentCut,
                testTag = "nav_booking"
            ),
            TopLevelTab(
                route = RaksRoutes.APPOINTMENTS,
                label = "Randevular",
                selectedIcon = Icons.AutoMirrored.Filled.EventNote,
                unselectedIcon = Icons.AutoMirrored.Outlined.EventNote,
                testTag = "nav_appointments"
            ),
            TopLevelTab(
                route = RaksRoutes.STAFF,
                label = "Personel",
                selectedIcon = Icons.Filled.Group,
                unselectedIcon = Icons.Outlined.Group,
                testTag = "nav_staff"
            )
        )
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val bookingRoutes = setOf(
        RaksRoutes.BOOKING,
        RaksRoutes.DATE_TIME,
        RaksRoutes.SUMMARY,
        RaksRoutes.SUCCESS
    )

    fun isTabSelected(tabRoute: String): Boolean {
        val currentRoute = currentDestination?.route ?: return false
        return if (tabRoute == RaksRoutes.BOOKING) {
            currentRoute in bookingRoutes
        } else {
            currentDestination.hierarchy.any { it.route == tabRoute }
        }
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openDialer() {
        val dialIntent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:${BarberCatalog.SHOP_PHONE_RAW}")
        }
        runCatching { context.startActivity(dialIntent) }.onFailure {
            scope.launch {
                snackbarHostState.showSnackbar("Arama ekranı açılamadı: ${BarberCatalog.SHOP_PHONE}")
            }
        }
    }

    fun openWhatsApp(prefilledMessage: String) {
        val waUri = Uri.Builder()
            .scheme("https")
            .authority("wa.me")
            .appendPath(BarberCatalog.SHOP_WHATSAPP_DIGITS)
            .appendQueryParameter("text", prefilledMessage)
            .build()
        val waIntent = Intent(Intent.ACTION_VIEW, waUri)
        runCatching { context.startActivity(waIntent) }.onFailure {
            scope.launch {
                snackbarHostState.showSnackbar("WhatsApp veya tarayıcı açılamadı.")
            }
        }
    }

    if (showShopInfo) {
        ShopInfoBottomSheet(
            userEmail = userEmail,
            visitCount = userProfile?.visitCount ?: 0L,
            isAdmin = viewModel.isAdmin,
            onDismiss = { showShopInfo = false },
            onCallClick = {
                showShopInfo = false
                openDialer()
            },
            onWhatsAppClick = {
                showShopInfo = false
                openWhatsApp("Merhaba Raks Berber, bilgi almak istiyorum.")
            },
            onSignOutClick = {
                showShopInfo = false
                signOutUser(
                    credentialManager = credentialManager,
                    scope = scope,
                    onSignOutComplete = onSignedOut
                )
            }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = SandBackground,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    Column {
                        HorizontalDivider(color = WarmBorder)
                        NavigationBar(
                            containerColor = SandBackground,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            topTabs.forEach { tab ->
                                val selected = isTabSelected(tab.route)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = BrassGold,
                                        selectedTextColor = BrassGold,
                                        indicatorColor = SoftGoldSurface,
                                        unselectedIconColor = MutedTaupe,
                                        unselectedTextColor = MutedTaupe
                                    ),
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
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
                        containerColor = SandBackground,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        topTabs.forEach { tab ->
                            val selected = isTabSelected(tab.route)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = BrassGold,
                                    selectedTextColor = BrassGold,
                                    indicatorColor = SoftGoldSurface,
                                    unselectedIconColor = MutedTaupe,
                                    unselectedTextColor = MutedTaupe
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                    VerticalDivider(color = WarmBorder)
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = RaksRoutes.BOOKING,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 640.dp)
                    ) {
                        composable(RaksRoutes.BOOKING) {
                            BookingScreen(
                                draft = draft,
                                activeStaff = activeStaff,
                                shopSettings = shopSettings,
                                todayBookingCount = todayBookingCount,
                                visitCount = userProfile?.visitCount ?: 0L,
                                onNameChange = viewModel::updateCustomerName,
                                onPhoneChange = viewModel::updateCustomerPhone,
                                onSelectService = viewModel::selectService,
                                onSelectHairStyle = viewModel::selectHairStyle,
                                onSelectBeardStyle = viewModel::selectBeardStyle,
                                onSelectStaff = viewModel::selectStaff,
                                onContinueClick = {
                                    if (viewModel.validateBookingStep()) {
                                        navController.navigate(RaksRoutes.DATE_TIME)
                                    }
                                },
                                onOpenShopInfo = { showShopInfo = true },
                                onCallShop = { openDialer() },
                                onWhatsAppShop = {
                                    val namePart = draft.customerName.trim()
                                    val msg = if (namePart.isNotEmpty()) {
                                        "Merhaba Raks Berber, ben $namePart. Randevu hakkında yazıyorum."
                                    } else {
                                        "Merhaba Raks Berber, randevu hakkında bilgi almak istiyorum."
                                    }
                                    openWhatsApp(msg)
                                }
                            )
                        }

                        composable(RaksRoutes.DATE_TIME) {
                            DateTimeScreen(
                                draft = draft,
                                days = viewModel.days,
                                activeStaff = activeStaff,
                                bookedSlotsMap = bookedSlotsMap,
                                blockedSlotsMap = blockedSlotsMap,
                                dayOccupiedAppointments = dayOccupied,
                                isAdmin = viewModel.isAdmin,
                                onSelectDate = viewModel::selectDate,
                                onSelectStaff = viewModel::selectStaff,
                                onSelectTimeSlot = viewModel::selectTimeSlot,
                                onToggleBarberBreak = viewModel::toggleBarberBreak,
                                onContinueToSummary = {
                                    navController.navigate(RaksRoutes.SUMMARY)
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(RaksRoutes.SUMMARY) {
                            val selectedStaff = staffList.firstOrNull { it.id == draft.selectedStaffId }
                            SummaryScreen(
                                draft = draft,
                                staff = selectedStaff,
                                onSelectReminder = viewModel::selectReminderOption,
                                onNoteChange = viewModel::updateCustomerNote,
                                onConfirmBooking = {
                                    viewModel.confirmBooking {
                                        navController.navigate(RaksRoutes.SUCCESS) {
                                            popUpTo(RaksRoutes.BOOKING)
                                        }
                                    }
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(RaksRoutes.SUCCESS) {
                            SuccessScreen(
                                bookedPair = lastBooked,
                                onGoToAppointments = {
                                    navigateToTab(RaksRoutes.APPOINTMENTS)
                                },
                                onNewBooking = {
                                    viewModel.resetDraftForNewBooking()
                                    navController.navigate(RaksRoutes.BOOKING) {
                                        popUpTo(RaksRoutes.BOOKING) { inclusive = true }
                                    }
                                },
                                onCallShop = { openDialer() },
                                onWhatsAppShop = { appt ->
                                    val msg = if (appt != null) {
                                        "Merhaba Raks Berber, ben ${appt.customerName}. ${DateTimeUtils.formatDisplayDay(appt.dateIso)} ${appt.timeSlot} (${appt.staffName} - ${appt.serviceName}) randevum hakkında yazıyorum."
                                    } else {
                                        "Merhaba Raks Berber, randevum hakkında bilgi almak istiyorum."
                                    }
                                    openWhatsApp(msg)
                                }
                            )
                        }

                        composable(RaksRoutes.APPOINTMENTS) {
                            AppointmentsScreen(
                                appointmentsUiState = appointmentsUiState,
                                filteredAppointments = filteredAppointments,
                                staffList = staffList,
                                remindersMap = remindersMap,
                                selectedFilter = appointmentsFilter,
                                searchQuery = searchQuery,
                                canCancelAppointment = viewModel::canCancelAppointment,
                                onFilterChange = viewModel::setAppointmentsFilter,
                                onSearchChange = viewModel::updateSearchQuery,
                                onCancelAppointment = viewModel::cancelAppointment,
                                onUpdateReminder = viewModel::updateAppointmentReminder,
                                onRebook = { appt ->
                                    viewModel.rebookFrom(appt) {
                                        navController.navigate(RaksRoutes.DATE_TIME)
                                    }
                                },
                                onOpenShopInfo = { showShopInfo = true }
                            )
                        }

                        composable(RaksRoutes.STAFF) {
                            StaffScreen(
                                staffUiState = staffUiState,
                                staffList = staffList,
                                allAppointments = allAppointments,
                                shopSettings = shopSettings,
                                isAdmin = viewModel.isAdmin,
                                canManageStaff = viewModel::canManageStaff,
                                onAddStaff = viewModel::addStaff,
                                onUpdateStaffPhoto = viewModel::updateStaffPhoto,
                                onToggleStaffActive = viewModel::toggleStaffActive,
                                onRemoveStaff = viewModel::removeStaff,
                                onUpdateShopSettings = viewModel::updateShopSettings,
                                onOpenShopInfo = { showShopInfo = true }
                            )
                        }
                    }
                }
            }
        }
    }
}
