package com.muscleplay.app.feature.workout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muscleplay.app.core.network.NetworkResult
import com.muscleplay.app.core.network.dto.ExerciseCatalogPageResponse
import com.muscleplay.app.core.network.dto.ExerciseHomeResponseDto
import com.muscleplay.app.core.network.dto.ExerciseResponseDto
import com.muscleplay.app.core.network.dto.WorkoutSessionResponse
import com.muscleplay.app.core.network.dto.WorkoutStartRequest
import com.muscleplay.app.feature.workout.data.ExerciseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface ExerciseHomeUiState {
    data object Loading : ExerciseHomeUiState
    data class Success(val homeData: ExerciseHomeResponseDto) : ExerciseHomeUiState
    data class Error(val message: String) : ExerciseHomeUiState
}

sealed interface ExerciseCatalogUiState {
    data object Loading : ExerciseCatalogUiState
    data class Success(val catalogPage: ExerciseCatalogPageResponse) : ExerciseCatalogUiState
    data class Error(val message: String) : ExerciseCatalogUiState
}

sealed interface ActiveSessionUiState {
    data object Idle : ActiveSessionUiState
    data object Starting : ActiveSessionUiState
    data class Active(val session: WorkoutSessionResponse) : ActiveSessionUiState
    data class Error(val message: String) : ActiveSessionUiState
}

data class WorkoutUiState(
    val exerciseName: String = "Push-ups",
    val completedReps: Int = 0,
    val targetReps: Int = 10,
    val isCompleted: Boolean = false,
)

data class ExerciseSectionUiState(
    val homeState: ExerciseHomeUiState = ExerciseHomeUiState.Loading,
    val catalogState: ExerciseCatalogUiState = ExerciseCatalogUiState.Loading,
    val sessionState: ActiveSessionUiState = ActiveSessionUiState.Idle,
    val selectedExerciseDetails: ExerciseResponseDto? = null,
)

class ExerciseViewModel(
    private val repository: ExerciseRepository? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExerciseSectionUiState())
    val uiState: StateFlow<ExerciseSectionUiState> = _uiState.asStateFlow()

    init {
        loadHome()
        searchCatalog()
    }

    fun loadHome(forceRefresh: Boolean = false) {
        if (!forceRefresh && _uiState.value.homeState is ExerciseHomeUiState.Success) {
            return
        }

        val repo = repository ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(homeState = ExerciseHomeUiState.Loading)
            when (val result = repo.fetchExerciseHome(forceRefresh)) {
                is NetworkResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        homeState = ExerciseHomeUiState.Success(result.data)
                    )
                    // Recover active session if backend reports one
                    result.data.activeWorkout?.let { active ->
                        if (active.id > 0L) {
                            fetchWorkoutSession(active.id)
                        }
                    }
                }

                is NetworkResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        homeState = ExerciseHomeUiState.Error("Unable to load workout overview. Please try again.")
                    )
                }

                is NetworkResult.Exception -> {
                    _uiState.value = _uiState.value.copy(
                        homeState = ExerciseHomeUiState.Error("Unable to load workout overview. Please try again.")
                    )
                }
            }
        }
    }

    fun searchCatalog(
        query: String? = null,
        difficulty: String? = null,
        type: String? = null,
        muscle: String? = null,
        forceRefresh: Boolean = false,
    ) {
        val repo = repository ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(catalogState = ExerciseCatalogUiState.Loading)
            when (val result = repo.fetchExerciseCatalog(query, difficulty, type, muscle, page = 0, size = 20, forceRefresh = forceRefresh)) {
                is NetworkResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        catalogState = ExerciseCatalogUiState.Success(result.data)
                    )
                }

                is NetworkResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        catalogState = ExerciseCatalogUiState.Error("Unable to load exercises. Please try again.")
                    )
                }

                is NetworkResult.Exception -> {
                    _uiState.value = _uiState.value.copy(
                        catalogState = ExerciseCatalogUiState.Error("Unable to load exercises. Please try again.")
                    )
                }
            }
        }
    }

    fun fetchWorkoutSession(workoutId: Long) {
        val repo = repository ?: return
        viewModelScope.launch {
            when (val result = repo.fetchWorkoutSession(workoutId)) {
                is NetworkResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        sessionState = ActiveSessionUiState.Active(result.data)
                    )
                }

                else -> {}
            }
        }
    }

    fun startSession(
        clientRequestId: String,
        mode: String = "MANUAL",
        planId: Long? = null,
        planDayId: Long? = null,
    ) {
        val repo = repository ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(sessionState = ActiveSessionUiState.Starting)
            val req = WorkoutStartRequest(
                clientRequestId = clientRequestId,
                sessionMode = mode,
                workoutPlanId = planId,
                planDayId = planDayId
            )
            when (val result = repo.startWorkoutSession(req)) {
                is NetworkResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        sessionState = ActiveSessionUiState.Active(result.data)
                    )
                    loadHome(forceRefresh = true)
                }

                is NetworkResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        sessionState = ActiveSessionUiState.Error(result.message)
                    )
                }

                is NetworkResult.Exception -> {
                    _uiState.value = _uiState.value.copy(
                        sessionState = ActiveSessionUiState.Error("Unable to start workout session. Please try again.")
                    )
                }
            }
        }
    }

    fun completeSession(workoutId: Long) {
        val repo = repository ?: return
        viewModelScope.launch {
            when (val result = repo.completeWorkoutSession(workoutId)) {
                is NetworkResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        sessionState = ActiveSessionUiState.Idle
                    )
                    loadHome(forceRefresh = true)
                }

                else -> {}
            }
        }
    }

    fun cancelSession(workoutId: Long) {
        val repo = repository ?: return
        viewModelScope.launch {
            when (val result = repo.cancelWorkoutSession(workoutId)) {
                is NetworkResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        sessionState = ActiveSessionUiState.Idle
                    )
                    loadHome(forceRefresh = true)
                }

                else -> {}
            }
        }
    }
}
