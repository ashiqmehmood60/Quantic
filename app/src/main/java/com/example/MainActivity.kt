package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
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
import com.example.data.PreferencesRepository
import com.example.data.SoundEffectsPlayer
import com.example.data.UserPreferences
import com.example.firebase.AiTutorRepository
import com.example.firebase.AuthHelper
import com.example.firebase.QuantIQRepository
import com.example.firebase.configureAppCheck
import com.example.model.UserProfile
import com.example.ui.components.QuantIQBackground
import com.example.ui.screens.AiTutorScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.GameplayOverlayScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PlayModesScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.theme.QuantIQTheme
import com.example.ui.theme.quantColors
import com.example.viewmodel.AiTutorViewModel
import com.example.viewmodel.GameplayPhase
import com.example.viewmodel.QuantIQViewModel
import com.example.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

private const val ROUTE_HOME = "home"
private const val ROUTE_PLAY = "play"
private const val ROUTE_TUTOR = "tutor"
private const val ROUTE_PROGRESS = "progress"
private const val ROUTE_PROFILE = "profile"

private enum class BottomNavTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME(ROUTE_HOME, R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home),
    PLAY(ROUTE_PLAY, R.string.nav_play, Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports),
    TUTOR(ROUTE_TUTOR, R.string.nav_tutor, Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
    PROGRESS(ROUTE_PROGRESS, R.string.nav_progress, Icons.Filled.Insights, Icons.Outlined.Insights),
    PROFILE(ROUTE_PROFILE, R.string.nav_profile, Icons.Filled.Person, Icons.Outlined.Person)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // App Check MUST run before Compose setContent, ViewModels, or Firebase operations.
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        setContent {
            val prefsRepo = remember { PreferencesRepository(applicationContext) }
            val userPrefs by prefsRepo.preferencesFlow.collectAsStateWithLifecycle(initialValue = UserPreferences())

            QuantIQTheme(themePreference = userPrefs.themePreference) {
                QuantIQAppRoot(
                    prefsRepo = prefsRepo,
                    userPrefs = userPrefs
                )
            }
        }
    }
}

@Composable
private fun QuantIQAppRoot(
    prefsRepo: PreferencesRepository,
    userPrefs: UserPreferences
) {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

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
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            AuthenticatedQuantIQShell(
                currentUserId = user.uid,
                defaultDisplayName = user.displayName ?: "QuantPlayer",
                prefsRepo = prefsRepo,
                userPrefs = userPrefs
            )
        }
    }
}

@Composable
private fun AuthenticatedQuantIQShell(
    currentUserId: String,
    defaultDisplayName: String,
    prefsRepo: PreferencesRepository,
    userPrefs: UserPreferences
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val soundPlayer = remember { SoundEffectsPlayer() }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(userPrefs.soundEnabled) {
        soundPlayer.enabled = userPrefs.soundEnabled
    }
    DisposableEffect(Unit) {
        onDispose { soundPlayer.release() }
    }

    val quantViewModel: QuantIQViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                QuantIQViewModel(
                    repository = QuantIQRepository(db),
                    aiTutorRepository = AiTutorRepository(),
                    soundPlayer = soundPlayer,
                    currentUserId = currentUserId,
                    defaultDisplayName = defaultDisplayName
                )
            }
        }
    )

    val tutorViewModel: AiTutorViewModel = viewModel(
        key = "tutor_$currentUserId",
        factory = viewModelFactory {
            initializer { AiTutorViewModel(AiTutorRepository()) }
        }
    )

    val profileState by quantViewModel.profileState.collectAsStateWithLifecycle()
    val topicStatsState by quantViewModel.topicStatsState.collectAsStateWithLifecycle()
    val sessionsState by quantViewModel.sessionsState.collectAsStateWithLifecycle()
    val mistakesState by quantViewModel.mistakesState.collectAsStateWithLifecycle()
    val leaderboardState by quantViewModel.leaderboardState.collectAsStateWithLifecycle()
    val aiRecommendationState by quantViewModel.aiRecommendationState.collectAsStateWithLifecycle()
    val gameplayPhase by quantViewModel.gameplayPhase.collectAsStateWithLifecycle()
    val actionMessage by quantViewModel.actionMessage.collectAsStateWithLifecycle()

    val tutorMessages by tutorViewModel.messages.collectAsStateWithLifecycle()
    val tutorBusy by tutorViewModel.isBusy.collectAsStateWithLifecycle()
    val practiceSelections by tutorViewModel.practiceSelection.collectAsStateWithLifecycle()

    LaunchedEffect(actionMessage) {
        val msg = actionMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            quantViewModel.clearActionMessage()
        }
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val useNavRail = LocalConfiguration.current.screenWidthDp >= 640

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val profile = (profileState as? UiState.Success)?.data ?: UserProfile(
        userId = currentUserId,
        username = defaultDisplayName
    )
    val topicStats = (topicStatsState as? UiState.Success)?.data.orEmpty()
    val sessions = (sessionsState as? UiState.Success)?.data.orEmpty()
    val mistakes = (mistakesState as? UiState.Success)?.data.orEmpty()

    if (gameplayPhase !is GameplayPhase.Idle) {
        GameplayOverlayScreen(
            phase = gameplayPhase,
            onSelectDifficulty = quantViewModel::updateInstructionDifficulty,
            onToggleAiQuestions = quantViewModel::toggleIncludeAiQuestions,
            onStartGame = quantViewModel::startGameplay,
            onToggleHint = quantViewModel::toggleHint,
            onSelectAnswer = quantViewModel::selectAnswer,
            onNextQuestion = quantViewModel::nextQuestion,
            onAskAiTutor = { question, chosen ->
                quantViewModel.exitGameplay()
                tutorViewModel.explainQuestionFromGame(question, chosen)
                navigateToTab(ROUTE_TUTOR)
            },
            onRetry = {
                val res = (gameplayPhase as? GameplayPhase.Results)?.result
                if (res != null) {
                    quantViewModel.openGameInstructions(res.mode, res.difficulty, res.isDailyChallenge)
                }
            },
            onExit = quantViewModel::exitGameplay
        )
        return
    }

    val quantColors = MaterialTheme.quantColors

    QuantIQBackground {
        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useNavRail) {
                    Column {
                        HorizontalDivider(color = quantColors.cardBorder)
                        NavigationBar(
                            containerColor = quantColors.cardSurface.copy(alpha = 0.96f),
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ) {
                            BottomNavTab.entries.forEach { tab ->
                                val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                                val label = stringResource(tab.labelRes)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = { Text(label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = quantColors.electricBlue,
                                        selectedTextColor = quantColors.electricBlue,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.route}")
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
                if (useNavRail) {
                    NavigationRail(
                        containerColor = quantColors.cardSurface.copy(alpha = 0.95f),
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ) {
                        BottomNavTab.entries.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            val label = stringResource(tab.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = quantColors.electricBlue,
                                    selectedTextColor = quantColors.electricBlue,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("rail_${tab.route}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    if (profileState is UiState.Loading) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    } else {
                        NavHost(
                            navController = navController,
                            startDestination = ROUTE_HOME
                        ) {
                            composable(ROUTE_HOME) {
                                HomeScreen(
                                    profile = profile,
                                    topicStats = topicStats,
                                    onStartMode = { mode, isDaily ->
                                        quantViewModel.openGameInstructions(mode, isDailyChallenge = isDaily)
                                    },
                                    onNavigateToPlay = { navigateToTab(ROUTE_PLAY) },
                                    onNavigateToTutor = { navigateToTab(ROUTE_TUTOR) },
                                    onNavigateToProfile = { navigateToTab(ROUTE_PROFILE) }
                                )
                            }
                            composable(ROUTE_PLAY) {
                                PlayModesScreen(
                                    profile = profile,
                                    topicStats = topicStats,
                                    onSelectMode = { mode, diff ->
                                        quantViewModel.openGameInstructions(mode, difficulty = diff)
                                    }
                                )
                            }
                            composable(ROUTE_TUTOR) {
                                AiTutorScreen(
                                    messages = tutorMessages,
                                    isBusy = tutorBusy,
                                    practiceSelections = practiceSelections,
                                    topicStats = topicStats,
                                    recentMistakes = mistakes,
                                    onSendPrompt = tutorViewModel::sendPrompt,
                                    onGeneratePractice = tutorViewModel::generatePracticeQuestion,
                                    onDiagnoseMistakes = {
                                        tutorViewModel.diagnoseRecurringMistakes(topicStats, mistakes)
                                    },
                                    onExplainMistake = tutorViewModel::explainMistake,
                                    onSelectPracticeAnswer = tutorViewModel::selectPracticeAnswer
                                )
                            }
                            composable(ROUTE_PROGRESS) {
                                ProgressScreen(
                                    currentUserId = currentUserId,
                                    profile = profile,
                                    topicStats = topicStats,
                                    sessions = sessions,
                                    leaderboardState = leaderboardState,
                                    aiRecommendationState = aiRecommendationState,
                                    onRefreshRecommendation = quantViewModel::refreshAiRecommendation,
                                    onStartRecommendedMode = { mode ->
                                        quantViewModel.openGameInstructions(mode)
                                    }
                                )
                            }
                            composable(ROUTE_PROFILE) {
                                ProfileScreen(
                                    profile = profile,
                                    preferences = userPrefs,
                                    onUpdateIdentity = quantViewModel::updateProfileIdentity,
                                    onSoundToggle = { enabled ->
                                        scope.launch { prefsRepo.setSoundEnabled(enabled) }
                                    },
                                    onNotificationsToggle = { enabled ->
                                        scope.launch { prefsRepo.setNotificationsEnabled(enabled) }
                                    },
                                    onThemeSelect = { theme ->
                                        scope.launch { prefsRepo.setThemePreference(theme) }
                                    },
                                    onResetProgress = quantViewModel::resetAllProgress,
                                    onSignOut = {
                                        AuthHelper.signOut(credentialManager = credentialManager, scope = scope)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
