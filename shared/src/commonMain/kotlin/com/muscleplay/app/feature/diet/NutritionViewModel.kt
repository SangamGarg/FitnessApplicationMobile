package com.muscleplay.app.feature.diet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muscleplay.app.core.network.NetworkResult
import com.muscleplay.app.core.network.dto.DailyNutritionHomeSummaryResponse
import com.muscleplay.app.core.network.dto.DietPreferencesResponse
import com.muscleplay.app.core.network.dto.NutritionGoalResponse
import com.muscleplay.app.core.network.dto.RecipePageResponse
import com.muscleplay.app.core.network.dto.RecipeResponse
import com.muscleplay.app.core.network.dto.UpdateDietPreferencesRequest
import com.muscleplay.app.feature.diet.data.NutritionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface NutritionHomeUiState {
    data object Loading : NutritionHomeUiState
    data class Success(val summary: DailyNutritionHomeSummaryResponse) : NutritionHomeUiState
    data class Error(val message: String) : NutritionHomeUiState
}

sealed interface RecipesUiState {
    data object Loading : RecipesUiState
    data class Success(val recipePage: RecipePageResponse) : RecipesUiState
    data class Error(val message: String) : RecipesUiState
}

sealed interface RecipeLogUiState {
    data object Idle : RecipeLogUiState
    data object Logging : RecipeLogUiState
    data class Success(val message: String) : RecipeLogUiState
    data class Error(val message: String) : RecipeLogUiState
}

data class NutritionUiState(
    val homeSummaryState: NutritionHomeUiState = NutritionHomeUiState.Loading,
    val recipesState: RecipesUiState = RecipesUiState.Loading,
    val recipeLogState: RecipeLogUiState = RecipeLogUiState.Idle,
    val selectedDate: String? = null,
    val selectedDietaryPreference: String = "ALL",
    val selectedRecipe: RecipeResponse? = null,
    val userPreferences: DietPreferencesResponse? = null,
    val userGoals: NutritionGoalResponse? = null,
)

class NutritionViewModel(
    private val repository: NutritionRepository? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(NutritionUiState())
    val uiState: StateFlow<NutritionUiState> = _uiState.asStateFlow()

    init {
        loadHomeSummary()
        loadRecipes()
        loadPreferences()
    }

    fun loadHomeSummary(date: String? = _uiState.value.selectedDate, forceRefresh: Boolean = false) {
        if (!forceRefresh && date == _uiState.value.selectedDate && _uiState.value.homeSummaryState is NutritionHomeUiState.Success) {
            return
        }

        val repo = repository ?: run {
            _uiState.value = _uiState.value.copy(
                homeSummaryState = NutritionHomeUiState.Error("Nutrition repository is unavailable.")
            )
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                homeSummaryState = NutritionHomeUiState.Loading,
                selectedDate = date
            )
            when (val result = repo.fetchHomeSummary(date, forceRefresh)) {
                is NetworkResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        homeSummaryState = NutritionHomeUiState.Success(result.data)
                    )
                }

                is NetworkResult.Error -> {
                    val msg = result.message.takeIf { it.isNotBlank() && !it.contains("http", ignoreCase = true) }
                        ?: "Unable to load nutrition summary. Please try again."
                    _uiState.value = _uiState.value.copy(
                        homeSummaryState = NutritionHomeUiState.Error(msg)
                    )
                }

                is NetworkResult.Exception -> {
                    _uiState.value = _uiState.value.copy(
                        homeSummaryState = NutritionHomeUiState.Error("Unable to connect to server. Please check your connection and try again.")
                    )
                }
            }
        }
    }

    fun loadRecipes(
        query: String? = null,
        dietaryPreference: String = _uiState.value.selectedDietaryPreference,
        forceRefresh: Boolean = false,
    ) {
        val repo = repository ?: run {
            _uiState.value = _uiState.value.copy(
                recipesState = RecipesUiState.Error("Recipes repository is unavailable.")
            )
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                recipesState = RecipesUiState.Loading,
                selectedDietaryPreference = dietaryPreference
            )
            val prefParam = if (dietaryPreference == "ALL") null else dietaryPreference
            when (val result = repo.fetchRecipes(query, prefParam, page = 0, size = 20, forceRefresh = forceRefresh)) {
                is NetworkResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        recipesState = RecipesUiState.Success(result.data)
                    )
                }

                is NetworkResult.Error -> {
                    val msg = result.message.takeIf { it.isNotBlank() && !it.contains("http", ignoreCase = true) }
                        ?: "Unable to load recipes. Please try again."
                    _uiState.value = _uiState.value.copy(
                        recipesState = RecipesUiState.Error(msg)
                    )
                }

                is NetworkResult.Exception -> {
                    _uiState.value = _uiState.value.copy(
                        recipesState = RecipesUiState.Error("Unable to connect to server. Please check your connection and try again.")
                    )
                }
            }
        }
    }

    fun loadPreferences(forceRefresh: Boolean = false) {
        val repo = repository ?: return
        viewModelScope.launch {
            when (val result = repo.fetchDietPreferences(forceRefresh)) {
                is NetworkResult.Success -> {
                    _uiState.value = _uiState.value.copy(userPreferences = result.data)
                }

                else -> {}
            }
        }
    }

    fun updateDietaryPreference(pref: String) {
        _uiState.value = _uiState.value.copy(selectedDietaryPreference = pref)
        loadRecipes(dietaryPreference = pref, forceRefresh = true)

        val currentPref = _uiState.value.userPreferences ?: return
        val repo = repository ?: return
        viewModelScope.launch {
            val req = UpdateDietPreferencesRequest(
                dietaryPreference = pref,
                fitnessGoal = currentPref.fitnessGoal,
                allergies = currentPref.allergies,
                excludedIngredients = currentPref.excludedIngredients
            )
            repo.updateDietPreferences(req)
        }
    }

    fun selectRecipe(recipe: RecipeResponse?) {
        _uiState.value = _uiState.value.copy(selectedRecipe = recipe)
    }

    fun logRecipeAsMeal(recipeId: String, mealType: String = "LUNCH") {
        if (_uiState.value.recipeLogState is RecipeLogUiState.Logging) return

        val repo = repository ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(recipeLogState = RecipeLogUiState.Logging)
            when (val result = repo.logRecipeAsMeal(recipeId, mealType, _uiState.value.selectedDate)) {
                is NetworkResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        recipeLogState = RecipeLogUiState.Success("Recipe logged as meal successfully!")
                    )
                    loadHomeSummary(forceRefresh = true)
                }

                is NetworkResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        recipeLogState = RecipeLogUiState.Error(result.message)
                    )
                }

                is NetworkResult.Exception -> {
                    _uiState.value = _uiState.value.copy(
                        recipeLogState = RecipeLogUiState.Error("Unable to log recipe. Please try again.")
                    )
                }
            }
        }
    }

    fun resetRecipeLogState() {
        _uiState.value = _uiState.value.copy(recipeLogState = RecipeLogUiState.Idle)
    }
}
