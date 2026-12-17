package com.example.data

import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AprendeRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Debes iniciar sesión con Google para sincronizar tu progreso.")

    private fun sanitizeId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120).ifBlank { "item" }

    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    handleFlowError(error, OperationType.GET, path, userId)
                }
        )
    }

    fun observeLessonProgress(userId: String): Flow<List<LessonProgress>> = flow {
        val path = "users/$userId/lesson_progress"
        emitAll(
            db.collection("users").document(userId).collection("lesson_progress")
                .snapshots()
                .map { snap ->
                    snap.toObjects(LessonProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, userId)
                }
        )
    }

    fun observeCertificates(userId: String): Flow<List<CertificateRecord>> = flow {
        val path = "users/$userId/certificates"
        emitAll(
            db.collection("users").document(userId).collection("certificates")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CertificateRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, userId)
                }
        )
    }

    fun observeStudioProjects(userId: String): Flow<List<StudioProject>> = flow {
        val path = "users/$userId/studio_projects"
        emitAll(
            db.collection("users").document(userId).collection("studio_projects")
                .snapshots()
                .map { snap ->
                    snap.toObjects(StudioProject::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, userId)
                }
        )
    }

    fun observeDailyChallenges(userId: String): Flow<List<DailyChallengeRecord>> = flow {
        val path = "users/$userId/daily_challenges"
        emitAll(
            db.collection("users").document(userId).collection("daily_challenges")
                .snapshots()
                .map { snap ->
                    snap.toObjects(DailyChallengeRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, userId)
                }
        )
    }

    private suspend fun <T> kotlinx.coroutines.flow.FlowCollector<T>.handleFlowError(
        error: Throwable,
        op: OperationType,
        path: String,
        userId: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, op, path)
        }
        throw error
    }

    suspend fun ensureProfileInitialized(displayName: String?, email: String?): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sin sesión activa"))
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = displayName?.take(80)?.ifBlank { "Estudiante Pro" } ?: "Estudiante Pro"
                val payload = buildMap<String, Any> {
                    put("userId", uid)
                    put("displayName", safeName)
                    if (!email.isNullOrBlank()) put("email", email.take(120))
                    put("skillLevel", "Principiante")
                    put("planTier", "Gratis")
                    put("xp", 120L)
                    put("streakDays", 1L)
                    put("dailyGoalMinutes", 20L)
                    put("practiceMinutes", 0L)
                    put("completedLessonsCount", 0L)
                    put("darkTheme", true)
                    put("soundEffectsEnabled", true)
                    put("voiceTutorEnabled", false)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfilePreferences(
        displayName: String? = null,
        skillLevel: String? = null,
        planTier: String? = null,
        dailyGoalMinutes: Long? = null,
        darkTheme: Boolean? = null,
        soundEffectsEnabled: Boolean? = null,
        voiceTutorEnabled: Boolean? = null
    ): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val updates = buildMap<String, Any> {
                displayName?.trim()?.takeIf { it.isNotEmpty() }?.let { put("displayName", it.take(80)) }
                skillLevel?.takeIf { it in listOf("Principiante", "Intermedio", "Avanzado") }?.let { put("skillLevel", it) }
                planTier?.takeIf { it in listOf("Gratis", "Premium") }?.let { put("planTier", it) }
                dailyGoalMinutes?.let { put("dailyGoalMinutes", it.coerceIn(5L, 240L)) }
                darkTheme?.let { put("darkTheme", it) }
                soundEffectsEnabled?.let { put("soundEffectsEnabled", it) }
                voiceTutorEnabled?.let { put("voiceTutorEnabled", it) }
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun completeLesson(
        courseId: String,
        lessonId: String,
        title: String,
        category: String,
        score: Long,
        xpEarned: Long,
        minutesPracticed: Long = 5L
    ): Result<Unit> {
        val safeDocId = sanitizeId("${courseId}_${lessonId}")
        var path = "users/unknown/lesson_progress/$safeDocId"
        return try {
            val uid = requireUserId()
            path = "users/$uid/lesson_progress/$safeDocId"
            val docRef = db.collection("users").document(uid).collection("lesson_progress").document(safeDocId)
            val existing = docRef.get().await()
            val boundedScore = score.coerceIn(0L, 100L)
            val boundedXp = xpEarned.coerceIn(0L, 1000L)
            if (existing.exists()) {
                val wasCompleted = existing.getBoolean("completed") ?: false
                val prevScore = existing.getLong("score") ?: 0L
                docRef.update(
                    mapOf(
                        "score" to maxOf(prevScore, boundedScore),
                        "completed" to true,
                        "xpEarned" to boundedXp,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                if (!wasCompleted) {
                    db.collection("users").document(uid).update(
                        mapOf(
                            "xp" to FieldValue.increment(boundedXp),
                            "completedLessonsCount" to FieldValue.increment(1L),
                            "practiceMinutes" to FieldValue.increment(minutesPracticed.coerceIn(1L, 120L)),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "courseId" to courseId.take(80),
                    "lessonId" to lessonId.take(80),
                    "title" to title.take(120),
                    "category" to category.take(60),
                    "score" to boundedScore,
                    "completed" to true,
                    "favorite" to false,
                    "xpEarned" to boundedXp,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                db.collection("users").document(uid).update(
                    mapOf(
                        "xp" to FieldValue.increment(boundedXp),
                        "completedLessonsCount" to FieldValue.increment(1L),
                        "practiceMinutes" to FieldValue.increment(minutesPracticed.coerceIn(1L, 120L)),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleFavorite(
        courseId: String,
        itemId: String,
        title: String,
        category: String
    ): Result<Unit> {
        val safeDocId = sanitizeId("${courseId}_${itemId}")
        var path = "users/unknown/lesson_progress/$safeDocId"
        return try {
            val uid = requireUserId()
            path = "users/$uid/lesson_progress/$safeDocId"
            val docRef = db.collection("users").document(uid).collection("lesson_progress").document(safeDocId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                val currentFav = existing.getBoolean("favorite") ?: false
                docRef.update(
                    mapOf(
                        "favorite" to !currentFav,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "courseId" to courseId.take(80),
                    "lessonId" to itemId.take(80),
                    "title" to title.take(120),
                    "category" to category.take(60),
                    "score" to 0L,
                    "completed" to false,
                    "favorite" to true,
                    "xpEarned" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun issueCertificate(
        courseId: String,
        courseTitle: String,
        academyName: String,
        recipientName: String,
        level: String,
        score: Long
    ): Result<Unit> {
        val safeDocId = sanitizeId("cert_${courseId}")
        var path = "users/unknown/certificates/$safeDocId"
        return try {
            val uid = requireUserId()
            path = "users/$uid/certificates/$safeDocId"
            val docRef = db.collection("users").document(uid).collection("certificates").document(safeDocId)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val code = "AP-${uid.take(4).uppercase()}-${courseId.take(4).uppercase()}-${(1000..9999).random()}"
                val validLevel = if (level in listOf("Principiante", "Intermedio", "Avanzado")) level else "Principiante"
                val payload = mapOf(
                    "userId" to uid,
                    "courseId" to courseId.take(80),
                    "courseTitle" to courseTitle.take(120),
                    "academyName" to academyName.take(80),
                    "recipientName" to recipientName.take(80).ifBlank { "Estudiante Pro" },
                    "level" to validLevel,
                    "score" to score.coerceIn(0L, 100L),
                    "verificationCode" to code,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveStudioProject(
        projectId: String?,
        title: String,
        bpm: Long,
        keySignature: String,
        instrumentPreset: String,
        patternJson: String,
        hasVocalRecording: Boolean,
        vocalFileName: String?,
        durationSeconds: Long
    ): Result<String> {
        var path = "users/unknown/studio_projects"
        return try {
            val uid = requireUserId()
            val colRef = db.collection("users").document(uid).collection("studio_projects")
            val docRef = if (projectId.isNullOrBlank()) colRef.document() else colRef.document(sanitizeId(projectId))
            path = docRef.path
            val existing = if (!projectId.isNullOrBlank()) docRef.get().await() else null
            val safeTitle = title.trim().ifBlank { "Proyecto Musical" }.take(100)
            val safeBpm = bpm.coerceIn(40L, 220L)
            val safeDuration = durationSeconds.coerceIn(0L, 3600L)

            if (existing != null && existing.exists()) {
                val updates = buildMap<String, Any> {
                    put("title", safeTitle)
                    put("bpm", safeBpm)
                    put("keySignature", keySignature.take(20))
                    put("instrumentPreset", instrumentPreset.take(40))
                    put("patternJson", patternJson.take(8000))
                    put("hasVocalRecording", hasVocalRecording)
                    if (!vocalFileName.isNullOrBlank()) put("vocalFileName", vocalFileName.take(120))
                    put("durationSeconds", safeDuration)
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.update(updates).await()
            } else {
                val payload = buildMap<String, Any> {
                    put("userId", uid)
                    put("title", safeTitle)
                    put("bpm", safeBpm)
                    put("keySignature", keySignature.take(20))
                    put("instrumentPreset", instrumentPreset.take(40))
                    put("patternJson", patternJson.take(8000))
                    put("hasVocalRecording", hasVocalRecording)
                    if (!vocalFileName.isNullOrBlank()) put("vocalFileName", vocalFileName.take(120))
                    put("durationSeconds", safeDuration)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.set(payload).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteStudioProject(projectId: String): Result<Unit> {
        val safeId = sanitizeId(projectId)
        var path = "users/unknown/studio_projects/$safeId"
        return try {
            val uid = requireUserId()
            path = "users/$uid/studio_projects/$safeId"
            db.collection("users").document(uid).collection("studio_projects").document(safeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun completeDailyChallenge(challengeId: String, title: String, xpReward: Long): Result<Unit> {
        val dateKey = todayKey()
        val safeDocId = sanitizeId("${dateKey}_${challengeId}")
        var path = "users/unknown/daily_challenges/$safeDocId"
        return try {
            val uid = requireUserId()
            path = "users/$uid/daily_challenges/$safeDocId"
            val docRef = db.collection("users").document(uid).collection("daily_challenges").document(safeDocId)
            val existing = docRef.get().await()
            val boundedXp = xpReward.coerceIn(0L, 500L)
            if (existing.exists()) {
                val alreadyDone = existing.getBoolean("completed") ?: false
                if (!alreadyDone) {
                    docRef.update(
                        mapOf(
                            "completed" to true,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                    db.collection("users").document(uid).update(
                        mapOf(
                            "xp" to FieldValue.increment(boundedXp),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "challengeId" to challengeId.take(60),
                    "title" to title.take(120),
                    "xpReward" to boundedXp,
                    "completed" to true,
                    "dateKey" to dateKey,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                db.collection("users").document(uid).update(
                    mapOf(
                        "xp" to FieldValue.increment(boundedXp),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
