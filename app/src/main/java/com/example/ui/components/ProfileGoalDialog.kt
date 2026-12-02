package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.FitnessCatalog
import com.example.model.ActivityLevel
import com.example.model.FitnessGoal
import com.example.model.Gender
import com.example.model.UserProfile

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileGoalDialog(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (
        displayName: String,
        weightKg: Double,
        heightCm: Double,
        age: Long,
        gender: Gender,
        activityLevel: ActivityLevel,
        fitnessGoal: FitnessGoal,
        waterGoalMl: Long
    ) -> Unit,
    onSignOut: () -> Unit
) {
    var displayName by remember(profile) { mutableStateOf(profile.displayName) }
    var weightText by remember(profile) { mutableStateOf(profile.weightKg.toInt().toString()) }
    var heightText by remember(profile) { mutableStateOf(profile.heightCm.toInt().toString()) }
    var ageText by remember(profile) { mutableStateOf(profile.age.toString()) }
    var gender by remember(profile) { mutableStateOf(Gender.fromRaw(profile.gender)) }
    var activityLevel by remember(profile) { mutableStateOf(ActivityLevel.fromRaw(profile.activityLevel)) }
    var fitnessGoal by remember(profile) { mutableStateOf(FitnessGoal.fromRaw(profile.fitnessGoal)) }
    var waterText by remember(profile) { mutableStateOf(profile.dailyWaterGoalMl.toString()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val previewPersona = remember(profile.dietPersonaId, fitnessGoal) {
        FitnessCatalog.getPersonaById(profile.dietPersonaId).copy(calorieOffset = fitnessGoal.calorieDelta)
    }
    val previewTargets = remember(weightText, heightText, ageText, gender, activityLevel, previewPersona) {
        val w = (weightText.toDoubleOrNull() ?: 70.0).coerceIn(25.0, 300.0)
        val h = (heightText.toDoubleOrNull() ?: 175.0).coerceIn(100.0, 250.0)
        val a = (ageText.toLongOrNull() ?: 28L).coerceIn(13L, 110L)
        FitnessCatalog.calculateTargets(w, h, a, gender, activityLevel, previewPersona)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Body & Daily Targets", style = MaterialTheme.typography.headlineMedium) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { if (it.length <= 60) displayName = it },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = weightText,
                        onValueChange = { weightText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Weight kg") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = heightText,
                        onValueChange = { heightText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Height cm") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { ageText = it.filter { c -> c.isDigit() } },
                        label = { Text("Age") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.8f)
                    )
                }

                Text("Sex (for BMR)", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Gender.entries.forEach { item ->
                        FilterChip(
                            selected = gender == item,
                            onClick = { gender = item },
                            label = { Text(item.label) }
                        )
                    }
                }

                Text("Activity Level", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ActivityLevel.entries.forEach { level ->
                        FilterChip(
                            selected = activityLevel == level,
                            onClick = { activityLevel = level },
                            label = { Text(level.label) }
                        )
                    }
                }

                Text("Primary Goal", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FitnessGoal.entries.forEach { goal ->
                        FilterChip(
                            selected = fitnessGoal == goal,
                            onClick = { fitnessGoal = goal },
                            label = { Text(goal.label) }
                        )
                    }
                }

                OutlinedTextField(
                    value = waterText,
                    onValueChange = { waterText = it.filter { c -> c.isDigit() } },
                    label = { Text("Daily water goal (ml)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Calculated Target: ${previewTargets.calories} kcal/day",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "P ${previewTargets.proteinG}g • C ${previewTargets.carbsG}g • F ${previewTargets.fatG}g • Recommended water ${previewTargets.waterMl} ml",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                errorMsg?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                OutlinedButton(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("sign_out_button")
                ) {
                    Text("Sign Out", color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanName = displayName.trim().ifBlank { "Athlete" }
                    val w = weightText.toDoubleOrNull()
                    val h = heightText.toDoubleOrNull()
                    val a = ageText.toLongOrNull()
                    val water = waterText.toLongOrNull()
                    if (w == null || w !in 25.0..300.0) {
                        errorMsg = "Weight must be 25-300 kg."
                        return@Button
                    }
                    if (h == null || h !in 100.0..250.0) {
                        errorMsg = "Height must be 100-250 cm."
                        return@Button
                    }
                    if (a == null || a !in 13L..110L) {
                        errorMsg = "Age must be 13-110."
                        return@Button
                    }
                    if (water == null || water !in 500L..10000L) {
                        errorMsg = "Water goal must be 500-10000 ml."
                        return@Button
                    }
                    onSave(cleanName, w, h, a, gender, activityLevel, fitnessGoal, water)
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("save_profile_button")
            ) {
                Text("Save Targets")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
