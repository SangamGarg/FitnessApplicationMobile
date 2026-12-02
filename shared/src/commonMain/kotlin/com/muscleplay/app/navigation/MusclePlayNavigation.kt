package com.muscleplay.app.navigation

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.muscleplay.app.core.di.AppContainer
import com.muscleplay.app.feature.auth.OtpVerificationScreen
import com.muscleplay.app.feature.auth.ResetPasswordScreen
import com.muscleplay.app.feature.auth.SignInScreen
import com.muscleplay.app.feature.auth.SignUpScreen
import com.muscleplay.app.feature.analytics.AllCalculatorsScreen
import com.muscleplay.app.feature.analytics.AnalyticsScreen
import com.muscleplay.app.feature.analytics.DynamicCalculatorInputScreen
import com.muscleplay.app.feature.coins.MpCoinsHubScreen
import com.muscleplay.app.feature.diet.DietHomeScreen
import com.muscleplay.app.feature.diet.IngredientScannerScreen
import com.muscleplay.app.feature.games.GameHistoryScreen
import com.muscleplay.app.feature.games.GamesScreen
import com.muscleplay.app.feature.games.RepChallengeScreen
import com.muscleplay.app.feature.games.RewardHistoryScreen
import com.muscleplay.app.feature.games.pushup.PushUpCameraScreen
import com.muscleplay.app.feature.games.squat.SquatCameraScreen
import com.muscleplay.app.feature.home.HomeScreen
import com.muscleplay.app.feature.notification.NotificationCenterScreen
import com.muscleplay.app.feature.onboarding.OnboardingScreen
import com.muscleplay.app.feature.onboarding.UserProfileSetupScreen
import com.muscleplay.app.feature.onboarding.rememberOnboardingPreferences
import com.muscleplay.app.feature.profile.ProfileScreen
import com.muscleplay.app.feature.profile.diagnostics.SelfDiagnosticsScreen
import com.muscleplay.app.feature.profile.gallery.FullPhotoGalleryScreen
import com.muscleplay.app.feature.profile.settings.SettingsScreen
import com.muscleplay.app.feature.profile.support.AiBotSupportScreen
import com.muscleplay.app.feature.profile.support.EmailSupportScreen
import com.muscleplay.app.feature.profile.support.HelpSupportScreen
import com.muscleplay.app.feature.profile.support.PreviousConversationsScreen
import com.muscleplay.app.feature.profile.support.MyTicketsScreen
import com.muscleplay.app.feature.profile.support.RaiseTicketScreen
import com.muscleplay.app.feature.splash.SplashScreen
import com.muscleplay.app.feature.workout.WorkoutScreen

private val OrangePrimary = Color(0xFFFF5722)
private val OrangeSecondary = Color(0xFFFF9800)
private val DarkBackground = Color(0xFF0F0F17)

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val SIGN_IN = "sign_in"
    const val SIGN_UP = "sign_up"
    const val OTP_VERIFICATION = "otp_verification"
    const val USER_PROFILE_SETUP = "user_profile_setup"
    const val RESET_PASSWORD = "reset_password"

    const val DIET_HOME = "diet_home"
    const val INGREDIENT_SCANNER = "ingredient_scanner"

    const val SQUAT_MASTER_ROUTE = "squat_master"
    const val REP_CHALLENGE_ROUTE = "rep_challenge"
    const val PUSH_UP_MASTER_ROUTE = "push_up_master"

    const val PROFILE_GALLERY = "profile_gallery"
    const val PROFILE_DIAGNOSTICS = "profile_diagnostics"
    const val PROFILE_HELP = "profile_help"
    const val PROFILE_SETTINGS = "profile_settings"
    const val PROFILE_RAISE_TICKET = "profile_raise_ticket"
    const val PROFILE_MY_TICKETS = "profile_my_tickets"
    const val PROFILE_COIN_REDEMPTION = "profile_coin_redemption"
    const val PROFILE_EMAIL_SUPPORT = "profile_email_support"
    const val PROFILE_AI_BOT = "profile_ai_bot"
    const val CHAT_PREVIOUS_CONVERSATIONS = "chat_previous_conversations"
    const val NOTIFICATIONS = "notifications"

    const val HOME = "home"
    const val WORKOUTS = "workouts"
    const val GAMES = "games"
    const val REWARD_HISTORY = "reward_history"
    const val GAME_HISTORY = "game_history"
    const val ANALYTICS = "analytics"
    const val ALL_CALCULATORS = "all_calculators"
    const val DYNAMIC_CALCULATOR = "dynamic_calculator/{calcKey}"
    const val PROFILE = "profile"
}

private data class TabItem(
    val route: String,
    val title: String,
)

private val tabs = listOf(
    TabItem(Routes.HOME, "Home"),
    TabItem(Routes.WORKOUTS, "Workouts"),
    TabItem(Routes.GAMES, "Games"),
    TabItem(Routes.ANALYTICS, "Analytics"),
    TabItem(Routes.PROFILE, "Profile")
)

private fun getTabIcon(route: String): ImageVector {
    return when (route) {
        Routes.HOME -> Icons.Filled.Home
        Routes.WORKOUTS -> Icons.Filled.FitnessCenter
        Routes.GAMES -> Icons.Filled.Gamepad
        Routes.ANALYTICS -> Icons.Filled.Analytics
        else -> Icons.Filled.Person
    }
}

@Composable
fun MusclePlayNavigation(
    appContainer: AppContainer,
) {
    val navController = rememberNavController()
    val onboardingPreferences = rememberOnboardingPreferences()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val currentRoute = currentDestination?.route

    val bottomBarHiddenRoutes = setOf(
        Routes.SPLASH,
        Routes.ONBOARDING,
        Routes.SIGN_IN,
        Routes.SIGN_UP,
        Routes.OTP_VERIFICATION,
        Routes.USER_PROFILE_SETUP,
        Routes.RESET_PASSWORD,
        Routes.INGREDIENT_SCANNER,
        Routes.SQUAT_MASTER_ROUTE,
        Routes.REP_CHALLENGE_ROUTE,
        Routes.PUSH_UP_MASTER_ROUTE,
        Routes.PROFILE_GALLERY,
        Routes.PROFILE_DIAGNOSTICS,
        Routes.PROFILE_HELP,
        Routes.PROFILE_SETTINGS,
        Routes.PROFILE_RAISE_TICKET,
        Routes.PROFILE_MY_TICKETS,
        Routes.PROFILE_COIN_REDEMPTION,
        Routes.PROFILE_EMAIL_SUPPORT,
        Routes.PROFILE_AI_BOT,
        Routes.CHAT_PREVIOUS_CONVERSATIONS,
        Routes.DIET_HOME,
        Routes.NOTIFICATIONS,
        Routes.REWARD_HISTORY,
        Routes.GAME_HISTORY,
        Routes.ALL_CALCULATORS,
        Routes.DYNAMIC_CALCULATOR
    )
    var isWorkoutSessionActive by remember { mutableStateOf(false) }

    val pendingNotificationRoute by NotificationIntentHandler.pendingRouteFlow.collectAsState()
    LaunchedEffect(pendingNotificationRoute) {
        pendingNotificationRoute?.let { route ->
            navController.navigate(route)
            NotificationIntentHandler.clearPendingRoute()
        }
    }

    LaunchedEffect(currentRoute) {
        if (currentRoute != Routes.WORKOUTS) {
            isWorkoutSessionActive = false
        }
    }

    val baseRoute = currentRoute?.substringBefore("?")?.substringBefore("/")
    val shouldHideBottomBar =
        isWorkoutSessionActive || currentRoute in bottomBarHiddenRoutes || baseRoute in bottomBarHiddenRoutes

    val selectedIndex = remember(currentDestination) {
        val activeRoute = tabs.firstOrNull { tab ->
            currentDestination?.hierarchy?.any { it.route == tab.route } == true
        }?.route ?: Routes.HOME
        tabs.indexOfFirst { it.route == activeRoute }.coerceAtLeast(0)
    }

    val density = LocalDensity.current
    var barWidthPx by remember { mutableFloatStateOf(0f) }

    val bumpWidthPx = with(density) { 62.dp.toPx() }
    val bumpHeightPx = with(density) { 10.dp.toPx() }
    val cornerRadiusPx = with(density) { 24.dp.toPx() }

    val tabRowInset = 28.dp
    val tabRowInsetPx = with(density) { tabRowInset.toPx() }

    val targetCenterX = if (barWidthPx > 0f) {
        val tabWidth = (barWidthPx - 2f * tabRowInsetPx) / tabs.size
        tabRowInsetPx + (selectedIndex + 0.5f) * tabWidth
    } else 0f

    val animatedCenterX by animateFloatAsState(
        targetValue = targetCenterX, animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow
        ), label = "animatedCenterX"
    )

    val bumpShape =
        remember(animatedCenterX, barWidthPx, bumpWidthPx, bumpHeightPx, cornerRadiusPx) {
            BumpBarShape(
                selectedCenterXPx = animatedCenterX,
                bumpWidthPx = bumpWidthPx,
                bumpHeightPx = bumpHeightPx,
                cornerRadiusPx = cornerRadiusPx
            )
        }

    val isSessionExpired by appContainer.authRepository.tokenStorageManager.onSessionExpired.collectAsState()

    Box(
        modifier = Modifier.fillMaxSize().background(DarkBackground)
    ) {
        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH,
            modifier = Modifier.fillMaxSize()
        ) {
            composable(Routes.SPLASH) {
                SplashScreen(
                    onSplashFinished = {
                        val tokenStorage = appContainer.authRepository.tokenStorageManager
                        val isLoggedIn = !tokenStorage.accessToken.isNullOrBlank()
                        val destination = when {
                            isLoggedIn && tokenStorage.isProfileComplete -> Routes.HOME
                            isLoggedIn && !tokenStorage.isProfileComplete -> Routes.USER_PROFILE_SETUP
                            onboardingPreferences.isOnboardingCompleted() -> Routes.SIGN_IN
                            else -> Routes.ONBOARDING
                        }
                        navController.navigate(destination) {
                            popUpTo(Routes.SPLASH) {
                                inclusive = true
                            }
                        }
                    })
            }
            composable(Routes.ONBOARDING) {
                OnboardingScreen(
                    onOnboardingFinished = {
                        onboardingPreferences.setOnboardingCompleted(true)
                        navController.navigate(Routes.SIGN_IN) {
                            popUpTo(Routes.ONBOARDING) {
                                inclusive = true
                            }
                        }
                    })
            }
            composable(Routes.SIGN_IN) {
                SignInScreen(
                    authRepository = appContainer.authRepository,
                    onSignInSuccess = { isProfileComplete ->
                        val destination =
                            if (isProfileComplete) Routes.HOME else Routes.USER_PROFILE_SETUP
                        navController.navigate(destination) {
                            popUpTo(Routes.SIGN_IN) {
                                inclusive = true
                            }
                        }
                    },
                    onNavigateToSignUp = {
                        navController.navigate(Routes.SIGN_UP)
                    },
                    onNavigateToResetPassword = {
                        navController.navigate(Routes.RESET_PASSWORD)
                    }
                )
            }
            composable(Routes.RESET_PASSWORD) {
                ResetPasswordScreen(
                    authRepository = appContainer.authRepository,
                    onResetSuccess = {
                        navController.navigate(Routes.SIGN_IN) {
                            popUpTo(Routes.SIGN_IN) {
                                inclusive = true
                            }
                        }
                    },
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
            composable(Routes.SIGN_UP) {
                SignUpScreen(
                    authRepository = appContainer.authRepository,
                    onNavigateToOtp = {
                        navController.navigate(Routes.OTP_VERIFICATION)
                    },
                    onNavigateToSignIn = {
                        navController.popBackStack()
                    }
                )
            }
            composable(Routes.OTP_VERIFICATION) {
                OtpVerificationScreen(
                    authRepository = appContainer.authRepository,
                    onOtpVerified = {
                        val isProfileComplete =
                            appContainer.authRepository.tokenStorageManager.isProfileComplete
                        val destination =
                            if (isProfileComplete) Routes.HOME else Routes.USER_PROFILE_SETUP
                        navController.navigate(destination) {
                            popUpTo(Routes.SIGN_IN) {
                                inclusive = true
                            }
                        }
                    },
                    onBack = {
                        navController.popBackStack()
                    })
            }
            composable(Routes.USER_PROFILE_SETUP) {
                UserProfileSetupScreen(
                    authRepository = appContainer.authRepository, onSetupComplete = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.USER_PROFILE_SETUP) {
                                inclusive = true
                            }
                        }
                    })
            }
            composable(Routes.HOME) {
                HomeScreen(
                    dashboardRepository = appContainer.dashboardRepository,
                    userSessionRepository = appContainer.userSessionRepository,
                    notificationRepository = appContainer.notificationRepository,
                    onNavigateToDiet = { navController.navigate(Routes.DIET_HOME) },
                    onNavigateToWorkouts = { navController.navigate(Routes.WORKOUTS) },
                    onNavigateToGames = { navController.navigate(Routes.GAMES) },
                    onNavigateToAnalytics = { navController.navigate(Routes.ANALYTICS) },
                    onNavigateToProfile = { navController.navigate(Routes.PROFILE) },
                    onNavigateToScanner = { navController.navigate(Routes.INGREDIENT_SCANNER) },
                    onNavigateToCoinsHub = { navController.navigate(Routes.PROFILE_COIN_REDEMPTION) },
                    onNavigateToNotifications = { navController.navigate(Routes.NOTIFICATIONS) }
                )
            }
            composable(Routes.DIET_HOME) {
                DietHomeScreen(
                    nutritionRepository = appContainer.nutritionRepository,
                    mealDao = appContainer.mealDao,
                    onNavigateToScanner = { navController.navigate(Routes.INGREDIENT_SCANNER) },
                    onBack = { navController.popBackStack() })
            }
            composable(Routes.INGREDIENT_SCANNER) {
                IngredientScannerScreen(
                    mealDao = appContainer.mealDao, onBack = { navController.popBackStack() })
            }
            composable(Routes.WORKOUTS) {
                WorkoutScreen(
                    exerciseRepository = appContainer.exerciseRepository,
                    repository = appContainer.workoutRepository,
                    onActiveSessionStateChange = { isActive ->
                        isWorkoutSessionActive = isActive
                    })
            }
            composable(Routes.GAMES) {
                GamesScreen(
                    gamesRepository = appContainer.gamesRepository,
                    onPlayGame = { gameId, sessionId ->
                        when (gameId) {
                            "squat_master" -> {
                                navController.navigate(
                                    "${Routes.SQUAT_MASTER_ROUTE}/$sessionId"
                                )
                            }

                            "push_up_master" -> {
                                navController.navigate(
                                    "${Routes.PUSH_UP_MASTER_ROUTE}/$sessionId"
                                )
                            }
                        }
                    },
                    onNavigateToRewardHistory = { navController.navigate(Routes.REWARD_HISTORY) },
                    onNavigateToGameHistory = { navController.navigate(Routes.GAME_HISTORY) }
                )
            }
            composable(Routes.REWARD_HISTORY) {
                RewardHistoryScreen(
                    gamesRepository = appContainer.gamesRepository,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Routes.GAME_HISTORY) {
                GameHistoryScreen(
                    gamesRepository = appContainer.gamesRepository,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Routes.ANALYTICS) {
                AnalyticsScreen(
                    analyticsRepository = appContainer.analyticsRepository,
                    onNavigateToAllCalculators = { navController.navigate(Routes.ALL_CALCULATORS) },
                    onNavigateToCalculatorInput = { calcKey ->
                        navController.navigate("dynamic_calculator/$calcKey")
                    },
                    onNavigateToDietHome = { navController.navigate(Routes.DIET_HOME) }
                )
            }
            composable(Routes.ALL_CALCULATORS) {
                AllCalculatorsScreen(
                    analyticsRepository = appContainer.analyticsRepository,
                    onBack = { navController.popBackStack() },
                    onSelectCalculator = { calcKey ->
                        navController.navigate("dynamic_calculator/$calcKey")
                    }
                )
            }
            composable(
                route = Routes.DYNAMIC_CALCULATOR,
                arguments = listOf(navArgument("calcKey") { type = NavType.StringType })
            ) { backStackEntry ->
                val calcKey = backStackEntry.destination.route?.substringAfterLast("/")
                    ?.takeIf { it != "calcKey" && it.isNotBlank() } ?: "bmi"
                DynamicCalculatorInputScreen(
                    calculatorKey = calcKey,
                    analyticsRepository = appContainer.analyticsRepository,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Routes.PROFILE) {
                ProfileScreen(
                    authRepository = appContainer.authRepository,
                    userSessionRepository = appContainer.userSessionRepository,
                    profileRepository = appContainer.profileRepository,
                    onNavigateToSettings = { navController.navigate(Routes.PROFILE_SETTINGS) },
                    onNavigateToHelp = { navController.navigate(Routes.PROFILE_HELP) },
                    onNavigateToDiagnostics = { navController.navigate(Routes.PROFILE_DIAGNOSTICS) },
                    onNavigateToGallery = { navController.navigate(Routes.PROFILE_GALLERY) },
                    onNavigateToCoinRedemption = { navController.navigate(Routes.PROFILE_COIN_REDEMPTION) },
                    onLogout = {
                        navController.navigate(Routes.SIGN_IN) {
                            popUpTo(Routes.HOME) {
                                inclusive = true
                            }
                        }
                    }
                )
            }
            composable(Routes.PROFILE_COIN_REDEMPTION) {
                MpCoinsHubScreen(
                    walletRepository = appContainer.walletRepository,
                    onBack = {
                        navController.popBackStack()
                    })
            }
            composable(Routes.PROFILE_GALLERY) {
                FullPhotoGalleryScreen(
                    profileRepository = appContainer.profileRepository,
                    onBack = {
                        navController.popBackStack()
                    })
            }
            composable(Routes.PROFILE_DIAGNOSTICS) {
                SelfDiagnosticsScreen(
                    onBack = {
                        navController.popBackStack()
                    })
            }
            composable(Routes.PROFILE_HELP) {
                HelpSupportScreen(
                    supportRepository = appContainer.supportRepository,
                    onBack = {
                        navController.popBackStack()
                    }, onNavigateToAiBot = {
                        navController.navigate(Routes.PROFILE_AI_BOT)
                    }, onNavigateToEmailSupport = {
                        navController.navigate(Routes.PROFILE_EMAIL_SUPPORT)
                    }, onNavigateToRaiseTicket = {
                        navController.navigate(Routes.PROFILE_RAISE_TICKET)
                    }, onNavigateToMyTickets = {
                        navController.navigate(Routes.PROFILE_MY_TICKETS)
                    })
            }
            composable(Routes.PROFILE_EMAIL_SUPPORT) {
                EmailSupportScreen(
                    emailSupportRepository = appContainer.emailSupportRepository,
                    onBack = {
                        navController.popBackStack()
                    })
            }
            composable(
                route = "${Routes.PROFILE_AI_BOT}?conversationId={conversationId}",
                arguments = listOf(
                    navArgument("conversationId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val conversationId = backStackEntry.destination.route
                    ?.substringAfter("conversationId=", "")
                    ?.takeIf { it.isNotBlank() && !it.contains("{") && !it.contains("profile_ai_bot") }
                AiBotSupportScreen(
                    conversationId = conversationId,
                    chatRepository = appContainer.chatRepository,
                    onBack = {
                        navController.popBackStack()
                    },
                    onNavigateRoute = { route ->
                        navController.navigate(route)
                    },
                    onNavigateToPreviousChats = {
                        navController.navigate(Routes.CHAT_PREVIOUS_CONVERSATIONS)
                    }
                )
            }
            composable(Routes.CHAT_PREVIOUS_CONVERSATIONS) {
                PreviousConversationsScreen(
                    chatRepository = appContainer.chatRepository,
                    onBack = {
                        navController.popBackStack()
                    },
                    onSelectConversation = { conversationId ->
                        navController.popBackStack()
                        navController.navigate("${Routes.PROFILE_AI_BOT}?conversationId=$conversationId")
                    }
                )
            }
            composable(Routes.PROFILE_SETTINGS) {
                SettingsScreen(
                    notificationRepository = appContainer.notificationRepository,
                    onBack = {
                        navController.popBackStack()
                    })
            }
            composable(Routes.NOTIFICATIONS) {
                NotificationCenterScreen(
                    notificationRepository = appContainer.notificationRepository,
                    onNavigateToRoute = { route ->
                        if (route.isNotBlank()) navController.navigate(route)
                    },
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
            composable(Routes.PROFILE_RAISE_TICKET) {
                RaiseTicketScreen(
                    ticketRepository = appContainer.ticketRepository,
                    onBack = {
                        navController.popBackStack()
                    }, onViewTickets = {
                        navController.popBackStack()
                        navController.navigate(Routes.PROFILE_MY_TICKETS)
                    })
            }
            composable(Routes.PROFILE_MY_TICKETS) {
                MyTicketsScreen(
                    ticketRepository = appContainer.ticketRepository,
                    onBack = {
                        navController.popBackStack()
                    }, onRaiseTicket = {
                        navController.navigate(Routes.PROFILE_RAISE_TICKET)
                    })
            }
            composable(Routes.REP_CHALLENGE_ROUTE) {
                RepChallengeScreen(
                    onBack = {
                        navController.popBackStack()
                    })
            }
            composable(
                route = "${Routes.SQUAT_MASTER_ROUTE}/{sessionId}",
                arguments = listOf(navArgument("sessionId") { type = NavType.StringType; defaultValue = "" })
            ) { backStackEntry ->
                val sessionId = backStackEntry.destination.route?.substringAfterLast("/")?.takeIf { it != "sessionId" && it.isNotBlank() } ?: ""
                SquatCameraScreen(
                    sessionId = sessionId,
                    onBack = {
                        navController.popBackStack()
                    },
                    onGameCompleted = { _, _ ->
                        navController.popBackStack()
                    }
                )
            }
            composable(Routes.SQUAT_MASTER_ROUTE) {
                SquatCameraScreen(
                    sessionId = "",
                    onBack = {
                        navController.popBackStack()
                    },
                    onGameCompleted = { _, _ ->
                        navController.popBackStack()
                    }
                )
            }
            composable(
                route = "${Routes.PUSH_UP_MASTER_ROUTE}/{sessionId}",
                arguments = listOf(navArgument("sessionId") { type = NavType.StringType; defaultValue = "" })
            ) { backStackEntry ->
                val sessionId = backStackEntry.destination.route?.substringAfterLast("/")?.takeIf { it != "sessionId" && it.isNotBlank() } ?: ""
                PushUpCameraScreen(
                    sessionId = sessionId,
                    onBack = {
                        navController.popBackStack()
                    },
                    onGameCompleted = { _, _ ->
                        navController.popBackStack()
                    }
                )
            }
            composable(Routes.PUSH_UP_MASTER_ROUTE) {
                PushUpCameraScreen(
                    sessionId = "",
                    onBack = {
                        navController.popBackStack()
                    },
                    onGameCompleted = { _, _ ->
                        navController.popBackStack()
                    }
                )
            }
        }

        // Floating Glass App Bottom Bar
        if (!shouldHideBottomBar) {
            Box(
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
                    .onGloballyPositioned { barWidthPx = it.size.width.toFloat() }.clip(bumpShape)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xEE1A1A26), Color(0xEE12121B)
                            )
                        ), shape = bumpShape
                    ).border(
                        width = 1.dp, brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.35f),
                                OrangePrimary.copy(alpha = 0.3f),
                                Color.White.copy(alpha = 0.08f)
                            )
                        ), shape = bumpShape
                    )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().height(58.dp)
                        .padding(horizontal = tabRowInset),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    tabs.forEachIndexed { index, tab ->
                        val selected = index == selectedIndex

                        val iconYOffset by animateDpAsState(
                            targetValue = if (selected) (-5).dp else 0.dp,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                            label = "iconY"
                        )

                        Box(
                            modifier = Modifier.weight(1f).fillMaxHeight().clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }, contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.offset(y = iconYOffset)
                            ) {
                                if (selected) {
                                    Box(
                                        modifier = Modifier.size(40.dp).clip(CircleShape)
                                            .background(
                                                brush = Brush.linearGradient(
                                                    colors = listOf(OrangePrimary, OrangeSecondary)
                                                )
                                            ), contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = getTabIcon(tab.route),
                                            contentDescription = tab.title,
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = getTabIcon(tab.route),
                                        contentDescription = tab.title,
                                        tint = Color.White.copy(alpha = 0.45f),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Non-cancelable Session Expired Dialog when Refresh Token returns 401
        if (isSessionExpired) {
            AlertDialog(
                onDismissRequest = { /* Non-cancelable */ },
                properties = DialogProperties(
                    dismissOnBackPress = false,
                    dismissOnClickOutside = false
                ),
                shape = RoundedCornerShape(28.dp),
                containerColor = Color(0xFF181824),
                icon = {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(OrangePrimary.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LockReset,
                            contentDescription = "Session Expired",
                            tint = OrangeSecondary,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                },
                title = {
                    Text(
                        text = "Session Expired",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                text = {
                    Text(
                        text = "Your session has expired. For your security, please sign in again to continue using MusclePlay.\n\nYour fitness progress and MP Coins are safe.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            appContainer.authRepository.tokenStorageManager.clearSession()
                            appContainer.authRepository.tokenStorageManager.resetSessionExpired()
                            navController.navigate(Routes.SIGN_IN) {
                                popUpTo(0) {
                                    inclusive = true
                                }
                            }
                        },
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = OrangePrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            text = "Sign In Again",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color.White
                        )
                    }
                }
            )
        }
    }
}

private class BumpBarShape(
    private val selectedCenterXPx: Float,
    private val bumpWidthPx: Float,
    private val bumpHeightPx: Float,
    private val cornerRadiusPx: Float,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val path = Path().apply {
            val width = size.width
            val height = size.height
            val r = cornerRadiusPx
            val bW = bumpWidthPx
            val bH = bumpHeightPx

            val minCenter = r + bW / 2f
            val maxCenter = width - r - bW / 2f
            val cX = if (maxCenter > minCenter) {
                selectedCenterXPx.coerceIn(minCenter, maxCenter)
            } else {
                width / 2f
            }

            val leftX = cX - bW / 2f
            val rightX = cX + bW / 2f

            moveTo(r, 0f)

            lineTo(leftX, 0f)

            cubicTo(
                leftX + (rightX - leftX) * 0.25f, 0f, leftX + (rightX - leftX) * 0.25f, -bH, cX, -bH
            )
            cubicTo(
                rightX - (rightX - leftX) * 0.25f,
                -bH,
                rightX - (rightX - leftX) * 0.25f,
                0f,
                rightX,
                0f
            )

            lineTo(width - r, 0f)

            arcTo(
                rect = Rect(width - 2 * r, 0f, width, 2 * r),
                startAngleDegrees = -90f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false
            )

            lineTo(width, height - r)

            arcTo(
                rect = Rect(width - 2 * r, height - 2 * r, width, height),
                startAngleDegrees = 0f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false
            )

            lineTo(r, height)

            arcTo(
                rect = Rect(0f, height - 2 * r, 2 * r, height),
                startAngleDegrees = 90f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false
            )

            lineTo(0f, r)

            arcTo(
                rect = Rect(0f, 0f, 2 * r, 2 * r),
                startAngleDegrees = 180f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false
            )

            close()
        }
        return Outline.Generic(path)
    }
}
