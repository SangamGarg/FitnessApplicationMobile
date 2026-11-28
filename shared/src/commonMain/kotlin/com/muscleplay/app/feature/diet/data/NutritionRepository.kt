package com.muscleplay.app.feature.diet.data

import com.muscleplay.app.core.network.ApiClient
import com.muscleplay.app.core.network.NetworkResult
import com.muscleplay.app.core.network.auth.TokenStorageManager
import com.muscleplay.app.core.network.dto.AiRecipeRequest
import com.muscleplay.app.core.network.dto.DailyNutritionHomeSummaryResponse
import com.muscleplay.app.core.network.dto.DietPreferencesResponse
import com.muscleplay.app.core.network.dto.FoodItemPageResponse
import com.muscleplay.app.core.network.dto.LogMealRequest
import com.muscleplay.app.core.network.dto.MealEntryResponse
import com.muscleplay.app.core.network.dto.MealHistoryPageResponse
import com.muscleplay.app.core.network.dto.NutritionGoalResponse
import com.muscleplay.app.core.network.dto.RecipePageResponse
import com.muscleplay.app.core.network.dto.RecipeResponse
import com.muscleplay.app.core.network.dto.UpdateDietPreferencesRequest
import com.muscleplay.app.core.network.dto.UpdateMealRequest
import com.muscleplay.app.core.network.dto.UpdateNutritionGoalRequest

interface NutritionRepository {
    suspend fun fetchHomeSummary(date: String? = null, forceRefresh: Boolean = false): NetworkResult<DailyNutritionHomeSummaryResponse>
    suspend fun searchFoods(query: String? = null, page: Int = 0, size: Int = 20): NetworkResult<FoodItemPageResponse>
    suspend fun logMeal(request: LogMealRequest): NetworkResult<MealEntryResponse>
    suspend fun updateMeal(mealId: String, request: UpdateMealRequest): NetworkResult<MealEntryResponse>
    suspend fun deleteMeal(mealId: String): NetworkResult<Boolean>
    suspend fun fetchMealHistory(page: Int = 0, size: Int = 20): NetworkResult<MealHistoryPageResponse>
    suspend fun fetchRecipes(
        query: String? = null,
        dietaryPreference: String? = null,
        page: Int = 0,
        size: Int = 20,
        forceRefresh: Boolean = false,
    ): NetworkResult<RecipePageResponse>
    suspend fun fetchRecipeDetails(recipeId: String): NetworkResult<RecipeResponse>
    suspend fun generateAiRecipes(request: AiRecipeRequest): NetworkResult<List<RecipeResponse>>
    suspend fun logRecipeAsMeal(recipeId: String, mealType: String, date: String? = null): NetworkResult<Boolean>
    suspend fun fetchDietPreferences(forceRefresh: Boolean = false): NetworkResult<DietPreferencesResponse>
    suspend fun updateDietPreferences(request: UpdateDietPreferencesRequest): NetworkResult<DietPreferencesResponse>
    suspend fun fetchNutritionGoals(forceRefresh: Boolean = false): NetworkResult<NutritionGoalResponse>
    suspend fun updateNutritionGoals(request: UpdateNutritionGoalRequest): NetworkResult<NutritionGoalResponse>
    fun clearCache()
}

class NutritionRepositoryImpl(
    private val apiClient: ApiClient,
    private val tokenStorageManager: TokenStorageManager,
) : NutritionRepository {

    private val cachedSummariesByDate = mutableMapOf<String, DailyNutritionHomeSummaryResponse>()
    private var cachedPreferences: DietPreferencesResponse? = null
    private var cachedGoals: NutritionGoalResponse? = null
    private var cachedRecipesKey: String? = null
    private var cachedRecipesResponse: RecipePageResponse? = null

    override suspend fun fetchHomeSummary(date: String?, forceRefresh: Boolean): NetworkResult<DailyNutritionHomeSummaryResponse> {
        val key = date ?: "today"
        if (!forceRefresh && cachedSummariesByDate.containsKey(key)) {
            return NetworkResult.Success(cachedSummariesByDate[key]!!)
        }
        val accessToken = tokenStorageManager.accessToken ?: ""
        return when (val result = apiClient.fetchHomeSummary(accessToken, date)) {
            is NetworkResult.Success -> {
                cachedSummariesByDate[key] = result.data
                result
            }

            else -> result
        }
    }

    override suspend fun searchFoods(query: String?, page: Int, size: Int): NetworkResult<FoodItemPageResponse> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        return apiClient.searchFoods(accessToken, query, page, size)
    }

    override suspend fun logMeal(request: LogMealRequest): NetworkResult<MealEntryResponse> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        val result = apiClient.logMeal(accessToken, request)
        if (result is NetworkResult.Success) {
            cachedSummariesByDate.clear()
        }
        return result
    }

    override suspend fun updateMeal(mealId: String, request: UpdateMealRequest): NetworkResult<MealEntryResponse> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        val result = apiClient.updateMeal(accessToken, mealId, request)
        if (result is NetworkResult.Success) {
            cachedSummariesByDate.clear()
        }
        return result
    }

    override suspend fun deleteMeal(mealId: String): NetworkResult<Boolean> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        val result = apiClient.deleteMeal(accessToken, mealId)
        if (result is NetworkResult.Success) {
            cachedSummariesByDate.clear()
        }
        return result
    }

    override suspend fun fetchMealHistory(page: Int, size: Int): NetworkResult<MealHistoryPageResponse> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        return apiClient.fetchMealHistory(accessToken, page, size)
    }

    override suspend fun fetchRecipes(
        query: String?,
        dietaryPreference: String?,
        page: Int,
        size: Int,
        forceRefresh: Boolean,
    ): NetworkResult<RecipePageResponse> {
        val cacheKey = "recipes_${query ?: ""}_${dietaryPreference ?: ""}_$page"
        if (!forceRefresh && cachedRecipesKey == cacheKey && cachedRecipesResponse != null) {
            return NetworkResult.Success(cachedRecipesResponse!!)
        }
        val accessToken = tokenStorageManager.accessToken ?: ""
        return when (val result = apiClient.fetchRecipes(accessToken, query, dietaryPreference, page, size)) {
            is NetworkResult.Success -> {
                cachedRecipesKey = cacheKey
                cachedRecipesResponse = result.data
                result
            }

            else -> result
        }
    }

    override suspend fun fetchRecipeDetails(recipeId: String): NetworkResult<RecipeResponse> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        return apiClient.fetchRecipeDetails(accessToken, recipeId)
    }

    override suspend fun generateAiRecipes(request: AiRecipeRequest): NetworkResult<List<RecipeResponse>> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        return apiClient.generateAiRecipes(accessToken, request)
    }

    override suspend fun logRecipeAsMeal(
        recipeId: String,
        mealType: String,
        date: String?,
    ): NetworkResult<Boolean> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        val result = apiClient.logRecipeAsMeal(accessToken, recipeId, mealType, date)
        if (result is NetworkResult.Success) {
            cachedSummariesByDate.clear()
        }
        return result
    }

    override suspend fun fetchDietPreferences(forceRefresh: Boolean): NetworkResult<DietPreferencesResponse> {
        if (!forceRefresh && cachedPreferences != null) {
            return NetworkResult.Success(cachedPreferences!!)
        }
        val accessToken = tokenStorageManager.accessToken ?: ""
        return when (val result = apiClient.fetchDietPreferences(accessToken)) {
            is NetworkResult.Success -> {
                cachedPreferences = result.data
                result
            }

            else -> result
        }
    }

    override suspend fun updateDietPreferences(request: UpdateDietPreferencesRequest): NetworkResult<DietPreferencesResponse> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        val result = apiClient.updateDietPreferences(accessToken, request)
        if (result is NetworkResult.Success) {
            cachedPreferences = result.data
            cachedRecipesKey = null
            cachedRecipesResponse = null
        }
        return result
    }

    override suspend fun fetchNutritionGoals(forceRefresh: Boolean): NetworkResult<NutritionGoalResponse> {
        if (!forceRefresh && cachedGoals != null) {
            return NetworkResult.Success(cachedGoals!!)
        }
        val accessToken = tokenStorageManager.accessToken ?: ""
        return when (val result = apiClient.fetchNutritionGoals(accessToken)) {
            is NetworkResult.Success -> {
                cachedGoals = result.data
                result
            }

            else -> result
        }
    }

    override suspend fun updateNutritionGoals(request: UpdateNutritionGoalRequest): NetworkResult<NutritionGoalResponse> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        val result = apiClient.updateNutritionGoals(accessToken, request)
        if (result is NetworkResult.Success) {
            cachedGoals = result.data
            cachedSummariesByDate.clear()
        }
        return result
    }

    override fun clearCache() {
        cachedSummariesByDate.clear()
        cachedPreferences = null
        cachedGoals = null
        cachedRecipesKey = null
        cachedRecipesResponse = null
    }
}
