package com.muscleplay.app.feature.home

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Height
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.muscleplay.app.core.network.auth.UserProfile
import com.muscleplay.app.core.network.auth.UserSessionRepository
import com.muscleplay.app.core.network.dto.ActivitySummaryResponseDto
import com.muscleplay.app.core.network.dto.DailyNutritionHomeSummaryResponse
import com.muscleplay.app.core.network.dto.DashboardResponseDto
import com.muscleplay.app.core.network.dto.WorkoutAnalyticsOverviewResponse
import com.muscleplay.app.feature.home.data.DashboardRepository
import com.muscleplay.app.feature.notification.data.NotificationRepository
import kotlinx.coroutines.launch

private val OrangePrimary = Color(0xFFFF5722)
private val OrangeSecondary = Color(0xFFFF9800)
private val OrangeGlow = Color(0xFFFF3D00)
private val DarkBackground = Color(0xFF0F0F17)
private val CardBackground = Color(0xFF181824)
private val CardBorderColor = Color(0xFF2A283A)
private val CyanAccent = Color(0xFF00E5FF)
private val GreenAccent = Color(0xFF00E676)
private val BlueAccent = Color(0xFF2979FF)
private val GoldAccent = Color(0xFFFFD700)
private val TextMuted = Color(0xFF9E9B9E)

@Composable
fun HomeScreen(
    dashboardRepository: DashboardRepository? = null,
    userSessionRepository: UserSessionRepository? = null,
    notificationRepository: NotificationRepository? = null,
    onNavigateToDiet: () -> Unit = {},
    onNavigateToWorkouts: () -> Unit = {},
    onNavigateToGames: () -> Unit = {},
    onNavigateToAnalytics: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onNavigateToScanner: () -> Unit = {},
    onNavigateToCoinsHub: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
) {
    val coroutineScope = rememberCoroutineScope()
    val sessionProfile by (userSessionRepository?.userProfile?.collectAsState()
        ?: remember { mutableStateOf(null) })

    val viewModel = remember(dashboardRepository) {
        dashboardRepository?.let { DashboardViewModel(it, coroutineScope) }
    }

    val uiState by (viewModel?.uiState?.collectAsState() ?: remember {
        mutableStateOf<DashboardUiState>(DashboardUiState.Loading)
    })

    LaunchedEffect(Unit) {
        viewModel?.loadDashboard(isRefresh = false)
    }

    com.muscleplay.app.core.network.notification.RequestNotificationPermissionEffect(
        onRequestCompleted = {
            coroutineScope.launch {
                notificationRepository?.registerCurrentDevice()
            }
        })

    Box(
        modifier = Modifier.fillMaxSize().background(DarkBackground)
    ) {
        val currentDashboardData = (uiState as? DashboardUiState.Success)?.data

        // 1. Fixed Non-Scrollable Background Image covering top 40% of screen height behind notification bar
        if (!currentDashboardData?.imageUrl.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.40f)
                    .align(Alignment.TopCenter)
            ) {
                AsyncImage(
                    model = currentDashboardData.imageUrl,
                    contentDescription = "Dashboard Background Image",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Gradient overlay blending image smoothly into DarkBackground
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    DarkBackground.copy(alpha = 0.35f),
                                    DarkBackground.copy(alpha = 0.75f),
                                    DarkBackground
                                )
                            )
                        )
                )
            }
        } else {
            // Ambient background gradient glow fallback
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(OrangeGlow.copy(alpha = 0.25f), Color.Transparent),
                        center = Offset(w * 0.85f, h * 0.15f),
                        radius = w * 0.8f
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(OrangeSecondary.copy(alpha = 0.15f), Color.Transparent),
                        center = Offset(w * 0.15f, h * 0.75f),
                        radius = w * 0.7f
                    )
                )
            }
        }

        Scaffold(
            containerColor = Color.Transparent
        ) { innerPadding ->
            when (val state = uiState) {
                is DashboardUiState.Loading -> {
                    DashboardLoadingSkeleton(
                        modifier = Modifier.fillMaxSize().padding(innerPadding)
                    )
                }

                is DashboardUiState.Error -> {
                    val sanitizedMessage = state.message.takeIf {
                        it.isNotBlank() &&
                                !it.contains("http", ignoreCase = true) &&
                                !it.contains("timeout has expired", ignoreCase = true) &&
                                !it.contains("Exception", ignoreCase = true)
                    }
                        ?: "Unable to load dashboard data right now. Please check your connection and try again."

                    DashboardErrorScreen(
                        message = sanitizedMessage,
                        onRetry = { viewModel?.loadDashboard() },
                        modifier = Modifier.fillMaxSize().padding(innerPadding)
                    )
                }

                is DashboardUiState.Empty -> {
                    DashboardErrorScreen(
                        message = "No dashboard data available yet.",
                        onRetry = { viewModel?.loadDashboard() },
                        modifier = Modifier.fillMaxSize().padding(innerPadding)
                    )
                }

                is DashboardUiState.Success -> {
                    val data = state.data
                    DashboardContent(
                        data = data,
                        sessionProfile = sessionProfile,
                        onNavigateToDiet = onNavigateToDiet,
                        onNavigateToWorkouts = onNavigateToWorkouts,
                        onNavigateToGames = onNavigateToGames,
                        onNavigateToAnalytics = onNavigateToAnalytics,
                        onNavigateToProfile = onNavigateToProfile,
                        onNavigateToCoinsHub = onNavigateToCoinsHub,
                        onNavigateToNotifications = onNavigateToNotifications,
                        modifier = Modifier.fillMaxSize(),
                        bottomPadding = innerPadding.calculateBottomPadding()
                    )

                    // Non-Exit-Able Welcome Reward Dialog
                    data.welcomeReward?.let { reward ->
                        AlertDialog(
                            onDismissRequest = { /* Non-exit-able: Cannot be closed by tapping outside or back button */ },
                            properties = DialogProperties(
                                dismissOnBackPress = false,
                                dismissOnClickOutside = false
                            ),
                            shape = RoundedCornerShape(28.dp),
                            containerColor = CardBackground,
                            icon = {
                                Box(
                                    modifier = Modifier
                                        .size(60.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                listOf(Color(0xFFFFD700), Color(0xFFFF9800))
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "🎁",
                                        fontSize = 30.sp
                                    )
                                }
                            },
                            title = {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = reward.title ?: "Welcome Reward! 🎉",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        textAlign = TextAlign.Center
                                    )
                                    if (reward.amountCoins != null && reward.amountCoins > 0) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Surface(
                                            color = GoldAccent.copy(alpha = 0.2f),
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(
                                                1.dp,
                                                GoldAccent.copy(alpha = 0.4f)
                                            )
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(
                                                    horizontal = 12.dp,
                                                    vertical = 6.dp
                                                ),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.MonetizationOn,
                                                    contentDescription = "Coins",
                                                    tint = GoldAccent,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Text(
                                                    text = "+${reward.amountCoins} Coins",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = GoldAccent
                                                )
                                            }
                                        }
                                    }
                                }
                            },
                            text = {
                                Text(
                                    text = reward.message
                                        ?: "Congratulations! Here is your welcome reward to kickstart your fitness journey on MusclePlay.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.85f),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            },
                            confirmButton = {
                                Button(
                                    onClick = { viewModel?.acknowledgeWelcomeReward() },
                                    shape = RoundedCornerShape(18.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = OrangePrimary),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                ) {
                                    Text(
                                        text = reward.buttonText ?: "Claim Reward",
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
        }
    }
}

@Composable
private fun DashboardContent(
    data: DashboardResponseDto,
    sessionProfile: UserProfile?,
    onNavigateToDiet: () -> Unit,
    onNavigateToWorkouts: () -> Unit,
    onNavigateToGames: () -> Unit,
    onNavigateToAnalytics: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToCoinsHub: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    modifier: Modifier = Modifier,
    bottomPadding: androidx.compose.ui.unit.Dp = 0.dp,
) {
    val welcomeMessage = data.welcomeMessage ?: "Hello, ${data.user?.name ?: "Athlete"}"
    val subtitle = data.subtitle ?: "Track your stats and achieve your goals today."
    val unreadNotifications = data.notifications?.unreadCount ?: 0L
    val balanceCoins = data.wallet?.balanceCoins ?: 0L
    val statusBarTopPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val systemNavBottomPadding =
        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = statusBarTopPadding + 12.dp,
            bottom = bottomPadding + systemNavBottomPadding + 110.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Top Header Row (App Title + Coins & Notifications)
        item {
            TopHeaderRow(
                balanceCoins = balanceCoins,
                unreadCount = unreadNotifications,
                onCoinsClick = onNavigateToCoinsHub,
                onNotificationClick = onNavigateToNotifications,
                onProfileClick = onNavigateToProfile
            )
        }

        // 2. Banner Carousel Slider (if banners are available)
        if (data.banners.isNotEmpty()) {
            item {
                BannerCarouselSection(banners = data.banners)
            }
        }

        // 3. User Greeting & 5-Detail Summary Card
        item {
            UserGreetingAndSummarySection(
                welcomeMessage = welcomeMessage,
                subtitle = subtitle,
                user = data.user
            )
        }

        // 4. Quick Action Grid
        item {
            QuickActionsGrid(
                onStartWorkout = onNavigateToWorkouts,
                onAiCoach = onNavigateToProfile,
                onNutrition = onNavigateToDiet,
                onFitnessGames = onNavigateToGames,
                onAnalytics = onNavigateToAnalytics,
                onChatbot = onNavigateToProfile
            )
        }

        // 5. Activity Summary Card (Vertical)
        data.activity?.let { activity ->
            item {
                ActivitySummaryCard(
                    activity = activity,
                    onViewDetails = onNavigateToWorkouts
                )
            }
        }

        // 6. Daily Nutrition Summary Card (Vertical)
        data.nutrition?.let { nutrition ->
            item {
                DailyNutritionCard(
                    nutrition = nutrition,
                    onNutritionClick = onNavigateToDiet
                )
            }
        }

        // 7. Workout Analytics Card (Vertical)
        data.workoutAnalytics?.let { analytics ->
            item {
                WorkoutAnalyticsCard(
                    analytics = analytics,
                    onAnalyticsClick = onNavigateToAnalytics
                )
            }
        }

        // 8. Recommended Workout Card (Vertical)
        data.recommendedWorkout?.let { recommendation ->
            item {
                RecommendedWorkoutCard(
                    workout = recommendation,
                    onStartWorkout = onNavigateToWorkouts
                )
            }
        }

        // 10. Achievements Summary Card (Vertical)
        data.achievements?.let { achievements ->
            item {
                AchievementsSummaryCard(
                    achievements = achievements
                )
            }
        }

        // 11. Challenges Summary Card (Vertical)
        data.challenges?.let { challenges ->
            item {
                ChallengesSummaryCard(
                    challenges = challenges,
                    onStartChallenge = onNavigateToGames
                )
            }
        }
    }
}

@Composable
private fun TopHeaderRow(
    balanceCoins: Long,
    unreadCount: Long,
    onCoinsClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onProfileClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // App Title (Top Left)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column {
                Row {
                    Text(
                        text = "Muscle",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = "Play",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = OrangePrimary
                    )
                }
            }
        }

        // Icons Row (Top Right: Coins + Notifications)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Available Coins Chip
            Surface(
                onClick = onCoinsClick,
                shape = RoundedCornerShape(14.dp),
                color = CardBackground.copy(alpha = 0.9f),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp, GoldAccent.copy(alpha = 0.4f)
                ),
                modifier = Modifier.height(32.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "🪙 $balanceCoins",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 11.sp
                    )
                }
            }

            // Notifications Bell Icon
            Box {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(CardBackground)
                        .border(1.dp, CardBorderColor, CircleShape)
                        .clickable { onNotificationClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Notifications",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                if (unreadCount > 0) {
                    val badgeText = if (unreadCount > 99) "99+" else unreadCount.toString()
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .clip(RoundedCornerShape(6.dp))
                            .background(OrangePrimary)
                            .padding(horizontal = 3.dp, vertical = 1.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 7.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BannerCarouselSection(
    banners: List<DashboardResponseDto.AppBannerResponse>,
) {
    val pagerState = rememberPagerState(pageCount = { banners.size })

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth().height(160.dp),
            contentPadding = PaddingValues(horizontal = 4.dp),
            pageSpacing = 12.dp
        ) { page ->
            val banner = banners[page]
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CardBackground,
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    val bannerImg = banner.mobileImageUrl.takeIf { !it.isNullOrBlank() }
                        ?: banner.imageUrl.takeIf { !it.isNullOrBlank() }

                    if (!bannerImg.isNullOrBlank()) {
                        AsyncImage(
                            model = bannerImg,
                            contentDescription = banner.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Dark gradient overlay at bottom for title readability
                    Box(
                        modifier = Modifier.fillMaxSize().background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    CardBackground.copy(alpha = 0.85f)
                                )
                            )
                        )
                    )

                    // Title positioned at Bottom Left
                    Box(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        contentAlignment = Alignment.BottomStart
                    ) {
                        banner.title?.let { title ->
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Pager Indicators
        if (banners.size > 1) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(banners.size) { iteration ->
                    val color =
                        if (pagerState.currentPage == iteration) OrangePrimary else TextMuted.copy(
                            alpha = 0.3f
                        )
                    val width = if (pagerState.currentPage == iteration) 18.dp else 6.dp
                    Box(
                        modifier = Modifier.padding(2.dp).height(6.dp).width(width)
                            .clip(CircleShape).background(color)
                    )
                }
            }
        }
    }
}

@Composable
private fun UserGreetingAndSummarySection(
    welcomeMessage: String,
    subtitle: String,
    user: DashboardResponseDto.UserSummary?,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = welcomeMessage,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
            Text(
                text = subtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted
            )
        }

        // Compact Card displaying User's 5 details (height, weight, activityLevel, goal, gender)
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = CardBackground,
            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                UserDetailItem(
                    icon = Icons.Default.Height,
                    label = "Height",
                    value = user?.heightCm?.let { "${it.toInt()} cm" } ?: "--",
                    modifier = Modifier.weight(1f))
                UserDetailItem(
                    icon = Icons.Default.MonitorWeight,
                    label = "Weight",
                    value = user?.weightKg?.let { "$it kg" } ?: "--",
                    modifier = Modifier.weight(1f))
                UserDetailItem(
                    icon = Icons.Default.Person,
                    label = "Gender",
                    value = user?.gender?.replaceFirstChar { it.uppercase() } ?: "--",
                    modifier = Modifier.weight(1f))
                UserDetailItem(
                    icon = Icons.Default.Flag,
                    label = "Goal",
                    value = user?.goal?.replace("_", " ")?.replaceFirstChar { it.uppercase() }
                        ?: "--",
                    modifier = Modifier.weight(1.2f))
                UserDetailItem(
                    icon = Icons.AutoMirrored.Filled.DirectionsRun,
                    label = "Activity",
                    value = user?.activityLevel?.replace("_", " ")
                        ?.replaceFirstChar { it.uppercase() } ?: "--",
                    modifier = Modifier.weight(1.2f))
            }
        }
    }
}

@Composable
private fun UserDetailItem(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier.size(28.dp).clip(CircleShape)
                .background(OrangePrimary.copy(alpha = 0.15f)), contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = OrangePrimary,
                modifier = Modifier.size(14.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            fontSize = 9.sp
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun QuickActionsGrid(
    onStartWorkout: () -> Unit,
    onAiCoach: () -> Unit,
    onNutrition: () -> Unit,
    onFitnessGames: () -> Unit,
    onAnalytics: () -> Unit,
    onChatbot: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ActionGridItem(
                icon = Icons.Default.PlayArrow,
                label = "Start Workout",
                iconColor = GreenAccent,
                onClick = onStartWorkout,
                modifier = Modifier.weight(1f)
            )
            ActionGridItem(
                icon = Icons.Default.SmartToy,
                label = "AI Coach",
                iconColor = OrangePrimary,
                onClick = onAiCoach,
                modifier = Modifier.weight(1f)
            )
            ActionGridItem(
                icon = Icons.Default.Fastfood,
                label = "Nutrition",
                iconColor = OrangeSecondary,
                onClick = onNutrition,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ActionGridItem(
                icon = Icons.Default.BarChart,
                label = "Fitness Games",
                iconColor = BlueAccent,
                onClick = onFitnessGames,
                modifier = Modifier.weight(1f)
            )
            ActionGridItem(
                icon = Icons.Default.Analytics,
                label = "Analytics",
                iconColor = CyanAccent,
                onClick = onAnalytics,
                modifier = Modifier.weight(1f)
            )
            ActionGridItem(
                icon = Icons.AutoMirrored.Filled.Chat,
                label = "Chatbot",
                iconColor = GreenAccent,
                onClick = onChatbot,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ActionGridItem(
    icon: ImageVector,
    label: String,
    iconColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = CardBackground,
        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor),
        modifier = modifier.height(90.dp)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(34.dp).clip(CircleShape)
                    .background(iconColor.copy(alpha = 0.2f)), contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ActivitySummaryCard(
    activity: ActivitySummaryResponseDto,
    onViewDetails: () -> Unit,
) {
    val progressPercent = activity.goalProgressPercent
    val completedWorkouts = activity.completedActivities

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = CardBackground,
        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor)
    ) {
        Column(
            modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.DirectionsRun,
                        contentDescription = "Activity",
                        tint = OrangePrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Daily Activity",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                TextButton(onClick = onViewDetails) {
                    Text(
                        text = "Details",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = OrangePrimary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Circular Ring Gauge
                Box(
                    modifier = Modifier.size(70.dp), contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 7.dp.toPx()
                        drawCircle(
                            color = Color.White.copy(alpha = 0.1f),
                            style = Stroke(width = strokeWidth)
                        )
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(CyanAccent, GreenAccent, CyanAccent)
                            ),
                            startAngle = -90f,
                            sweepAngle = 360f * (progressPercent.coerceIn(0, 100) / 100f),
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }
                    Text(
                        text = "$progressPercent%",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(
                    modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ActivityMetricItem(
                            label = "Steps", value = "${activity.steps}"
                        )
                        ActivityMetricItem(
                            label = "Calories",
                            value = activity.caloriesBurned?.let { "${it.toInt()} kcal" } ?: "--")
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ActivityMetricItem(
                            label = "Active Time",
                            value = "${activity.activeMinutes}/${activity.dailyGoalMinutes}m"
                        )
                        ActivityMetricItem(
                            label = "Activities", value = "$completedWorkouts done"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActivityMetricItem(
    label: String,
    value: String,
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            fontSize = 9.sp
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

@Composable
private fun DailyNutritionCard(
    nutrition: DailyNutritionHomeSummaryResponse,
    onNutritionClick: () -> Unit,
) {
    val consumed = nutrition.consumed.calories.toInt()
    val target = nutrition.target.dailyCalories?.toInt() ?: 0
    val progress = (nutrition.calorieProgressPercent / 100.0).coerceIn(0.0, 1.0).toFloat()

    Surface(
        onClick = onNutritionClick,
        shape = RoundedCornerShape(22.dp),
        color = CardBackground,
        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Restaurant,
                        contentDescription = "Nutrition",
                        tint = GreenAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Daily Nutrition",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Text(
                    text = "$consumed / $target kcal",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = GreenAccent
                )
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                color = GreenAccent,
                trackColor = Color.White.copy(alpha = 0.1f),
            )

            Row(
                modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MacroPill(
                    label = "Protein",
                    consumed = nutrition.consumed.protein.toInt(),
                    target = nutrition.target.dailyProtein?.toInt() ?: 0,
                    color = OrangePrimary
                )
                MacroPill(
                    label = "Carbs",
                    consumed = nutrition.consumed.carbohydrates.toInt(),
                    target = nutrition.target.dailyCarbohydrates?.toInt() ?: 0,
                    color = CyanAccent
                )
                MacroPill(
                    label = "Fats",
                    consumed = nutrition.consumed.fat.toInt(),
                    target = nutrition.target.dailyFat?.toInt() ?: 0,
                    color = OrangeSecondary
                )
            }
        }
    }
}

@Composable
private fun MacroPill(
    label: String,
    consumed: Int,
    target: Int,
    color: Color,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            fontSize = 10.sp
        )
        Text(
            text = "${consumed}g / ${target}g",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
private fun WorkoutAnalyticsCard(
    analytics: WorkoutAnalyticsOverviewResponse,
    onAnalyticsClick: () -> Unit,
) {
    val durationHours = analytics.totalDurationSeconds / 3600
    val durationMins = (analytics.totalDurationSeconds % 3600) / 60

    Surface(
        onClick = onAnalyticsClick,
        shape = RoundedCornerShape(22.dp),
        color = CardBackground,
        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Analytics,
                        contentDescription = "Analytics",
                        tint = CyanAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Workout Analytics",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Text(
                    text = "${analytics.activeDays} Active Days",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyanAccent,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween
            ) {
                AnalyticsStatBox(
                    label = "Workouts",
                    value = "${analytics.totalWorkouts}",
                    icon = Icons.Default.FitnessCenter,
                    color = OrangePrimary
                )
                AnalyticsStatBox(
                    label = "Duration",
                    value = "${durationHours}h ${durationMins}m",
                    icon = Icons.Default.Timer,
                    color = BlueAccent
                )
                AnalyticsStatBox(
                    label = "Sets / Reps",
                    value = "${analytics.totalSets}/${analytics.totalReps}",
                    icon = Icons.Default.Refresh,
                    color = GreenAccent
                )
                AnalyticsStatBox(
                    label = "Volume",
                    value = analytics.totalVolumeKg?.let { "${it.toInt()}kg" } ?: "--",
                    icon = Icons.Default.LocalFireDepartment,
                    color = OrangeSecondary)
            }
        }
    }
}

@Composable
private fun AnalyticsStatBox(
    label: String,
    value: String,
    icon: ImageVector,
    color: Color,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier.size(30.dp).clip(CircleShape).background(color.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(16.dp)
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            fontSize = 9.sp
        )
    }
}

@Composable
private fun RecommendedWorkoutCard(
    workout: DashboardResponseDto.WorkoutRecommendation,
    onStartWorkout: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = CardBackground,
        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().background(
                Brush.linearGradient(
                    listOf(OrangePrimary.copy(alpha = 0.25f), CardBackground)
                )
            ).padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recommended Workout",
                        style = MaterialTheme.typography.labelSmall,
                        color = OrangeSecondary,
                        fontWeight = FontWeight.Bold
                    )
                    workout.difficulty?.let { difficulty ->
                        Surface(
                            color = OrangePrimary.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = difficulty.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = OrangePrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Text(
                    text = workout.name ?: "Daily Fitness Routine",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                workout.description?.let { desc ->
                    Text(
                        text = desc,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        workout.estimatedSessionMinutes?.let { mins ->
                            Text(
                                text = "⏱️ $mins mins",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                        if (workout.daysPerWeek > 0) {
                            Text(
                                text = "📅 ${workout.daysPerWeek} days/wk",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }

                    Button(
                        onClick = onStartWorkout,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = OrangePrimary),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Start",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AchievementsSummaryCard(
    achievements: DashboardResponseDto.AchievementSummary,
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = CardBackground,
        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Achievements",
                        tint = OrangeSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Achievements",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Text(
                    text = "${achievements.unlockedCount} / ${achievements.totalCount} Unlocked",
                    style = MaterialTheme.typography.labelSmall,
                    color = OrangeSecondary,
                    fontWeight = FontWeight.Bold
                )
            }

            if (achievements.recentUnlocked.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(achievements.recentUnlocked) { achievement ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.05f),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp, CardBorderColor
                            ),
                            modifier = Modifier.width(130.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (!achievement.iconUrl.isNullOrBlank()) {
                                    AsyncImage(
                                        model = achievement.iconUrl,
                                        contentDescription = achievement.title,
                                        modifier = Modifier.size(32.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = GoldAccent,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                achievement.title?.let { title ->
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Text(
                    text = "Complete workouts and daily goals to unlock achievements!",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
private fun ChallengesSummaryCard(
    challenges: DashboardResponseDto.ChallengeSummary,
    onStartChallenge: () -> Unit,
) {
    Surface(
        onClick = onStartChallenge,
        shape = RoundedCornerShape(22.dp),
        color = CardBackground,
        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Flag,
                        contentDescription = "Challenges",
                        tint = OrangePrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Active Challenges",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Text(
                    text = "${challenges.activeCount} Active",
                    style = MaterialTheme.typography.labelSmall,
                    color = OrangePrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            if (challenges.challenges.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    challenges.challenges.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                item.title?.let { title ->
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { (item.progressPercent / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth(0.9f).height(4.dp)
                                        .padding(top = 4.dp).clip(RoundedCornerShape(2.dp)),
                                    color = OrangePrimary,
                                    trackColor = Color.White.copy(alpha = 0.1f)
                                )
                            }
                            if (item.rewardCoins > 0) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MonetizationOn,
                                        contentDescription = null,
                                        tint = GoldAccent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "+${item.rewardCoins}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = GoldAccent
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Text(
                    text = "No active challenges right now. Check back soon for new quests!",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
private fun DashboardLoadingSkeleton(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.2f, targetValue = 0.6f, animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing), repeatMode = RepeatMode.Reverse
        ), label = "alpha"
    )

    Column(
        modifier = modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(0.5f).height(30.dp).clip(RoundedCornerShape(8.dp))
                .background(Color.White.copy(alpha = alpha))
        )
        Box(
            modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(20.dp))
                .background(Color.White.copy(alpha = alpha))
        )
        Box(
            modifier = Modifier.fillMaxWidth().height(80.dp).clip(RoundedCornerShape(20.dp))
                .background(Color.White.copy(alpha = alpha))
        )
        Row(
            modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            repeat(3) {
                Box(
                    modifier = Modifier.weight(1f).height(90.dp).clip(RoundedCornerShape(18.dp))
                        .background(Color.White.copy(alpha = alpha))
                )
            }
        }
        Box(
            modifier = Modifier.fillMaxWidth().height(140.dp).clip(RoundedCornerShape(22.dp))
                .background(Color.White.copy(alpha = alpha))
        )
    }
}

@Composable
private fun DashboardErrorScreen(
    message: String = "Unable to load dashboard data right now. Please check your connection and try again.",
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier, contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = null,
                tint = OrangePrimary,
                modifier = Modifier.size(48.dp)
            )
            Text(
                text = "Oops! Something went wrong",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(containerColor = OrangePrimary),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Retry", fontWeight = FontWeight.Bold)
            }
        }
    }
}
