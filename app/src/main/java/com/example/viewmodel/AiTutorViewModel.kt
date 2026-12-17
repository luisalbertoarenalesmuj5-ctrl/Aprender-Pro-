package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false
)

data class GeneratedExercise(
    val title: String,
    val subject: String,
    val difficulty: String,
    val steps: List<String>,
    val challengeQuestion: String,
    val answerHint: String
)

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Streaming(val partialText: String) : AiUiState
    data class Success(val lastReply: String) : AiUiState
    data class Error(val message: String) : AiUiState
}

class AiTutorViewModel : ViewModel() {

    private companion object {
        const val TAG = "AiTutorVM"
        const val PRIMARY_TIMEOUT_MS = 25_000L
        const val FALLBACK_TIMEOUT_MS = 35_000L

        val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
        val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
        val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
            "unavailable", "overloaded", "high demand",
            "resource exhausted", "resource_exhausted",
            "quota", "rate limit", "too many requests", "deadline exceeded"
        )
    }

    private val systemPrompt = content {
        text(
            """
            Eres el Profesor IA oficial de Aprende Pro+, una academia educativa integral.
            Responde siempre en español claro, cálido, estructurado y motivador.
            Dominas:
            1. Música e instrumentos (Piano, Guitarra acústica/eléctrica, Bajo, Batería, Violín, Saxofón, Flauta, Trompeta, Acordeón, Teclado, Ukelele, Arpa, Órgano, Percusión).
            2. Música Cristiana (Coros de Dios, coros pentecostales, alabanzas, adoración, himnos, acordes e instrumentación para iglesias y cultos).
            3. Técnica vocal, respiración, afinación y canto profesional/cristiano.
            4. Academias generales: Matemáticas, Inglés y otros idiomas, Informática, Programación, IA, Diseño gráfico, Edición de video, Fotografía, Tecnología, Ciencias, Historia, Emprendimiento, Educación financiera y Escritura.
            Cuando enseñes, usa pasos numerados cortos, ejemplos prácticos, y sugiere cursos o prácticas concretas de la plataforma. Si detectas un error del estudiante, corrígelo con amabilidad y explica el porqué.
            """.trimIndent()
        )
    }

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = systemPrompt
        )

    private val primaryChatModel by lazy {
        createChatModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackChatModel by lazy {
        createChatModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val exerciseSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string("Título corto del ejercicio"),
            "subject" to Schema.string("Área o instrumento"),
            "difficulty" to Schema.string("Principiante, Intermedio o Avanzado"),
            "steps" to Schema.array(Schema.string(), "Pasos numerados de práctica"),
            "challengeQuestion" to Schema.string("Pregunta o reto de verificación"),
            "answerHint" to Schema.string("Pista o solución explicada")
        )
    )

    private fun createExerciseModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = exerciseSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = systemPrompt
        )

    private val primaryExerciseModel by lazy {
        createExerciseModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackExerciseModel by lazy {
        createExerciseModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val chatHistory = mutableListOf<Content>()

    private val _messages = MutableStateFlow(
        listOf(
            ChatMessage(
                id = "welcome",
                isUser = false,
                text = "¡Hola! Soy tu Profesor IA de Aprende Pro+. Puedo explicarte cualquier lección, crear ejercicios personalizados, ayudarte a practicar instrumentos o coros cristianos, corregir dudas de matemáticas o programación y responder por texto o voz. ¿Qué aprendemos hoy?"
            )
        )
    )
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _uiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val uiState: StateFlow<AiUiState> = _uiState.asStateFlow()

    private val _generatedExercise = MutableStateFlow<GeneratedExercise?>(null)
    val generatedExercise: StateFlow<GeneratedExercise?> = _generatedExercise.asStateFlow()

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary AI model timed out; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary AI model hit transient error; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    fun sendMessage(userPrompt: String, studentLevel: String = "Principiante") {
        val trimmed = userPrompt.trim()
        if (trimmed.isEmpty()) return

        val userMsgId = "u_${System.currentTimeMillis()}"
        val aiMsgId = "a_${System.currentTimeMillis() + 1}"
        _messages.value = _messages.value + ChatMessage(userMsgId, true, trimmed)
        _uiState.value = AiUiState.Loading

        viewModelScope.launch {
            try {
                val enrichedPrompt = "[Nivel del estudiante: $studentLevel] $trimmed"
                val replyText = runWithFallback(primaryChatModel, fallbackChatModel) { model ->
                    val chat = model.startChat(history = chatHistory.toList())
                    val buffer = StringBuilder()
                    var insertedStreamBubble = false
                    chat.sendMessageStream(enrichedPrompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                            val current = buffer.toString()
                            _uiState.value = AiUiState.Streaming(current)
                            if (!insertedStreamBubble) {
                                insertedStreamBubble = true
                                _messages.value = _messages.value + ChatMessage(aiMsgId, false, current, isStreaming = true)
                            } else {
                                _messages.value = _messages.value.map {
                                    if (it.id == aiMsgId) it.copy(text = current, isStreaming = true) else it
                                }
                            }
                        }
                    }
                    buffer.toString()
                }

                if (replyText.isNotBlank()) {
                    chatHistory.add(content("user") { text(enrichedPrompt) })
                    chatHistory.add(content("model") { text(replyText) })
                    _messages.value = _messages.value.map {
                        if (it.id == aiMsgId) it.copy(text = replyText, isStreaming = false) else it
                    }
                    _uiState.value = AiUiState.Success(replyText)
                } else {
                    _uiState.value = AiUiState.Error("El Profesor IA no devolvió respuesta. Intenta nuevamente.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI chat timed out", e)
                _uiState.value = AiUiState.Error("Tiempo de espera agotado al consultar a Gemini. Intenta nuevamente.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI chat failed", e)
                _uiState.value = AiUiState.Error(e.localizedMessage ?: "Error al comunicarse con el Profesor IA.")
            }
        }
    }

    fun generateCustomExercise(topic: String, level: String) {
        _uiState.value = AiUiState.Loading
        viewModelScope.launch {
            try {
                val prompt = "Crea un ejercicio práctico paso a paso sobre '$topic' adaptado al nivel '$level'."
                val jsonString = runWithFallback(primaryExerciseModel, fallbackExerciseModel) { model ->
                    val buffer = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        buffer.append(chunk.text.orEmpty())
                    }
                    buffer.toString()
                }
                if (jsonString.isBlank()) {
                    _uiState.value = AiUiState.Error("El modelo devolvió un ejercicio vacío.")
                    return@launch
                }
                val json = JSONObject(jsonString)
                val stepsArr = json.getJSONArray("steps")
                val steps = (0 until stepsArr.length()).map { stepsArr.getString(it) }
                val exercise = GeneratedExercise(
                    title = json.getString("title"),
                    subject = json.optString("subject", topic),
                    difficulty = json.optString("difficulty", level),
                    steps = steps,
                    challengeQuestion = json.getString("challengeQuestion"),
                    answerHint = json.getString("answerHint")
                )
                _generatedExercise.value = exercise
                _uiState.value = AiUiState.Success("Ejercicio creado: ${exercise.title}")
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Exercise generation timed out", e)
                _uiState.value = AiUiState.Error("Tiempo agotado generando el ejercicio.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Exercise generation failed", e)
                _uiState.value = AiUiState.Error(e.localizedMessage ?: "No se pudo generar el ejercicio.")
            }
        }
    }

    fun clearExercise() {
        _generatedExercise.value = null
    }
}
