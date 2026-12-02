package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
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
import com.example.auth.AuthScreen
import com.example.auth.signOutUser
import com.example.data.FitnessCatalog
import com.example.data.FitnessRepository
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.ui.components.AddCustomWaterDialog
import com.example.ui.components.AddCustomWorkoutDialog
import com.example.ui.components.AddMealDialog
import com.example.ui.components.GuidedWorkoutSheet
import com.example.ui.components.ProfileGoalDialog
import com.example.ui.screens.DietPlansScreen
import com.example.ui.screens.NourishScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.screens.TrainScreen
import com.example.ui.theme.FormaTheme
import com.example.viewmodel.FormaViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

const val ROUTE_TODAY = "today"
const val ROUTE_TRAIN = "train"
const val ROUTE_NOURISH = "nourish"
const val ROUTE_PLANS = "plans"

data class NavDestinationItem(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navDestinations = listOf(
    NavDestinationItem(ROUTE_TODAY, R.string.nav_today, Icons.Filled.CalendarToday, Icons.Outlined.CalendarToday),
    NavDestinationItem(ROUTE_TRAIN, R.string.nav_train, Icons.Filled.FitnessCenter, Icons.Outlined.FitnessCenter),
    NavDestinationItem(ROUTE_NOURISH, R.string.nav_nourish, Icons.Filled.WaterDrop, Icons.Outlined.WaterDrop),
    NavDestinationItem(ROUTE_PLANS, R.string.nav_plans, Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FormaTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        val uid = user.uid
        val displayName = user.displayName ?: "Athlete"
        key(uid) {
            FormaMainShell(
                currentUserId = uid,
                initialDisplayName = displayName
            )
        }
    }
}

@Composable
fun FormaMainShell(
    currentUserId: String,
    initialDisplayName: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: FormaViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                FormaViewModel(
                    repository = FitnessRepository(db),
                    currentUserId = currentUserId,
                    initialDisplayName = initialDisplayName
                )
            }
        }
    )

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_TODAY

    val selectedDateKey by viewModel.selectedDateKey.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val workoutLogsState by viewModel.workoutLogsState.collectAsStateWithLifecycle()
    val mealLogsState by viewModel.mealLogsState.collectAsStateWithLifecycle()
    val waterLogsState by viewModel.waterLogsState.collectAsStateWithLifecycle()
    val activeSession by viewModel.activeSession.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(feedbackMessage) {
        val msg = feedbackMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedbackMessage()
        }
    }

    var showAddMealDialog by remember { mutableStateOf(false) }
    var showAddWorkoutDialog by remember { mutableStateOf(false) }
    var showCustomWaterDialog by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }

    val dateLabel = viewModel.formatDisplayDate(selectedDateKey)
    val isToday = dateLabel == "Today"

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        navDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val label = stringResource(dest.labelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) }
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
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        navDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val label = stringResource(dest.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) }
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_TODAY,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp)
                    ) {
                        composable(ROUTE_TODAY) {
                            TodayScreen(
                                dateLabel = dateLabel,
                                isToday = isToday,
                                selectedDateKey = selectedDateKey,
                                profileState = profileState,
                                mealLogsState = mealLogsState,
                                waterLogsState = waterLogsState,
                                workoutLogsState = workoutLogsState,
                                onPreviousDay = { viewModel.shiftDate(-1) },
                                onNextDay = { viewModel.shiftDate(1) },
                                onJumpToday = { viewModel.resetToToday() },
                                onOpenProfileDialog = { showProfileDialog = true },
                                onAddWater = { ml -> viewModel.addWater(ml) },
                                onOpenCustomWaterDialog = { showCustomWaterDialog = true },
                                onOpenAddMealDialog = { showAddMealDialog = true },
                                onNavigateToTrain = { navigateToTab(ROUTE_TRAIN) },
                                onNavigateToNourish = { navigateToTab(ROUTE_NOURISH) },
                                onNavigateToPlans = { navigateToTab(ROUTE_PLANS) },
                                onQuickStartWorkout = {
                                    viewModel.startWorkoutProgram(FitnessCatalog.workoutPrograms.first())
                                }
                            )
                        }
                        composable(ROUTE_TRAIN) {
                            TrainScreen(
                                workoutLogsState = workoutLogsState,
                                onStartProgram = { program -> viewModel.startWorkoutProgram(program) },
                                onOpenCustomWorkoutDialog = { showAddWorkoutDialog = true },
                                onDeleteWorkoutLog = { id -> viewModel.deleteWorkoutLog(id) }
                            )
                        }
                        composable(ROUTE_NOURISH) {
                            NourishScreen(
                                dateLabel = dateLabel,
                                isToday = isToday,
                                profileState = profileState,
                                mealLogsState = mealLogsState,
                                waterLogsState = waterLogsState,
                                onPreviousDay = { viewModel.shiftDate(-1) },
                                onNextDay = { viewModel.shiftDate(1) },
                                onJumpToday = { viewModel.resetToToday() },
                                onOpenAddMealDialog = { showAddMealDialog = true },
                                onLogQuickPreset = { preset -> viewModel.logQuickPreset(preset) },
                                onDeleteMealLog = { id -> viewModel.deleteMealLog(id) },
                                onAddWater = { ml -> viewModel.addWater(ml) },
                                onOpenCustomWaterDialog = { showCustomWaterDialog = true },
                                onDeleteWaterLog = { id -> viewModel.deleteWaterLog(id) }
                            )
                        }
                        composable(ROUTE_PLANS) {
                            DietPlansScreen(
                                profileState = profileState,
                                onActivatePersona = { persona -> viewModel.activateDietPersona(persona) },
                                onLogPlannedMeal = { meal -> viewModel.logPlannedMeal(meal) }
                            )
                        }
                    }
                }
            }
        }
    }

    activeSession?.let { session ->
        GuidedWorkoutSheet(
            session = session,
            onTogglePause = { viewModel.toggleWorkoutTimer() },
            onSkipPhase = { viewModel.skipToNextPhase() },
            onFinishAndSave = { notes -> viewModel.finishAndSaveActiveWorkout(notes) },
            onCancel = { viewModel.cancelActiveWorkout() }
        )
    }

    if (showAddMealDialog) {
        AddMealDialog(
            onDismiss = { showAddMealDialog = false },
            onSave = { name, type, cal, p, c, f ->
                showAddMealDialog = false
                viewModel.logMeal(name, type, cal, p, c, f)
            }
        )
    }

    if (showAddWorkoutDialog) {
        AddCustomWorkoutDialog(
            onDismiss = { showAddWorkoutDialog = false },
            onSave = { title, cat, dur, cal, ex, notes ->
                showAddWorkoutDialog = false
                viewModel.logCustomWorkout(title, cat, dur, cal, ex, notes)
            }
        )
    }

    if (showCustomWaterDialog) {
        AddCustomWaterDialog(
            onDismiss = { showCustomWaterDialog = false },
            onSave = { ml ->
                showCustomWaterDialog = false
                viewModel.addWater(ml)
            }
        )
    }

    if (showProfileDialog) {
        val currentProfile = (profileState as? UiState.Success)?.data ?: UserProfile()
        ProfileGoalDialog(
            profile = currentProfile,
            onDismiss = { showProfileDialog = false },
            onSave = { name, w, h, age, gender, activity, goal, waterMl ->
                showProfileDialog = false
                viewModel.updateProfileAndRecalculate(name, w, h, age, gender, activity, goal, waterMl)
            },
            onSignOut = {
                showProfileDialog = false
                signOutUser(credentialManager, scope)
            }
        )
    }
}
