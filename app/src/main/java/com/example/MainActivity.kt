package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ai.configureAppCheck
import com.example.data.FirestoreProfileRepository
import com.example.data.PreferencesRepository
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOut
import com.example.ui.components.AiSettingsDialog
import com.example.ui.components.AppNavigationDrawerSheet
import com.example.ui.components.BeginnerTutorSheet
import com.example.ui.components.DomainSelectorSheet
import com.example.ui.components.PrivacySecurityPolicySheet
import com.example.ui.components.StreakMilestoneDialog
import com.example.ui.components.TopDomainHeaderBar
import com.example.ui.screens.AptitudeRoundScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.MockInterviewScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.TechAndCodeScreen
import com.example.ui.screens.VerbalRoundScreen
import com.example.ui.theme.ITCrackTheme
import com.example.viewmodel.MainViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

object AppRoutes {
    const val ROADMAP = "roadmap"
    const val VERBAL = "verbal"
    const val APTITUDE = "aptitude"
    const val TECH_CODE = "tech_code"
    const val MOCK = "mock"
    const val PROFILE = "profile"
}

private data class NavDestinationItem(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val navDestinations = listOf(
    NavDestinationItem(
        route = AppRoutes.ROADMAP,
        labelRes = R.string.nav_roadmap,
        selectedIcon = Icons.Filled.Dashboard,
        unselectedIcon = Icons.Outlined.Dashboard,
        testTag = "nav_roadmap"
    ),
    NavDestinationItem(
        route = AppRoutes.VERBAL,
        labelRes = R.string.nav_verbal,
        selectedIcon = Icons.Filled.RecordVoiceOver,
        unselectedIcon = Icons.Outlined.RecordVoiceOver,
        testTag = "nav_verbal"
    ),
    NavDestinationItem(
        route = AppRoutes.APTITUDE,
        labelRes = R.string.nav_aptitude,
        selectedIcon = Icons.Filled.Calculate,
        unselectedIcon = Icons.Outlined.Calculate,
        testTag = "nav_aptitude"
    ),
    NavDestinationItem(
        route = AppRoutes.TECH_CODE,
        labelRes = R.string.nav_tech_code,
        selectedIcon = Icons.Filled.Code,
        unselectedIcon = Icons.Outlined.Code,
        testTag = "nav_tech_code"
    ),
    NavDestinationItem(
        route = AppRoutes.MOCK,
        labelRes = R.string.nav_mock,
        selectedIcon = Icons.Filled.Mic,
        unselectedIcon = Icons.Outlined.Mic,
        testTag = "nav_mock"
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before UI or ViewModel creation
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            val appContext = applicationContext
            val localPrefsRepo = remember(appContext) { PreferencesRepository(appContext) }
            val localPrefs by localPrefsRepo.stateFlow.collectAsStateWithLifecycle(
                initialValue = com.example.data.UserPreferencesState()
            )

            ITCrackTheme(darkTheme = localPrefs.isDarkTheme) {
                ITCrackRoot(
                    appContext = appContext,
                    localPrefsRepo = localPrefsRepo
                )
            }
        }
    }
}

@Composable
private fun ITCrackRoot(
    appContext: android.content.Context,
    localPrefsRepo: PreferencesRepository
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val signedInUser = currentUser
    if (signedInUser == null) {
        AuthScreen(
            onAuthSuccess = {
                currentUser = Firebase.auth.currentUser
            }
        )
    } else {
        val uid = signedInUser.uid
        val displayName = signedInUser.displayName?.takeIf { it.isNotBlank() }
            ?: signedInUser.email?.substringBefore("@")
            ?: "ITCrack Learner"
        val email = signedInUser.email
        val photoUrl = signedInUser.photoUrl?.toString()

        key(uid) {
            val profileRepo = remember(appContext, uid) { FirestoreProfileRepository(appContext) }
            val factory = remember(appContext, uid) {
                viewModelFactory {
                    initializer {
                        MainViewModel(
                            appContext = appContext,
                            profileRepo = profileRepo,
                            prefsRepo = localPrefsRepo,
                            currentUserId = uid,
                            accountDisplayName = displayName,
                            accountEmail = email,
                            accountPhotoUrl = photoUrl
                        )
                    }
                }
            }
            val viewModel: MainViewModel = viewModel(key = uid, factory = factory)

            ITCrackAppShell(
                viewModel = viewModel,
                onSignOut = {
                    signOut(
                        credentialManager = credentialManager,
                        scope = scope,
                        onSignOutComplete = { currentUser = null }
                    )
                }
            )
        }
    }
}

@Composable
private fun ITCrackAppShell(
    viewModel: MainViewModel,
    onSignOut: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppRoutes.ROADMAP

    val prefs by viewModel.prefsState.collectAsStateWithLifecycle()
    val roadmapTasks by viewModel.roadmapTasks.collectAsStateWithLifecycle()
    val syncState by viewModel.profileSyncState.collectAsStateWithLifecycle()
    val streakMilestonePopup by viewModel.streakMilestonePopup.collectAsStateWithLifecycle()

    val pitchDuration by viewModel.pitchDurationSec.collectAsStateWithLifecycle()
    val pitchRemaining by viewModel.pitchRemainingSec.collectAsStateWithLifecycle()
    val isTimerRunning by viewModel.isPitchTimerRunning.collectAsStateWithLifecycle()
    val pitchAiState by viewModel.pitchAiState.collectAsStateWithLifecycle()
    val explainerAiState by viewModel.explainerAiState.collectAsStateWithLifecycle()
    val emailAiState by viewModel.emailAiState.collectAsStateWithLifecycle()
    val aptitudeAiState by viewModel.aptitudeAiState.collectAsStateWithLifecycle()
    val tutorMessages by viewModel.tutorMessages.collectAsStateWithLifecycle()
    val tutorState by viewModel.tutorState.collectAsStateWithLifecycle()
    val codeReviewState by viewModel.codeReviewState.collectAsStateWithLifecycle()
    val mockPersona by viewModel.mockPersona.collectAsStateWithLifecycle()
    val mockMessages by viewModel.mockMessages.collectAsStateWithLifecycle()
    val mockTurnState by viewModel.mockTurnState.collectAsStateWithLifecycle()
    val scorecardState by viewModel.scorecardState.collectAsStateWithLifecycle()

    val peerDuration by viewModel.peerDurationSec.collectAsStateWithLifecycle()
    val peerRemaining by viewModel.peerRemainingSec.collectAsStateWithLifecycle()
    val isPeerRunning by viewModel.isPeerTimerRunning.collectAsStateWithLifecycle()
    val peerPhase by viewModel.peerTurnPhase.collectAsStateWithLifecycle()
    val exportMessage by viewModel.exportStatusMessage.collectAsStateWithLifecycle()
    val isSavingProfile by viewModel.isSavingProfile.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(exportMessage) {
        exportMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearExportMessage()
        }
    }

    val pdfExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            viewModel.exportSummaryPdf(uri)
        }
    }

    fun launchPdfExport() {
        val safeDomain = prefs.selectedDomain.shortTitle.replace(" ", "_").replace("/", "_")
        pdfExportLauncher.launch("ITCrack_${safeDomain}_Readiness_Report.pdf")
    }

    var showDomainSheet by remember { mutableStateOf(false) }
    var showAiSettings by remember { mutableStateOf(false) }
    var showBeginnerTutor by remember { mutableStateOf(false) }
    var showPrivacyHelp by remember { mutableStateOf(false) }
    var techCodeInitialSection by remember { mutableIntStateOf(0) }
    var mockInitialTab by remember { mutableIntStateOf(0) }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val drawerScope = rememberCoroutineScope()

    fun navigateSingleTop(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AppNavigationDrawerSheet(
                prefs = prefs,
                currentRoute = currentRoute,
                completedTasksCount = roadmapTasks.count { it.id in prefs.completedTaskIds },
                totalTasksCount = roadmapTasks.size,
                onNavigateRoute = { route ->
                    drawerScope.launch { drawerState.close() }
                    navigateSingleTop(route)
                },
                onNavigateToMockSection = { tab ->
                    mockInitialTab = tab
                    drawerScope.launch { drawerState.close() }
                    navigateSingleTop(AppRoutes.MOCK)
                },
                onNavigateToTechSection = { sec ->
                    techCodeInitialSection = sec
                    drawerScope.launch { drawerState.close() }
                    navigateSingleTop(AppRoutes.TECH_CODE)
                },
                onSelectDomain = { domain ->
                    viewModel.selectDomain(domain)
                    drawerScope.launch { drawerState.close() }
                },
                onExportPdf = {
                    drawerScope.launch { drawerState.close() }
                    launchPdfExport()
                },
                onOpenBeginnerTutor = {
                    drawerScope.launch { drawerState.close() }
                    showBeginnerTutor = true
                },
                onToggleTheme = viewModel::toggleTheme,
                onOpenAiSettings = {
                    drawerScope.launch { drawerState.close() }
                    showAiSettings = true
                },
                onOpenPrivacyHelp = {
                    drawerScope.launch { drawerState.close() }
                    showPrivacyHelp = true
                }
            )
        }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 700.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (useNavigationRail) {
                    NavigationRail {
                        navDestinations.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateSingleTop(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(item.labelRes),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier.weight(1f),
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    topBar = {
                        TopDomainHeaderBar(
                            selectedDomain = prefs.selectedDomain,
                            aiProviderMode = prefs.aiProviderMode,
                            isDarkTheme = prefs.isDarkTheme,
                            displayName = prefs.displayName.ifBlank { viewModel.accountDisplayName },
                            streakDays = prefs.streakDays,
                            onOpenDrawer = { drawerScope.launch { drawerState.open() } },
                            onOpenAccountProfile = { navigateSingleTop(AppRoutes.PROFILE) },
                            onOpenDomainSelector = { showDomainSheet = true },
                            onOpenAiSettings = { showAiSettings = true },
                            onToggleTheme = viewModel::toggleTheme
                        )
                    },
                    bottomBar = {
                        if (!useNavigationRail) {
                            NavigationBar {
                                navDestinations.forEach { item ->
                                    val selected = currentRoute == item.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateSingleTop(item.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = stringResource(item.labelRes)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = stringResource(item.labelRes),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        modifier = Modifier.testTag(item.testTag)
                                    )
                                }
                            }
                        }
                    },
                    floatingActionButton = {
                        if (currentRoute != AppRoutes.MOCK && currentRoute != AppRoutes.PROFILE) {
                            FloatingActionButton(
                                onClick = { showBeginnerTutor = true },
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary,
                                modifier = Modifier.testTag("fab_beginner_tutor")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Psychology,
                                    contentDescription = stringResource(R.string.cd_beginner_tutor)
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = AppRoutes.ROADMAP,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                    composable(AppRoutes.ROADMAP) {
                        DashboardScreen(
                            prefs = prefs,
                            roadmapTasks = roadmapTasks,
                            onSelectDomain = viewModel::selectDomain,
                            onSelectTimeline = viewModel::selectTimeline,
                            onSelectCompany = viewModel::selectCompanyTrack,
                            onToggleTask = viewModel::toggleTask,
                            onNavigateToRound = { round ->
                                when (round) {
                                    1 -> navigateSingleTop(AppRoutes.VERBAL)
                                    2 -> navigateSingleTop(AppRoutes.APTITUDE)
                                    3 -> {
                                        techCodeInitialSection = 0
                                        navigateSingleTop(AppRoutes.TECH_CODE)
                                    }
                                    4 -> {
                                        techCodeInitialSection = 1
                                        navigateSingleTop(AppRoutes.TECH_CODE)
                                    }
                                    5 -> {
                                        mockInitialTab = 0
                                        navigateSingleTop(AppRoutes.MOCK)
                                    }
                                    6 -> {
                                        mockInitialTab = 1
                                        navigateSingleTop(AppRoutes.MOCK)
                                    }
                                }
                            },
                            onExportPdf = ::launchPdfExport,
                            onOpenStreakPopup = viewModel::openStreakPopupManually,
                            onOpenAccountProfile = { navigateSingleTop(AppRoutes.PROFILE) }
                        )
                    }

                    composable(AppRoutes.VERBAL) {
                        VerbalRoundScreen(
                            domain = prefs.selectedDomain,
                            pitchDurationSec = pitchDuration,
                            pitchRemainingSec = pitchRemaining,
                            isTimerRunning = isTimerRunning,
                            pitchAiState = pitchAiState,
                            explainerAiState = explainerAiState,
                            emailAiState = emailAiState,
                            onSelectPitchDuration = viewModel::setPitchDuration,
                            onToggleTimer = viewModel::togglePitchTimer,
                            onResetTimer = viewModel::resetPitchTimer,
                            onPolishPitch = viewModel::polishPitch,
                            onEvaluateExplainer = viewModel::evaluateFourSentenceExplainer,
                            onEvaluateEmail = viewModel::evaluateBusinessEmail
                        )
                    }

                    composable(AppRoutes.APTITUDE) {
                        AptitudeRoundScreen(
                            solvedCount = prefs.aptitudeSolved,
                            correctCount = prefs.aptitudeCorrect,
                            aiState = aptitudeAiState,
                            onRecordAttempt = viewModel::recordAptitudeAttempt,
                            onAskAiBreakdown = viewModel::explainAptitudeDeeply,
                            onClearAi = viewModel::clearAptitudeAi
                        )
                    }

                    composable(AppRoutes.TECH_CODE) {
                        TechAndCodeScreen(
                            domain = prefs.selectedDomain,
                            initialSection = techCodeInitialSection,
                            masteredCardIds = prefs.masteredCardIds,
                            codeReviewState = codeReviewState,
                            onToggleCardMastered = viewModel::toggleCardMastered,
                            onRecordTechAttempt = viewModel::recordTechAttempt,
                            onReviewCode = viewModel::reviewCode,
                            onOpenBeginnerTutor = { showBeginnerTutor = true }
                        )
                    }

                    composable(AppRoutes.MOCK) {
                        MockInterviewScreen(
                            domain = prefs.selectedDomain,
                            initialTab = mockInitialTab,
                            savedResume = prefs.savedResume,
                            savedScorecards = prefs.savedScorecards,
                            persona = mockPersona,
                            messages = mockMessages,
                            turnState = mockTurnState,
                            scorecardState = scorecardState,
                            peerSessions = prefs.peerSessions,
                            practicedPeerPromptIds = prefs.practicedPeerPromptIds,
                            peerDurationSec = peerDuration,
                            peerRemainingSec = peerRemaining,
                            isPeerTimerRunning = isPeerRunning,
                            peerTurnPhase = peerPhase,
                            onSelectPersona = viewModel::selectMockPersona,
                            onStartInterview = viewModel::startMockInterview,
                            onSendAnswer = viewModel::sendMockAnswer,
                            onGenerateScorecard = viewModel::generateMockScorecard,
                            onExportPdf = ::launchPdfExport,
                            onSchedulePeerSession = viewModel::schedulePeerSession,
                            onTogglePeerSessionCompleted = viewModel::togglePeerSessionCompleted,
                            onDeletePeerSession = viewModel::deletePeerSession,
                            onTogglePeerPromptPracticed = viewModel::togglePeerPromptPracticed,
                            onSetPeerTimer = viewModel::setPeerTimerDuration,
                            onTogglePeerTimer = viewModel::togglePeerTimer,
                            onResetPeerTimer = viewModel::resetPeerTimer,
                            onSwapPeerPhase = viewModel::swapPeerPhase
                        )
                    }

                    composable(AppRoutes.PROFILE) {
                        ProfileScreen(
                            prefs = prefs,
                            roadmapTasks = roadmapTasks,
                            syncState = syncState,
                            isSavingProfile = isSavingProfile,
                            onSaveProfile = viewModel::saveStudentProfile,
                            onRetrySync = viewModel::syncUserProfileOnOpen,
                            onOpenStreakPopup = viewModel::openStreakPopupManually,
                            onNavigateBack = {
                                if (!navController.popBackStack()) {
                                    navigateSingleTop(AppRoutes.ROADMAP)
                                }
                            },
                            onSignOut = onSignOut
                        )
                    }
                }
            }
        }
    }

    streakMilestonePopup?.let { milestone ->
        val completedCount = roadmapTasks.count { it.id in prefs.completedTaskIds }
        StreakMilestoneDialog(
            milestone = milestone,
            completedTasksCount = completedCount,
            totalTasksCount = roadmapTasks.size,
            profileCompleted = prefs.profileCompleted,
            onOpenProfile = {
                viewModel.dismissStreakPopup()
                navigateSingleTop(AppRoutes.PROFILE)
            },
            onSendNotification = viewModel::postStreakNotification,
            onDismiss = viewModel::dismissStreakPopup
        )
    }

    if (showDomainSheet) {
        DomainSelectorSheet(
            selectedDomain = prefs.selectedDomain,
            onSelectDomain = viewModel::selectDomain,
            onDismiss = { showDomainSheet = false }
        )
    }

    if (showAiSettings) {
        AiSettingsDialog(
            currentMode = prefs.aiProviderMode,
            currentApiKey = prefs.byokApiKey,
            onSave = viewModel::updateAiSettings,
            onDismiss = { showAiSettings = false }
        )
    }

    if (showBeginnerTutor) {
        BeginnerTutorSheet(
            domain = prefs.selectedDomain,
            messages = tutorMessages,
            tutorState = tutorState,
            onAsk = viewModel::askBeginnerTutor,
            onDismiss = { showBeginnerTutor = false }
        )
    }

    if (showPrivacyHelp) {
        PrivacySecurityPolicySheet(
            onDismiss = { showPrivacyHelp = false }
        )
    }
    }
}
