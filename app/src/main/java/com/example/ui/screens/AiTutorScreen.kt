package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.GlassCard
import com.example.ui.theme.CardSurfaceHigh
import com.example.ui.theme.CoralError
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.WorshipGold
import com.example.viewmodel.AiTutorViewModel
import com.example.viewmodel.AiUiState
import java.util.Locale

@Composable
fun AiTutorScreen(
    aiViewModel: AiTutorViewModel,
    studentLevel: String,
    autoSpeakReplies: Boolean,
    initialPrompt: String?,
    onClearInitialPrompt: () -> Unit
) {
    val context = LocalContext.current
    val messages by aiViewModel.messages.collectAsStateWithLifecycle()
    val uiState by aiViewModel.uiState.collectAsStateWithLifecycle()
    val exercise by aiViewModel.generatedExercise.collectAsStateWithLifecycle()

    var inputText by remember { mutableStateOf("") }
    var voiceNotice by remember { mutableStateOf<String?>(null) }

    // TextToSpeech for AI voice replies
    var ttsReady by remember { mutableStateOf(false) }
    val tts = remember(context) {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                instance?.language = Locale("es", "ES")
                ttsReady = true
            }
        }
        instance
    }

    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    LaunchedEffect(initialPrompt) {
        if (!initialPrompt.isNullOrBlank()) {
            aiViewModel.sendMessage(initialPrompt, studentLevel)
            onClearInitialPrompt()
        }
    }

    LaunchedEffect(uiState) {
        if (autoSpeakReplies && ttsReady && uiState is AiUiState.Success) {
            val reply = (uiState as AiUiState.Success).lastReply
            if (reply.isNotBlank()) {
                tts.speak(reply.take(600), TextToSpeech.QUEUE_FLUSH, null, "ai_reply")
            }
        }
    }

    // Speech-to-Text Launcher
    val speechLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                inputText = spoken
                aiViewModel.sendMessage(spoken, studentLevel)
                inputText = ""
            }
        }
    }

    val quickPrompts = listOf(
        "Explícame acordes de adoración en piano",
        "¿Cómo mejorar mi afinación al cantar?",
        "Crea rutina de guitarra acústica 15 min",
        "Explícame funciones en Python desde cero",
        "Recomiéndame cursos según mi nivel"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
                .clip(RoundedCornerShape(18.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_ai_tutor),
                contentDescription = "Profesor IA Aprende Pro+",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.horizontalGradient(listOf(ObsidianBlack.copy(alpha = 0.92f), Color.Transparent)))
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(Modifier.weight(1f)) {
                    Text("PROFESOR IA • TEXTO Y VOZ", style = MaterialTheme.typography.labelMedium, color = NeonCyan)
                    Text("Mentor Inteligente 24/7", style = MaterialTheme.typography.titleLarge, color = Color.White)
                }
                OutlinedButton(
                    onClick = { aiViewModel.generateCustomExercise("Música o Habilidad General", studentLevel) },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, null, Modifier.size(16.dp), tint = WorshipGold)
                    Spacer(Modifier.width(4.dp))
                    Text("Crear Reto", color = WorshipGold)
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(quickPrompts) { qp ->
                AssistChip(
                    onClick = { aiViewModel.sendMessage(qp, studentLevel) },
                    label = { Text(qp) }
                )
            }
        }

        if (exercise != null) {
            val ex = exercise!!
            Spacer(Modifier.height(8.dp))
            GlassCard(
                accentBrush = Brush.linearGradient(listOf(WorshipGold, RoyalViolet)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Ejercicio Personalizado: ${ex.title}", style = MaterialTheme.typography.titleMedium, color = WorshipGold)
                        OutlinedButton(onClick = { aiViewModel.clearExercise() }) { Text("Cerrar") }
                    }
                    ex.steps.forEach { s -> Text(s, style = MaterialTheme.typography.bodyMedium) }
                    Text("Reto: ${ex.challengeQuestion}", style = MaterialTheme.typography.labelLarge, color = NeonCyan)
                    Text("Guía: ${ex.answerHint}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        if (uiState is AiUiState.Error) {
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CoralError.copy(alpha = 0.18f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = (uiState as AiUiState.Error).message,
                    color = CoralError,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        if (voiceNotice != null) {
            Text(voiceNotice!!, color = CoralError, style = MaterialTheme.typography.labelMedium)
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                val bg = if (msg.isUser) ElectricBlue.copy(alpha = 0.24f) else CardSurfaceHigh
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = bg,
                        modifier = Modifier.fillMaxWidth(0.92f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (msg.isUser) "Tú" else "Profesor IA",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (msg.isUser) NeonCyan else RoyalViolet,
                                    fontWeight = FontWeight.Bold
                                )
                                if (!msg.isUser && !msg.isStreaming && ttsReady) {
                                    IconButton(
                                        onClick = {
                                            tts.speak(msg.text.take(800), TextToSpeech.QUEUE_FLUSH, null, msg.id)
                                        }
                                    ) {
                                        Icon(Icons.Default.VolumeUp, "Escuchar respuesta", tint = NeonCyan, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            Text(msg.text, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
            if (uiState is AiUiState.Loading) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(Modifier.size(20.dp), color = NeonCyan, strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("El Profesor IA está preparando tu respuesta...", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        // Input Bar (Text + Voice)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = {
                    voiceNotice = null
                    try {
                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-ES")
                            putExtra(RecognizerIntent.EXTRA_PROMPT, "Habla con tu Profesor IA")
                        }
                        speechLauncher.launch(intent)
                    } catch (_: Exception) {
                        voiceNotice = "Reconocimiento de voz no disponible en este dispositivo; escribe tu pregunta."
                    }
                },
                modifier = Modifier.testTag("ai_voice_input_button")
            ) {
                Icon(Icons.Default.Mic, contentDescription = "Hablar con Profesor IA", tint = NeonCyan)
            }
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("Pregunta lo que quieras aprender...") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_chat_input")
            )
            Button(
                onClick = {
                    val text = inputText
                    inputText = ""
                    aiViewModel.sendMessage(text, studentLevel)
                },
                enabled = inputText.isNotBlank() && uiState !is AiUiState.Loading,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RoyalViolet),
                modifier = Modifier.testTag("ai_send_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Enviar")
            }
        }
    }
}
