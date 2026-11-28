package com.muscleplay.app.core.network.api

import com.muscleplay.app.core.network.NetworkResult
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

interface NutritionApiService {
    suspend fun fetchHomeSummary(accessToken: String, date: String? = null): NetworkResult<DailyNutritionHomeSummaryResponse>
    suspend fun searchFoods(accessToken: String, query: String? = null, page: Int = 0, size: Int = 20): NetworkResult<FoodItemPageResponse>
    suspend fun logMeal(accessToken: String, request: LogMealRequest): NetworkResult<MealEntryResponse>
    suspend fun updateMeal(accessToken: String, mealId: String, request: UpdateMealRequest): NetworkResult<MealEntryResponse>
    suspend fun deleteMeal(accessToken: String, mealId: String): NetworkResult<Boolean>
    suspend fun fetchMealHistory(accessToken: String, page: Int = 0, size: Int = 20): NetworkResult<MealHistoryPageResponse>
    suspend fun fetchRecipes(
        accessToken: String,
        query: String? = null,
        dietaryPreference: String? = null,
        page: Int = 0,
        size: Int = 20,
    ): NetworkResult<RecipePageResponse>
    suspend fun fetchRecipeDetails(accessToken: String, recipeId: String): NetworkResult<RecipeResponse>
    suspend fun generateAiRecipes(accessToken: String, request: AiRecipeRequest): NetworkResult<List<RecipeResponse>>
    suspend fun logRecipeAsMeal(accessToken: String, recipeId: String, mealType: String, date: String? = null): NetworkResult<Boolean>
    suspend fun fetchDietPreferences(accessToken: String): NetworkResult<DietPreferencesResponse>
    suspend fun updateDietPreferences(accessToken: String, request: UpdateDietPreferencesRequest): NetworkResult<DietPreferencesResponse>
    suspend fun fetchNutritionGoals(accessToken: String): NetworkResult<NutritionGoalResponse>
    suspend fun updateNutritionGoals(accessToken: String, request: UpdateNutritionGoalRequest): NetworkResult<NutritionGoalResponse>
}
