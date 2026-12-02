package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.FitnessCatalog
import com.example.model.MealLog
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.model.WaterLog
import com.example.model.WorkoutLog
import com.example.ui.components.CalorieProgressRing
import com.example.ui.components.DateSwitcherRow
import com.example.ui.components.HydrationWaveGauge
import com.example.ui.components.MacroProgressRow
import com.example.ui.components.MinimalCard
import com.example.ui.theme.CarbsAccent
import com.example.ui.theme.FatAccent
import com.example.ui.theme.ProteinAccent

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TodayScreen(
    dateLabel: String,
    isToday: Boolean,
    selectedDateKey: String,
    profileState: UiState<UserProfile>,
    mealLogsState: UiState<List<MealLog>>,
    waterLogsState: UiState<List<WaterLog>>,
    workoutLogsState: UiState<List<WorkoutLog>>,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onJumpToday: () -> Unit,
    onOpenProfileDialog: () -> Unit,
    onAddWater: (Long) -> Unit,
    onOpenCustomWaterDialog: () -> Unit,
    onOpenAddMealDialog: () -> Unit,
    onNavigateToTrain: () -> Unit,
    onNavigateToNourish: () -> Unit,
    onNavigateToPlans: () -> Unit,
    onQuickStartWorkout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = (profileState as? UiState.Success)?.data ?: UserProfile()
    val meals = (mealLogsState as? UiState.Success)?.data ?: emptyList()
    val waters = (waterLogsState as? UiState.Success)?.data ?: emptyList()
    val allWorkouts = (workoutLogsState as? UiState.Success)?.data ?: emptyList()

    val todayWorkouts = allWorkouts.filter { it.dateKey == selectedDateKey }
    val caloriesConsumed = meals.sumOf { it.calories }
    val proteinG = meals.sumOf { it.proteinG }
    val carbsG = meals.sumOf { it.carbsG }
    val fatG = meals.sumOf { it.fatG }
    val waterMl = waters.sumOf { it.amountMl }
    val caloriesBurned = todayWorkouts.sumOf { it.caloriesBurned }
    val activePersona = FitnessCatalog.getPersonaById(profile.dietPersonaId)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hi, ${profile.displayName.substringBefore(" ")}",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${activePersona.name} • ${profile.dailyCalorieGoal} kcal target",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    IconButton(
                        onClick = onOpenProfileDialog,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("profile_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PersonOutline,
                            contentDescription = "Profile and daily targets"
                        )
                    }
                }
            }
        }

        item {
            DateSwitcherRow(
                dateLabel = dateLabel,
                isToday = isToday,
                onPreviousDay = onPreviousDay,
                onNextDay = onNextDay,
                onJumpToday = onJumpToday
            )
        }

        // Daily Energy & Macro Overview
        item {
            MinimalCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Restaurant,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Energy & Macros",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    TextButton(onClick = onOpenAddMealDialog) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Log Meal")
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    CalorieProgressRing(
                        consumed = caloriesConsumed,
                        goal = profile.dailyCalorieGoal,
                        burned = caloriesBurned
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MacroProgressRow(
                            label = "Protein",
                            currentG = proteinG,
                            goalG = profile.dailyProteinGoalG,
                            accentColor = ProteinAccent
                        )
                        MacroProgressRow(
                            label = "Carbs",
                            currentG = carbsG,
                            goalG = profile.dailyCarbsGoalG,
                            accentColor = CarbsAccent
                        )
                        MacroProgressRow(
                            label = "Fat",
                            currentG = fatG,
                            goalG = profile.dailyFatGoalG,
                            accentColor = FatAccent
                        )
                    }
                }
            }
        }

        // Water Intake Interactive Card
        item {
            MinimalCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.WaterDrop,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Water Intake",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    TextButton(onClick = onNavigateToNourish) {
                        Text("History")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    HydrationWaveGauge(
                        currentMl = waterMl,
                        goalMl = profile.dailyWaterGoalMl
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "$waterMl / ${profile.dailyWaterGoalMl} ml",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        val remainingMl = (profile.dailyWaterGoalMl - waterMl).coerceAtLeast(0L)
                        Text(
                            text = if (remainingMl == 0L) "Daily hydration goal met" else "$remainingMl ml remaining",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(150L, 250L, 500L).forEach { ml ->
                                FilledTonalButton(
                                    onClick = { onAddWater(ml) },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("quick_water_${ml}")
                                ) {
                                    Text("+${ml}ml")
                                }
                            }
                            OutlinedButton(
                                onClick = onOpenCustomWaterDialog,
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Custom")
                            }
                        }
                    }
                }
            }
        }

        // Fitness Training Status Card
        item {
            MinimalCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.FitnessCenter,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Training",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    TextButton(onClick = onNavigateToTrain) {
                        Text("All Programs")
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (todayWorkouts.isEmpty()) {
                    Text(
                        text = "No session logged for this date yet. Start a guided 24-min Upper Minimal Strength workout.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = onQuickStartWorkout,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("today_quick_start_workout")
                    ) {
                        Text("Start Guided Workout")
                    }
                } else {
                    val totalMin = todayWorkouts.sumOf { it.durationMinutes }
                    Text(
                        text = "${todayWorkouts.size} session(s) completed • $totalMin min • $caloriesBurned kcal burned",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    todayWorkouts.take(2).forEach { w ->
                        Text(
                            text = "• ${w.programTitle} (${w.durationMinutes} min)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Diet Plan Banner Strip
        item {
            MinimalCard(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                onClick = onNavigateToPlans,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ACTIVE DIET BLUEPRINT",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = activePersona.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "Tap to explore 5 diet plans for different people & log planned meals",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Explore diet plans",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}
