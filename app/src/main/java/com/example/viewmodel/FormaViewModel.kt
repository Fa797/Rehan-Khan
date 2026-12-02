package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FitnessCatalog
import com.example.data.FitnessRepository
import com.example.model.ActivityLevel
import com.example.model.DietPersona
import com.example.model.FitnessGoal
import com.example.model.Gender
import com.example.model.MealLog
import com.example.model.MealType
import com.example.model.PlannedMeal
import com.example.model.QuickFoodPreset
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.model.WaterLog
import com.example.model.WorkoutCategory
import com.example.model.WorkoutLog
import com.example.model.WorkoutProgram
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ActiveWorkoutSession(
    val program: WorkoutProgram,
    val exerciseIndex: Int = 0,
    val restingPhase: Boolean = false,
    val secondsRemaining: Int = program.exercises.firstOrNull()?.workSeconds ?: 45,
    val running: Boolean = true,
    val totalElapsedSeconds: Int = 0,
    val completedExercises: Int = 0,
    val finished: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class FormaViewModel(
    private val repository: FitnessRepository,
    private val currentUserId: String,
    private val initialDisplayName: String
) : ViewModel() {

    private val dateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    private val _selectedDateKey = MutableStateFlow(dateFormatter.format(Date()))
    val selectedDateKey: StateFlow<String> = _selectedDateKey.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _activeSession = MutableStateFlow<ActiveWorkoutSession?>(null)
    val activeSession: StateFlow<ActiveWorkoutSession?> = _activeSession.asStateFlow()

    private var timerJob: Job? = null
    private var hasInitializedProfile = false

    val profileState: StateFlow<UiState<UserProfile>> = repository.observeProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile>> { profile ->
            if (profile != null) {
                hasInitializedProfile = true
                UiState.Success(profile)
            } else {
                val defaultPersona = FitnessCatalog.dietPersonas.first()
                val defaultTargets = FitnessCatalog.calculateTargets(
                    weightKg = 70.0,
                    heightCm = 175.0,
                    age = 28L,
                    gender = Gender.OTHER,
                    activityLevel = ActivityLevel.MODERATE,
                    persona = defaultPersona
                )
                val defaultProfile = UserProfile(
                    id = currentUserId,
                    userId = currentUserId,
                    displayName = initialDisplayName.ifBlank { "Athlete" }.take(60),
                    weightKg = 70.0,
                    heightCm = 175.0,
                    age = 28L,
                    gender = Gender.OTHER.name,
                    activityLevel = ActivityLevel.MODERATE.name,
                    fitnessGoal = defaultPersona.recommendedGoal.name,
                    dietPersonaId = defaultPersona.id,
                    dailyCalorieGoal = defaultTargets.calories,
                    dailyProteinGoalG = defaultTargets.proteinG,
                    dailyCarbsGoalG = defaultTargets.carbsG,
                    dailyFatGoalG = defaultTargets.fatG,
                    dailyWaterGoalMl = defaultTargets.waterMl
                )
                if (!hasInitializedProfile) {
                    hasInitializedProfile = true
                    viewModelScope.launch {
                        repository.saveProfile(defaultProfile, isExisting = false)
                    }
                }
                UiState.Success(defaultProfile)
            }
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing profile", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Failed to load profile"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val workoutLogsState: StateFlow<UiState<List<WorkoutLog>>> = repository.observeWorkoutLogs(currentUserId)
        .map<List<WorkoutLog>, UiState<List<WorkoutLog>>> { list ->
            val sorted = list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            UiState.Success(sorted)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing workouts", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Failed to load workouts"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val mealLogsState: StateFlow<UiState<List<MealLog>>> = _selectedDateKey
        .flatMapLatest { dateKey -> repository.observeMealLogs(currentUserId, dateKey) }
        .map<List<MealLog>, UiState<List<MealLog>>> { list ->
            val sorted = list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            UiState.Success(sorted)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing meal logs", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Failed to load meals"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val waterLogsState: StateFlow<UiState<List<WaterLog>>> = _selectedDateKey
        .flatMapLatest { dateKey -> repository.observeWaterLogs(currentUserId, dateKey) }
        .map<List<WaterLog>, UiState<List<WaterLog>>> { list ->
            val sorted = list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            UiState.Success(sorted)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing water logs", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Failed to load water intake"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    fun shiftDate(deltaDays: Int) {
        val current = runCatching { dateFormatter.parse(_selectedDateKey.value) }.getOrNull() ?: Date()
        val cal = Calendar.getInstance().apply {
            time = current
            add(Calendar.DAY_OF_YEAR, deltaDays)
        }
        _selectedDateKey.value = dateFormatter.format(cal.time)
    }

    fun resetToToday() {
        _selectedDateKey.value = dateFormatter.format(Date())
    }

    fun formatDisplayDate(dateKey: String): String {
        val todayKey = dateFormatter.format(Date())
        if (dateKey == todayKey) return "Today"
        val parsed = runCatching { dateFormatter.parse(dateKey) }.getOrNull() ?: return dateKey
        return SimpleDateFormat("EEE, MMM d", Locale.US).format(parsed)
    }

    fun clearFeedbackMessage() {
        _feedbackMessage.value = null
    }

    // --- GUIDED WORKOUT TRAINER ---
    fun startWorkoutProgram(program: WorkoutProgram) {
        timerJob?.cancel()
        val firstExercise = program.exercises.firstOrNull() ?: return
        _activeSession.value = ActiveWorkoutSession(
            program = program,
            exerciseIndex = 0,
            restingPhase = false,
            secondsRemaining = firstExercise.workSeconds,
            running = true,
            totalElapsedSeconds = 0,
            completedExercises = 0,
            finished = false
        )
        startTicker()
    }

    fun toggleWorkoutTimer() {
        val current = _activeSession.value ?: return
        if (current.finished) return
        val nextRunning = !current.running
        _activeSession.value = current.copy(running = nextRunning)
        if (nextRunning) startTicker() else timerJob?.cancel()
    }

    fun skipToNextPhase() {
        val current = _activeSession.value ?: return
        if (current.finished) return
        advancePhase(current)
    }

    private fun startTicker() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val session = _activeSession.value ?: break
                if (!session.running || session.finished) break
                if (session.secondsRemaining > 1) {
                    _activeSession.value = session.copy(
                        secondsRemaining = session.secondsRemaining - 1,
                        totalElapsedSeconds = session.totalElapsedSeconds + 1
                    )
                } else {
                    advancePhase(
                        session.copy(totalElapsedSeconds = session.totalElapsedSeconds + 1)
                    )
                }
            }
        }
    }

    private fun advancePhase(session: ActiveWorkoutSession) {
        val exercises = session.program.exercises
        if (!session.restingPhase) {
            val completedNow = (session.completedExercises + 1).coerceAtMost(exercises.size)
            val currentEx = exercises.getOrNull(session.exerciseIndex)
            val isLast = session.exerciseIndex >= exercises.lastIndex
            if (isLast) {
                timerJob?.cancel()
                _activeSession.value = session.copy(
                    completedExercises = completedNow,
                    secondsRemaining = 0,
                    running = false,
                    finished = true
                )
            } else {
                _activeSession.value = session.copy(
                    restingPhase = true,
                    secondsRemaining = currentEx?.restSeconds ?: 20,
                    completedExercises = completedNow
                )
            }
        } else {
            val nextIdx = (session.exerciseIndex + 1).coerceAtMost(exercises.lastIndex)
            val nextEx = exercises[nextIdx]
            _activeSession.value = session.copy(
                exerciseIndex = nextIdx,
                restingPhase = false,
                secondsRemaining = nextEx.workSeconds
            )
        }
    }

    fun finishAndSaveActiveWorkout(notes: String? = null) {
        val session = _activeSession.value ?: return
        timerJob?.cancel()
        val elapsedMinutes = ((session.totalElapsedSeconds + 59) / 60).coerceAtLeast(1)
        val completedCount = session.completedExercises.coerceAtLeast(1)
        val ratio = completedCount.toFloat() / session.program.exercises.size.coerceAtLeast(1)
        val estBurn = (session.program.estimatedCalories * ratio).toLong().coerceAtLeast(25L)

        _activeSession.value = null
        viewModelScope.launch {
            val res = repository.addWorkoutLog(
                programId = session.program.id,
                programTitle = session.program.title,
                category = session.program.category,
                durationMinutes = elapsedMinutes.toLong(),
                caloriesBurned = estBurn,
                completedExercises = completedCount.toLong(),
                dateKey = _selectedDateKey.value,
                notes = notes
            )
            _feedbackMessage.value = if (res.isSuccess) {
                "Workout saved: ${session.program.title}"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Could not save workout"
            }
        }
    }

    fun cancelActiveWorkout() {
        timerJob?.cancel()
        _activeSession.value = null
    }

    // --- WORKOUT TRACKER CRUD ---
    fun logCustomWorkout(
        title: String,
        category: WorkoutCategory,
        durationMinutes: Long,
        caloriesBurned: Long,
        exercisesCount: Long,
        notes: String?
    ) {
        viewModelScope.launch {
            val res = repository.addWorkoutLog(
                programId = "custom_${category.name.lowercase(Locale.US)}",
                programTitle = title,
                category = category,
                durationMinutes = durationMinutes,
                caloriesBurned = caloriesBurned,
                completedExercises = exercisesCount,
                dateKey = _selectedDateKey.value,
                notes = notes
            )
            _feedbackMessage.value = if (res.isSuccess) {
                "Logged $title"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Failed to log workout"
            }
        }
    }

    fun deleteWorkoutLog(logId: String) {
        viewModelScope.launch {
            val res = repository.deleteWorkoutLog(logId)
            if (res.isFailure) {
                _feedbackMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Delete failed"
            }
        }
    }

    // --- NUTRITION TRACKER CRUD ---
    fun logMeal(
        name: String,
        mealType: MealType,
        calories: Long,
        proteinG: Long,
        carbsG: Long,
        fatG: Long
    ) {
        viewModelScope.launch {
            val res = repository.addMealLog(
                name = name,
                mealType = mealType,
                calories = calories,
                proteinG = proteinG,
                carbsG = carbsG,
                fatG = fatG,
                dateKey = _selectedDateKey.value
            )
            _feedbackMessage.value = if (res.isSuccess) {
                "Added $name"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Failed to add meal"
            }
        }
    }

    fun logPlannedMeal(meal: PlannedMeal) {
        logMeal(
            name = meal.title,
            mealType = meal.mealType,
            calories = meal.calories.toLong(),
            proteinG = meal.proteinG.toLong(),
            carbsG = meal.carbsG.toLong(),
            fatG = meal.fatG.toLong()
        )
    }

    fun logQuickPreset(preset: QuickFoodPreset) {
        logMeal(
            name = preset.name,
            mealType = preset.mealType,
            calories = preset.calories.toLong(),
            proteinG = preset.proteinG.toLong(),
            carbsG = preset.carbsG.toLong(),
            fatG = preset.fatG.toLong()
        )
    }

    fun deleteMealLog(mealId: String) {
        viewModelScope.launch {
            val res = repository.deleteMealLog(mealId)
            if (res.isFailure) {
                _feedbackMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Delete failed"
            }
        }
    }

    // --- WATER INTAKE TRACKER CRUD ---
    fun addWater(amountMl: Long) {
        viewModelScope.launch {
            val res = repository.addWaterLog(amountMl = amountMl, dateKey = _selectedDateKey.value)
            _feedbackMessage.value = if (res.isSuccess) {
                "+$amountMl ml logged"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Failed to log water"
            }
        }
    }

    fun deleteWaterLog(entryId: String) {
        viewModelScope.launch {
            val res = repository.deleteWaterLog(entryId)
            if (res.isFailure) {
                _feedbackMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Delete failed"
            }
        }
    }

    // --- DIET PLAN & PROFILE ---
    fun activateDietPersona(persona: DietPersona) {
        val current = (profileState.value as? UiState.Success)?.data ?: return
        val existing = current.createdAt != null
        val gender = Gender.fromRaw(current.gender)
        val activity = ActivityLevel.fromRaw(current.activityLevel)
        val targets = FitnessCatalog.calculateTargets(
            weightKg = current.weightKg,
            heightCm = current.heightCm,
            age = current.age,
            gender = gender,
            activityLevel = activity,
            persona = persona
        )
        val updated = current.copy(
            dietPersonaId = persona.id,
            fitnessGoal = persona.recommendedGoal.name,
            dailyCalorieGoal = targets.calories,
            dailyProteinGoalG = targets.proteinG,
            dailyCarbsGoalG = targets.carbsG,
            dailyFatGoalG = targets.fatG,
            dailyWaterGoalMl = targets.waterMl
        )
        viewModelScope.launch {
            val res = repository.saveProfile(updated, isExisting = existing)
            _feedbackMessage.value = if (res.isSuccess) {
                "Activated ${persona.name} (${targets.calories} kcal/day)"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Failed to update diet plan"
            }
        }
    }

    fun updateProfileAndRecalculate(
        displayName: String,
        weightKg: Double,
        heightCm: Double,
        age: Long,
        gender: Gender,
        activityLevel: ActivityLevel,
        fitnessGoal: FitnessGoal,
        waterGoalMl: Long
    ) {
        val current = (profileState.value as? UiState.Success)?.data ?: return
        val existing = current.createdAt != null
        val persona = FitnessCatalog.getPersonaById(current.dietPersonaId)
        val targets = FitnessCatalog.calculateTargets(
            weightKg = weightKg,
            heightCm = heightCm,
            age = age,
            gender = gender,
            activityLevel = activityLevel,
            persona = persona.copy(calorieOffset = fitnessGoal.calorieDelta)
        )
        val updated = current.copy(
            displayName = displayName,
            weightKg = weightKg,
            heightCm = heightCm,
            age = age,
            gender = gender.name,
            activityLevel = activityLevel.name,
            fitnessGoal = fitnessGoal.name,
            dailyCalorieGoal = targets.calories,
            dailyProteinGoalG = targets.proteinG,
            dailyCarbsGoalG = targets.carbsG,
            dailyFatGoalG = targets.fatG,
            dailyWaterGoalMl = waterGoalMl
        )
        viewModelScope.launch {
            val res = repository.saveProfile(updated, isExisting = existing)
            _feedbackMessage.value = if (res.isSuccess) {
                "Profile & daily targets updated"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Failed to save profile"
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    private companion object {
        const val TAG = "FormaVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
