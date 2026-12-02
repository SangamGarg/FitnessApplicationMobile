package com.muscleplay.app.core.network

import com.muscleplay.app.core.network.api.AnalyticsApiService
import com.muscleplay.app.core.network.api.AuthApiService
import com.muscleplay.app.core.network.api.ChatApiService
import com.muscleplay.app.core.network.api.DashboardApiService
import com.muscleplay.app.core.network.api.EmailSupportApiService
import com.muscleplay.app.core.network.api.ExerciseApiService
import com.muscleplay.app.core.network.api.GamesApiService
import com.muscleplay.app.core.network.api.NotificationApiService
import com.muscleplay.app.core.network.api.NutritionApiService
import com.muscleplay.app.core.network.api.ProfileApiService
import com.muscleplay.app.core.network.api.SupportApiService
import com.muscleplay.app.core.network.api.TicketApiService
import com.muscleplay.app.core.network.api.WalletApiService
import com.muscleplay.app.core.network.api.WorkoutApiService
import com.muscleplay.app.core.network.auth.TokenStorageManager
import com.muscleplay.app.core.network.client.HttpClientFactory
import com.muscleplay.app.core.network.dto.AnalyticsHomeResponseDto
import com.muscleplay.app.core.network.dto.AppInfoContentResponseDto
import com.muscleplay.app.core.network.dto.AuthResponseDto
import com.muscleplay.app.core.network.dto.CalculatorHomeResponseDto
import com.muscleplay.app.core.network.dto.ChatConversationPageResponse
import com.muscleplay.app.core.network.dto.ChatConversationResponse
import com.muscleplay.app.core.network.dto.ChatMessagePageResponse
import com.muscleplay.app.core.network.dto.ChatMessageResponse
import com.muscleplay.app.core.network.dto.ChatTicketResponse
import com.muscleplay.app.core.network.dto.ChatbotHomeResponse
import com.muscleplay.app.core.network.dto.CreateChatConversationRequest
import com.muscleplay.app.core.network.dto.CreateSupportTicketRequestDTO
import com.muscleplay.app.core.network.dto.DashboardResponseDto
import com.muscleplay.app.core.network.dto.DeviceRegisterRequestDto
import com.muscleplay.app.core.network.dto.EmailFromUserRequestDto
import com.muscleplay.app.core.network.dto.EmailFromUserResponseDto
import com.muscleplay.app.core.network.dto.EscalateChatRequest
import com.muscleplay.app.core.network.dto.FeedbackRequestDto
import com.muscleplay.app.core.network.dto.FeedbackResponseDto
import com.muscleplay.app.core.network.dto.FollowUsLinkDto
import com.muscleplay.app.core.network.dto.GameCompleteRequestDto
import com.muscleplay.app.core.network.dto.GameDetailResponseDto
import com.muscleplay.app.core.network.dto.GameHistoryPageResponse
import com.muscleplay.app.core.network.dto.GameSessionResponseDto
import com.muscleplay.app.core.network.dto.GameStartRequestDto
import com.muscleplay.app.core.network.dto.GamificationHomeSummaryResponseDto
import com.muscleplay.app.core.network.dto.RewardHistoryPageResponse
import com.muscleplay.app.core.network.dto.AiRecipeRequest
import com.muscleplay.app.core.network.dto.DailyNutritionHomeSummaryResponse
import com.muscleplay.app.core.network.dto.DietPreferencesResponse
import com.muscleplay.app.core.network.dto.ExerciseCatalogPageResponse
import com.muscleplay.app.core.network.dto.ExerciseHomeResponseDto
import com.muscleplay.app.core.network.dto.ExercisePerformanceHistoryResponse
import com.muscleplay.app.core.network.dto.ExerciseResponseDto
import com.muscleplay.app.core.network.dto.FoodItemPageResponse
import com.muscleplay.app.core.network.dto.MuscleGroupVolumeResponse
import com.muscleplay.app.core.network.dto.PersonalRecordResponse
import com.muscleplay.app.core.network.dto.UpdateConversationStatusRequestDTO
import com.muscleplay.app.core.network.dto.WorkoutAnalyticsOverviewResponse
import com.muscleplay.app.core.network.dto.WorkoutExerciseAddRequest
import com.muscleplay.app.core.network.dto.WorkoutPlanPageResponse
import com.muscleplay.app.core.network.dto.WorkoutPlanResponseDto
import com.muscleplay.app.core.network.dto.WorkoutSessionPageResponse
import com.muscleplay.app.core.network.dto.WorkoutSessionResponse
import com.muscleplay.app.core.network.dto.WorkoutSetLogRequest
import com.muscleplay.app.core.network.dto.WorkoutStartRequest
import com.muscleplay.app.core.network.dto.WorkoutTrendsResponse
import com.muscleplay.app.core.network.dto.LogMealRequest
import com.muscleplay.app.core.network.dto.MealEntryResponse
import com.muscleplay.app.core.network.dto.MealHistoryPageResponse
import com.muscleplay.app.core.network.dto.NutritionGoalResponse
import com.muscleplay.app.core.network.dto.RecipePageResponse
import com.muscleplay.app.core.network.dto.RecipeResponse
import com.muscleplay.app.core.network.dto.SendChatMessageRequest
import com.muscleplay.app.core.network.dto.SendChatMessageResponse
import com.muscleplay.app.core.network.dto.SubmitChatFeedbackRequest
import com.muscleplay.app.core.network.dto.UpdateDietPreferencesRequest
import com.muscleplay.app.core.network.dto.UpdateMealRequest
import com.muscleplay.app.core.network.dto.UpdateNutritionGoalRequest
import com.muscleplay.app.core.network.dto.WalletBuyResponseDto
import com.muscleplay.app.core.network.dto.WalletCashoutRequestDto
import com.muscleplay.app.core.network.dto.WalletCashoutResponseDto
import com.muscleplay.app.core.network.dto.WalletEarnResponseDto
import com.muscleplay.app.core.network.dto.WalletHomeResponseDto
import com.muscleplay.app.core.network.dto.WalletRulesResponseDto
import com.muscleplay.app.core.network.dto.WalletTransactionPageResponse
import com.muscleplay.app.core.network.dto.NotificationHistoryResponseDto
import com.muscleplay.app.core.network.dto.NotificationPreferenceRequestDto
import com.muscleplay.app.core.network.dto.OtpActionResponseDto
import com.muscleplay.app.core.network.dto.OtpRequestDto
import com.muscleplay.app.core.network.dto.ProfileHomeResponse
import com.muscleplay.app.core.network.dto.ProgressGalleryPageResponse
import com.muscleplay.app.core.network.dto.ProgressGalleryResponseDto
import com.muscleplay.app.core.network.dto.RefreshTokenRequestDto
import com.muscleplay.app.core.network.dto.RefreshTokenResponseDto
import com.muscleplay.app.core.network.dto.ResetPasswordWithOtpRequestDto
import com.muscleplay.app.core.network.dto.SignInRequestDto
import com.muscleplay.app.core.network.dto.SignUpRequestDto
import com.muscleplay.app.core.network.dto.SmartCalculationRequest
import com.muscleplay.app.core.network.dto.SupportAttachment
import com.muscleplay.app.core.network.dto.SupportEmailHomeResponseDto
import com.muscleplay.app.core.network.dto.SupportFaqPageDto
import com.muscleplay.app.core.network.dto.SupportHomeResponseDto
import com.muscleplay.app.core.network.dto.SupportTicketHomeResponseDto
import com.muscleplay.app.core.network.dto.SupportTicketMessageResponseDTO
import com.muscleplay.app.core.network.dto.SupportTicketResponseDTO
import com.muscleplay.app.core.network.dto.SyncWorkoutRequestDto
import com.muscleplay.app.core.network.dto.UnreadCountResponseDto
import com.muscleplay.app.core.network.dto.UserDetailsDto
import com.muscleplay.app.core.network.dto.UserDetailsResponseDto
import com.muscleplay.app.core.network.dto.UserDto
import com.muscleplay.app.core.network.dto.UserPatchRequestDto
import com.muscleplay.app.core.network.dto.UserRegisterResponseDto
import com.muscleplay.app.core.network.dto.VerifyEmailOtpRequestDto
import com.muscleplay.app.core.network.dto.WorkoutLogDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

private val jsonParser = Json {
    ignoreUnknownKeys = true
    isLenient = true
    coerceInputValues = true
    encodeDefaults = true
}

class ApiClient(
    val baseUrl: String = getPlatformBaseUrl(),
    private val ktorClient: HttpClient = HttpClientFactory.create(),
    var tokenStorageManager: TokenStorageManager? = null,
) : AuthApiService, WorkoutApiService, NotificationApiService, DashboardApiService, ProfileApiService, SupportApiService, EmailSupportApiService, TicketApiService, AnalyticsApiService, GamesApiService, ChatApiService, WalletApiService, NutritionApiService, ExerciseApiService {

    override suspend fun sendSignupOtp(email: String): NetworkResult<OtpActionResponseDto> {
        return executeKtorRequest(
            url = "$baseUrl/otp/signup/send",
            httpMethod = HttpMethod.Post,
            bodyObj = OtpRequestDto(email = email)
        )
    }

    override suspend fun verifySignupOtp(
        email: String,
        otp: String,
    ): NetworkResult<OtpActionResponseDto> {
        return executeKtorRequest(
            url = "$baseUrl/otp/signup/verify",
            httpMethod = HttpMethod.Post,
            bodyObj = VerifyEmailOtpRequestDto(email = email, otp = otp)
        )
    }

    override suspend fun sendForgotPasswordOtp(email: String): NetworkResult<OtpActionResponseDto> {
        return executeKtorRequest(
            url = "$baseUrl/otp/forgot-password/send",
            httpMethod = HttpMethod.Post,
            bodyObj = OtpRequestDto(email = email)
        )
    }

    override suspend fun verifyForgotPasswordOtp(
        email: String,
        otp: String,
    ): NetworkResult<OtpActionResponseDto> {
        return executeKtorRequest(
            url = "$baseUrl/otp/forgot-password/verify",
            httpMethod = HttpMethod.Post,
            bodyObj = VerifyEmailOtpRequestDto(email = email, otp = otp)
        )
    }

    override suspend fun resetPasswordWithOtp(request: ResetPasswordWithOtpRequestDto): NetworkResult<OtpActionResponseDto> {
        return executeKtorRequest(
            url = "$baseUrl/otp/forgot-password/reset",
            httpMethod = HttpMethod.Post,
            bodyObj = request
        )
    }

    override suspend fun loginRegister(
        firebaseIdToken: String,
        referralCode: String?,
    ): NetworkResult<UserRegisterResponseDto> {
        val cleanCode = referralCode?.trim()?.uppercase()?.takeIf { it.isNotBlank() }
        val url = if (cleanCode != null) {
            "$baseUrl/auth/loginRegister?referralCode=$cleanCode"
        } else {
            "$baseUrl/auth/loginRegister"
        }
        return executeKtorRequest(
            url = url,
            httpMethod = HttpMethod.Post,
            headers = mapOf("Authorization" to "Bearer $firebaseIdToken")
        )
    }

    override suspend fun refreshToken(refreshToken: String): NetworkResult<RefreshTokenResponseDto> {
        return executeKtorRequest(
            url = "$baseUrl/auth/refresh-token",
            httpMethod = HttpMethod.Post,
            bodyObj = RefreshTokenRequestDto(refreshToken = refreshToken)
        )
    }

    override suspend fun logout(
        refreshToken: String,
        logoutEverywhere: Boolean,
        accessToken: String,
    ): NetworkResult<Boolean> {
        val extraHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/auth/logout?logoutEverywhere=$logoutEverywhere",
            httpMethod = HttpMethod.Post,
            headers = extraHeader,
            bodyObj = RefreshTokenRequestDto(refreshToken = refreshToken)
        )
    }

    override suspend fun addUserDetails(
        accessToken: String,
        details: UserDetailsDto,
    ): NetworkResult<UserDetailsResponseDto> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/auth/add-details",
            httpMethod = HttpMethod.Post,
            headers = authHeader,
            bodyObj = details
        )
    }

    override suspend fun patchUserDetails(
        accessToken: String,
        patch: UserPatchRequestDto,
    ): NetworkResult<UserDetailsResponseDto> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/auth/patch-details",
            httpMethod = HttpMethod.Patch,
            headers = authHeader,
            bodyObj = patch
        )
    }

    override suspend fun getUserDetails(accessToken: String): NetworkResult<UserDetailsResponseDto> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/auth/get-details",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun deleteUserAccount(accessToken: String): NetworkResult<Boolean> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/auth/delete",
            httpMethod = HttpMethod.Delete,
            headers = authHeader
        )
    }

    override suspend fun signIn(request: SignInRequestDto): NetworkResult<AuthResponseDto> {
        return executeKtorRequest(
            url = "$baseUrl/auth/signin",
            httpMethod = HttpMethod.Post,
            bodyObj = request
        )
    }

    override suspend fun signUp(request: SignUpRequestDto): NetworkResult<AuthResponseDto> {
        return executeKtorRequest(
            url = "$baseUrl/auth/signup",
            httpMethod = HttpMethod.Post,
            bodyObj = request
        )
    }

    override suspend fun getUserProfile(authToken: String): NetworkResult<UserDto> {
        val authHeader =
            if (authToken.isNotBlank()) mapOf("Authorization" to "Bearer $authToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/user/profile",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun fetchWorkoutHistory(authToken: String): NetworkResult<List<WorkoutLogDto>> {
        val authHeader =
            if (authToken.isNotBlank()) mapOf("Authorization" to "Bearer $authToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/workouts/history",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun syncWorkoutLogs(
        authToken: String,
        request: SyncWorkoutRequestDto,
    ): NetworkResult<Boolean> {
        val authHeader =
            if (authToken.isNotBlank()) mapOf("Authorization" to "Bearer $authToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/workouts/sync",
            httpMethod = HttpMethod.Post,
            headers = authHeader,
            bodyObj = request
        )
    }

    override suspend fun registerDevice(
        accessToken: String,
        request: DeviceRegisterRequestDto,
    ): NetworkResult<Boolean> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/devices/register",
            httpMethod = HttpMethod.Post,
            headers = authHeader,
            bodyObj = request
        )
    }

    override suspend fun unregisterDevice(
        accessToken: String,
        deviceId: String,
    ): NetworkResult<Boolean> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/devices/$deviceId",
            httpMethod = HttpMethod.Delete,
            headers = authHeader
        )
    }

    override suspend fun updateNotificationPreference(
        accessToken: String,
        deviceId: String,
        request: NotificationPreferenceRequestDto,
    ): NetworkResult<Boolean> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/devices/$deviceId/notifications",
            httpMethod = HttpMethod.Patch,
            headers = authHeader,
            bodyObj = request
        )
    }

    override suspend fun fetchNotificationHistory(
        accessToken: String,
        page: Int,
        size: Int,
        unreadOnly: Boolean,
    ): NetworkResult<NotificationHistoryResponseDto> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/notifications?page=$page&size=$size&unreadOnly=$unreadOnly",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun fetchUnreadCount(accessToken: String): NetworkResult<UnreadCountResponseDto> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/notifications/unread-count",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun markNotificationAsRead(
        accessToken: String,
        id: String,
    ): NetworkResult<Boolean> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/notifications/$id/read",
            httpMethod = HttpMethod.Patch,
            headers = authHeader
        )
    }

    override suspend fun markAllNotificationsAsRead(accessToken: String): NetworkResult<Boolean> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/notifications/read-all",
            httpMethod = HttpMethod.Patch,
            headers = authHeader
        )
    }

    override suspend fun fetchDashboard(accessToken: String): NetworkResult<DashboardResponseDto> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/dashboard",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun acknowledgeWelcomeReward(accessToken: String): NetworkResult<Boolean> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/dashboard/welcome-reward/acknowledge",
            httpMethod = HttpMethod.Post,
            headers = authHeader
        )
    }

    override suspend fun submitFeedback(
        accessToken: String,
        request: FeedbackRequestDto,
    ): NetworkResult<FeedbackResponseDto> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/feedback/submit",
            httpMethod = HttpMethod.Post,
            headers = authHeader,
            bodyObj = request
        )
    }

    override suspend fun fetchFollowUsLinks(accessToken: String): NetworkResult<List<FollowUsLinkDto>> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/follow-us/links",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun fetchProfileHome(accessToken: String): NetworkResult<ProfileHomeResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/profile/home",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun fetchProgressGallery(
        accessToken: String,
        page: Int,
        size: Int,
    ): NetworkResult<ProgressGalleryPageResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/profile/gallery?page=$page&size=$size",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun fetchGalleryImageDetails(
        accessToken: String,
        imageId: Long,
    ): NetworkResult<ProgressGalleryResponseDto> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/profile/gallery/$imageId",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun uploadProgressGalleryImage(
        accessToken: String,
        attachment: SupportAttachment,
        caption: String?,
    ): NetworkResult<ProgressGalleryResponseDto> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()

        return try {
            val response = ktorClient.post("$baseUrl/profile/gallery") {
                authHeader.forEach { (key, value) -> header(key, value) }
                setBody(
                    MultiPartFormDataContent(
                        formData {
                            if (attachment.bytes != null) {
                                append("file", attachment.bytes, Headers.build {
                                    append(HttpHeaders.ContentDisposition, "filename=\"${attachment.name}\"")
                                    append(HttpHeaders.ContentType, attachment.mimeType)
                                })
                            }
                            if (!caption.isNullOrBlank()) {
                                append("caption", caption)
                            }
                        }
                    )
                )
            }

            if (response.status.isSuccess()) {
                val parsed: ProgressGalleryResponseDto = response.body()
                NetworkResult.Success(parsed)
            } else {
                val errorBody = response.bodyAsText()
                val errorMsg = parseErrorMessage(errorBody, "Server error (${response.status.value})")
                NetworkResult.Error(response.status.value, errorMsg)
            }
        } catch (e: Throwable) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            NetworkResult.Exception(e)
        }
    }

    override suspend fun deleteProgressGalleryImage(
        accessToken: String,
        imageId: Long,
    ): NetworkResult<Boolean> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/profile/gallery/$imageId",
            httpMethod = HttpMethod.Delete,
            headers = authHeader
        )
    }

    override suspend fun fetchSupportHome(accessToken: String): NetworkResult<SupportHomeResponseDto> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/support/home",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun fetchAboutInfo(accessToken: String): NetworkResult<AppInfoContentResponseDto> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/support/about",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun fetchPrivacyPolicy(accessToken: String): NetworkResult<AppInfoContentResponseDto> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/support/privacy-policy",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun fetchTermsConditions(accessToken: String): NetworkResult<AppInfoContentResponseDto> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/support/terms-condition",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun searchFaqs(
        accessToken: String,
        categoryKey: String?,
        query: String?,
        page: Int,
        size: Int,
    ): NetworkResult<SupportFaqPageDto> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        val queryParams = mutableListOf<String>()
        if (!categoryKey.isNullOrBlank()) queryParams.add("categoryKey=$categoryKey")
        if (!query.isNullOrBlank()) queryParams.add("query=$query")
        queryParams.add("page=$page")
        queryParams.add("size=$size")
        val queryString = queryParams.joinToString("&")
        return executeKtorRequest(
            url = "$baseUrl/support/faq?$queryString",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun fetchEmailSupportHome(accessToken: String): NetworkResult<SupportEmailHomeResponseDto> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/support/email/home",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun sendSupportEmail(
        accessToken: String,
        requestDto: EmailFromUserRequestDto,
        attachments: List<SupportAttachment>,
    ): NetworkResult<EmailFromUserResponseDto> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        val requestJson = jsonParser.encodeToString(EmailFromUserRequestDto.serializer(), requestDto)

        return try {
            val response = ktorClient.post("$baseUrl/support/email/send") {
                authHeader.forEach { (key, value) -> header(key, value) }
                setBody(
                    MultiPartFormDataContent(
                        formData {
                            append("request", requestJson, Headers.build {
                                append(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                            })
                            attachments.forEach { att ->
                                if (att.bytes != null) {
                                    append("attachments", att.bytes, Headers.build {
                                        append(HttpHeaders.ContentDisposition, "filename=\"${att.name}\"")
                                        append(HttpHeaders.ContentType, att.mimeType)
                                    })
                                }
                            }
                        }
                    )
                )
            }

            if (response.status.isSuccess()) {
                val parsed: EmailFromUserResponseDto = response.body()
                NetworkResult.Success(parsed)
            } else {
                val errorBody = response.bodyAsText()
                val errorMsg = parseErrorMessage(errorBody, "Server error (${response.status.value})")
                NetworkResult.Error(response.status.value, errorMsg)
            }
        } catch (e: Throwable) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            NetworkResult.Exception(e)
        }
    }

    override suspend fun fetchUserTickets(accessToken: String): NetworkResult<List<SupportTicketResponseDTO>> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/support/tickets",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun fetchTicketDetails(accessToken: String, ticketNumber: String): NetworkResult<SupportTicketResponseDTO> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/support/tickets/$ticketNumber",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun fetchTicketMessages(accessToken: String, ticketNumber: String): NetworkResult<List<SupportTicketMessageResponseDTO>> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/support/tickets/$ticketNumber/messages",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun fetchTicketsHome(accessToken: String): NetworkResult<SupportTicketHomeResponseDto> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/support/tickets/home",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun createTicket(
        accessToken: String,
        requestDto: CreateSupportTicketRequestDTO,
        files: List<SupportAttachment>,
    ): NetworkResult<SupportTicketResponseDTO> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        val requestJson = jsonParser.encodeToString(CreateSupportTicketRequestDTO.serializer(), requestDto)

        return try {
            val response = ktorClient.post("$baseUrl/support/tickets") {
                authHeader.forEach { (key, value) -> header(key, value) }
                setBody(
                    MultiPartFormDataContent(
                        formData {
                            append("ticket", requestJson, Headers.build {
                                append(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                            })
                            files.forEach { att ->
                                if (att.bytes != null) {
                                    append("files", att.bytes, Headers.build {
                                        append(HttpHeaders.ContentDisposition, "filename=\"${att.name}\"")
                                        append(HttpHeaders.ContentType, att.mimeType)
                                    })
                                }
                            }
                        }
                    )
                )
            }

            if (response.status.isSuccess()) {
                val parsed: SupportTicketResponseDTO = response.body()
                NetworkResult.Success(parsed)
            } else {
                val errorBody = response.bodyAsText()
                val errorMsg = parseErrorMessage(errorBody, "Server error (${response.status.value})")
                NetworkResult.Error(response.status.value, errorMsg)
            }
        } catch (e: Throwable) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            NetworkResult.Exception(e)
        }
    }

    override suspend fun fetchAnalyticsHome(accessToken: String): NetworkResult<AnalyticsHomeResponseDto> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/analytics/home",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun fetchCalculatorHome(accessToken: String): NetworkResult<CalculatorHomeResponseDto> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/analytics/calculator/home",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun calculateSmart(
        accessToken: String,
        calculatorKey: String,
        request: SmartCalculationRequest,
    ): NetworkResult<Map<String, JsonElement>> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/analytics/$calculatorKey",
            httpMethod = HttpMethod.Post,
            headers = authHeader,
            bodyObj = request
        )
    }

    override suspend fun fetchGamificationHome(accessToken: String): NetworkResult<GamificationHomeSummaryResponseDto> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/gamification/home/summary",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun fetchGameDetails(accessToken: String, gameType: String): NetworkResult<GameDetailResponseDto> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/gamification/$gameType/details",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun startGameSession(
        accessToken: String,
        request: GameStartRequestDto,
    ): NetworkResult<GameSessionResponseDto> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/gamification/sessions/start",
            httpMethod = HttpMethod.Post,
            headers = authHeader,
            bodyObj = request
        )
    }

    override suspend fun completeGameSession(
        accessToken: String,
        sessionId: String,
        request: GameCompleteRequestDto,
    ): NetworkResult<GameSessionResponseDto> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/gamification/sessions/$sessionId/complete",
            httpMethod = HttpMethod.Post,
            headers = authHeader,
            bodyObj = request
        )
    }

    override suspend fun fetchRewardHistory(
        accessToken: String,
        page: Int,
        size: Int,
    ): NetworkResult<RewardHistoryPageResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/gamification/rewards/history?page=$page&size=$size",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun fetchGameHistory(
        accessToken: String,
        page: Int,
        size: Int,
    ): NetworkResult<GameHistoryPageResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/gamification/history?page=$page&size=$size",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun fetchChatbotHome(accessToken: String): NetworkResult<ChatbotHomeResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/support/chat/home",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun createConversation(
        accessToken: String,
        request: CreateChatConversationRequest,
    ): NetworkResult<ChatConversationResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/support/chat/conversations",
            httpMethod = HttpMethod.Post,
            headers = authHeader,
            bodyObj = request
        )
    }

    override suspend fun updateConversationStatus(
        accessToken: String,
        conversationId: String,
        request: UpdateConversationStatusRequestDTO,
    ): NetworkResult<ChatConversationResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/support/chat/conversations/$conversationId",
            httpMethod = HttpMethod.Post,
            headers = authHeader,
            bodyObj = request
        )
    }

    override suspend fun fetchConversations(
        accessToken: String,
        page: Int,
        size: Int,
    ): NetworkResult<ChatConversationPageResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/support/chat/conversations?page=$page&size=$size",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun fetchConversationDetails(
        accessToken: String,
        conversationId: String,
    ): NetworkResult<ChatConversationResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/support/chat/conversations/$conversationId",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun fetchConversationMessages(
        accessToken: String,
        conversationId: String,
        page: Int,
        size: Int,
    ): NetworkResult<ChatMessagePageResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/support/chat/conversations/$conversationId/messages?page=$page&size=$size",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun sendMessage(
        accessToken: String,
        conversationId: String,
        request: SendChatMessageRequest,
    ): NetworkResult<SendChatMessageResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/support/chat/conversations/$conversationId/messages",
            httpMethod = HttpMethod.Post,
            headers = authHeader,
            bodyObj = request
        )
    }

    override suspend fun submitMessageFeedback(
        accessToken: String,
        messageId: String,
        request: SubmitChatFeedbackRequest,
    ): NetworkResult<Boolean> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/support/chat/messages/$messageId/feedback",
            httpMethod = HttpMethod.Post,
            headers = authHeader,
            bodyObj = request
        )
    }

    override suspend fun escalateConversation(
        accessToken: String,
        conversationId: String,
        request: EscalateChatRequest,
    ): NetworkResult<ChatTicketResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/support/chat/conversations/$conversationId/escalate",
            httpMethod = HttpMethod.Post,
            headers = authHeader,
            bodyObj = request
        )
    }

    override suspend fun fetchLinkedTicket(
        accessToken: String,
        conversationId: String,
    ): NetworkResult<ChatTicketResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/support/chat/conversations/$conversationId/ticket",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun fetchWalletHome(accessToken: String): NetworkResult<WalletHomeResponseDto> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/wallet/home",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun fetchWalletRules(accessToken: String): NetworkResult<WalletRulesResponseDto> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/wallet/rules",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun fetchWalletBuy(accessToken: String): NetworkResult<WalletBuyResponseDto> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/wallet/buy",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun initiatePurchase(
        accessToken: String,
        packageId: Long,
        transactionId: String,
    ): NetworkResult<Boolean> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/wallet/buy/initiate?packageId=$packageId&transactionId=$transactionId",
            httpMethod = HttpMethod.Post,
            headers = authHeader
        )
    }

    override suspend fun completePurchase(
        accessToken: String,
        transactionId: String,
        success: Boolean,
    ): NetworkResult<Boolean> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/wallet/buy/complete/$transactionId?success=$success",
            httpMethod = HttpMethod.Post,
            headers = authHeader
        )
    }

    override suspend fun fetchWalletEarn(accessToken: String): NetworkResult<WalletEarnResponseDto> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/wallet/earn",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun fetchWalletCashout(accessToken: String): NetworkResult<WalletCashoutResponseDto> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/wallet/cashout",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun requestCashout(
        accessToken: String,
        request: WalletCashoutRequestDto,
    ): NetworkResult<Boolean> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/wallet/cashout/request",
            httpMethod = HttpMethod.Post,
            headers = authHeader,
            bodyObj = request
        )
    }

    override suspend fun fetchWalletTransactions(
        accessToken: String,
        page: Int,
        size: Int,
    ): NetworkResult<WalletTransactionPageResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/wallet/transactions?page=$page&size=$size",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun fetchHomeSummary(
        accessToken: String,
        date: String?,
    ): NetworkResult<DailyNutritionHomeSummaryResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        val url = if (!date.isNullOrBlank()) "$baseUrl/nutrition/home/summary?date=$date" else "$baseUrl/nutrition/home/summary"
        return executeKtorRequest(
            url = url,
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun searchFoods(
        accessToken: String,
        query: String?,
        page: Int,
        size: Int,
    ): NetworkResult<FoodItemPageResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        val url = if (!query.isNullOrBlank()) "$baseUrl/nutrition/foods?query=$query&page=$page&size=$size" else "$baseUrl/nutrition/foods?page=$page&size=$size"
        return executeKtorRequest(
            url = url,
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun logMeal(
        accessToken: String,
        request: LogMealRequest,
    ): NetworkResult<MealEntryResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/nutrition/meals",
            httpMethod = HttpMethod.Post,
            headers = authHeader,
            bodyObj = request
        )
    }

    override suspend fun updateMeal(
        accessToken: String,
        mealId: String,
        request: UpdateMealRequest,
    ): NetworkResult<MealEntryResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/nutrition/meals/$mealId",
            httpMethod = HttpMethod.Put,
            headers = authHeader,
            bodyObj = request
        )
    }

    override suspend fun deleteMeal(accessToken: String, mealId: String): NetworkResult<Boolean> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/nutrition/meals/$mealId",
            httpMethod = HttpMethod.Delete,
            headers = authHeader
        )
    }

    override suspend fun fetchMealHistory(
        accessToken: String,
        page: Int,
        size: Int,
    ): NetworkResult<MealHistoryPageResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/nutrition/meals/history?page=$page&size=$size",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun fetchRecipes(
        accessToken: String,
        query: String?,
        dietaryPreference: String?,
        page: Int,
        size: Int,
    ): NetworkResult<RecipePageResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        val queryPart = if (!query.isNullOrBlank()) "&query=$query" else ""
        val prefPart = if (!dietaryPreference.isNullOrBlank()) "&dietaryPreference=$dietaryPreference" else ""
        val url = "$baseUrl/nutrition/recipes?page=$page&size=$size$queryPart$prefPart"
        return executeKtorRequest(
            url = url,
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun fetchRecipeDetails(
        accessToken: String,
        recipeId: String,
    ): NetworkResult<RecipeResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/nutrition/recipes/$recipeId",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun generateAiRecipes(
        accessToken: String,
        request: AiRecipeRequest,
    ): NetworkResult<List<RecipeResponse>> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/nutrition/recipes/generate",
            httpMethod = HttpMethod.Post,
            headers = authHeader,
            bodyObj = request
        )
    }

    override suspend fun logRecipeAsMeal(
        accessToken: String,
        recipeId: String,
        mealType: String,
        date: String?,
    ): NetworkResult<Boolean> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        val datePart = if (!date.isNullOrBlank()) "&date=$date" else ""
        return executeKtorRequest(
            url = "$baseUrl/nutrition/recipes/$recipeId/log?mealType=$mealType$datePart",
            httpMethod = HttpMethod.Post,
            headers = authHeader
        )
    }

    override suspend fun fetchDietPreferences(accessToken: String): NetworkResult<DietPreferencesResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/nutrition/preferences",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun updateDietPreferences(
        accessToken: String,
        request: UpdateDietPreferencesRequest,
    ): NetworkResult<DietPreferencesResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/nutrition/preferences",
            httpMethod = HttpMethod.Put,
            headers = authHeader,
            bodyObj = request
        )
    }

    override suspend fun fetchNutritionGoals(accessToken: String): NetworkResult<NutritionGoalResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/nutrition/goals",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun updateNutritionGoals(
        accessToken: String,
        request: UpdateNutritionGoalRequest,
    ): NetworkResult<NutritionGoalResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/nutrition/goals",
            httpMethod = HttpMethod.Put,
            headers = authHeader,
            bodyObj = request
        )
    }

    override suspend fun fetchExerciseHome(accessToken: String): NetworkResult<ExerciseHomeResponseDto> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/exercise/home",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun fetchExerciseCatalog(
        accessToken: String,
        query: String?,
        difficulty: String?,
        type: String?,
        muscle: String?,
        role: String?,
        page: Int,
        size: Int,
    ): NetworkResult<ExerciseCatalogPageResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        val queryPart = if (!query.isNullOrBlank()) "&query=$query" else ""
        val diffPart = if (!difficulty.isNullOrBlank()) "&difficulty=$difficulty" else ""
        val typePart = if (!type.isNullOrBlank()) "&type=$type" else ""
        val musclePart = if (!muscle.isNullOrBlank()) "&muscle=$muscle" else ""
        val rolePart = if (!role.isNullOrBlank()) "&role=$role" else ""
        val url = "$baseUrl/exercise/catalog?page=$page&size=$size$queryPart$diffPart$typePart$musclePart$rolePart"
        return executeKtorRequest(
            url = url,
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun fetchExercisesByMuscle(
        accessToken: String,
        muscle: String,
        role: String?,
        page: Int,
        size: Int,
    ): NetworkResult<ExerciseCatalogPageResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        val rolePart = if (!role.isNullOrBlank()) "&role=$role" else ""
        val url = "$baseUrl/exercise/catalog/by-muscle?muscle=$muscle&page=$page&size=$size$rolePart"
        return executeKtorRequest(
            url = url,
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun fetchExerciseDetails(
        accessToken: String,
        id: Long,
    ): NetworkResult<ExerciseResponseDto> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/exercise/catalog/$id",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun fetchWorkoutPlans(
        accessToken: String,
        query: String?,
        goal: String?,
        difficulty: String?,
        page: Int,
        size: Int,
    ): NetworkResult<WorkoutPlanPageResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        val queryPart = if (!query.isNullOrBlank()) "&query=$query" else ""
        val goalPart = if (!goal.isNullOrBlank()) "&goal=$goal" else ""
        val diffPart = if (!difficulty.isNullOrBlank()) "&difficulty=$difficulty" else ""
        val url = "$baseUrl/exercise/workout-plans?page=$page&size=$size$queryPart$goalPart$diffPart"
        return executeKtorRequest(
            url = url,
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun fetchWorkoutPlanDetails(
        accessToken: String,
        id: Long,
    ): NetworkResult<WorkoutPlanResponseDto> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/exercise/workout-plans/$id",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun startWorkoutSession(
        accessToken: String,
        request: WorkoutStartRequest,
    ): NetworkResult<WorkoutSessionResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/exercise/workouts/sessions",
            httpMethod = HttpMethod.Post,
            headers = authHeader,
            bodyObj = request
        )
    }

    override suspend fun fetchWorkoutSession(
        accessToken: String,
        workoutId: Long,
    ): NetworkResult<WorkoutSessionResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/exercise/workouts/sessions/$workoutId",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun pauseWorkoutSession(
        accessToken: String,
        workoutId: Long,
    ): NetworkResult<WorkoutSessionResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/exercise/workouts/sessions/$workoutId/pause",
            httpMethod = HttpMethod.Post,
            headers = authHeader
        )
    }

    override suspend fun resumeWorkoutSession(
        accessToken: String,
        workoutId: Long,
    ): NetworkResult<WorkoutSessionResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/exercise/workouts/sessions/$workoutId/resume",
            httpMethod = HttpMethod.Post,
            headers = authHeader
        )
    }

    override suspend fun addExerciseToWorkout(
        accessToken: String,
        workoutId: Long,
        request: WorkoutExerciseAddRequest,
    ): NetworkResult<WorkoutSessionResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/exercise/workouts/sessions/$workoutId/exercises",
            httpMethod = HttpMethod.Post,
            headers = authHeader,
            bodyObj = request
        )
    }

    override suspend fun logSet(
        accessToken: String,
        workoutId: Long,
        exerciseLogId: Long,
        request: WorkoutSetLogRequest,
    ): NetworkResult<WorkoutSessionResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/exercise/workouts/sessions/$workoutId/exercises/$exerciseLogId/sets",
            httpMethod = HttpMethod.Post,
            headers = authHeader,
            bodyObj = request
        )
    }

    override suspend fun completeWorkoutSession(
        accessToken: String,
        workoutId: Long,
    ): NetworkResult<WorkoutSessionResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/exercise/workouts/sessions/$workoutId/complete",
            httpMethod = HttpMethod.Post,
            headers = authHeader
        )
    }

    override suspend fun cancelWorkoutSession(
        accessToken: String,
        workoutId: Long,
    ): NetworkResult<WorkoutSessionResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/exercise/workouts/sessions/$workoutId/cancel",
            httpMethod = HttpMethod.Post,
            headers = authHeader
        )
    }

    override suspend fun fetchWorkoutHistory(
        accessToken: String,
        page: Int,
        size: Int,
    ): NetworkResult<WorkoutSessionPageResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/exercise/workouts/sessions?page=$page&size=$size",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun fetchAnalyticsOverview(
        accessToken: String,
        from: String?,
        to: String?,
        timeZone: String,
    ): NetworkResult<WorkoutAnalyticsOverviewResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        val fromPart = if (!from.isNullOrBlank()) "&from=$from" else ""
        val toPart = if (!to.isNullOrBlank()) "&to=$to" else ""
        val url = "$baseUrl/exercise/workouts/analytics/overview?timeZone=$timeZone$fromPart$toPart"
        return executeKtorRequest(
            url = url,
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun fetchPersonalRecords(
        accessToken: String,
        timeZone: String,
    ): NetworkResult<List<PersonalRecordResponse>> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        return executeKtorRequest(
            url = "$baseUrl/exercise/workouts/analytics/records?timeZone=$timeZone",
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun fetchExercisePerformanceHistory(
        accessToken: String,
        exerciseId: Long,
        from: String?,
        to: String?,
        timeZone: String,
        page: Int,
        size: Int,
    ): NetworkResult<ExercisePerformanceHistoryResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        val fromPart = if (!from.isNullOrBlank()) "&from=$from" else ""
        val toPart = if (!to.isNullOrBlank()) "&to=$to" else ""
        val url = "$baseUrl/exercise/workouts/analytics/exercises/$exerciseId/history?page=$page&size=$size&timeZone=$timeZone$fromPart$toPart"
        return executeKtorRequest(
            url = url,
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun fetchMuscleGroupVolume(
        accessToken: String,
        from: String?,
        to: String?,
        timeZone: String,
    ): NetworkResult<MuscleGroupVolumeResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        val fromPart = if (!from.isNullOrBlank()) "&from=$from" else ""
        val toPart = if (!to.isNullOrBlank()) "&to=$to" else ""
        val url = "$baseUrl/exercise/workouts/analytics/muscle-groups/volume?timeZone=$timeZone$fromPart$toPart"
        return executeKtorRequest(
            url = url,
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    override suspend fun fetchWorkoutTrends(
        accessToken: String,
        from: String?,
        to: String?,
        period: String,
        timeZone: String,
    ): NetworkResult<WorkoutTrendsResponse> {
        val authHeader =
            if (accessToken.isNotBlank()) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        val fromPart = if (!from.isNullOrBlank()) "&from=$from" else ""
        val toPart = if (!to.isNullOrBlank()) "&to=$to" else ""
        val url = "$baseUrl/exercise/workouts/analytics/trends?period=$period&timeZone=$timeZone$fromPart$toPart"
        return executeKtorRequest(
            url = url,
            httpMethod = HttpMethod.Get,
            headers = authHeader
        )
    }

    private suspend inline fun <reified T> executeKtorRequest(
        url: String,
        httpMethod: HttpMethod = HttpMethod.Get,
        headers: Map<String, String> = emptyMap(),
        bodyObj: Any? = null,
    ): NetworkResult<T> = withContext(Dispatchers.Default) {
        val storage = tokenStorageManager
        val isAuthEndpoint = url.contains("/auth/loginRegister") ||
                url.contains("/auth/refresh-token") ||
                url.contains("/auth/signin") ||
                url.contains("/auth/signup") ||
                url.contains("/otp/")

        val currentToken = storage?.accessToken
        val authHeaders =
            if (!headers.containsKey("Authorization") && !currentToken.isNullOrBlank() && !isAuthEndpoint) {
                headers + ("Authorization" to "Bearer $currentToken")
            } else {
                headers
            }

        var result = sendKtorRequest<T>(url, httpMethod, authHeaders, bodyObj)

        // Handle 401 Unauthorized for protected endpoints with automatic thread-safe token refresh retry
        if (result is NetworkResult.Error && result.statusCode == 401 && !isAuthEndpoint && storage != null) {
            val failedToken = authHeaders["Authorization"]?.removePrefix("Bearer ")
            val refreshResult = storage.performTokenRefresh(
                refreshCall = { rToken -> refreshToken(rToken) },
                failedToken = failedToken
            )

            if (refreshResult is NetworkResult.Success) {
                val newAccessToken = refreshResult.data
                val retriedHeaders = headers + ("Authorization" to "Bearer $newAccessToken")
                result = sendKtorRequest<T>(url, httpMethod, retriedHeaders, bodyObj)
            }
        }

        result
    }

    private suspend inline fun <reified T> sendKtorRequest(
        url: String,
        httpMethod: HttpMethod,
        headers: Map<String, String>,
        bodyObj: Any?,
    ): NetworkResult<T> {
        return try {
            val response = ktorClient.request(url) {
                method = httpMethod
                headers.forEach { (key, value) ->
                    header(key, value)
                }
                if (bodyObj != null) {
                    contentType(ContentType.Application.Json)
                    setBody(bodyObj)
                }
            }

            if (response.status.isSuccess()) {
                if (T::class == Boolean::class) {
                    @Suppress("UNCHECKED_CAST")
                    NetworkResult.Success(true as T)
                } else {
                    val parsed: T = response.body()
                    NetworkResult.Success(parsed)
                }
            } else {
                val errorBody = response.bodyAsText()
                val errorMsg = parseErrorMessage(errorBody, "Server error (${response.status.value})")
                NetworkResult.Error(response.status.value, errorMsg)
            }
        } catch (e: Throwable) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            NetworkResult.Exception(e)
        }
    }

    private fun parseErrorMessage(json: String, fallback: String): String {
        if (json.isBlank()) return fallback
        return try {
            val element = jsonParser.parseToJsonElement(json)
            val jsonObject = element as? JsonObject ?: return fallback
            jsonObject["message"]?.let { (it as? JsonPrimitive)?.content }
                ?: jsonObject["error"]?.let { (it as? JsonPrimitive)?.content }
                ?: jsonObject["status"]?.let { (it as? JsonPrimitive)?.content }
                ?: fallback
        } catch (e: Throwable) {
            fallback
        }
    }
}
