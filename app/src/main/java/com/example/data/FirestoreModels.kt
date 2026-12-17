package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Estudiante",
    val email: String? = null,
    val skillLevel: String = "Principiante",
    val planTier: String = "Gratis",
    val xp: Long = 0L,
    val streakDays: Long = 1L,
    val dailyGoalMinutes: Long = 20L,
    val practiceMinutes: Long = 0L,
    val completedLessonsCount: Long = 0L,
    val darkTheme: Boolean = true,
    val soundEffectsEnabled: Boolean = true,
    val voiceTutorEnabled: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LessonProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val courseId: String = "",
    val lessonId: String = "",
    val title: String = "",
    val category: String = "",
    val score: Long = 0L,
    val completed: Boolean = false,
    val favorite: Boolean = false,
    val xpEarned: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CertificateRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val courseId: String = "",
    val courseTitle: String = "",
    val academyName: String = "",
    val recipientName: String = "",
    val level: String = "Principiante",
    val score: Long = 100L,
    val verificationCode: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudioProject(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val bpm: Long = 110L,
    val keySignature: String = "Do Mayor (C)",
    val instrumentPreset: String = "Piano de Cola",
    val patternJson: String = "",
    val hasVocalRecording: Boolean = false,
    val vocalFileName: String? = null,
    val durationSeconds: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DailyChallengeRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val challengeId: String = "",
    val title: String = "",
    val xpReward: Long = 50L,
    val completed: Boolean = false,
    val dateKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
