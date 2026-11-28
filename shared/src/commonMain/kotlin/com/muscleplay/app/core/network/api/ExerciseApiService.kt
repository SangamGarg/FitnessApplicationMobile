package com.muscleplay.app.core.network.api

import com.muscleplay.app.core.network.NetworkResult
import com.muscleplay.app.core.network.dto.ExerciseCatalogPageResponse
import com.muscleplay.app.core.network.dto.ExerciseHomeResponseDto
import com.muscleplay.app.core.network.dto.ExercisePerformanceHistoryResponse
import com.muscleplay.app.core.network.dto.ExerciseResponseDto
import com.muscleplay.app.core.network.dto.MuscleGroupVolumeResponse
import com.muscleplay.app.core.network.dto.PersonalRecordResponse
import com.muscleplay.app.core.network.dto.WorkoutAnalyticsOverviewResponse
import com.muscleplay.app.core.network.dto.WorkoutExerciseAddRequest
import com.muscleplay.app.core.network.dto.WorkoutPlanPageResponse
import com.muscleplay.app.core.network.dto.WorkoutPlanResponseDto
import com.muscleplay.app.core.network.dto.WorkoutSessionPageResponse
import com.muscleplay.app.core.network.dto.WorkoutSessionResponse
import com.muscleplay.app.core.network.dto.WorkoutSetLogRequest
import com.muscleplay.app.core.network.dto.WorkoutStartRequest
import com.muscleplay.app.core.network.dto.WorkoutTrendsResponse

interface ExerciseApiService {
    suspend fun fetchExerciseHome(accessToken: String): NetworkResult<ExerciseHomeResponseDto>
    suspend fun fetchExerciseCatalog(
        accessToken: String,
        query: String? = null,
        difficulty: String? = null,
        type: String? = null,
        muscle: String? = null,
        role: String? = null,
        page: Int = 0,
        size: Int = 20,
    ): NetworkResult<ExerciseCatalogPageResponse>
    suspend fun fetchExercisesByMuscle(
        accessToken: String,
        muscle: String,
        role: String? = null,
        page: Int = 0,
        size: Int = 20,
    ): NetworkResult<ExerciseCatalogPageResponse>
    suspend fun fetchExerciseDetails(accessToken: String, id: Long): NetworkResult<ExerciseResponseDto>
    suspend fun fetchWorkoutPlans(
        accessToken: String,
        query: String? = null,
        goal: String? = null,
        difficulty: String? = null,
        page: Int = 0,
        size: Int = 20,
    ): NetworkResult<WorkoutPlanPageResponse>
    suspend fun fetchWorkoutPlanDetails(accessToken: String, id: Long): NetworkResult<WorkoutPlanResponseDto>
    suspend fun startWorkoutSession(accessToken: String, request: WorkoutStartRequest): NetworkResult<WorkoutSessionResponse>
    suspend fun fetchWorkoutSession(accessToken: String, workoutId: Long): NetworkResult<WorkoutSessionResponse>
    suspend fun pauseWorkoutSession(accessToken: String, workoutId: Long): NetworkResult<WorkoutSessionResponse>
    suspend fun resumeWorkoutSession(accessToken: String, workoutId: Long): NetworkResult<WorkoutSessionResponse>
    suspend fun addExerciseToWorkout(accessToken: String, workoutId: Long, request: WorkoutExerciseAddRequest): NetworkResult<WorkoutSessionResponse>
    suspend fun logSet(accessToken: String, workoutId: Long, exerciseLogId: Long, request: WorkoutSetLogRequest): NetworkResult<WorkoutSessionResponse>
    suspend fun completeWorkoutSession(accessToken: String, workoutId: Long): NetworkResult<WorkoutSessionResponse>
    suspend fun cancelWorkoutSession(accessToken: String, workoutId: Long): NetworkResult<WorkoutSessionResponse>
    suspend fun fetchWorkoutHistory(accessToken: String, page: Int = 0, size: Int = 20): NetworkResult<WorkoutSessionPageResponse>
    suspend fun fetchAnalyticsOverview(accessToken: String, from: String? = null, to: String? = null, timeZone: String = "Asia/Kolkata"): NetworkResult<WorkoutAnalyticsOverviewResponse>
    suspend fun fetchPersonalRecords(accessToken: String, timeZone: String = "Asia/Kolkata"): NetworkResult<List<PersonalRecordResponse>>
    suspend fun fetchExercisePerformanceHistory(
        accessToken: String,
        exerciseId: Long,
        from: String? = null,
        to: String? = null,
        timeZone: String = "Asia/Kolkata",
        page: Int = 0,
        size: Int = 20,
    ): NetworkResult<ExercisePerformanceHistoryResponse>
    suspend fun fetchMuscleGroupVolume(accessToken: String, from: String? = null, to: String? = null, timeZone: String = "Asia/Kolkata"): NetworkResult<MuscleGroupVolumeResponse>
    suspend fun fetchWorkoutTrends(accessToken: String, from: String? = null, to: String? = null, period: String = "WEEKLY", timeZone: String = "Asia/Kolkata"): NetworkResult<WorkoutTrendsResponse>
}
