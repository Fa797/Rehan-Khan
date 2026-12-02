package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class Gender(val label: String) {
    MALE("Male"),
    FEMALE("Female"),
    OTHER("Other");

    companion object {
        fun fromRaw(raw: String): Gender =
            entries.firstOrNull { it.name == raw } ?: OTHER
    }
}

enum class ActivityLevel(val label: String, val multiplier: Double, val waterBonusMl: Int) {
    SEDENTARY("Sedentary", 1.2, 0),
    LIGHT("Light (1-2x/wk)", 1.375, 250),
    MODERATE("Moderate (3-4x/wk)", 1.55, 500),
    ACTIVE("Active (5-6x/wk)", 1.725, 750),
    ATHLETE("Athlete (Daily)", 1.9, 1000);

    companion object {
        fun fromRaw(raw: String): ActivityLevel =
            entries.firstOrNull { it.name == raw } ?: MODERATE
    }
}

enum class FitnessGoal(val label: String, val calorieDelta: Int) {
    FAT_LOSS("Fat Loss", -450),
    MAINTENANCE("Maintenance", 0),
    MUSCLE_GAIN("Muscle Gain", 350),
    ENDURANCE("Endurance", 200);

    companion object {
        fun fromRaw(raw: String): FitnessGoal =
            entries.firstOrNull { it.name == raw } ?: MAINTENANCE
    }
}

enum class WorkoutCategory(val label: String) {
    STRENGTH("Strength"),
    HIIT("HIIT"),
    CORE("Core"),
    MOBILITY("Mobility"),
    CARDIO("Cardio");

    companion object {
        fun fromRaw(raw: String): WorkoutCategory =
            entries.firstOrNull { it.name == raw } ?: STRENGTH
    }
}

enum class MealType(val label: String) {
    BREAKFAST("Breakfast"),
    LUNCH("Lunch"),
    DINNER("Dinner"),
    SNACK("Snack");

    companion object {
        fun fromRaw(raw: String): MealType =
            entries.firstOrNull { it.name == raw } ?: LUNCH
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Athlete",
    val weightKg: Double = 70.0,
    val heightCm: Double = 175.0,
    val age: Long = 28L,
    val gender: String = Gender.OTHER.name,
    val activityLevel: String = ActivityLevel.MODERATE.name,
    val fitnessGoal: String = FitnessGoal.MAINTENANCE.name,
    val dietPersonaId: String = "balanced_vitality",
    val dailyCalorieGoal: Long = 2200L,
    val dailyProteinGoalG: Long = 150L,
    val dailyCarbsGoalG: Long = 230L,
    val dailyFatGoalG: Long = 73L,
    val dailyWaterGoalMl: Long = 2750L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WorkoutLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val programId: String = "",
    val programTitle: String = "",
    val category: String = WorkoutCategory.STRENGTH.name,
    val durationMinutes: Long = 20L,
    val caloriesBurned: Long = 150L,
    val completedExercises: Long = 1L,
    val dateKey: String = "",
    val notes: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MealLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val mealType: String = MealType.LUNCH.name,
    val calories: Long = 0L,
    val proteinG: Long = 0L,
    val carbsG: Long = 0L,
    val fatG: Long = 0L,
    val dateKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WaterLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val amountMl: Long = 250L,
    val dateKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class ProgramExercise(
    val id: String,
    val name: String,
    val setsReps: String,
    val workSeconds: Int,
    val restSeconds: Int,
    val coachingCue: String
)

data class WorkoutProgram(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: WorkoutCategory,
    val level: String,
    val durationMinutes: Int,
    val estimatedCalories: Int,
    val equipment: String,
    val exercises: List<ProgramExercise>
)

data class PlannedMeal(
    val mealType: MealType,
    val title: String,
    val description: String,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int
)

data class DietPersona(
    val id: String,
    val name: String,
    val audienceTag: String,
    val summary: String,
    val recommendedGoal: FitnessGoal,
    val calorieOffset: Int,
    val proteinPct: Int,
    val carbsPct: Int,
    val fatPct: Int,
    val hydrationBonusMl: Int,
    val keyRules: List<String>,
    val sampleMeals: List<PlannedMeal>
)

data class QuickFoodPreset(
    val name: String,
    val mealType: MealType,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int
)

data class NutritionTargets(
    val calories: Long,
    val proteinG: Long,
    val carbsG: Long,
    val fatG: Long,
    val waterMl: Long
)
