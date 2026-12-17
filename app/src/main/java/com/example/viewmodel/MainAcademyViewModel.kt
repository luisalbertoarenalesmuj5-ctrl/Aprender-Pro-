package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AcademiesCatalog
import com.example.data.AprendeRepository
import com.example.data.CertificateRecord
import com.example.data.DailyChallengeRecord
import com.example.data.LessonProgress
import com.example.data.StudioProject
import com.example.data.UserProfile
import com.example.audio.InstrumentSoundEngine
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface DataUiState<out T> {
    data object Loading : DataUiState<Nothing>
    data class Success<T>(val data: T) : DataUiState<T>
    data class Error(val message: String) : DataUiState<Nothing>
}

class MainAcademyViewModel(
    private val repository: AprendeRepository,
    private val currentUserId: String,
    initialDisplayName: String?,
    initialEmail: String?
) : ViewModel() {

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage = _toastMessage.asSharedFlow()

    private val _selectedInstrumentId = MutableStateFlow("piano")
    val selectedInstrumentId: StateFlow<String> = _selectedInstrumentId.asStateFlow()

    val profileState: StateFlow<DataUiState<UserProfile?>> = repository.observeProfile(currentUserId)
        .map<UserProfile?, DataUiState<UserProfile?>> { profile ->
            if (profile != null) {
                InstrumentSoundEngine.soundEnabled = profile.soundEffectsEnabled
            }
            DataUiState.Success(profile)
        }
        .catch { error -> emit(mapFlowError(error, "No se pudo cargar tu perfil")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataUiState.Loading)

    val progressState: StateFlow<DataUiState<List<LessonProgress>>> = repository.observeLessonProgress(currentUserId)
        .map<List<LessonProgress>, DataUiState<List<LessonProgress>>> { DataUiState.Success(it) }
        .catch { error -> emit(mapFlowError(error, "No se pudo cargar tu progreso")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataUiState.Loading)

    val certificatesState: StateFlow<DataUiState<List<CertificateRecord>>> = repository.observeCertificates(currentUserId)
        .map<List<CertificateRecord>, DataUiState<List<CertificateRecord>>> { DataUiState.Success(it) }
        .catch { error -> emit(mapFlowError(error, "No se pudieron cargar tus certificados")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataUiState.Loading)

    val studioProjectsState: StateFlow<DataUiState<List<StudioProject>>> = repository.observeStudioProjects(currentUserId)
        .map<List<StudioProject>, DataUiState<List<StudioProject>>> { DataUiState.Success(it) }
        .catch { error -> emit(mapFlowError(error, "No se pudieron cargar tus proyectos")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataUiState.Loading)

    val challengesState: StateFlow<DataUiState<List<DailyChallengeRecord>>> = repository.observeDailyChallenges(currentUserId)
        .map<List<DailyChallengeRecord>, DataUiState<List<DailyChallengeRecord>>> { DataUiState.Success(it) }
        .catch { error -> emit(mapFlowError(error, "No se pudieron cargar los retos diarios")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataUiState.Loading)

    init {
        viewModelScope.launch {
            val res = repository.ensureProfileInitialized(initialDisplayName, initialEmail)
            res.onFailure { e ->
                Log.w("MainAcademyVM", "Profile init failed", e)
            }
        }
    }

    private fun <T> mapFlowError(error: Throwable, fallback: String): DataUiState<T> {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w("MainAcademyVM", fallback, rootError)
        return DataUiState.Error(rootError.localizedMessage ?: fallback)
    }

    fun selectInstrument(id: String) {
        _selectedInstrumentId.value = id
    }

    fun completeLesson(
        courseId: String,
        lessonId: String,
        title: String,
        category: String,
        score: Long,
        xpEarned: Long,
        minutesPracticed: Long = 8L
    ) {
        viewModelScope.launch {
            repository.completeLesson(courseId, lessonId, title, category, score, xpEarned, minutesPracticed)
                .onSuccess {
                    _toastMessage.tryEmit("¡Lección completada! +$xpEarned XP")
                }
                .onFailure { e ->
                    _toastMessage.tryEmit(e.localizedMessage ?: "Error al guardar avance")
                }
        }
    }

    fun completeCourseAndIssueCertificate(
        courseId: String,
        score: Long,
        recipientName: String
    ) {
        val course = AcademiesCatalog.allCourses.firstOrNull { it.id == courseId } ?: return
        viewModelScope.launch {
            val lastLesson = course.lessons.lastOrNull()
            if (lastLesson != null) {
                repository.completeLesson(
                    courseId = course.id,
                    lessonId = lastLesson.id,
                    title = course.title,
                    category = course.academyName,
                    score = score,
                    xpEarned = course.xpReward.toLong(),
                    minutesPracticed = 15L
                )
            }
            if (score >= 70L) {
                repository.issueCertificate(
                    courseId = course.id,
                    courseTitle = course.title,
                    academyName = course.academyName,
                    recipientName = recipientName,
                    level = course.level.label,
                    score = score
                ).onSuccess {
                    _toastMessage.tryEmit("¡Evaluación aprobada ($score%)! Certificado emitido.")
                }.onFailure { e ->
                    _toastMessage.tryEmit(e.localizedMessage ?: "No se pudo emitir el certificado")
                }
            } else {
                _toastMessage.tryEmit("Puntaje: $score%. Necesitas al menos 70% para obtener el certificado.")
            }
        }
    }

    fun toggleFavorite(courseId: String, itemId: String, title: String, category: String) {
        viewModelScope.launch {
            repository.toggleFavorite(courseId, itemId, title, category)
                .onFailure { e -> _toastMessage.tryEmit(e.localizedMessage ?: "Error al actualizar favorito") }
        }
    }

    fun completeDailyChallenge(challengeId: String, title: String, xpReward: Long) {
        viewModelScope.launch {
            repository.completeDailyChallenge(challengeId, title, xpReward)
                .onSuccess { _toastMessage.tryEmit("¡Reto completado! +$xpReward XP") }
                .onFailure { e -> _toastMessage.tryEmit(e.localizedMessage ?: "Error al guardar reto") }
        }
    }

    fun saveStudioProject(
        projectId: String?,
        title: String,
        bpm: Long,
        keySignature: String,
        instrumentPreset: String,
        patternJson: String,
        hasVocalRecording: Boolean,
        vocalFileName: String?,
        durationSeconds: Long
    ) {
        viewModelScope.launch {
            repository.saveStudioProject(
                projectId, title, bpm, keySignature, instrumentPreset,
                patternJson, hasVocalRecording, vocalFileName, durationSeconds
            ).onSuccess {
                _toastMessage.tryEmit("Proyecto '$title' guardado en la nube")
            }.onFailure { e ->
                _toastMessage.tryEmit(e.localizedMessage ?: "Error al guardar proyecto")
            }
        }
    }

    fun deleteStudioProject(projectId: String) {
        viewModelScope.launch {
            repository.deleteStudioProject(projectId)
                .onSuccess { _toastMessage.tryEmit("Proyecto eliminado") }
                .onFailure { e -> _toastMessage.tryEmit(e.localizedMessage ?: "Error al eliminar proyecto") }
        }
    }

    fun updateProfilePreferences(
        displayName: String? = null,
        skillLevel: String? = null,
        planTier: String? = null,
        dailyGoalMinutes: Long? = null,
        darkTheme: Boolean? = null,
        soundEffectsEnabled: Boolean? = null,
        voiceTutorEnabled: Boolean? = null
    ) {
        viewModelScope.launch {
            repository.updateProfilePreferences(
                displayName, skillLevel, planTier, dailyGoalMinutes,
                darkTheme, soundEffectsEnabled, voiceTutorEnabled
            ).onSuccess {
                if (planTier != null) {
                    _toastMessage.tryEmit("Plan actualizado a $planTier")
                }
            }.onFailure { e ->
                _toastMessage.tryEmit(e.localizedMessage ?: "Error al actualizar preferencias")
            }
        }
    }
}
