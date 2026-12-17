package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.audio.InstrumentSoundEngine
import com.example.audio.VocalPitchAndRecorderEngine
import com.example.data.AcademiesCatalog
import com.example.data.InstrumentTimbre
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.TierBadge
import com.example.ui.theme.CardSurfaceHigh
import com.example.ui.theme.CoralError
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RoyalViolet
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
fun SingingScreen(
    onOpenCourse: (String) -> Unit
) {
    val context = LocalContext.current
    val pitchEngine = remember(context) { VocalPitchAndRecorderEngine(context) }
    val pitchState by pitchEngine.pitchState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }

    val micLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
        if (granted) pitchEngine.startPitchDetection()
    }

    DisposableEffect(Unit) {
        onDispose { pitchEngine.release() }
    }

    // Breathing exercise state
    var breathingActive by remember { mutableStateOf(false) }
    var breathPhase by remember { mutableStateOf("Pulsa Iniciar para entrenar respiración diafragmática") }
    var breathTargetScale by remember { mutableStateOf(0.45f) }
    val animatedBreath by animateFloatAsState(
        targetValue = breathTargetScale,
        animationSpec = tween(durationMillis = 1200),
        label = "breathScale"
    )

    LaunchedEffect(breathingActive) {
        if (!breathingActive) {
            breathTargetScale = 0.45f
            breathPhase = "Pulsa Iniciar para entrenar respiración diafragmática"
            return@LaunchedEffect
        }
        while (breathingActive) {
            breathPhase = "INHALA profundo (4s) — expande el abdomen"
            breathTargetScale = 1.0f
            delay(4000)
            if (!breathingActive) break
            breathPhase = "SOSTÉN el aire suave (4s)"
            delay(4000)
            if (!breathingActive) break
            breathPhase = "EXHALA en 'S' constante (6s)"
            breathTargetScale = 0.4f
            delay(6000)
        }
    }

    val vocalScale = listOf("Do4" to 60, "Re4" to 62, "Mi4" to 64, "Fa4" to 65, "Sol4" to 67, "La4" to 69, "Si4" to 71, "Do5" to 72)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(155.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_vocal_studio),
                    contentDescription = "Estudio Vocal Aprende Pro+",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, ObsidianBlack.copy(alpha = 0.9f))))
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text("ENTRENAMIENTO VOCAL", style = MaterialTheme.typography.labelMedium, color = NeonCyan)
                    Text("Aprender a Cantar", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                }
            }
        }

        // Live Microphone Pitch & Tuning Evaluator
        item {
            GlassCard(
                accentBrush = Brush.linearGradient(listOf(RoyalViolet, NeonCyan)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Evaluador de Afinación en Vivo", style = MaterialTheme.typography.titleLarge)
                            Text(pitchState.statusMessage, style = MaterialTheme.typography.bodyMedium, color = NeonCyan)
                        }
                        Text(
                            text = pitchState.noteName,
                            style = MaterialTheme.typography.displayLarge,
                            color = if (abs(pitchState.centsOffset) <= 12 && pitchState.frequencyHz > 0) EmeraldSuccess else Color.White
                        )
                    }

                    // Pitch Gauge Bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(36.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val centerY = size.height / 2f
                            val centerX = size.width / 2f
                            drawLine(
                                color = Color(0xFF2B3154),
                                start = Offset(16f, centerY),
                                end = Offset(size.width - 16f, centerY),
                                strokeWidth = 10f,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = EmeraldSuccess,
                                start = Offset(centerX, 4f),
                                end = Offset(centerX, size.height - 4f),
                                strokeWidth = 6f,
                                cap = StrokeCap.Round
                            )
                            val normalized = (pitchState.centsOffset.coerceIn(-50, 50) / 50f)
                            val indicatorX = centerX + normalized * (size.width / 2f - 24f)
                            val dotColor = if (abs(pitchState.centsOffset) <= 12) EmeraldSuccess else CoralError
                            drawCircle(color = dotColor, radius = 14f, center = Offset(indicatorX, centerY))
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (pitchState.frequencyHz > 0) String.format("%.1f Hz", pitchState.frequencyHz) else "-- Hz",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Text(
                            text = "Desviación: ${pitchState.centsOffset} cents",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonCyan
                        )
                    }

                    LinearProgressIndicator(
                        progress = { pitchState.volumeLevel },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = RoyalViolet
                    )

                    Button(
                        onClick = {
                            if (pitchState.isListening) {
                                pitchEngine.stopPitchDetection()
                            } else if (hasMicPermission) {
                                pitchEngine.startPitchDetection()
                            } else {
                                micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (pitchState.isListening) CoralError else ElectricBlue
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("vocal_tuner_toggle_button")
                    ) {
                        Icon(if (pitchState.isListening) Icons.Default.Stop else Icons.Default.Mic, null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (pitchState.isListening) "Detener Micrófono" else "Evaluar Mi Afinación con Micrófono")
                    }
                }
            }
        }

        // Vocalization Guide Scales
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Vocalización y Calentamiento", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Toca una nota o ejecuta la escala guiada para imitar con sílaba 'Ma' o 'Nu'.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        vocalScale.forEach { (label, midi) ->
                            Surface(
                                onClick = { InstrumentSoundEngine.playNote(midi, InstrumentTimbre.PIANO, 700) },
                                shape = RoundedCornerShape(10.dp),
                                color = CardSurfaceHigh,
                                border = BorderStroke(1.dp, RoyalViolet.copy(alpha = 0.5f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 2.dp)
                                )
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                (vocalScale + vocalScale.reversed().drop(1)).forEach { (_, midi) ->
                                    InstrumentSoundEngine.playNote(midi, InstrumentTimbre.PIANO, 450)
                                    delay(420)
                                }
                            }
                        }
                    ) {
                        Icon(Icons.Default.VolumeUp, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Reproducir Escala Completa")
                    }
                }
            }
        }

        // Diaphragmatic Breathing Trainer
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Air, null, tint = NeonCyan)
                        Spacer(Modifier.width(8.dp))
                        Text("Entrenador de Respiración", style = MaterialTheme.typography.titleLarge)
                    }
                    Box(modifier = Modifier.size(110.dp), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(
                                brush = Brush.radialGradient(listOf(RoyalViolet.copy(alpha = 0.65f), ElectricBlue.copy(alpha = 0.25f))),
                                radius = (size.minDimension / 2f) * animatedBreath
                            )
                        }
                        Icon(Icons.Default.GraphicEq, null, tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                    Text(breathPhase, style = MaterialTheme.typography.bodyLarge, color = NeonCyan)
                    Button(
                        onClick = { breathingActive = !breathingActive },
                        colors = ButtonDefaults.buttonColors(containerColor = if (breathingActive) CoralError else RoyalViolet)
                    ) {
                        Text(if (breathingActive) "Detener Ejercicio" else "Iniciar Respiración 4-4-6")
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "Cursos de Canto y Canto Cristiano",
                subtitle = "Técnica vocal, voz mixta, vibrato y adoración"
            )
        }

        items(AcademiesCatalog.singingCourses, key = { it.id }) { course ->
            GlassCard(onClick = { onOpenCourse(course.id) }, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(course.level.label, style = MaterialTheme.typography.labelMedium, color = NeonCyan)
                        Text(course.title, style = MaterialTheme.typography.titleMedium)
                        Text(course.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TierBadge(isPremium = course.premiumOnly)
                }
            }
        }
    }
}
