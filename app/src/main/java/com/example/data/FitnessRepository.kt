package com.example.data

import android.content.Context
import com.example.R
import com.example.model.MealLog
import com.example.model.MealType
import com.example.model.UserProfile
import com.example.model.WaterLog
import com.example.model.WorkoutCategory
import com.example.model.WorkoutLog
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FitnessRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun userDocRef(uid: String) = db.collection("users").document(uid)

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid"
        emitAll(
            userDocRef(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeWorkoutLogs(userId: String): Flow<List<WorkoutLog>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid/workoutLogs"
        emitAll(
            userDocRef(uid).collection("workoutLogs")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        WorkoutLog::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeMealLogs(userId: String, dateKey: String): Flow<List<MealLog>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid/nutritionLogs"
        emitAll(
            userDocRef(uid).collection("nutritionLogs")
                .whereEqualTo("dateKey", dateKey)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        MealLog::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeWaterLogs(userId: String, dateKey: String): Flow<List<WaterLog>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid/waterLogs"
        emitAll(
            userDocRef(uid).collection("waterLogs")
                .whereEqualTo("dateKey", dateKey)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        WaterLog::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveProfile(profile: UserProfile, isExisting: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = userDocRef(uid)
            docPath = ref.path
            val safeName = profile.displayName.trim().ifBlank { "Athlete" }.take(60)
            val safeWeight = profile.weightKg.coerceIn(25.0, 300.0)
            val safeHeight = profile.heightCm.coerceIn(100.0, 250.0)
            val safeAge = profile.age.coerceIn(13L, 110L)
            val safeCal = profile.dailyCalorieGoal.coerceIn(1000L, 8000L)
            val safeProtein = profile.dailyProteinGoalG.coerceIn(30L, 500L)
            val safeCarbs = profile.dailyCarbsGoalG.coerceIn(20L, 900L)
            val safeFat = profile.dailyFatGoalG.coerceIn(15L, 300L)
            val safeWater = profile.dailyWaterGoalMl.coerceIn(500L, 10000L)

            if (isExisting) {
                ref.update(
                    mapOf(
                        "displayName" to safeName,
                        "weightKg" to safeWeight,
                        "heightCm" to safeHeight,
                        "age" to safeAge,
                        "gender" to profile.gender,
                        "activityLevel" to profile.activityLevel,
                        "fitnessGoal" to profile.fitnessGoal,
                        "dietPersonaId" to profile.dietPersonaId.take(64),
                        "dailyCalorieGoal" to safeCal,
                        "dailyProteinGoalG" to safeProtein,
                        "dailyCarbsGoalG" to safeCarbs,
                        "dailyFatGoalG" to safeFat,
                        "dailyWaterGoalMl" to safeWater,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "weightKg" to safeWeight,
                    "heightCm" to safeHeight,
                    "age" to safeAge,
                    "gender" to profile.gender,
                    "activityLevel" to profile.activityLevel,
                    "fitnessGoal" to profile.fitnessGoal,
                    "dietPersonaId" to profile.dietPersonaId.take(64),
                    "dailyCalorieGoal" to safeCal,
                    "dailyProteinGoalG" to safeProtein,
                    "dailyCarbsGoalG" to safeCarbs,
                    "dailyFatGoalG" to safeFat,
                    "dailyWaterGoalMl" to safeWater,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isExisting) OperationType.UPDATE else OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addWorkoutLog(
        programId: String,
        programTitle: String,
        category: WorkoutCategory,
        durationMinutes: Long,
        caloriesBurned: Long,
        completedExercises: Long,
        dateKey: String,
        notes: String?
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/workoutLogs"
        return try {
            val uid = requireUserId()
            val ref = userDocRef(uid).collection("workoutLogs").document()
            docPath = ref.path
            val cleanTitle = programTitle.trim().take(80)
            require(cleanTitle.isNotEmpty()) { "Workout title is required" }
            val cleanNotes = notes?.trim()?.take(200)?.takeIf { it.isNotEmpty() }

            val payload = buildMap<String, Any> {
                put("userId", uid)
                put("programId", programId.trim().ifBlank { "custom" }.take(64))
                put("programTitle", cleanTitle)
                put("category", category.name)
                put("durationMinutes", durationMinutes.coerceIn(1L, 300L))
                put("caloriesBurned", caloriesBurned.coerceIn(0L, 3000L))
                put("completedExercises", completedExercises.coerceIn(1L, 50L))
                put("dateKey", dateKey)
                if (cleanNotes != null) put("notes", cleanNotes)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }

            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteWorkoutLog(logId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/workoutLogs/$logId"
        return try {
            val uid = requireUserId()
            require(logId.isNotBlank()) { "Workout log ID required" }
            val ref = userDocRef(uid).collection("workoutLogs").document(logId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addMealLog(
        name: String,
        mealType: MealType,
        calories: Long,
        proteinG: Long,
        carbsG: Long,
        fatG: Long,
        dateKey: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/nutritionLogs"
        return try {
            val uid = requireUserId()
            val ref = userDocRef(uid).collection("nutritionLogs").document()
            docPath = ref.path
            val cleanName = name.trim().take(80)
            require(cleanName.isNotEmpty()) { "Meal name is required" }

            val payload = mapOf(
                "userId" to uid,
                "name" to cleanName,
                "mealType" to mealType.name,
                "calories" to calories.coerceIn(0L, 5000L),
                "proteinG" to proteinG.coerceIn(0L, 400L),
                "carbsG" to carbsG.coerceIn(0L, 600L),
                "fatG" to fatG.coerceIn(0L, 300L),
                "dateKey" to dateKey,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteMealLog(mealId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/nutritionLogs/$mealId"
        return try {
            val uid = requireUserId()
            require(mealId.isNotBlank()) { "Meal ID required" }
            val ref = userDocRef(uid).collection("nutritionLogs").document(mealId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addWaterLog(amountMl: Long, dateKey: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/waterLogs"
        return try {
            val uid = requireUserId()
            val ref = userDocRef(uid).collection("waterLogs").document()
            docPath = ref.path
            val payload = mapOf(
                "userId" to uid,
                "amountMl" to amountMl.coerceIn(10L, 3000L),
                "dateKey" to dateKey,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteWaterLog(entryId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/waterLogs/$entryId"
        return try {
            val uid = requireUserId()
            require(entryId.isNotBlank()) { "Water entry ID required" }
            val ref = userDocRef(uid).collection("waterLogs").document(entryId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
