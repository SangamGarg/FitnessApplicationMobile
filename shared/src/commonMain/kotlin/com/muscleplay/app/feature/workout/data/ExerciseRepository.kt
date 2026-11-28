package com.muscleplay.app.feature.workout.data

import com.muscleplay.app.core.network.ApiClient
import com.muscleplay.app.core.network.NetworkResult
import com.muscleplay.app.core.network.auth.TokenStorageManager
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

interface ExerciseRepository {
    suspend fun fetchExerciseHome(forceRefresh: Boolean = false): NetworkResult<ExerciseHomeResponseDto>
    suspend fun fetchExerciseCatalog(
        query: String? = null,
        difficulty: String? = null,
        type: String? = null,
        muscle: String? = null,
        role: String? = null,
        page: Int = 0,
        size: Int = 20,
        forceRefresh: Boolean = false,
    ): NetworkResult<ExerciseCatalogPageResponse>
    suspend fun fetchExercisesByMuscle(
        muscle: String,
        role: String? = null,
        page: Int = 0,
        size: Int = 20,
    ): NetworkResult<ExerciseCatalogPageResponse>
    suspend fun fetchExerciseDetails(id: Long): NetworkResult<ExerciseResponseDto>
    suspend fun fetchWorkoutPlans(
        query: String? = null,
        goal: String? = null,
        difficulty: String? = null,
        page: Int = 0,
        size: Int = 20,
        forceRefresh: Boolean = false,
    ): NetworkResult<WorkoutPlanPageResponse>
    suspend fun fetchWorkoutPlanDetails(id: Long): NetworkResult<WorkoutPlanResponseDto>
    suspend fun startWorkoutSession(request: WorkoutStartRequest): NetworkResult<WorkoutSessionResponse>
    suspend fun fetchWorkoutSession(workoutId: Long): NetworkResult<WorkoutSessionResponse>
    suspend fun pauseWorkoutSession(workoutId: Long): NetworkResult<WorkoutSessionResponse>
    suspend fun resumeWorkoutSession(workoutId: Long): NetworkResult<WorkoutSessionResponse>
    suspend fun addExerciseToWorkout(workoutId: Long, request: WorkoutExerciseAddRequest): NetworkResult<WorkoutSessionResponse>
    suspend fun logSet(workoutId: Long, exerciseLogId: Long, request: WorkoutSetLogRequest): NetworkResult<WorkoutSessionResponse>
    suspend fun completeWorkoutSession(workoutId: Long): NetworkResult<WorkoutSessionResponse>
    suspend fun cancelWorkoutSession(workoutId: Long): NetworkResult<WorkoutSessionResponse>
    suspend fun fetchWorkoutHistory(page: Int = 0, size: Int = 20): NetworkResult<WorkoutSessionPageResponse>
    suspend fun fetchAnalyticsOverview(from: String? = null, to: String? = null, timeZone: String = "Asia/Kolkata"): NetworkResult<WorkoutAnalyticsOverviewResponse>
    suspend fun fetchPersonalRecords(timeZone: String = "Asia/Kolkata"): NetworkResult<List<PersonalRecordResponse>>
    suspend fun fetchExercisePerformanceHistory(
        exerciseId: Long,
        from: String? = null,
        to: String? = null,
        timeZone: String = "Asia/Kolkata",
        page: Int = 0,
        size: Int = 20,
    ): NetworkResult<ExercisePerformanceHistoryResponse>
    suspend fun fetchMuscleGroupVolume(from: String? = null, to: String? = null, timeZone: String = "Asia/Kolkata"): NetworkResult<MuscleGroupVolumeResponse>
    suspend fun fetchWorkoutTrends(from: String? = null, to: String? = null, period: String = "WEEKLY", timeZone: String = "Asia/Kolkata"): NetworkResult<WorkoutTrendsResponse>
    fun clearCache()
}

class ExerciseRepositoryImpl(
    private val apiClient: ApiClient,
    private val tokenStorageManager: TokenStorageManager,
) : ExerciseRepository {

    private var cachedHomeResponse: ExerciseHomeResponseDto? = null
    private val cachedCatalogMap = mutableMapOf<String, ExerciseCatalogPageResponse>()
    private val cachedExerciseDetails = mutableMapOf<Long, ExerciseResponseDto>()
    private val cachedPlansMap = mutableMapOf<String, WorkoutPlanPageResponse>()

    override suspend fun fetchExerciseHome(forceRefresh: Boolean): NetworkResult<ExerciseHomeResponseDto> {
        if (!forceRefresh && cachedHomeResponse != null) {
            return NetworkResult.Success(cachedHomeResponse!!)
        }
        val accessToken = tokenStorageManager.accessToken ?: ""
        return when (val result = apiClient.fetchExerciseHome(accessToken)) {
            is NetworkResult.Success -> {
                cachedHomeResponse = result.data
                result
            }

            else -> result
        }
    }

    override suspend fun fetchExerciseCatalog(
        query: String?,
        difficulty: String?,
        type: String?,
        muscle: String?,
        role: String?,
        page: Int,
        size: Int,
        forceRefresh: Boolean,
    ): NetworkResult<ExerciseCatalogPageResponse> {
        val cacheKey = "${query ?: ""}_${difficulty ?: ""}_${type ?: ""}_${muscle ?: ""}_${role ?: ""}_$page"
        if (!forceRefresh && cachedCatalogMap.containsKey(cacheKey)) {
            return NetworkResult.Success(cachedCatalogMap[cacheKey]!!)
        }
        val accessToken = tokenStorageManager.accessToken ?: ""
        return when (val result = apiClient.fetchExerciseCatalog(accessToken, query, difficulty, type, muscle, role, page, size)) {
            is NetworkResult.Success -> {
                cachedCatalogMap[cacheKey] = result.data
                result
            }

            else -> result
        }
    }

    override suspend fun fetchExercisesByMuscle(
        muscle: String,
        role: String?,
        page: Int,
        size: Int,
    ): NetworkResult<ExerciseCatalogPageResponse> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        return apiClient.fetchExercisesByMuscle(accessToken, muscle, role, page, size)
    }

    override suspend fun fetchExerciseDetails(id: Long): NetworkResult<ExerciseResponseDto> {
        if (cachedExerciseDetails.containsKey(id)) {
            return NetworkResult.Success(cachedExerciseDetails[id]!!)
        }
        val accessToken = tokenStorageManager.accessToken ?: ""
        return when (val result = apiClient.fetchExerciseDetails(accessToken, id)) {
            is NetworkResult.Success -> {
                cachedExerciseDetails[id] = result.data
                result
            }

            else -> result
        }
    }

    override suspend fun fetchWorkoutPlans(
        query: String?,
        goal: String?,
        difficulty: String?,
        page: Int,
        size: Int,
        forceRefresh: Boolean,
    ): NetworkResult<WorkoutPlanPageResponse> {
        val cacheKey = "${query ?: ""}_${goal ?: ""}_${difficulty ?: ""}_$page"
        if (!forceRefresh && cachedPlansMap.containsKey(cacheKey)) {
            return NetworkResult.Success(cachedPlansMap[cacheKey]!!)
        }
        val accessToken = tokenStorageManager.accessToken ?: ""
        return when (val result = apiClient.fetchWorkoutPlans(accessToken, query, goal, difficulty, page, size)) {
            is NetworkResult.Success -> {
                cachedPlansMap[cacheKey] = result.data
                result
            }

            else -> result
        }
    }

    override suspend fun fetchWorkoutPlanDetails(id: Long): NetworkResult<WorkoutPlanResponseDto> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        return apiClient.fetchWorkoutPlanDetails(accessToken, id)
    }

    override suspend fun startWorkoutSession(request: WorkoutStartRequest): NetworkResult<WorkoutSessionResponse> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        val result = apiClient.startWorkoutSession(accessToken, request)
        if (result is NetworkResult.Success) {
            cachedHomeResponse = null
        }
        return result
    }

    override suspend fun fetchWorkoutSession(workoutId: Long): NetworkResult<WorkoutSessionResponse> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        return apiClient.fetchWorkoutSession(accessToken, workoutId)
    }

    override suspend fun pauseWorkoutSession(workoutId: Long): NetworkResult<WorkoutSessionResponse> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        return apiClient.pauseWorkoutSession(accessToken, workoutId)
    }

    override suspend fun resumeWorkoutSession(workoutId: Long): NetworkResult<WorkoutSessionResponse> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        return apiClient.resumeWorkoutSession(accessToken, workoutId)
    }

    override suspend fun addExerciseToWorkout(
        workoutId: Long,
        request: WorkoutExerciseAddRequest,
    ): NetworkResult<WorkoutSessionResponse> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        return apiClient.addExerciseToWorkout(accessToken, workoutId, request)
    }

    override suspend fun logSet(
        workoutId: Long,
        exerciseLogId: Long,
        request: WorkoutSetLogRequest,
    ): NetworkResult<WorkoutSessionResponse> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        return apiClient.logSet(accessToken, workoutId, exerciseLogId, request)
    }

    override suspend fun completeWorkoutSession(workoutId: Long): NetworkResult<WorkoutSessionResponse> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        val result = apiClient.completeWorkoutSession(accessToken, workoutId)
        if (result is NetworkResult.Success) {
            cachedHomeResponse = null
        }
        return result
    }

    override suspend fun cancelWorkoutSession(workoutId: Long): NetworkResult<WorkoutSessionResponse> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        val result = apiClient.cancelWorkoutSession(accessToken, workoutId)
        if (result is NetworkResult.Success) {
            cachedHomeResponse = null
        }
        return result
    }

    override suspend fun fetchWorkoutHistory(page: Int, size: Int): NetworkResult<WorkoutSessionPageResponse> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        return apiClient.fetchWorkoutHistory(accessToken, page, size)
    }

    override suspend fun fetchAnalyticsOverview(
        from: String?,
        to: String?,
        timeZone: String,
    ): NetworkResult<WorkoutAnalyticsOverviewResponse> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        return apiClient.fetchAnalyticsOverview(accessToken, from, to, timeZone)
    }

    override suspend fun fetchPersonalRecords(timeZone: String): NetworkResult<List<PersonalRecordResponse>> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        return apiClient.fetchPersonalRecords(accessToken, timeZone)
    }

    override suspend fun fetchExercisePerformanceHistory(
        exerciseId: Long,
        from: String?,
        to: String?,
        timeZone: String,
        page: Int,
        size: Int,
    ): NetworkResult<ExercisePerformanceHistoryResponse> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        return apiClient.fetchExercisePerformanceHistory(accessToken, exerciseId, from, to, timeZone, page, size)
    }

    override suspend fun fetchMuscleGroupVolume(
        from: String?,
        to: String?,
        timeZone: String,
    ): NetworkResult<MuscleGroupVolumeResponse> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        return apiClient.fetchMuscleGroupVolume(accessToken, from, to, timeZone)
    }

    override suspend fun fetchWorkoutTrends(
        from: String?,
        to: String?,
        period: String,
        timeZone: String,
    ): NetworkResult<WorkoutTrendsResponse> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        return apiClient.fetchWorkoutTrends(accessToken, from, to, period, timeZone)
    }

    override fun clearCache() {
        cachedHomeResponse = null
        cachedCatalogMap.clear()
        cachedExerciseDetails.clear()
        cachedPlansMap.clear()
    }
}
