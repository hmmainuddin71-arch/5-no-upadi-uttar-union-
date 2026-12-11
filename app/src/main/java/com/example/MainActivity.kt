package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReportProblem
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.DailyPrayerTimes
import com.example.data.DefaultUnionData
import com.example.data.PrayerTimeCalculator
import com.example.data.local.AppPreferences
import com.example.data.model.AppNotificationItem
import com.example.data.model.Complaint
import com.example.data.model.ComplaintCategory
import com.example.data.model.ComplaintStatus
import com.example.data.model.EmergencyCategory
import com.example.data.model.EmergencyService
import com.example.data.model.Notice
import com.example.data.model.NoticeCategory
import com.example.data.model.ServiceApplication
import com.example.data.model.ServiceApplicationStatus
import com.example.data.model.ServiceApplicationType
import com.example.data.model.UiState
import com.example.data.model.UnionInfo
import com.example.data.model.UserProfile
import com.example.data.model.WardInfo
import com.example.data.remote.UnionRepository
import com.example.data.toBengaliDigits
import com.example.notifications.UnionNotificationHelper
import com.example.ui.auth.AuthScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.ComplaintsScreen
import com.example.ui.screens.DeveloperProfileScreen
import com.example.ui.screens.EmergencyServicesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NoticesScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.PrayerTimetableScreen
import com.example.ui.screens.PrivacyPolicyScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ServiceApplicationScreen
import com.example.ui.screens.ServiceGuideScreen
import com.example.ui.screens.UnionInfoScreen
import com.example.ui.screens.WardsScreen
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.NavyBackground
import com.example.ui.theme.NavySurface
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.UpadhiUttarTheme
import com.example.ui.theme.YellowPrimary
import com.example.ui.viewmodel.MainViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

object AppRoutes {
    const val HOME = "home"
    const val NOTICES = "notices"
    const val COMPLAINTS = "complaints"
    const val PROFILE = "profile"
    const val UNION_INFO = "union_info"
    const val EMERGENCY = "emergency"
    const val PRAYER_TIMES = "prayer_times"
    const val SERVICE_GUIDE = "service_guide"
    const val SERVICE_APPLICATIONS = "service_applications"
    const val WARDS = "wards"
    const val DEVELOPER = "developer"
    const val NOTIFICATIONS = "notifications"
    const val PRIVACY_POLICY = "privacy_policy"
    const val ADMIN = "admin"
}

private data class BottomNavTab(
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
        setContent {
            UpadhiUttarTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val preferences = remember(context) { AppPreferences(context.applicationContext) }
    val persistedGuestMode by preferences.guestModeEnabled.collectAsStateWithLifecycle(initialValue = false)

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var forceAuthScreen by remember { mutableStateOf(false) }
    var showPreAuthPrivacy by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
            if (auth.currentUser != null) {
                forceAuthScreen = false
            }
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose {
            Firebase.auth.removeAuthStateListener(listener)
        }
    }

    val user = currentUser
    when {
        user != null -> {
            key(user.uid) {
                AuthenticatedAppShell(user = user)
            }
        }
        persistedGuestMode && !forceAuthScreen -> {
            GuestAppShell(
                preferences = preferences,
                onRequestSignIn = {
                    forceAuthScreen = true
                }
            )
        }
        showPreAuthPrivacy -> {
            BackHandler { showPreAuthPrivacy = false }
            PrivacyPolicyScreen(onBack = { showPreAuthPrivacy = false })
        }
        else -> {
            AuthScreen(
                onAuthSuccess = {
                    currentUser = Firebase.auth.currentUser
                    forceAuthScreen = false
                },
                onContinueAsGuest = {
                    forceAuthScreen = false
                    scope.launch { preferences.setGuestModeEnabled(true) }
                },
                onOpenPrivacyPolicy = {
                    showPreAuthPrivacy = true
                }
            )
        }
    }
}

@Composable
private fun GuestAppShell(
    preferences: AppPreferences,
    onRequestSignIn: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val notificationHelper = remember(context) { UnionNotificationHelper(context.applicationContext) }
    val snackbarHostState = remember { SnackbarHostState() }
    val guestWard by preferences.guestWardNumber.collectAsStateWithLifecycle(initialValue = 1)
    var prayerTimes by remember { mutableStateOf(PrayerTimeCalculator.calculateForToday()) }

    val guestProfileState = remember(guestWard) {
        UiState.Success<UserProfile?>(
            UserProfile(
                userId = "guest",
                displayName = "সম্মানিত নাগরিক",
                wardNumber = guestWard.toLong()
            )
        )
    }
    val noticesState = remember { UiState.Success(DefaultUnionData.defaultNotices) }
    val unionInfoState = remember { UiState.Success(DefaultUnionData.defaultUnionInfo) }
    val wardsState = remember { UiState.Success(DefaultUnionData.defaultWards) }
    val emergencyState = remember { UiState.Success(DefaultUnionData.defaultEmergencyServices) }
    val emptyComplaints = remember { UiState.Success(emptyList<Complaint>()) }
    val emptyApps = remember { UiState.Success(emptyList<ServiceApplication>()) }
    val guestNotifications = remember {
        DefaultUnionData.defaultNotices.map { notice ->
            AppNotificationItem(
                id = "guest_${notice.id}",
                title = notice.title,
                message = notice.body,
                timeLabel = notice.categoryEnum().bengaliLabel,
                type = "NOTICE",
                isUnread = false
            )
        }
    }

    UnionAppScaffold(
        isGuest = true,
        snackbarHostState = snackbarHostState,
        userProfileState = guestProfileState,
        fallbackName = "সম্মানিত নাগরিক",
        fallbackEmail = "",
        fallbackPhotoUrl = "",
        noticesState = noticesState,
        unionInfoState = unionInfoState,
        wardsState = wardsState,
        emergencyState = emergencyState,
        myComplaintsState = emptyComplaints,
        allComplaintsState = emptyComplaints,
        myServiceApplicationsState = emptyApps,
        allServiceApplicationsState = emptyApps,
        prayerTimes = prayerTimes,
        notificationsFeed = guestNotifications,
        isAdmin = false,
        isBusy = false,
        notificationHelper = notificationHelper,
        onRefreshPrayerTimes = { prayerTimes = PrayerTimeCalculator.calculateForToday() },
        onSelectUserWard = { w ->
            scope.launch {
                preferences.setGuestWardNumber(w)
                snackbarHostState.showSnackbar("${toBengaliDigits(w.toString())}নং ওয়ার্ড নির্বাচন করা হয়েছে।")
            }
        },
        onSaveProfile = { _, _, _, _, _ -> },
        onSubmitComplaint = { _, _, _, _, _, _, _ -> },
        onDeleteComplaint = {},
        onSubmitServiceApplication = { _, _, _, _, _, _, _, _, _ -> },
        onDeleteServiceApplication = {},
        onSendTestNotification = {
            if (!notificationHelper.hasNotificationPermission()) {
                scope.launch { snackbarHostState.showSnackbar("অনুগ্রহ করে আগে নোটিফিকেশন অনুমতি প্রদান করুন।") }
            } else {
                notificationHelper.showNoticeNotification(
                    title = "আমাদের ৫নং উপাধি উত্তর ইউনিয়ন",
                    body = "পুশ নোটিফিকেশন সক্রিয় আছে! পরবর্তী নামাজ ${prayerTimes.nextPrayerName} (${prayerTimes.nextPrayerTime})।",
                    notificationId = 9001
                )
                scope.launch { snackbarHostState.showSnackbar("টেস্ট নোটিফিকেশন পাঠানো হয়েছে।") }
            }
        },
        onMarkAllRead = {},
        onCreateOrUpdateNotice = { _, _, _, _, _, _, _, _ -> },
        onDeleteNotice = {},
        onUpdateComplaint = { _, _, _ -> },
        onUpdateServiceApplication = { _, _, _ -> },
        onSaveUnionInfo = {},
        onSaveWardInfo = {},
        onAddEmergencyService = { _, _, _, _, _ -> },
        onDeleteEmergencyService = {},
        onSeedCloudData = {},
        onDeleteAccount = {},
        onRequestSignIn = onRequestSignIn
    )
}

@Composable
private fun AuthenticatedAppShell(user: FirebaseUser) {
    val context = LocalContext.current
    val notificationHelper = remember(context) { UnionNotificationHelper(context.applicationContext) }
    val viewModel: MainViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                MainViewModel(
                    repository = UnionRepository(db),
                    currentUserId = user.uid,
                    userDisplayName = user.displayName ?: "নাগরিক",
                    userEmail = user.email ?: "",
                    isEmailVerified = user.isEmailVerified,
                    userPhotoUrl = user.photoUrl?.toString() ?: "",
                    notificationHelper = UnionNotificationHelper(app),
                    preferences = AppPreferences(app)
                )
            }
        }
    )

    val snackbarHostState = remember { SnackbarHostState() }
    val userProfileState by viewModel.userProfile.collectAsStateWithLifecycle()
    val noticesState by viewModel.noticesState.collectAsStateWithLifecycle()
    val unionInfoState by viewModel.unionInfoState.collectAsStateWithLifecycle()
    val wardsState by viewModel.wardsState.collectAsStateWithLifecycle()
    val emergencyState by viewModel.emergencyState.collectAsStateWithLifecycle()
    val myComplaintsState by viewModel.myComplaintsState.collectAsStateWithLifecycle()
    val allComplaintsState by viewModel.allComplaintsState.collectAsStateWithLifecycle()
    val myServiceApplicationsState by viewModel.myServiceApplicationsState.collectAsStateWithLifecycle()
    val allServiceApplicationsState by viewModel.allServiceApplicationsState.collectAsStateWithLifecycle()
    val prayerTimes by viewModel.prayerTimes.collectAsStateWithLifecycle()
    val notificationsFeed by viewModel.notificationsFeed.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    UnionAppScaffold(
        isGuest = false,
        snackbarHostState = snackbarHostState,
        userProfileState = userProfileState,
        fallbackName = user.displayName ?: "নাগরিক",
        fallbackEmail = user.email ?: "",
        fallbackPhotoUrl = user.photoUrl?.toString() ?: "",
        noticesState = noticesState,
        unionInfoState = unionInfoState,
        wardsState = wardsState,
        emergencyState = emergencyState,
        myComplaintsState = myComplaintsState,
        allComplaintsState = allComplaintsState,
        myServiceApplicationsState = myServiceApplicationsState,
        allServiceApplicationsState = allServiceApplicationsState,
        prayerTimes = prayerTimes,
        notificationsFeed = notificationsFeed,
        isAdmin = isAdmin,
        isBusy = isBusy,
        notificationHelper = notificationHelper,
        onRefreshPrayerTimes = { viewModel.refreshPrayerTimes() },
        onSelectUserWard = { viewModel.updateWardSelection(it) },
        onSaveProfile = { name, phone, ward, notif, prayer ->
            viewModel.saveProfileSettings(name, phone, ward, notif, prayer)
        },
        onSubmitComplaint = { name, phone, ward, cat, title, desc, onDone ->
            viewModel.submitComplaint(name, phone, ward, cat, title, desc, onDone)
        },
        onDeleteComplaint = { viewModel.deleteComplaint(it) },
        onSubmitServiceApplication = { name, guardian, nid, phone, ward, village, type, details, onDone ->
            viewModel.submitServiceApplication(
                applicantName = name,
                fatherOrHusbandName = guardian,
                nidOrBirthReg = nid,
                phone = phone,
                wardNumber = ward,
                village = village,
                serviceType = type,
                details = details,
                onSuccess = onDone
            )
        },
        onDeleteServiceApplication = { viewModel.deleteServiceApplication(it) },
        onSendTestNotification = { viewModel.sendTestPushNotification() },
        onMarkAllRead = { viewModel.markNotificationsRead() },
        onCreateOrUpdateNotice = { id, t, b, c, pin, w, pub, done ->
            viewModel.createOrUpdateNotice(id, t, b, c, pin, w, pub, done)
        },
        onDeleteNotice = { viewModel.deleteNotice(it) },
        onUpdateComplaint = { id, status, reply ->
            viewModel.updateComplaintStatus(id, status, reply)
        },
        onUpdateServiceApplication = { id, status, note ->
            viewModel.updateServiceApplicationStatus(id, status, note)
        },
        onSaveUnionInfo = { viewModel.saveUnionInfo(it) },
        onSaveWardInfo = { viewModel.saveWardInfo(it) },
        onAddEmergencyService = { t, c, p, l, done ->
            viewModel.addEmergencyService(t, c, p, l, done)
        },
        onDeleteEmergencyService = { viewModel.deleteEmergencyService(it) },
        onSeedCloudData = { viewModel.seedDefaultCloudData() },
        onDeleteAccount = { onDeleted -> viewModel.deleteAccount(onDeleted) },
        onRequestSignIn = {}
    )
}

@Composable
private fun UnionAppScaffold(
    isGuest: Boolean,
    snackbarHostState: SnackbarHostState,
    userProfileState: UiState<UserProfile?>,
    fallbackName: String,
    fallbackEmail: String,
    fallbackPhotoUrl: String,
    noticesState: UiState<List<Notice>>,
    unionInfoState: UiState<UnionInfo>,
    wardsState: UiState<List<WardInfo>>,
    emergencyState: UiState<List<EmergencyService>>,
    myComplaintsState: UiState<List<Complaint>>,
    allComplaintsState: UiState<List<Complaint>>,
    myServiceApplicationsState: UiState<List<ServiceApplication>>,
    allServiceApplicationsState: UiState<List<ServiceApplication>>,
    prayerTimes: DailyPrayerTimes,
    notificationsFeed: List<AppNotificationItem>,
    isAdmin: Boolean,
    isBusy: Boolean,
    notificationHelper: UnionNotificationHelper,
    onRefreshPrayerTimes: () -> Unit,
    onSelectUserWard: (Int) -> Unit,
    onSaveProfile: (String, String, Int, Boolean, Boolean) -> Unit,
    onSubmitComplaint: (String, String, Int, ComplaintCategory, String, String, () -> Unit) -> Unit,
    onDeleteComplaint: (String) -> Unit,
    onSubmitServiceApplication: (String, String, String, String, Int, String, ServiceApplicationType, String, () -> Unit) -> Unit,
    onDeleteServiceApplication: (String) -> Unit,
    onSendTestNotification: () -> Unit,
    onMarkAllRead: () -> Unit,
    onCreateOrUpdateNotice: (String?, String, String, NoticeCategory, Boolean, Int, Boolean, () -> Unit) -> Unit,
    onDeleteNotice: (String) -> Unit,
    onUpdateComplaint: (String, ComplaintStatus, String) -> Unit,
    onUpdateServiceApplication: (String, ServiceApplicationStatus, String) -> Unit,
    onSaveUnionInfo: (UnionInfo) -> Unit,
    onSaveWardInfo: (WardInfo) -> Unit,
    onAddEmergencyService: (String, EmergencyCategory, String, String, () -> Unit) -> Unit,
    onDeleteEmergencyService: (String) -> Unit,
    onSeedCloudData: () -> Unit,
    onDeleteAccount: (() -> Unit) -> Unit,
    onRequestSignIn: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppRoutes.HOME
    var selectedNoticeForSheet by remember { mutableStateOf<Notice?>(null) }

    val bottomTabs = remember {
        listOf(
            BottomNavTab(AppRoutes.HOME, "হোম", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
            BottomNavTab(AppRoutes.NOTICES, "নোটিশ", Icons.Filled.Campaign, Icons.Outlined.Campaign, "nav_notices"),
            BottomNavTab(AppRoutes.COMPLAINTS, "অভিযোগ", Icons.Filled.ReportProblem, Icons.Outlined.ReportProblem, "nav_complaints"),
            BottomNavTab(AppRoutes.PROFILE, "প্রোফাইল", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
        )
    }
    val topLevelRoutes = remember { bottomTabs.map { it.route }.toSet() }
    val showBottomBar = currentRoute in topLevelRoutes

    val navigateToTopTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp && showBottomBar

        Scaffold(
            containerColor = NavyBackground,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showBottomBar && !useNavRail) {
                    NavigationBar(
                        containerColor = NavySurface,
                        tonalElevation = 0.dp
                    ) {
                        bottomTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTopTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = DeepBlack,
                                    selectedTextColor = YellowPrimary,
                                    indicatorColor = YellowPrimary,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag(tab.testTag)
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
                if (useNavRail) {
                    NavigationRail(
                        containerColor = NavySurface
                    ) {
                        bottomTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTopTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = DeepBlack,
                                    selectedTextColor = YellowPrimary,
                                    indicatorColor = YellowPrimary,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = AppRoutes.HOME,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                ) {
                    composable(AppRoutes.HOME) {
                        HomeScreen(
                            userProfileState = userProfileState,
                            noticesState = noticesState,
                            prayerTimes = prayerTimes,
                            notificationsFeed = notificationsFeed,
                            isAdmin = isAdmin,
                            onOpenNotices = { navigateToTopTab(AppRoutes.NOTICES) },
                            onOpenNoticeDetail = { notice ->
                                selectedNoticeForSheet = notice
                                navigateToTopTab(AppRoutes.NOTICES)
                            },
                            onOpenUnionInfo = { navController.navigate(AppRoutes.UNION_INFO) },
                            onOpenEmergency = { navController.navigate(AppRoutes.EMERGENCY) },
                            onOpenPrayerTimes = {
                                onRefreshPrayerTimes()
                                navController.navigate(AppRoutes.PRAYER_TIMES)
                            },
                            onOpenServiceGuide = { navController.navigate(AppRoutes.SERVICE_GUIDE) },
                            onOpenServiceApplication = { navController.navigate(AppRoutes.SERVICE_APPLICATIONS) },
                            onOpenWards = { navController.navigate(AppRoutes.WARDS) },
                            onOpenComplaints = { navigateToTopTab(AppRoutes.COMPLAINTS) },
                            onOpenDeveloper = { navController.navigate(AppRoutes.DEVELOPER) },
                            onOpenNotifications = { navController.navigate(AppRoutes.NOTIFICATIONS) },
                            onOpenAdminPanel = { navController.navigate(AppRoutes.ADMIN) }
                        )
                    }

                    composable(AppRoutes.NOTICES) {
                        NoticesScreen(
                            noticesState = noticesState,
                            isAdmin = isAdmin,
                            selectedNoticeForSheet = selectedNoticeForSheet,
                            onSelectNotice = { selectedNoticeForSheet = it },
                            onOpenAdminPanel = { navController.navigate(AppRoutes.ADMIN) }
                        )
                    }

                    composable(AppRoutes.COMPLAINTS) {
                        ComplaintsScreen(
                            userProfileState = userProfileState,
                            myComplaintsState = myComplaintsState,
                            isBusy = isBusy,
                            onSubmitComplaint = onSubmitComplaint,
                            onDeleteComplaint = onDeleteComplaint,
                            isGuest = isGuest,
                            onRequestSignIn = onRequestSignIn
                        )
                    }

                    composable(AppRoutes.PROFILE) {
                        ProfileScreen(
                            userProfileState = userProfileState,
                            fallbackName = fallbackName,
                            fallbackEmail = fallbackEmail,
                            fallbackPhotoUrl = fallbackPhotoUrl,
                            isAdmin = isAdmin,
                            isBusy = isBusy,
                            notificationHelper = notificationHelper,
                            onSaveProfile = onSaveProfile,
                            onOpenNotifications = { navController.navigate(AppRoutes.NOTIFICATIONS) },
                            onOpenDeveloper = { navController.navigate(AppRoutes.DEVELOPER) },
                            onOpenPrivacyPolicy = { navController.navigate(AppRoutes.PRIVACY_POLICY) },
                            onOpenAdminPanel = { navController.navigate(AppRoutes.ADMIN) },
                            onDeleteAccount = onDeleteAccount,
                            isGuest = isGuest,
                            onRequestSignIn = onRequestSignIn
                        )
                    }

                    composable(AppRoutes.UNION_INFO) {
                        UnionInfoScreen(
                            unionInfoState = unionInfoState,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(AppRoutes.EMERGENCY) {
                        EmergencyServicesScreen(
                            emergencyState = emergencyState,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(AppRoutes.PRAYER_TIMES) {
                        PrayerTimetableScreen(
                            prayerTimes = prayerTimes,
                            onSendPrayerAlertPreview = onSendTestNotification,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(AppRoutes.SERVICE_GUIDE) {
                        ServiceGuideScreen(
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(AppRoutes.SERVICE_APPLICATIONS) {
                        ServiceApplicationScreen(
                            userProfileState = userProfileState,
                            myApplicationsState = myServiceApplicationsState,
                            isBusy = isBusy,
                            onSubmitApplication = onSubmitServiceApplication,
                            onDeleteApplication = onDeleteServiceApplication,
                            onBack = { navController.popBackStack() },
                            isGuest = isGuest,
                            onRequestSignIn = onRequestSignIn
                        )
                    }

                    composable(AppRoutes.WARDS) {
                        WardsScreen(
                            wardsState = wardsState,
                            userProfileState = userProfileState,
                            isBusy = isBusy,
                            onSelectUserWard = onSelectUserWard,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(AppRoutes.DEVELOPER) {
                        DeveloperProfileScreen(
                            onBack = { navController.popBackStack() },
                            onOpenPrivacyPolicy = { navController.navigate(AppRoutes.PRIVACY_POLICY) }
                        )
                    }

                    composable(AppRoutes.NOTIFICATIONS) {
                        NotificationsScreen(
                            notificationsFeed = notificationsFeed,
                            notificationHelper = notificationHelper,
                            onSendTestNotification = onSendTestNotification,
                            onMarkAllRead = onMarkAllRead,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(AppRoutes.PRIVACY_POLICY) {
                        PrivacyPolicyScreen(
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(AppRoutes.ADMIN) {
                        AdminPanelScreen(
                            isAdmin = isAdmin,
                            isBusy = isBusy,
                            noticesState = noticesState,
                            allComplaintsState = allComplaintsState,
                            allServiceApplicationsState = allServiceApplicationsState,
                            unionInfoState = unionInfoState,
                            wardsState = wardsState,
                            emergencyState = emergencyState,
                            onCreateOrUpdateNotice = onCreateOrUpdateNotice,
                            onDeleteNotice = onDeleteNotice,
                            onUpdateComplaint = onUpdateComplaint,
                            onUpdateServiceApplication = onUpdateServiceApplication,
                            onSaveUnionInfo = onSaveUnionInfo,
                            onSaveWardInfo = onSaveWardInfo,
                            onAddEmergencyService = onAddEmergencyService,
                            onDeleteEmergencyService = onDeleteEmergencyService,
                            onSeedCloudData = onSeedCloudData,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
