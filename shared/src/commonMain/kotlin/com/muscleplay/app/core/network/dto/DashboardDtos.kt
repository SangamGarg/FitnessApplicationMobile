package com.muscleplay.app.core.network.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

private val jsonConfig = Json {
    ignoreUnknownKeys = true
    isLenient = true
    coerceInputValues = true
}

typealias DailyNutritionSummaryResponse = DailyNutritionHomeSummaryResponse

@Serializable
data class DashboardResponseDto(
    val welcomeMessage: String? = null,
    val subtitle: String? = null,
    val imageUrl: String? = null,
    val wallet: WalletSummary? = null,
    val notifications: NotificationSummary? = null,
    val banners: List<AppBannerResponse> = emptyList(),
    val user: UserSummary? = null,
    val activity: ActivitySummaryResponseDto? = null,
    val nutrition: DailyNutritionHomeSummaryResponse? = null,
    val workoutAnalytics: WorkoutAnalyticsOverviewResponse? = null,
    val recommendedWorkout: WorkoutRecommendation? = null,
    val gamification: GamificationSummary? = null,
    val achievements: AchievementSummary? = null,
    val challenges: ChallengeSummary? = null,
    val generatedAt: String? = null,
) {
    @Serializable
    data class AppBannerResponse(
        val id: Long? = null,
        val bannerKey: String? = null,
        val title: String? = null,
        val subTitle: String? = null,
        val description: String? = null,
        val imageUrl: String? = null,
        val mobileImageUrl: String? = null,
        val actionLabel: String? = null,
        val actionType: String? = null,
        val actionValue: String? = null,
    )

    @Serializable
    data class UserSummary(
        val userId: String? = null,
        val email: String? = null,
        val name: String? = null,
        val profileImageUrl: String? = null,
        val gender: String? = null,
        val age: Int? = null,
        val heightCm: Double? = null,
        val weightKg: Double? = null,
        val activityLevel: String? = null,
        val goal: String? = null,
        val profileCompleted: Boolean = false,
    )

    @Serializable
    data class WalletSummary(
        val balanceCoins: Long = 0L,
    )

    @Serializable
    data class NotificationSummary(
        val unreadCount: Long = 0L,
    )

    @Serializable
    data class WorkoutRecommendation(
        val id: Long? = null,
        val planKey: String? = null,
        val name: String? = null,
        val description: String? = null,
        val goal: String? = null,
        val difficulty: String? = null,
        val estimatedSessionMinutes: Int? = null,
        val daysPerWeek: Int = 0,
    )

    @Serializable
    data class GamificationSummary(
        val totalXp: Long = 0L,
        val level: Int = 1,
        val coins: Long = 0L,
        val currentStreak: Int = 0,
        val longestStreak: Int = 0,
        val lastActiveDate: String? = null,
        val xpToNextLevel: Long = 0L,
    )

    @Serializable
    data class AchievementSummary(
        val unlockedCount: Int = 0,
        val totalCount: Int = 0,
        val recentUnlocked: List<AchievementItemDto> = emptyList(),
    )

    @Serializable
    data class ChallengeSummary(
        val activeCount: Int = 0,
        val challenges: List<ChallengeItemDto> = emptyList(),
    )
}

@Serializable
data class AchievementItemDto(
    val id: Long? = null,
    val achievementKey: String? = null,
    val title: String? = null,
    val description: String? = null,
    val iconUrl: String? = null,
    val unlockedAt: String? = null,
)

@Serializable
data class ChallengeItemDto(
    val id: Long? = null,
    val challengeKey: String? = null,
    val title: String? = null,
    val description: String? = null,
    val rewardCoins: Long = 0L,
    val completed: Boolean = false,
    val progressPercent: Int = 0,
)

@Serializable
data class WorkoutAnalyticsOverviewResponse(
    val from: String? = null,
    val to: String? = null,
    val totalWorkouts: Long = 0L,
    val totalDurationSeconds: Long = 0L,
    val averageDurationSeconds: Long = 0L,
    val totalSets: Long = 0L,
    val totalReps: Long = 0L,
    val totalVolumeKg: Double? = null,
    val activeDays: Long = 0L,
)

@Serializable
data class ActivitySummaryResponseDto(
    val date: String? = null,
    val timeZone: String? = null,
    val activeMinutes: Int = 0,
    val caloriesBurned: Double? = null,
    val distanceMeters: Double? = null,
    val steps: Long = 0L,
    val completedActivities: Long = 0L,
    val dailyGoalMinutes: Int = 0,
    val goalProgressPercent: Int = 0,
)

object DashboardJsonParser {
    fun parseDashboardResponseDto(json: String): DashboardResponseDto {
        if (json.isBlank()) return DashboardResponseDto()
        return try {
            jsonConfig.decodeFromString<DashboardResponseDto>(json)
        } catch (e: Throwable) {
            DashboardResponseDto()
        }
    }
}
