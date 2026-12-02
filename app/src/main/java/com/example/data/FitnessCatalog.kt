package com.example.data

import com.example.model.ActivityLevel
import com.example.model.DietPersona
import com.example.model.FitnessGoal
import com.example.model.Gender
import com.example.model.MealType
import com.example.model.NutritionTargets
import com.example.model.PlannedMeal
import com.example.model.ProgramExercise
import com.example.model.QuickFoodPreset
import com.example.model.WorkoutCategory
import com.example.model.WorkoutProgram
import kotlin.math.roundToLong

object FitnessCatalog {

    fun calculateTargets(
        weightKg: Double,
        heightCm: Double,
        age: Long,
        gender: Gender,
        activityLevel: ActivityLevel,
        persona: DietPersona
    ): NutritionTargets {
        val sexOffset = when (gender) {
            Gender.MALE -> 5.0
            Gender.FEMALE -> -161.0
            Gender.OTHER -> -78.0
        }
        val bmr = (10.0 * weightKg) + (6.25 * heightCm) - (5.0 * age) + sexOffset
        val tdee = bmr * activityLevel.multiplier
        val rawCalories = (tdee + persona.calorieOffset).roundToLong().coerceIn(1200L, 6000L)

        val proteinG = ((rawCalories * (persona.proteinPct / 100.0)) / 4.0).roundToLong().coerceIn(40L, 450L)
        val carbsG = ((rawCalories * (persona.carbsPct / 100.0)) / 4.0).roundToLong().coerceIn(20L, 800L)
        val fatG = ((rawCalories * (persona.fatPct / 100.0)) / 9.0).roundToLong().coerceIn(20L, 280L)

        val waterMl = ((weightKg * 35.0) + activityLevel.waterBonusMl + persona.hydrationBonusMl)
            .roundToLong()
            .let { ((it + 125L) / 250L) * 250L } // round to nearest 250 ml
            .coerceIn(1500L, 6000L)

        return NutritionTargets(
            calories = rawCalories,
            proteinG = proteinG,
            carbsG = carbsG,
            fatG = fatG,
            waterMl = waterMl
        )
    }

    val workoutPrograms: List<WorkoutProgram> = listOf(
        WorkoutProgram(
            id = "upper_minimal_strength",
            title = "Upper Minimal Strength",
            subtitle = "Controlled push, pull, and shoulder stability",
            category = WorkoutCategory.STRENGTH,
            level = "Intermediate",
            durationMinutes = 24,
            estimatedCalories = 230,
            equipment = "Dumbbells / Bodyweight",
            exercises = listOf(
                ProgramExercise(
                    id = "ex_pushup",
                    name = "Tempo Push-Ups",
                    setsReps = "3 x 12 reps",
                    workSeconds = 45,
                    restSeconds = 30,
                    coachingCue = "3-second lower, brace your core, drive cleanly through palms."
                ),
                ProgramExercise(
                    id = "ex_row",
                    name = "Bent-Over Dumbbell Row",
                    setsReps = "3 x 12 reps",
                    workSeconds = 50,
                    restSeconds = 35,
                    coachingCue = "Hinge at hips, keep spine neutral, squeeze shoulder blades at top."
                ),
                ProgramExercise(
                    id = "ex_ohp",
                    name = "Overhead Dumbbell Press",
                    setsReps = "3 x 10 reps",
                    workSeconds = 45,
                    restSeconds = 35,
                    coachingCue = "Ribs stacked over pelvis; press straight overhead without arching."
                ),
                ProgramExercise(
                    id = "ex_curl",
                    name = "Hammer Curls to Hold",
                    setsReps = "3 x 12 reps",
                    workSeconds = 45,
                    restSeconds = 30,
                    coachingCue = "Keep elbows pinned to sides and pause 1 second at mid-range."
                ),
                ProgramExercise(
                    id = "ex_plank_tap",
                    name = "Shoulder Tap Plank",
                    setsReps = "3 x 40 sec",
                    workSeconds = 40,
                    restSeconds = 25,
                    coachingCue = "Widen feet slightly and resist any hip sway between taps."
                )
            )
        ),
        WorkoutProgram(
            id = "metabolic_hiit_pulse",
            title = "Metabolic HIIT Pulse",
            subtitle = "High-output intervals for conditioning & fat burn",
            category = WorkoutCategory.HIIT,
            level = "All Levels",
            durationMinutes = 18,
            estimatedCalories = 265,
            equipment = "No Equipment",
            exercises = listOf(
                ProgramExercise(
                    id = "ex_jumping",
                    name = "Seal Jacks",
                    setsReps = "40s work / 20s rest",
                    workSeconds = 40,
                    restSeconds = 20,
                    coachingCue = "Stay light on balls of feet and keep breathing rhythmic."
                ),
                ProgramExercise(
                    id = "ex_squat_jump",
                    name = "Pulse Squat Jumps",
                    setsReps = "40s work / 20s rest",
                    workSeconds = 40,
                    restSeconds = 20,
                    coachingCue = "Soft knees on landing, drop hips back into a clean squat."
                ),
                ProgramExercise(
                    id = "ex_climbers",
                    name = "Mountain Climbers",
                    setsReps = "40s work / 20s rest",
                    workSeconds = 40,
                    restSeconds = 20,
                    coachingCue = "Hands directly under shoulders, drive knees swiftly toward chest."
                ),
                ProgramExercise(
                    id = "ex_burpee_step",
                    name = "Athletic Sprawls",
                    setsReps = "40s work / 20s rest",
                    workSeconds = 40,
                    restSeconds = 20,
                    coachingCue = "Snap hips forward cleanly into an athletic stance each rep."
                ),
                ProgramExercise(
                    id = "ex_skaters",
                    name = "Lateral Skater Bounds",
                    setsReps = "40s work / 20s rest",
                    workSeconds = 40,
                    restSeconds = 20,
                    coachingCue = "Load the outside hip and stabilize for a beat on each side."
                )
            )
        ),
        WorkoutProgram(
            id = "foundation_lower_power",
            title = "Lower Body Foundation",
            subtitle = "Glutes, quads, and posterior chain power",
            category = WorkoutCategory.STRENGTH,
            level = "Intermediate",
            durationMinutes = 28,
            estimatedCalories = 280,
            equipment = "Kettlebell / Mat",
            exercises = listOf(
                ProgramExercise(
                    id = "ex_goblet",
                    name = "Goblet Squats",
                    setsReps = "3 x 12 reps",
                    workSeconds = 50,
                    restSeconds = 35,
                    coachingCue = "Keep chest proud, elbows inside knees at depth, drive through heels."
                ),
                ProgramExercise(
                    id = "ex_rdl",
                    name = "Romanian Deadlift",
                    setsReps = "3 x 12 reps",
                    workSeconds = 50,
                    restSeconds = 35,
                    coachingCue = "Push hips back as if closing a door; feel stretch in hamstrings."
                ),
                ProgramExercise(
                    id = "ex_split_squat",
                    name = "Split Squat Hold & Drive",
                    setsReps = "3 x 10 each side",
                    workSeconds = 55,
                    restSeconds = 30,
                    coachingCue = "Vertical front shin, control the descent before driving up."
                ),
                ProgramExercise(
                    id = "ex_bridge",
                    name = "Single-Leg Glute Bridge",
                    setsReps = "3 x 12 each side",
                    workSeconds = 45,
                    restSeconds = 25,
                    coachingCue = "Tuck pelvis slightly and pause at full hip extension."
                )
            )
        ),
        WorkoutProgram(
            id = "core_posture_control",
            title = "Core & Posture Control",
            subtitle = "Deep trunk stability and spinal alignment",
            category = WorkoutCategory.CORE,
            level = "Beginner+",
            durationMinutes = 15,
            estimatedCalories = 125,
            equipment = "Mat Only",
            exercises = listOf(
                ProgramExercise(
                    id = "ex_deadbug",
                    name = "Slow Dead Bug",
                    setsReps = "3 x 10 each side",
                    workSeconds = 45,
                    restSeconds = 20,
                    coachingCue = "Press lower back gently into the floor as opposite limbs extend."
                ),
                ProgramExercise(
                    id = "ex_hollow",
                    name = "Hollow Body Hold",
                    setsReps = "3 x 35 sec",
                    workSeconds = 35,
                    restSeconds = 25,
                    coachingCue = "Exhale ribs down; keep shoulders and heels hovering off mat."
                ),
                ProgramExercise(
                    id = "ex_side_plank",
                    name = "Side Plank Reach",
                    setsReps = "3 x 30s per side",
                    workSeconds = 45,
                    restSeconds = 20,
                    coachingCue = "Stack hips and press forearm firmly away from the floor."
                ),
                ProgramExercise(
                    id = "ex_bird_dog",
                    name = "Bird-Dog Pause",
                    setsReps = "3 x 10 each side",
                    workSeconds = 45,
                    restSeconds = 15,
                    coachingCue = "Lengthen from fingertips to heel for 2 full seconds per rep."
                )
            )
        ),
        WorkoutProgram(
            id = "morning_mobility_flow",
            title = "Morning Mobility Flow",
            subtitle = "Hip openers, thoracic rotation, and joint decompression",
            category = WorkoutCategory.MOBILITY,
            level = "Recovery",
            durationMinutes = 12,
            estimatedCalories = 80,
            equipment = "Mat Only",
            exercises = listOf(
                ProgramExercise(
                    id = "ex_cat_cow",
                    name = "Segmental Cat-Cow",
                    setsReps = "45s continuous",
                    workSeconds = 45,
                    restSeconds = 15,
                    coachingCue = "Move one vertebra at a time paired with slow nasal breaths."
                ),
                ProgramExercise(
                    id = "ex_worlds_greatest",
                    name = "World's Greatest Stretch",
                    setsReps = "50s alternating",
                    workSeconds = 50,
                    restSeconds = 15,
                    coachingCue = "Sink into the front hip and rotate chest toward the front knee."
                ),
                ProgramExercise(
                    id = "ex_90_90",
                    name = "90/90 Hip Switches",
                    setsReps = "45s controlled",
                    workSeconds = 45,
                    restSeconds = 15,
                    coachingCue = "Keep torso tall as knees rotate smoothly from side to side."
                ),
                ProgramExercise(
                    id = "ex_childs_reach",
                    name = "Lat & Thoracic Child's Pose",
                    setsReps = "45s hold",
                    workSeconds = 45,
                    restSeconds = 10,
                    coachingCue = "Walk hands slightly left and right to breathe into side ribs."
                )
            )
        ),
        WorkoutProgram(
            id = "endurance_cardio_intervals",
            title = "Endurance Zone-2 & Surge",
            subtitle = "Aerobic base builder with crisp tempo surges",
            category = WorkoutCategory.CARDIO,
            level = "All Levels",
            durationMinutes = 22,
            estimatedCalories = 290,
            equipment = "Bodyweight / Space",
            exercises = listOf(
                ProgramExercise(
                    id = "ex_march_run",
                    name = "High-Knee Tempo Run in Place",
                    setsReps = "60s steady",
                    workSeconds = 60,
                    restSeconds = 20,
                    coachingCue = "Tall posture, quick arm swing, quiet landings."
                ),
                ProgramExercise(
                    id = "ex_shadow_box",
                    name = "Footwork Shadow Boxing",
                    setsReps = "60s crisp combos",
                    workSeconds = 60,
                    restSeconds = 20,
                    coachingCue = "Pivot hips on hooks and keep guard relaxed near cheekbones."
                ),
                ProgramExercise(
                    id = "ex_step_back",
                    name = "Alternating Reverse Lunge March",
                    setsReps = "60s continuous",
                    workSeconds = 60,
                    restSeconds = 20,
                    coachingCue = "Maintain steady cadence without pausing at the top."
                ),
                ProgramExercise(
                    id = "ex_fast_feet",
                    name = "Athletic Fast Feet Finisher",
                    setsReps = "45s surge",
                    workSeconds = 45,
                    restSeconds = 25,
                    coachingCue = "Light quick contacts, hips slightly hinged, strong finish."
                )
            )
        )
    )

    val dietPersonas: List<DietPersona> = listOf(
        DietPersona(
            id = "balanced_vitality",
            name = "Balanced Vitality",
            audienceTag = "Professionals & Everyday Wellness",
            summary = "Whole-food equilibrium designed for steady focus, workout recovery, and effortless adherence without strict restrictions.",
            recommendedGoal = FitnessGoal.MAINTENANCE,
            calorieOffset = 0,
            proteinPct = 30,
            carbsPct = 40,
            fatPct = 30,
            hydrationBonusMl = 250,
            keyRules = listOf(
                "30g+ lean protein per main meal for satiety",
                "Half your plate colorful vegetables or fruit",
                "500 ml water before your morning coffee"
            ),
            sampleMeals = listOf(
                PlannedMeal(
                    MealType.BREAKFAST,
                    "Greek Yogurt & Berry Oat Bowl",
                    "200g 2% Greek yogurt, 45g rolled oats, blueberries, 15g chia & almonds",
                    460, 32, 52, 14
                ),
                PlannedMeal(
                    MealType.LUNCH,
                    "Herb Chicken Quinoa Plate",
                    "160g grilled chicken breast, 150g cooked quinoa, avocado, roasted greens",
                    610, 48, 54, 21
                ),
                PlannedMeal(
                    MealType.DINNER,
                    "Baked Salmon & Sweet Potato",
                    "170g Atlantic salmon, 200g roasted sweet potato, steamed broccolini",
                    650, 44, 48, 28
                ),
                PlannedMeal(
                    MealType.SNACK,
                    "Apple Slices & Almond Butter",
                    "1 crisp honeycrisp apple with 20g natural almond butter",
                    240, 6, 28, 12
                )
            )
        ),
        DietPersona(
            id = "lean_cut",
            name = "Lean Cut Protocol",
            audienceTag = "Fat Loss & Body Recomposition",
            summary = "High-protein, high-volume nutrition at a sustainable calorie deficit to shed fat while protecting strength and lean muscle.",
            recommendedGoal = FitnessGoal.FAT_LOSS,
            calorieOffset = -450,
            proteinPct = 38,
            carbsPct = 34,
            fatPct = 28,
            hydrationBonusMl = 500,
            keyRules = listOf(
                "Prioritize 2.0g protein per kg body weight",
                "High-fiber leafy volume at lunch & dinner",
                "Zero liquid calories; hydrate between meals"
            ),
            sampleMeals = listOf(
                PlannedMeal(
                    MealType.BREAKFAST,
                    "Egg White & Spinach Scramble",
                    "2 whole eggs + 150g egg whites, sautéed spinach, 1 slice sourdough",
                    360, 34, 26, 13
                ),
                PlannedMeal(
                    MealType.LUNCH,
                    "Turkey & Edamame Crunch Salad",
                    "170g lean turkey, edamame, cucumber, mixed greens, lemon vinaigrette",
                    450, 46, 30, 15
                ),
                PlannedMeal(
                    MealType.DINNER,
                    "Seared Cod & Cauliflower Mash",
                    "200g white fish, garlic cauliflower mash, roasted asparagus",
                    430, 45, 24, 14
                ),
                PlannedMeal(
                    MealType.SNACK,
                    "Whey Isolate & Berries",
                    "1 scoop whey isolate in cold water + 100g raspberries",
                    185, 28, 14, 2
                )
            )
        ),
        DietPersona(
            id = "athletic_bulk",
            name = "Athletic Lean Bulk",
            audienceTag = "Strength Lifters & Hardgainers",
            summary = "Clean calorie surplus fueled by fast-digesting training carbs and dense protein to drive progressive strength and muscle hypertrophy.",
            recommendedGoal = FitnessGoal.MUSCLE_GAIN,
            calorieOffset = 380,
            proteinPct = 30,
            carbsPct = 46,
            fatPct = 24,
            hydrationBonusMl = 600,
            keyRules = listOf(
                "Anchor carbs around pre- and post-workout windows",
                "4-5 structured feedings to hit surplus comfortably",
                "Target 3L+ water + electrolytes on heavy lift days"
            ),
            sampleMeals = listOf(
                PlannedMeal(
                    MealType.BREAKFAST,
                    "Power Oatmeal & Whey Shake",
                    "80g oats, 1 banana, 1 scoop protein, 20g peanut butter",
                    640, 40, 82, 16
                ),
                PlannedMeal(
                    MealType.LUNCH,
                    "Sirloin Beef & Jasmine Rice Bowl",
                    "180g lean sirloin, 240g jasmine rice, peppers & sesame",
                    780, 52, 88, 22
                ),
                PlannedMeal(
                    MealType.DINNER,
                    "Pesto Chicken Whole-Wheat Pasta",
                    "180g chicken thigh/breast mix, 110g dry pasta, light basil pesto",
                    760, 54, 78, 24
                ),
                PlannedMeal(
                    MealType.SNACK,
                    "Cottage Cheese & Honey Pineapple",
                    "250g low-fat cottage cheese, pineapple chunks, walnuts",
                    380, 30, 36, 12
                )
            )
        ),
        DietPersona(
            id = "plant_power",
            name = "Plant-Powered Whole",
            audienceTag = "Vegetarians, Vegans & Plant-Forward",
            summary = "Complete amino-acid pairings from legumes, tofu, tempeh, and seeds for sustained energy, gut diversity, and clean recovery.",
            recommendedGoal = FitnessGoal.MAINTENANCE,
            calorieOffset = 0,
            proteinPct = 26,
            carbsPct = 48,
            fatPct = 26,
            hydrationBonusMl = 350,
            keyRules = listOf(
                "Pair legumes + whole grains for complete proteins",
                "Include hemp, chia, or flax daily for Omega-3",
                "Extra water supports high-fiber digestion"
            ),
            sampleMeals = listOf(
                PlannedMeal(
                    MealType.BREAKFAST,
                    "Tofu Scramble & Avocado Toast",
                    "180g firm tofu with turmeric, nutritional yeast, 2 slices sprouted toast",
                    490, 29, 44, 21
                ),
                PlannedMeal(
                    MealType.LUNCH,
                    "Mediterranean Chickpea & Farro Bowl",
                    "180g chickpeas, 140g farro, tahini drizzle, cucumber, olives",
                    610, 24, 78, 22
                ),
                PlannedMeal(
                    MealType.DINNER,
                    "Ginger Tamari Tempeh & Sobanoodles",
                    "160g seared tempeh, buckwheat noodles, bok choy, edamame",
                    640, 38, 72, 20
                ),
                PlannedMeal(
                    MealType.SNACK,
                    "Roasted Pumpkin Seeds & Soy Latte",
                    "30g pepitas with unsweetened fortified soy protein milk",
                    250, 18, 12, 14
                )
            )
        ),
        DietPersona(
            id = "keto_focus",
            name = "Metabolic Low-Carb",
            audienceTag = "Steady Energy & Carb-Sensitive",
            summary = "Low-glycemic, healthy-fat-forward nutrition minimizing insulin spikes for mental clarity, endurance stability, and appetite control.",
            recommendedGoal = FitnessGoal.FAT_LOSS,
            calorieOffset = -250,
            proteinPct = 28,
            carbsPct = 12,
            fatPct = 60,
            hydrationBonusMl = 650,
            keyRules = listOf(
                "Keep net carbs under 40-50g from non-starchy greens",
                "Prioritize olive oil, avocado, eggs, and fatty fish",
                "Replenish sodium & hydration consistently"
            ),
            sampleMeals = listOf(
                PlannedMeal(
                    MealType.BREAKFAST,
                    "Avocado & Smoked Salmon Omelette",
                    "3 pasture-raised eggs, 70g smoked salmon, half avocado, chives",
                    520, 34, 8, 39
                ),
                PlannedMeal(
                    MealType.LUNCH,
                    "Grilled Chicken Cobb Salad",
                    "160g chicken, 2 boiled eggs, olives, feta, olive oil dressing",
                    590, 44, 10, 42
                ),
                PlannedMeal(
                    MealType.DINNER,
                    "Herb Butter Steak & Zucchini",
                    "190g ribeye/strip steak, sautéed zucchini & mushrooms in herb butter",
                    640, 46, 9, 46
                ),
                PlannedMeal(
                    MealType.SNACK,
                    "Macadamia & Dark Cacao Mix",
                    "25g macadamia nuts + 15g 85% dark chocolate",
                    245, 4, 7, 23
                )
            )
        )
    )

    val quickFoodPresets: List<QuickFoodPreset> = listOf(
        QuickFoodPreset("Greek Yogurt + Berries", MealType.BREAKFAST, 280, 22, 28, 8),
        QuickFoodPreset("3 Eggs + Whole Grain Toast", MealType.BREAKFAST, 390, 24, 28, 19),
        QuickFoodPreset("Protein Oat Smoothie", MealType.BREAKFAST, 410, 34, 48, 9),
        QuickFoodPreset("Grilled Chicken & Rice Bowl", MealType.LUNCH, 560, 46, 58, 14),
        QuickFoodPreset("Salmon Avocado Salad", MealType.LUNCH, 540, 38, 18, 34),
        QuickFoodPreset("Chickpea Quinoa Harvest", MealType.LUNCH, 490, 20, 66, 15),
        QuickFoodPreset("Steak, Sweet Potato & Greens", MealType.DINNER, 650, 48, 46, 28),
        QuickFoodPreset("Tofu Stir-Fry & Brown Rice", MealType.DINNER, 520, 28, 60, 17),
        QuickFoodPreset("Whey Protein Shake", MealType.SNACK, 160, 28, 5, 2),
        QuickFoodPreset("Almonds & Apple", MealType.SNACK, 230, 6, 24, 13)
    )

    fun getPersonaById(id: String): DietPersona =
        dietPersonas.firstOrNull { it.id == id } ?: dietPersonas.first()
}
