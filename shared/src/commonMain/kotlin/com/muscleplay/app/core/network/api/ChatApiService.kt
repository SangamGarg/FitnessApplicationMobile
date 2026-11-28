package com.muscleplay.app.core.network.api

import com.muscleplay.app.core.network.NetworkResult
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

import com.muscleplay.app.core.network.dto.UpdateConversationStatusRequestDTO

interface ChatApiService {
    suspend fun fetchChatbotHome(accessToken: String): NetworkResult<ChatbotHomeResponse>
    suspend fun createConversation(accessToken: String, request: CreateChatConversationRequest): NetworkResult<ChatConversationResponse>
    suspend fun updateConversationStatus(accessToken: String, conversationId: String, request: UpdateConversationStatusRequestDTO): NetworkResult<ChatConversationResponse>
    suspend fun fetchConversations(accessToken: String, page: Int = 0, size: Int = 20): NetworkResult<ChatConversationPageResponse>
    suspend fun fetchConversationDetails(accessToken: String, conversationId: String): NetworkResult<ChatConversationResponse>
    suspend fun fetchConversationMessages(accessToken: String, conversationId: String, page: Int = 0, size: Int = 30): NetworkResult<ChatMessagePageResponse>
    suspend fun sendMessage(accessToken: String, conversationId: String, request: SendChatMessageRequest): NetworkResult<SendChatMessageResponse>
    suspend fun submitMessageFeedback(accessToken: String, messageId: String, request: SubmitChatFeedbackRequest): NetworkResult<Boolean>
    suspend fun escalateConversation(accessToken: String, conversationId: String, request: EscalateChatRequest): NetworkResult<ChatTicketResponse>
    suspend fun fetchLinkedTicket(accessToken: String, conversationId: String): NetworkResult<ChatTicketResponse>
}
