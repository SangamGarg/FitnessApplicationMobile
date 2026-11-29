package com.muscleplay.app.feature.notification

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.foundation.clickable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muscleplay.app.core.network.dto.NotificationItemDto
import com.muscleplay.app.feature.notification.data.NotificationRepository
import kotlinx.coroutines.launch

private val OrangePrimary = Color(0xFFFF5722)
private val OrangeSecondary = Color(0xFFFF9800)
private val OrangeGlow = Color(0xFFFF3D00)
private val DarkBackground = Color(0xFF0F0F17)

enum class NotificationTab(val label: String, val unreadOnly: Boolean) {
    UNREAD("Unread", true),
    ALL("All", false)
}

sealed interface NotificationUiState {
    data object Loading : NotificationUiState
    data class Success(val items: List<NotificationItemDto>) : NotificationUiState
    data class Error(val message: String) : NotificationUiState
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationCenterScreen(
    notificationRepository: NotificationRepository? = null,
    onNavigateToRoute: (String) -> Unit = {},
    onBack: () -> Unit = {}
) {
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var activeTab by remember { mutableStateOf(NotificationTab.UNREAD) }
    var uiState by remember { mutableStateOf<NotificationUiState>(NotificationUiState.Loading) }

    val unreadCount by notificationRepository?.unreadCountFlow?.collectAsState()
        ?: remember { mutableStateOf(0) }

    fun loadNotifications(tab: NotificationTab, forceRefresh: Boolean = false) {
        if (notificationRepository == null) {
            uiState = NotificationUiState.Error("Notification repository not initialized.")
            return
        }

        coroutineScope.launch {
            uiState = NotificationUiState.Loading
            uiState = when (val res = notificationRepository.fetchNotificationHistory(page = 0, size = 20, unreadOnly = tab.unreadOnly)) {
                is com.muscleplay.app.core.network.NetworkResult.Success -> {
                    NotificationUiState.Success(res.data)
                }

                is com.muscleplay.app.core.network.NetworkResult.Error -> {
                    NotificationUiState.Error("Unable to load notifications. Please try again.")
                }

                is com.muscleplay.app.core.network.NetworkResult.Exception -> {
                    NotificationUiState.Error("Unable to load notifications. Please check your connection.")
                }
            }
            notificationRepository.fetchUnreadCount()
        }
    }

    LaunchedEffect(activeTab) {
        loadNotifications(activeTab)
    }

    val infiniteTransition = rememberInfiniteTransition(label = "notifPulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(3500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "notifPulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(OrangeGlow.copy(alpha = pulseAlpha), Color.Transparent),
                    center = Offset(w * 0.85f, h * 0.15f),
                    radius = w * 0.7f
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        OrangeSecondary.copy(alpha = pulseAlpha * 0.6f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.15f, h * 0.85f),
                    radius = w * 0.6f
                )
            )
        }

        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "Notifications",
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            if (unreadCount > 0) {
                                Surface(
                                    color = OrangePrimary,
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = if (unreadCount > 99) "99+" else "$unreadCount",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }
                    },
                    actions = {
                        TextButton(
                            onClick = {
                                coroutineScope.launch {
                                    if (unreadCount <= 0) {
                                        snackbarHostState.showSnackbar("All notifications are already read!")
                                    } else {
                                        notificationRepository?.markAllAsRead()
                                        loadNotifications(activeTab, forceRefresh = true)
                                        snackbarHostState.showSnackbar("All notifications marked as read")
                                    }
                                }
                            }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Default.DoneAll,
                                    contentDescription = "Mark All Read",
                                    tint = OrangeSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    "Mark All Read",
                                    color = OrangeSecondary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 32.dp, top = 8.dp)
            ) {
                // Tab Segmented Controller (Unread / All)
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        NotificationTab.entries.forEach { tab ->
                            val isSelected = activeTab == tab
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isSelected) OrangePrimary else Color.Transparent
                                    )
                                    .clickable {
                                        if (activeTab != tab) {
                                            activeTab = tab
                                        }
                                    }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (tab == NotificationTab.UNREAD && unreadCount > 0) "${tab.label} ($unreadCount)" else tab.label,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (isSelected) Color.White else Color.White.copy(alpha = 0.6f)
                                )
                            }
                        }
                    }
                }

                when (val state = uiState) {
                    is NotificationUiState.Loading -> {
                        items(4) {
                            ShimmerNotificationCard()
                        }
                    }

                    is NotificationUiState.Error -> {
                        item {
                            Surface(
                                color = OrangePrimary.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(16.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, OrangePrimary.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = state.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedButton(
                                        onClick = { loadNotifications(activeTab, forceRefresh = true) },
                                        shape = RoundedCornerShape(10.dp),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, OrangePrimary),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = OrangePrimary)
                                    ) {
                                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Retry", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    is NotificationUiState.Success -> {
                        if (state.items.isEmpty()) {
                            item {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 40.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(72.dp)
                                            .clip(CircleShape)
                                            .background(OrangePrimary.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.NotificationsNone,
                                            contentDescription = null,
                                            tint = OrangeSecondary,
                                            modifier = Modifier.size(36.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Text(
                                        text = if (activeTab == NotificationTab.UNREAD) "No Unread Notifications!" else "You're All Caught Up!",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

//                                    Text(
//                                        text = if (activeTab == NotificationTab.UNREAD) "All unread challenge alerts and reminders will appear here." else "Workout reminders, challenge alerts, and achievements will appear here.",
//                                        style = MaterialTheme.typography.bodySmall,
//                                        color = Color.White.copy(alpha = 0.7f)
//                                    )
                                }
                            }
                        } else {
                            items(state.items, key = { it.id }) { item ->
                                NotificationCardItem(
                                    item = item,
                                    onClick = {
                                        coroutineScope.launch {
                                            if (!item.read) {
                                                notificationRepository?.markAsRead(item.id)
                                                loadNotifications(activeTab)
                                            }
                                            val safeRoute = com.muscleplay.app.navigation.NotificationRouteWhitelist.mapToSafeRoute(item.displayTargetRoute)
                                            if (!safeRoute.isNullOrBlank()) {
                                                onNavigateToRoute(safeRoute)
                                            }
                                        }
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

@Composable
private fun NotificationCardItem(
    item: NotificationItemDto,
    onClick: () -> Unit
) {
    val (categoryIcon, iconTint) = when (item.displayCategory) {
        "WORKOUT_REMINDER" -> Icons.Default.FitnessCenter to OrangePrimary
        "WORKOUT_COMPLETED" -> Icons.Default.CheckCircle to Color(0xFF4CAF50)
        "ACHIEVEMENT_UNLOCKED" -> Icons.Default.EmojiEvents to OrangeSecondary
        "FITNESS_GOAL_REACHED" -> Icons.Default.MilitaryTech to Color(0xFF9C27B0)
        "SUPPORT_REPLY" -> Icons.Default.Forum to Color(0xFF00BCD4)
        "ACCOUNT_UPDATE" -> Icons.Default.Security to Color(0xFF009688)
        else -> Icons.Default.Campaign to Color(0xFF2196F3)
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (!item.read) Color.White.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.04f),
        border = androidx.compose.foundation.BorderStroke(
            width = if (!item.read) 1.5.dp else 1.dp,
            color = if (!item.read) OrangePrimary.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.10f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(iconTint.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = categoryIcon,
                    contentDescription = item.displayCategory,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.displayTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (!item.read) FontWeight.ExtraBold else FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.weight(1f, fill = false),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (!item.read) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(OrangePrimary)
                        )
                    }
                }

                Text(
                    text = item.displayBody,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = if (!item.read) 0.90f else 0.65f),
                    lineHeight = 18.sp
                )

                if (item.displayTimestamp.isNotBlank()) {
                    Text(
                        text = item.displayTimestamp,
                        style = MaterialTheme.typography.labelSmall,
                        color = OrangeSecondary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ShimmerNotificationCard() {
    val infiniteTransition = rememberInfiniteTransition(label = "shimmerNotif")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alphaNotif"
    )

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White.copy(alpha = 0.05f),
        modifier = Modifier.fillMaxWidth().height(80.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White.copy(alpha = alpha))
        )
    }
}
