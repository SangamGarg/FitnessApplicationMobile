package com.muscleplay.app.core.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class DeviceRegisterRequestDto(
    val deviceId: String,
    val fcmToken: String,
    val platform: String = "ANDROID",
    val deviceName: String = "Android Device",
    val appVersion: String? = "1.0.0",
    val notificationEnabled: Boolean = true,
)

@Serializable
data class NotificationPreferenceRequestDto(
    val notificationEnabled: Boolean,
)

@Serializable
data class NotificationItemDto(
    val id: String = "",
    val title: String? = null,
    val body: String? = null,
    val imageUrl: String? = null,
    val data: Map<String, String>? = null,
    val createdAt: String? = null,
    val readAt: String? = null,
    val read: Boolean = false,
    val category: String? = null,
    val timestamp: String? = null,
    val targetRoute: String? = null,
) {
    val displayTitle: String
        get() = title ?: "Notification"

    val displayBody: String
        get() = body ?: ""

    val displayCategory: String
        get() = category ?: data?.get("category") ?: "SYSTEM_ANNOUNCEMENT"

    val displayTimestamp: String
        get() = timestamp ?: createdAt?.take(10) ?: "Recent"

    val displayTargetRoute: String?
        get() = targetRoute ?: data?.get("targetRoute") ?: data?.get("route")
}

@Serializable
data class NotificationHistoryResponseDto(
    val content: List<NotificationItemDto> = emptyList(),
    val page: PageMetadata = PageMetadata(),
    val unreadCount: Int = 0,
)

@Serializable
data class UnreadCountResponseDto(
    val unreadCount: Int = 0,
)
