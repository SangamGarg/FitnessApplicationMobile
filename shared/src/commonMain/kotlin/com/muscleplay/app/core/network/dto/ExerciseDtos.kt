package com.muscleplay.app.core.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class ExerciseHomeResponseDto(
    val title: String? = null,
    val subTitle: String? = null,
    val description: String? = null,
    val activeWorkout: ActiveWorkoutDto? = null,
    val stats: WorkoutHomeStatsDto? = null,
    val recentWorkouts: List<RecentWorkoutDto> = emptyList(),
    val featuredPlans: List<PlanSummaryDto> = emptyList(),
    val muscleGroups: List<MuscleGroupSummaryDto> = emptyList(),
    val newExercises: List<ExerciseSummaryDto> = emptyList(),
    val filters: HomeFiltersDto? = null,
)

@Serializable
data class ActiveWorkoutDto(
    val id: Long = 0L,
    val status: String = "IN_PROGRESS",
    val startedAt: String? = null,
    val workoutPlanId: Long? = null,
    val exerciseCount: Int = 0,
)

@Serializable
data class WorkoutHomeStatsDto(
    val totalCompletedWorkouts: Long = 0L,
    val completedLast7Days: Long = 0L,
)

@Serializable
data class RecentWorkoutDto(
    val id: Long = 0L,
    val workoutPlanId: Long? = null,
    val startedAt: String? = null,
    val completedAt: String? = null,
    val durationSeconds: Int? = null,
    val exerciseCount: Int = 0,
)

@Serializable
data class PlanSummaryDto(
    val id: Long = 0L,
    val planKey: String? = null,
    val name: String = "",
    val goal: String? = null,
    val difficulty: String? = null,
    val durationWeeks: Int = 0,
    val daysPerWeek: Int = 0,
    val estimatedSessionMinutes: Int? = null,
)

@Serializable
data class MuscleGroupSummaryDto(
    val muscleKey: String = "",
    val name: String = "",
    val exerciseCount: Long = 0L,
)

@Serializable
data class ExerciseSummaryDto(
    val id: Long = 0L,
    val exerciseKey: String = "",
    val name: String = "",
    val difficulty: String? = null,
    val exerciseType: String? = null,
    val equipment: String? = null,
    val thumbnailUrl: String? = null,
)

@Serializable
data class HomeFiltersDto(
    val exerciseTypes: List<String> = emptyList(),
    val difficulties: List<String> = emptyList(),
)

@Serializable
data class MediaItemDto(
    val id: Long = 0L,
    val type: String = "IMAGE",
    val url: String = "",
    val thumbnailUrl: String? = null,
    val sortOrder: Int = 0,
    val primary: Boolean = false,
)

@Serializable
data class MuscleGroupItemDto(
    val muscleKey: String = "",
    val name: String = "",
)

@Serializable
data class ExerciseMuscleListDto(
    val role: String = "PRIMARY",
    val muscleGroup: MuscleGroupItemDto = MuscleGroupItemDto(),
)

@Serializable
data class CategoryItemDto(
    val categoryKey: String = "",
    val name: String = "",
)

@Serializable
data class SubCategoryItemDto(
    val subCategoryKey: String = "",
    val name: String = "",
)

@Serializable
data class LevelItemDto(
    val levelKey: String = "",
    val name: String = "",
    val sortOrder: Int = 0,
)

@Serializable
data class ExerciseDetailItemDto(
    val setup: String? = null,
    val benefits: String? = null,
    val safetyNotes: String? = null,
    val commonMistakes: String? = null,
)

@Serializable
data class ExerciseResponseDto(
    val id: Long = 0L,
    val exerciseKey: String = "",
    val name: String = "",
    val description: String? = null,
    val instructionsJson: String? = null,
    val difficulty: String = "BEGINNER",
    val exerciseType: String = "STRENGTH",
    val movementPattern: String? = null,
    val equipment: String? = null,
    val unilateral: Boolean = false,
    val supportsAiTracking: Boolean = false,
    val trackingConfigJson: String? = null,
    val published: Boolean = true,
    val media: List<MediaItemDto> = emptyList(),
    val exerciseMuscles: List<ExerciseMuscleListDto> = emptyList(),
    val category: CategoryItemDto? = null,
    val subCategory: SubCategoryItemDto? = null,
    val level: LevelItemDto? = null,
    val detail: ExerciseDetailItemDto? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
)

@Serializable
data class ExerciseCatalogPageResponse(
    val content: List<ExerciseResponseDto> = emptyList(),
    val page: PageMetadata = PageMetadata(),
)

@Serializable
data class PlanExerciseDto(
    val exerciseId: Long = 0L,
    val exerciseKey: String = "",
    val exerciseName: String = "",
    val sortOrder: Int = 0,
    val targetSets: Int = 3,
    val targetRepsMin: Int? = null,
    val targetRepsMax: Int? = null,
    val targetDurationSeconds: Int? = null,
    val restSeconds: Int? = null,
    val targetWeightKg: Double? = null,
    val notes: String? = null,
)

@Serializable
data class DayDto(
    val id: Long = 0L,
    val dayNumber: Int = 1,
    val name: String = "",
    val restDay: Boolean = false,
    val exercises: List<PlanExerciseDto> = emptyList(),
)

@Serializable
data class WorkoutPlanResponseDto(
    val id: Long = 0L,
    val planKey: String = "",
    val name: String = "",
    val description: String? = null,
    val goal: String? = null,
    val difficulty: String? = null,
    val durationWeeks: Int = 0,
    val daysPerWeek: Int = 0,
    val estimatedSessionMinutes: Int? = null,
    val equipmentRequirementsJson: String? = null,
    val published: Boolean = true,
    val version: Int = 1,
    val days: List<DayDto> = emptyList(),
    val createdAt: String? = null,
    val updatedAt: String? = null,
)

@Serializable
data class WorkoutPlanPageResponse(
    val content: List<WorkoutPlanResponseDto> = emptyList(),
    val page: PageMetadata = PageMetadata(),
)

@Serializable
data class WorkoutStartRequest(
    val clientRequestId: String,
    val sessionMode: String = "MANUAL",
    val workoutPlanId: Long? = null,
    val planDayId: Long? = null,
)

@Serializable
data class WorkoutExerciseAddRequest(
    val exerciseId: Long,
    val trackingMethod: String = "MANUAL",
    val trackerVersion: String? = "1.0.0",
)

@Serializable
data class WorkoutSetLogRequest(
    val setNumber: Short,
    val repsCompleted: Int? = null,
    val weightKg: Double? = null,
    val durationSeconds: Int? = null,
    val restSeconds: Int? = null,
    val repConfidence: Double? = null,
)

@Serializable
data class SetLogDto(
    val id: Long = 0L,
    val setNumber: Int = 1,
    val repsCompleted: Int? = null,
    val weightKg: Double? = null,
    val durationSeconds: Int? = null,
    val restSeconds: Int? = null,
    val repConfidence: Double? = null,
    val completedAt: String? = null,
)

@Serializable
data class ExerciseLogDto(
    val id: Long = 0L,
    val exerciseId: Long = 0L,
    val exerciseKey: String = "",
    val exerciseName: String = "",
    val sortOrder: Int = 0,
    val status: String? = null,
    val trackingMethod: String? = null,
    val trackerVersion: String? = null,
    val sets: List<SetLogDto> = emptyList(),
)

@Serializable
data class WorkoutSessionResponse(
    val id: Long = 0L,
    val workoutPlanId: Long? = null,
    val planDayId: Long? = null,
    val sessionMode: String = "MANUAL",
    val status: String = "IN_PROGRESS",
    val startedAt: String? = null,
    val completedAt: String? = null,
    val durationSeconds: Int? = null,
    val exercises: List<ExerciseLogDto> = emptyList(),
)

@Serializable
data class WorkoutSessionPageResponse(
    val content: List<WorkoutSessionResponse> = emptyList(),
    val page: PageMetadata = PageMetadata(),
)

@Serializable
data class RecordValueDto(
    val value: Double = 0.0,
    val unit: String? = null,
    val achievedAt: String? = null,
)

@Serializable
data class PersonalRecordResponse(
    val exerciseId: Long = 0L,
    val exerciseKey: String = "",
    val exerciseName: String = "",
    val maxWeight: RecordValueDto? = null,
    val maxReps: RecordValueDto? = null,
    val maxDuration: RecordValueDto? = null,
    val estimatedOneRepMax: RecordValueDto? = null,
)

@Serializable
data class PerformancePointDto(
    val workoutId: Long = 0L,
    val completedAt: String? = null,
    val workoutDurationSeconds: Int? = null,
    val sets: Int = 0,
    val totalReps: Long = 0L,
    val volumeKg: Double = 0.0,
    val bestWeightKg: Double = 0.0,
    val estimatedOneRepMaxKg: Double = 0.0,
)

@Serializable
data class ExercisePerformanceHistoryResponse(
    val exerciseId: Long = 0L,
    val exerciseKey: String = "",
    val exerciseName: String = "",
    val history: List<PerformancePointDto> = emptyList(),
    val page: PageMetadata = PageMetadata(),
)

@Serializable
data class MuscleGroupMetricDto(
    val muscleGroupId: Long = 0L,
    val muscleGroupKey: String = "",
    val muscleGroupName: String = "",
    val sets: Long = 0L,
    val reps: Long = 0L,
    val volumeKg: Double = 0.0,
    val workoutFrequency: Long = 0L,
)

@Serializable
data class MuscleGroupVolumeResponse(
    val from: String? = null,
    val to: String? = null,
    val muscleGroups: List<MuscleGroupMetricDto> = emptyList(),
)

@Serializable
data class TrendPointDto(
    val periodStart: String? = null,
    val workouts: Long = 0L,
    val durationSeconds: Long = 0L,
    val sets: Long = 0L,
    val reps: Long = 0L,
    val volumeKg: Double = 0.0,
)

@Serializable
data class WorkoutTrendsResponse(
    val period: String = "WEEKLY",
    val from: String? = null,
    val to: String? = null,
    val points: List<TrendPointDto> = emptyList(),
)
