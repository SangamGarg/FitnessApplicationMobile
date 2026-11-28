package com.muscleplay.app.feature.profile.support.data

import com.muscleplay.app.core.network.ApiClient
import com.muscleplay.app.core.network.NetworkResult
import com.muscleplay.app.core.network.auth.TokenStorageManager
import com.muscleplay.app.core.network.dto.ChatConversationPageResponse
import com.muscleplay.app.core.network.dto.ChatConversationResponse
import com.muscleplay.app.core.network.dto.ChatMessagePageResponse
import com.muscleplay.app.core.network.dto.ChatTicketResponse
import com.muscleplay.app.core.network.dto.ChatbotHomeResponse
import com.muscleplay.app.core.network.dto.CreateChatConversationRequest
import com.muscleplay.app.core.network.dto.EscalateChatRequest
import com.muscleplay.app.core.network.dto.SendChatMessageRequest
import com.muscleplay.app.core.network.dto.SendChatMessageResponse
import com.muscleplay.app.core.network.dto.SubmitChatFeedbackRequest

interface ChatRepository {
    suspend fun fetchChatbotHome(forceRefresh: Boolean = false): NetworkResult<ChatbotHomeResponse>
    suspend fun createConversation(title: String? = null): NetworkResult<ChatConversationResponse>
    suspend fun updateConversationStatus(conversationId: String, status: String): NetworkResult<ChatConversationResponse>
    suspend fun fetchConversations(page: Int = 0, size: Int = 20): NetworkResult<ChatConversationPageResponse>
    suspend fun fetchConversationDetails(conversationId: String): NetworkResult<ChatConversationResponse>
    suspend fun fetchConversationMessages(conversationId: String, page: Int = 0, size: Int = 30): NetworkResult<ChatMessagePageResponse>
    suspend fun sendMessage(conversationId: String, message: String): NetworkResult<SendChatMessageResponse>
    suspend fun submitMessageFeedback(messageId: String, rating: String, feedbackText: String? = null): NetworkResult<Boolean>
    suspend fun escalateConversation(conversationId: String, category: String, subject: String, description: String): NetworkResult<ChatTicketResponse>
    suspend fun fetchLinkedTicket(conversationId: String): NetworkResult<ChatTicketResponse>
    fun clearCache()
}

class ChatRepositoryImpl(
    private val apiClient: ApiClient,
    private val tokenStorageManager: TokenStorageManager,
) : ChatRepository {

    private var cachedHomeResponse: ChatbotHomeResponse? = null

    override suspend fun fetchChatbotHome(forceRefresh: Boolean): NetworkResult<ChatbotHomeResponse> {
        if (!forceRefresh && cachedHomeResponse != null) {
            return NetworkResult.Success(cachedHomeResponse!!)
        }
        val accessToken = tokenStorageManager.accessToken ?: ""
        return when (val result = apiClient.fetchChatbotHome(accessToken)) {
            is NetworkResult.Success -> {
                cachedHomeResponse = result.data
                result
            }

            else -> result
        }
    }

    override suspend fun createConversation(title: String?): NetworkResult<ChatConversationResponse> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        return apiClient.createConversation(accessToken, CreateChatConversationRequest(title = title))
    }

    override suspend fun updateConversationStatus(conversationId: String, status: String): NetworkResult<ChatConversationResponse> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        return apiClient.updateConversationStatus(accessToken, conversationId, com.muscleplay.app.core.network.dto.UpdateConversationStatusRequestDTO(status = status))
    }

    override suspend fun fetchConversations(page: Int, size: Int): NetworkResult<ChatConversationPageResponse> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        return apiClient.fetchConversations(accessToken, page, size)
    }

    override suspend fun fetchConversationDetails(conversationId: String): NetworkResult<ChatConversationResponse> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        return apiClient.fetchConversationDetails(accessToken, conversationId)
    }

    override suspend fun fetchConversationMessages(
        conversationId: String,
        page: Int,
        size: Int,
    ): NetworkResult<ChatMessagePageResponse> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        return apiClient.fetchConversationMessages(accessToken, conversationId, page, size)
    }

    override suspend fun sendMessage(
        conversationId: String,
        message: String,
    ): NetworkResult<SendChatMessageResponse> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        return apiClient.sendMessage(accessToken, conversationId, SendChatMessageRequest(message = message))
    }

    override suspend fun submitMessageFeedback(
        messageId: String,
        rating: String,
        feedbackText: String?,
    ): NetworkResult<Boolean> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        return apiClient.submitMessageFeedback(
            accessToken,
            messageId,
            SubmitChatFeedbackRequest(rating = rating, feedbackText = feedbackText)
        )
    }

    override suspend fun escalateConversation(
        conversationId: String,
        category: String,
        subject: String,
        description: String,
    ): NetworkResult<ChatTicketResponse> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        return apiClient.escalateConversation(
            accessToken,
            conversationId,
            EscalateChatRequest(category = category, subject = subject, description = description)
        )
    }

    override suspend fun fetchLinkedTicket(conversationId: String): NetworkResult<ChatTicketResponse> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        return apiClient.fetchLinkedTicket(accessToken, conversationId)
    }

    override fun clearCache() {
        cachedHomeResponse = null
    }
}
