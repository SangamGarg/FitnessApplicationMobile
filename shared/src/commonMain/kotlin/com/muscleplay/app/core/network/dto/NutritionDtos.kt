package com.muscleplay.app.core.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class NutrientTotals(
    val calories: Double = 0.0,
    val protein: Double = 0.0,
    val carbohydrates: Double = 0.0,
    val fat: Double = 0.0,
    val fiber: Double = 0.0,
    val sugar: Double = 0.0,
)

@Serializable
data class UpdateNutritionGoalRequest(
    val dailyCalories: Double,
    val dailyProtein: Double,
    val dailyCarbohydrates: Double,
    val dailyFat: Double,
)

@Serializable
data class NutritionGoalResponse(
    val dailyCalories: Double? = null,
    val dailyProtein: Double? = null,
    val dailyCarbohydrates: Double? = null,
    val dailyFat: Double? = null,
)

@Serializable
data class MealEntryResponse(
    val id: String? = null,
    val foodId: String? = null,
    val foodName: String? = null,
    val mealType: String? = null,
    val mealDate: String? = null,
    val quantityGrams: Double? = null,
    val quantityUnit: String? = null,
    val calories: Double? = null,
    val protein: Double? = null,
    val carbohydrates: Double? = null,
    val fat: Double? = null,
    val fiber: Double? = null,
    val sugar: Double? = null,
    val notes: String? = null,
    val createdAt: String? = null,
    val clientMealId: String? = null,
    val photoUrl: String? = null,
    val syncStatus: String? = null,
)

@Serializable
data class DailyNutritionHomeSummaryResponse(
    val title: String? = null,
    val subTitle: String? = null,
    val description: String? = null,
    val date: String? = null,
    val target: NutritionGoalResponse = NutritionGoalResponse(),
    val consumed: NutrientTotals = NutrientTotals(),
    val remaining: NutrientTotals = NutrientTotals(),
    val calorieProgressPercent: Double = 0.0,
    val meals: List<MealEntryResponse> = emptyList(),
)

@Serializable
data class FoodItemResponse(
    val id: String = "",
    val name: String = "",
    val brand: String? = null,
    val servingLabel: String = "serving",
    val servingSizeGrams: Double = 100.0,
    val calories: Double = 0.0,
    val protein: Double = 0.0,
    val carbohydrates: Double = 0.0,
    val fat: Double = 0.0,
    val fiber: Double = 0.0,
    val sugar: Double = 0.0,
    val imageUrl: String? = null,
    val verified: Boolean = false,
    val custom: Boolean = false,
)

@Serializable
data class FoodItemPageResponse(
    val content: List<FoodItemResponse> = emptyList(),
    val page: PageMetadata = PageMetadata(),

    )

@Serializable
data class LogMealRequest(
    val foodId: String,
    val mealType: String = "LUNCH",
    val mealDate: String? = null,
    val quantityGrams: Double = 100.0,
    val notes: String? = null,
    val clientMealId: String? = null,
    val photoUrl: String? = null,
)

@Serializable
data class UpdateMealRequest(
    val foodId: String,
    val mealType: String = "LUNCH",
    val mealDate: String,
    val quantityGrams: Double = 100.0,
    val notes: String? = null,
    val photoUrl: String? = null,
)

@Serializable
data class MealHistoryPageResponse(
    val content: List<MealEntryResponse> = emptyList(),
    val page: PageMetadata = PageMetadata(),

    )

@Serializable
data class RecipeResponse(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val prepTimeMinutes: Int? = null,
    val difficulty: String = "EASY",
    val dietType: String = "ALL",
    val servings: Int = 1,
    val calories: Double = 0.0,
    val protein: Double = 0.0,
    val carbohydrates: Double = 0.0,
    val fat: Double = 0.0,
    val fiber: Double = 0.0,
    val sugar: Double = 0.0,
    val imageUrl: String? = null,
    val ingredients: List<String> = emptyList(),
    val instructions: List<String> = emptyList(),
    val aiGenerated: Boolean = false,
    val nutritionDataStatus: String? = null,
    val nutritionDisclaimer: String? = null,
)

@Serializable
data class RecipePageResponse(
    val content: List<RecipeResponse> = emptyList(),
    val page: PageMetadata = PageMetadata(),

    )

@Serializable
data class AiRecipeRequest(
    val ingredients: List<String> = emptyList(),
    val dietaryPreference: String = "ALL",
    val targetCalories: Double? = null,
)

@Serializable
data class DietPreferencesResponse(
    val dietaryPreference: String = "ALL",
    val fitnessGoal: String = "MUSCLE_GAIN",
    val allergies: String? = null,
    val excludedIngredients: String? = null,
)

@Serializable
data class UpdateDietPreferencesRequest(
    val dietaryPreference: String,
    val fitnessGoal: String,
    val allergies: String? = null,
    val excludedIngredients: String? = null,
)
