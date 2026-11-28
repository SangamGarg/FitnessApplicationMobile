package com.muscleplay.app.core.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class ChatbotHomeResponse(
    val title: String? = null,
    val subtitle: String? = null,
    val welcomeMessage: String? = null,
    val suggestedQuestions: List<String> = emptyList(),
)

@Serializable
data class CreateChatConversationRequest(
    val title: String? = null,
)

@Serializable
data class UpdateConversationStatusRequestDTO(
    val status: String,
)

@Serializable
data class ChatConversationResponse(
    val id: String = "",
    val title: String? = null,
    val status: String = "ACTIVE",
    val linkedTicketNumber: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
    val lastMessageAt: String? = null,
)

@Serializable
data class ChatConversationPageResponse(
    val content: List<ChatConversationResponse> = emptyList(),
    val page: Int = 0,
    val size: Int = 20,
    val totalElements: Long = 0L,
    val totalPages: Int = 0,
    val first: Boolean = true,
    val last: Boolean = true,
)

@Serializable
data class ChatMessageResponse(
    val id: String = "",
    val senderType: String = "ASSISTANT",
    val message: String = "",
    val createdAt: String? = null,
)

@Serializable
data class ChatMessagePageResponse(
    val content: List<ChatMessageResponse> = emptyList(),
    val page: PageMetadata = PageMetadata(),
)

@Serializable
data class SendChatMessageRequest(
    val message: String,
)

@Serializable
data class SendChatMessageResponse(
    val conversationId: String = "",
    val userMessage: ChatMessageResponse? = null,
    val assistantMessage: ChatMessageResponse? = null,
    val faqReferences: List<String> = emptyList(),
    val humanSupportRecommended: Boolean = false,
)

@Serializable
data class SubmitChatFeedbackRequest(
    val rating: String,
    val feedbackText: String? = null,
)

@Serializable
data class EscalateChatRequest(
    val category: String,
    val subject: String,
    val description: String,
)

@Serializable
data class ChatTicketResponse(
    val conversationId: String = "",
    val ticketNumber: String = "",
    val status: String = "OPEN",
    val priority: String = "MEDIUM",
    val createdAt: String? = null,
)
