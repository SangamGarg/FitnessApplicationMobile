package com.muscleplay.app.feature.profile.support

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muscleplay.app.feature.profile.support.data.ChatRepository
import kotlinx.coroutines.launch

private val OrangePrimary = Color(0xFFFF5722)
private val OrangeSecondary = Color(0xFFFF9800)
private val DarkBackground = Color(0xFF0F0F17)
private val TextMuted = Color(0xFF9E9B9E)
private val CardBackground = Color(0xFF181824)
private val CardBorderColor = Color(0xFF2A283A)

private val escalationCategories = listOf(
    "ACCOUNT" to "Account & Login",
    "PAYMENT" to "Payment & Subscription",
    "WORKOUT" to "Workout & Exercise",
    "TECHNICAL" to "Technical Issue",
    "OTHER" to "Other General Issue"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiBotSupportScreen(
    conversationId: String? = null,
    chatRepository: ChatRepository? = null,
    onBack: () -> Unit,
    onNavigateRoute: (String) -> Unit = {},
    onNavigateToPreviousChats: () -> Unit = {},
) {
    val viewModel = remember(chatRepository, conversationId) { AiChatViewModel(chatRepository) }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    var showEscalateDialog by remember { mutableStateOf(false) }

    LaunchedEffect(conversationId) {
        if (!conversationId.isNullOrBlank()) {
            viewModel.selectConversation(conversationId)
        }
    }

    LaunchedEffect(uiState.messages.size, uiState.isTyping) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.size - 1)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                val homeData = (uiState.homeState as? ChatHomeUiState.Success)?.homeData
                val botTitle = homeData?.title?.ifBlank { null } ?: "MusclePlay AI Support"
                val botSubtitle = homeData?.subtitle?.ifBlank { null } ?: "Online • 24/7 Instant Assistant"

                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(OrangePrimary.copy(alpha = 0.25f))
                                        .border(1.dp, OrangePrimary, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.SmartToy,
                                        contentDescription = "Bot Avatar",
                                        tint = OrangeSecondary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF4CAF50))
                                        .border(1.dp, DarkBackground, CircleShape)
                                        .align(Alignment.BottomEnd)
                                )
                            }

                            Column {
                                Text(
                                    botTitle,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = Color.White
                                )
                                Text(
                                    botSubtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF4CAF50)
                                )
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
                        IconButton(onClick = { viewModel.startNewChat() }) {
                            Icon(Icons.Default.Add, contentDescription = "New Chat", tint = Color.White)
                        }
                        IconButton(onClick = onNavigateToPreviousChats) {
                            Icon(Icons.Default.History, contentDescription = "Previous Chats", tint = OrangeSecondary)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
            ) {
                // Conversation Status Bar Options (visible when conversation is created or selected)
                if (!uiState.activeConversationId.isNullOrBlank()) {
                    Surface(
                        color = Color.White.copy(alpha = 0.05f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Status:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.6f)
                                )
                                Surface(
                                    color = when (uiState.conversationStatus.uppercase()) {
                                        "RESOLVED", "CLOSED" -> Color(0xFF4CAF50).copy(alpha = 0.2f)
                                        "ESCALATED" -> OrangePrimary.copy(alpha = 0.2f)
                                        else -> OrangeSecondary.copy(alpha = 0.2f)
                                    },
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = uiState.conversationStatus,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = when (uiState.conversationStatus.uppercase()) {
                                            "RESOLVED", "CLOSED" -> Color(0xFF4CAF50)
                                            "ESCALATED" -> OrangePrimary
                                            else -> OrangeSecondary
                                        },
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (uiState.conversationStatus.uppercase() != "RESOLVED") {
                                    OutlinedButton(
                                        onClick = { viewModel.updateConversationStatus("RESOLVED") },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF4CAF50)),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF4CAF50))
                                    ) {
                                        Text("Mark Resolved", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                if (uiState.conversationStatus.uppercase() != "CLOSED") {
                                    OutlinedButton(
                                        onClick = { viewModel.updateConversationStatus("CLOSED") },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White.copy(alpha = 0.7f)),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
                                    ) {
                                        Text("Close", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                // Messages & Suggestions List
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 12.dp)
                ) {
                    when (val homeState = uiState.homeState) {
                        is ChatHomeUiState.Loading -> {
                            item { ShimmerChatMessage() }
                            item { ShimmerChatMessage() }
                        }

                        is ChatHomeUiState.Error -> {
                            item {
                                Surface(
                                    color = OrangePrimary.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(14.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, OrangePrimary.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = homeState.message,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White,
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedButton(
                                            onClick = { viewModel.loadHomeConfig(forceRefresh = true) },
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

                        else -> {}
                    }

                    // Render First Message (Welcome Message Bubble)
                    if (uiState.messages.isNotEmpty()) {
                        val firstMsg = uiState.messages.first()
                        item(key = firstMsg.id) {
                            val isFeedbackGiven = uiState.feedbackGivenMessageIds.contains(firstMsg.id)
                            ChatBubble(
                                message = firstMsg,
                                isFeedbackGiven = isFeedbackGiven,
                                onFeedback = { isHelpful -> viewModel.submitFeedback(firstMsg.id, isHelpful) },
                                onActionClick = { route -> onNavigateRoute(route) }
                            )
                        }
                    }

                    // Suggested Questions Chips (Displayed directly below Welcome Text, stacked in a Column)
                    if (uiState.suggestionChips.isNotEmpty()) {
                        item(key = "suggested_questions_section") {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Suggested Questions 💡",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OrangeSecondary,
                                    fontWeight = FontWeight.Bold
                                )
                                uiState.suggestionChips.forEach { question ->
                                    Surface(
                                        onClick = { viewModel.sendMessage(question) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = Color.White.copy(alpha = 0.08f),
                                        border = androidx.compose.foundation.BorderStroke(
                                            1.dp,
                                            OrangePrimary.copy(alpha = 0.4f)
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = question,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Remaining Chat Messages
                    if (uiState.messages.size > 1) {
                        items(uiState.messages.drop(1), key = { it.id }) { message ->
                            val isFeedbackGiven = uiState.feedbackGivenMessageIds.contains(message.id)
                            ChatBubble(
                                message = message,
                                isFeedbackGiven = isFeedbackGiven,
                                onFeedback = { isHelpful -> viewModel.submitFeedback(message.id, isHelpful) },
                                onActionClick = { route -> onNavigateRoute(route) }
                            )
                        }
                    }

                    // Human Support Recommendation Banner
                    if (uiState.humanSupportRecommended) {
                        item {
                            Surface(
                                color = OrangePrimary.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(16.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, OrangePrimary.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.SupportAgent, contentDescription = null, tint = OrangeSecondary, modifier = Modifier.size(24.dp))
                                        Column {
                                            Text("Staff Assistance Recommended", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White)
                                            Text("Would you like to escalate this chat to a support ticket?", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
                                        }
                                    }

                                    Button(
                                        onClick = { showEscalateDialog = true },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = OrangePrimary)
                                    ) {
                                        Text("Escalate", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }

                    // Typing Indicator
                    if (uiState.isTyping) {
                        item {
                            TypingIndicatorBubble()
                        }
                    }
                }

                // Error Message Banner if present
                uiState.errorMessage?.let { errorMsg ->
                    Surface(
                        color = OrangePrimary.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = errorMsg,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                // Input Bar Section
                Surface(
                    color = Color(0xFF14141F),
                    border = androidx.compose.foundation.BorderStroke(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.1f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = uiState.inputText,
                            onValueChange = { viewModel.updateInputText(it) },
                            placeholder = {
                                Text(
                                    "Ask AI Support Coach...",
                                    color = Color.White.copy(alpha = 0.4f),
                                    fontSize = 14.sp
                                )
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(20.dp),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(
                                onSend = {
                                    viewModel.sendMessage()
                                    coroutineScope.launch {
                                        if (uiState.messages.isNotEmpty()) {
                                            listState.animateScrollToItem(uiState.messages.size - 1)
                                        }
                                    }
                                }
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = OrangePrimary,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                            )
                        )

                        IconButton(
                            onClick = {
                                viewModel.sendMessage()
                                coroutineScope.launch {
                                    if (uiState.messages.isNotEmpty()) {
                                        listState.animateScrollToItem(uiState.messages.size - 1)
                                    }
                                }
                            },
                            enabled = uiState.inputText.isNotBlank() && !uiState.isTyping,
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(
                                    if (uiState.inputText.isNotBlank() && !uiState.isTyping) OrangePrimary else Color.White.copy(
                                        alpha = 0.12f
                                    )
                                )
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // Escalate Chat to Ticket Modal
        if (showEscalateDialog) {
            EscalateChatDialog(
                escalationState = uiState.escalationState,
                onDismiss = {
                    showEscalateDialog = false
                    viewModel.resetEscalationState()
                },
                onSubmit = { category, subject, description ->
                    viewModel.escalateToTicket(category, subject, description)
                },
                onViewTicket = { ticketNumber ->
                    showEscalateDialog = false
                    viewModel.resetEscalationState()
                    onNavigateRoute("profile_my_tickets")
                }
            )
        }
    }
}

@Composable
private fun ChatBubble(
    message: ChatMessage,
    isFeedbackGiven: Boolean,
    onFeedback: (Boolean) -> Unit,
    onActionClick: (String) -> Unit,
) {
    val isUser = message.sender == MessageSender.USER

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUser) 18.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 18.dp
            ),
            color = if (isUser) OrangePrimary else CardBackground,
            border = if (!isUser) androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor) else null,
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White,
                    lineHeight = 18.sp
                )

                message.actionText?.let { action ->
                    message.actionRoute?.let { route ->
                        TextButton(
                            onClick = { onActionClick(route) },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(action, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = OrangeSecondary)
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = OrangeSecondary, modifier = Modifier.size(12.dp))
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = message.timestamp,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 9.sp
                    )

                    if (!isUser) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(
                                onClick = { onFeedback(true) },
                                modifier = Modifier.size(20.dp)
                            ) {
                                Icon(
                                    Icons.Default.ThumbUp,
                                    contentDescription = "Helpful",
                                    tint = if (isFeedbackGiven) Color(0xFF4CAF50) else Color.White.copy(alpha = 0.5f),
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                            IconButton(
                                onClick = { onFeedback(false) },
                                modifier = Modifier.size(20.dp)
                            ) {
                                Icon(
                                    Icons.Default.ThumbDown,
                                    contentDescription = "Unhelpful",
                                    tint = Color.White.copy(alpha = 0.5f),
                                    modifier = Modifier.size(12.dp)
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
private fun TypingIndicatorBubble() {
    val infiniteTransition = rememberInfiniteTransition(label = "typing")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardBackground,
        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(OrangePrimary.copy(alpha = alpha)))
            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(OrangeSecondary.copy(alpha = alpha)))
            Text("AI is typing...", style = MaterialTheme.typography.labelSmall, color = TextMuted)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EscalateChatDialog(
    escalationState: EscalationUiState,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String) -> Unit,
    onViewTicket: (String) -> Unit,
) {
    var selectedCategoryKey by remember { mutableStateOf(escalationCategories[0].first) }
    var selectedCategoryLabel by remember { mutableStateOf(escalationCategories[0].second) }
    var isCategoryExpanded by remember { mutableStateOf(false) }
    var subjectText by remember { mutableStateOf("") }
    var descriptionText by remember { mutableStateOf("") }

    val isFormValid = subjectText.trim().length in 5..100 && descriptionText.trim().length in 10..1500

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = CardBackground,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Escalate to Ticket 🎫", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White.copy(alpha = 0.7f))
                }
            }
        },
        text = {
            when (escalationState) {
                is EscalationUiState.Success -> {
                    val ticket = escalationState.ticket
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(vertical = 12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF4CAF50).copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(32.dp))
                        }
                        Text("Ticket Created Successfully!", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Ticket Ref: ${ticket.ticketNumber}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = OrangeSecondary)
                    }
                }

                else -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ExposedDropdownMenuBox(
                            expanded = isCategoryExpanded,
                            onExpandedChange = { isCategoryExpanded = !isCategoryExpanded }
                        ) {
                            OutlinedTextField(
                                value = selectedCategoryLabel,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Category", color = OrangePrimary) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isCategoryExpanded) },
                                modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true),
                                shape = RoundedCornerShape(14.dp),
                                colors = inputColors()
                            )

                            ExposedDropdownMenu(
                                expanded = isCategoryExpanded,
                                onDismissRequest = { isCategoryExpanded = false },
                                modifier = Modifier.background(Color(0xFF181824))
                            ) {
                                escalationCategories.forEach { (key, label) ->
                                    DropdownMenuItem(
                                        text = { Text(label, color = Color.White) },
                                        onClick = {
                                            selectedCategoryKey = key
                                            selectedCategoryLabel = label
                                            isCategoryExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = subjectText,
                            onValueChange = { if (it.length <= 100) subjectText = it },
                            label = { Text("Subject", color = OrangePrimary) },
                            placeholder = { Text("Short issue summary...", color = Color.White.copy(alpha = 0.4f)) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            singleLine = true,
                            colors = inputColors()
                        )

                        OutlinedTextField(
                            value = descriptionText,
                            onValueChange = { if (it.length <= 1500) descriptionText = it },
                            label = { Text("Description", color = OrangePrimary) },
                            placeholder = { Text("Provide details for staff support...", color = Color.White.copy(alpha = 0.4f)) },
                            modifier = Modifier.fillMaxWidth().height(120.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = inputColors()
                        )

                        if (escalationState is EscalationUiState.Error) {
                            Text(escalationState.message, style = MaterialTheme.typography.labelSmall, color = Color(0xFFFF5252))
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (escalationState is EscalationUiState.Success) {
                Button(
                    onClick = { onViewTicket(escalationState.ticket.ticketNumber) },
                    colors = ButtonDefaults.buttonColors(containerColor = OrangePrimary)
                ) {
                    Icon(Icons.Default.ConfirmationNumber, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("View Ticket", fontWeight = FontWeight.Bold)
                }
            } else {
                val isEscalating = escalationState is EscalationUiState.Escalating
                Button(
                    onClick = { onSubmit(selectedCategoryKey, subjectText, descriptionText) },
                    enabled = isFormValid && !isEscalating,
                    colors = ButtonDefaults.buttonColors(containerColor = OrangePrimary)
                ) {
                    if (isEscalating) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                    } else {
                        Text("Create Support Ticket", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    )
}

@Composable
private fun ShimmerChatMessage() {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardBackground,
        modifier = Modifier.fillMaxWidth(0.7f).height(60.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.05f)))
    }
}

@Composable
private fun inputColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    errorTextColor = Color.White,
    focusedBorderColor = OrangePrimary,
    unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
    errorBorderColor = OrangePrimary,
    errorCursorColor = Color.White,
    errorTrailingIconColor = Color.White.copy(alpha = 0.5f)
)
