package com.muscleplay.app.feature.profile.support

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muscleplay.app.core.network.NetworkResult
import com.muscleplay.app.core.network.dto.ChatConversationResponse
import com.muscleplay.app.core.network.dto.ChatMessageResponse
import com.muscleplay.app.core.network.dto.ChatTicketResponse
import com.muscleplay.app.core.network.dto.ChatbotHomeResponse
import com.muscleplay.app.feature.profile.support.data.ChatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class MessageSender {
    USER, ASSISTANT, SYSTEM
}

data class ChatMessage(
    val id: String,
    val sender: MessageSender,
    val text: String,
    val timestamp: String,
    val actionText: String? = null,
    val actionRoute: String? = null,
    val isFeedbackSubmitted: Boolean = false,
)

sealed interface ChatHomeUiState {
    data object Loading : ChatHomeUiState
    data class Success(val homeData: ChatbotHomeResponse) : ChatHomeUiState
    data class Error(val message: String) : ChatHomeUiState
}

sealed interface ConversationsUiState {
    data object Loading : ConversationsUiState
    data class Success(
        val items: List<ChatConversationResponse>,
        val currentPage: Int,
        val totalPages: Int,
        val hasMorePages: Boolean,
    ) : ConversationsUiState
    data class Error(val message: String) : ConversationsUiState
    data object Empty : ConversationsUiState
}

sealed interface EscalationUiState {
    data object Idle : EscalationUiState
    data object Escalating : EscalationUiState
    data class Success(val ticket: ChatTicketResponse) : EscalationUiState
    data class Error(val message: String) : EscalationUiState
}

data class AiChatUiState(
    val homeState: ChatHomeUiState = ChatHomeUiState.Loading,
    val conversationsState: ConversationsUiState = ConversationsUiState.Loading,
    val escalationState: EscalationUiState = EscalationUiState.Idle,
    val activeConversationId: String? = null,
    val activeTicketNumber: String? = null,
    val conversationStatus: String = "ACTIVE",
    val messages: List<ChatMessage> = emptyList(),
    val inputText: String = "",
    val isTyping: Boolean = false,
    val suggestionChips: List<String> = emptyList(),
    val faqReferences: List<String> = emptyList(),
    val humanSupportRecommended: Boolean = false,
    val feedbackGivenMessageIds: Set<String> = emptySet(),
    val errorMessage: String? = null,
)

class AiChatViewModel(
    private val chatRepository: ChatRepository? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AiChatUiState())
    val uiState: StateFlow<AiChatUiState> = _uiState.asStateFlow()

    init {
        loadHomeConfig()
    }

    fun loadHomeConfig(forceRefresh: Boolean = false) {
        val repo = chatRepository ?: run {
            _uiState.value = _uiState.value.copy(
                homeState = ChatHomeUiState.Error("Support repository not initialized.")
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(homeState = ChatHomeUiState.Loading)
            when (val result = repo.fetchChatbotHome(forceRefresh)) {
                is NetworkResult.Success -> {
                    val home = result.data
                    val welcomeText = home.welcomeMessage
                        ?: "Hello! 👋 I'm your MusclePlay AI Support Bot. How can I help you today?"
                    val welcomeMsg = ChatMessage(
                        id = "welcome_msg",
                        sender = MessageSender.ASSISTANT,
                        text = welcomeText,
                        timestamp = "Just Now"
                    )

                    val currentMsgs = _uiState.value.messages
                    val hasActiveConv = _uiState.value.activeConversationId != null
                    val updatedMsgs = if (!hasActiveConv) {
                        listOf(welcomeMsg) + currentMsgs.filterNot { it.id == "welcome_msg" }
                    } else {
                        currentMsgs
                    }

                    _uiState.value = _uiState.value.copy(
                        homeState = ChatHomeUiState.Success(home),
                        suggestionChips = if (hasActiveConv) emptyList() else home.suggestedQuestions,
                        messages = updatedMsgs
                    )
                }

                is NetworkResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        homeState = ChatHomeUiState.Error("Unable to load support assistant. Please try again.")
                    )
                }

                is NetworkResult.Exception -> {
                    _uiState.value = _uiState.value.copy(
                        homeState = ChatHomeUiState.Error("Unable to load support assistant. Please try again.")
                    )
                }
            }
        }
    }

    fun updateInputText(text: String) {
        val clamped = if (text.length > 3000) text.take(3000) else text
        _uiState.value = _uiState.value.copy(inputText = clamped, errorMessage = null)
    }

    fun sendMessage(userText: String = _uiState.value.inputText) {
        val trimmed = userText.trim()
        if (trimmed.isEmpty() || _uiState.value.isTyping) return

        val userMsg = ChatMessage(
            id = "user_${(1000..9999).random()}",
            sender = MessageSender.USER,
            text = trimmed,
            timestamp = "Just Now"
        )

        val updatedMessages = _uiState.value.messages + userMsg
        _uiState.value = _uiState.value.copy(
            messages = updatedMessages,
            inputText = "",
            isTyping = true,
            errorMessage = null
        )

        val repo = chatRepository
        if (repo == null) {
            _uiState.value = _uiState.value.copy(
                isTyping = false,
                errorMessage = "Unable to send message. Support service not available."
            )
            return
        }

        viewModelScope.launch {
            var conversationId = _uiState.value.activeConversationId
            if (conversationId.isNullOrBlank()) {
                when (val createRes = repo.createConversation()) {
                    is NetworkResult.Success -> {
                        conversationId = createRes.data.id
                        _uiState.value = _uiState.value.copy(activeConversationId = conversationId)
                    }

                    is NetworkResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isTyping = false,
                            errorMessage = "Unable to start conversation. Please try again."
                        )
                        return@launch
                    }

                    is NetworkResult.Exception -> {
                        _uiState.value = _uiState.value.copy(
                            isTyping = false,
                            errorMessage = "Unable to start conversation. Please try again."
                        )
                        return@launch
                    }
                }
            }

            when (val sendRes = repo.sendMessage(conversationId, trimmed)) {
                is NetworkResult.Success -> {
                    val data = sendRes.data
                    val botMsgDto = data.assistantMessage ?: ChatMessageResponse(
                        id = "bot_${(1000..9999).random()}",
                        senderType = "ASSISTANT",
                        message = "Thank you for reaching out! I'm here to help."
                    )
                    val assistantMsg = ChatMessage(
                        id = botMsgDto.id.ifBlank { "bot_${(1000..9999).random()}" },
                        sender = MessageSender.ASSISTANT,
                        text = botMsgDto.message,
                        timestamp = "Just Now"
                    )

                    _uiState.value = _uiState.value.copy(
                        messages = updatedMessages + assistantMsg,
                        isTyping = false,
                        faqReferences = data.faqReferences,
                        humanSupportRecommended = data.humanSupportRecommended
                    )
                }

                is NetworkResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isTyping = false,
                        errorMessage = "Unable to send message. Please check your connection and try again."
                    )
                }

                is NetworkResult.Exception -> {
                    _uiState.value = _uiState.value.copy(
                        isTyping = false,
                        errorMessage = "Unable to send message. Please check your connection and try again."
                    )
                }
            }
        }
    }

    fun submitFeedback(messageId: String, isHelpful: Boolean, feedbackText: String? = null) {
        val repo = chatRepository ?: return
        val rating = if (isHelpful) "HELPFUL" else "UNHELPFUL"

        viewModelScope.launch {
            val result = repo.submitMessageFeedback(messageId, rating, feedbackText)
            if (result is NetworkResult.Success) {
                val updatedGiven = _uiState.value.feedbackGivenMessageIds + messageId
                _uiState.value = _uiState.value.copy(feedbackGivenMessageIds = updatedGiven)
            }
        }
    }

    fun escalateToTicket(category: String, subject: String, description: String) {
        val conversationId = _uiState.value.activeConversationId ?: return
        val repo = chatRepository ?: return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(escalationState = EscalationUiState.Escalating)
            when (val result = repo.escalateConversation(conversationId, category, subject, description)) {
                is NetworkResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        escalationState = EscalationUiState.Success(result.data),
                        activeTicketNumber = result.data.ticketNumber
                    )
                }

                is NetworkResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        escalationState = EscalationUiState.Error(result.message)
                    )
                }

                is NetworkResult.Exception -> {
                    _uiState.value = _uiState.value.copy(
                        escalationState = EscalationUiState.Error("Unable to create ticket. Please try again.")
                    )
                }
            }
        }
    }

    fun loadPreviousConversations(forceRefresh: Boolean = false) {
        val repo = chatRepository ?: return
        val current = _uiState.value.conversationsState
        if (!forceRefresh && current is ConversationsUiState.Success && current.items.isNotEmpty()) {
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(conversationsState = ConversationsUiState.Loading)
            when (val result = repo.fetchConversations(page = 0, size = 20)) {
                is NetworkResult.Success -> {
                    val pageData = result.data
                    val items = pageData.content
                    val totalPages = pageData.totalPages
                    val currentPage = pageData.page
                    val hasMore = currentPage < totalPages - 1

                    if (items.isEmpty()) {
                        _uiState.value = _uiState.value.copy(conversationsState = ConversationsUiState.Empty)
                    } else {
                        _uiState.value = _uiState.value.copy(
                            conversationsState = ConversationsUiState.Success(
                                items = items,
                                currentPage = currentPage,
                                totalPages = totalPages,
                                hasMorePages = hasMore
                            )
                        )
                    }
                }

                is NetworkResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        conversationsState = ConversationsUiState.Error("Unable to load previous chats. Please try again.")
                    )
                }

                is NetworkResult.Exception -> {
                    _uiState.value = _uiState.value.copy(
                        conversationsState = ConversationsUiState.Error("Unable to load previous chats. Please try again.")
                    )
                }
            }
        }
    }

    fun selectConversation(conversationId: String) {
        val repo = chatRepository ?: return
        _uiState.value = _uiState.value.copy(
            activeConversationId = conversationId,
            isTyping = true,
            errorMessage = null
        )
        viewModelScope.launch {
            when (val result = repo.fetchConversationMessages(conversationId, page = 0, size = 30)) {
                is NetworkResult.Success -> {
                    val mappedMessages = result.data.content.map { msgDto ->
                        ChatMessage(
                            id = msgDto.id.ifBlank { "msg_${(1000..9999).random()}" },
                            sender = when (msgDto.senderType.uppercase()) {
                                "USER" -> MessageSender.USER
                                "SYSTEM" -> MessageSender.SYSTEM
                                else -> MessageSender.ASSISTANT
                            },
                            text = msgDto.message,
                            timestamp = msgDto.createdAt?.take(10) ?: "Recent"
                        )
                    }
                    _uiState.value = _uiState.value.copy(
                        messages = mappedMessages,
                        suggestionChips = emptyList(),
                        isTyping = false
                    )
                }

                is NetworkResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isTyping = false,
                        errorMessage = "Unable to load conversation messages. Please try again."
                    )
                }

                is NetworkResult.Exception -> {
                    _uiState.value = _uiState.value.copy(
                        isTyping = false,
                        errorMessage = "Unable to load conversation messages. Please check your connection."
                    )
                }
            }
        }
    }

    fun updateConversationStatus(status: String) {
        val conversationId = _uiState.value.activeConversationId
        if (conversationId.isNullOrBlank()) return
        val repo = chatRepository ?: return

        viewModelScope.launch {
            when (val result = repo.updateConversationStatus(conversationId, status)) {
                is NetworkResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        conversationStatus = result.data.status,
                        errorMessage = "Conversation status updated to ${result.data.status}"
                    )
                }

                is NetworkResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Unable to update status. Please try again."
                    )
                }

                is NetworkResult.Exception -> {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Unable to update status. Please check your connection."
                    )
                }
            }
        }
    }

    fun startNewChat() {
        val homeWelcome = (_uiState.value.homeState as? ChatHomeUiState.Success)?.homeData?.welcomeMessage
            ?: "Hello! 👋 I'm your MusclePlay AI Support Bot. How can I help you today?"
        val welcomeMsg = ChatMessage(
            id = "welcome_msg_${(1000..9999).random()}",
            sender = MessageSender.ASSISTANT,
            text = homeWelcome,
            timestamp = "Just Now"
        )
        _uiState.value = _uiState.value.copy(
            activeConversationId = null,
            activeTicketNumber = null,
            messages = listOf(welcomeMsg),
            humanSupportRecommended = false,
            faqReferences = emptyList(),
            inputText = "",
            errorMessage = null
        )
    }

    fun resetEscalationState() {
        _uiState.value = _uiState.value.copy(escalationState = EscalationUiState.Idle)
    }
}
