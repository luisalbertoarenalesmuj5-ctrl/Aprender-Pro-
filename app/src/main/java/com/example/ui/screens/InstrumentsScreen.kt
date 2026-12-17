package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.InstrumentSoundEngine
import com.example.data.InstrumentCatalog
import com.example.data.InstrumentTimbre
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.TierBadge
import com.example.ui.theme.CardSurfaceHigh
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.WorshipGold
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun InstrumentsScreen(
    selectedInstrumentId: String,
    onSelectInstrument: (String) -> Unit,
    onOpenCourse: (String) -> Unit,
    onAskAiTutor: (String) -> Unit
) {
    val instrument = remember(selectedInstrumentId) {
        InstrumentCatalog.allInstruments.firstOrNull { it.id == selectedInstrumentId }
            ?: InstrumentCatalog.allInstruments.first()
    }
    val scope = rememberCoroutineScope()
    var songJob by remember { mutableStateOf<Job?>(null) }
    var activeStepIndex by remember { mutableIntStateOf(-1) }
    var slowTempo by remember { mutableStateOf(false) }

    DisposableEffect(selectedInstrumentId) {
        onDispose {
            songJob?.cancel()
        }
    }

    val scaleNotes = listOf(
        "Do" to 60, "Re" to 62, "Mi" to 64, "Fa" to 65,
        "Sol" to 67, "La" to 69, "Si" to 71, "Do5" to 72
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SectionHeader(
                title = "Aprender Instrumentos",
                subtitle = "15 instrumentos con sonido real, acordes y canciones guiadas"
            )
        }

        // Selector of all 15 instruments
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(InstrumentCatalog.allInstruments, key = { it.id }) { spec ->
                    FilterChip(
                        selected = spec.id == instrument.id,
                        onClick = {
                            songJob?.cancel()
                            activeStepIndex = -1
                            onSelectInstrument(spec.id)
                        },
                        label = { Text(spec.name) },
                        modifier = Modifier.testTag("instrument_chip_${spec.id}")
                    )
                }
            }
        }

        // Active Instrument Interactive Stage
        item {
            GlassCard(
                accentBrush = Brush.linearGradient(listOf(RoyalViolet, ElectricBlue)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(instrument.family.uppercase(), style = MaterialTheme.typography.labelMedium, color = NeonCyan)
                            Text(instrument.name, style = MaterialTheme.typography.headlineMedium)
                        }
                        OutlinedButton(
                            onClick = { onAskAiTutor("Dame una rutina de 15 minutos para practicar ${instrument.name}") }
                        ) {
                            Icon(Icons.Default.AutoAwesome, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Coach IA")
                        }
                    }

                    Text(
                        instrument.tagline,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = if (instrument.timbre == InstrumentTimbre.DRUMS || instrument.timbre == InstrumentTimbre.PERCUSSION)
                            "Pads Interactivos (Toca para sonar)"
                        else
                            "Notas Interactivas en Vivo (Toca para escuchar)",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonCyan
                    )

                    // Playable Pads / Keys
                    if (instrument.timbre == InstrumentTimbre.DRUMS || instrument.timbre == InstrumentTimbre.PERCUSSION) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            instrument.chordsGuide.forEach { (padName, midis) ->
                                Surface(
                                    onClick = { InstrumentSoundEngine.playDrumHit(midis.first()) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = CardSurfaceHigh,
                                    border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.6f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(68.dp)
                                        .testTag("drum_pad_$padName")
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(Icons.Default.MusicNote, null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                                        Text(padName, style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            scaleNotes.forEach { (label, midi) ->
                                val adjustedMidi = if (instrument.timbre == InstrumentTimbre.ELECTRIC_BASS) midi - 24 else midi
                                Surface(
                                    onClick = { InstrumentSoundEngine.playNote(adjustedMidi, instrument.timbre, 540) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = CardSurfaceHigh,
                                    border = BorderStroke(1.dp, RoyalViolet.copy(alpha = 0.55f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(62.dp)
                                        .testTag("note_key_$label")
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    // Chords / Articulations Section
                    if (instrument.timbre != InstrumentTimbre.DRUMS && instrument.timbre != InstrumentTimbre.PERCUSSION) {
                        Text("Acordes y Posiciones Clave", style = MaterialTheme.typography.labelLarge)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            instrument.chordsGuide.forEach { (chordName, chordMidis) ->
                                Surface(
                                    onClick = { InstrumentSoundEngine.playChord(chordMidis, instrument.timbre, 900) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = ElectricBlue.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.5f)),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = chordName,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = NeonCyan,
                                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Practice Song Player (Slow vs Normal)
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Canción de Práctica", style = MaterialTheme.typography.labelMedium, color = WorshipGold)
                            Text(instrument.practiceSongTitle, style = MaterialTheme.typography.titleLarge)
                        }
                        FilterChip(
                            selected = slowTempo,
                            onClick = { slowTempo = !slowTempo },
                            leadingIcon = { Icon(Icons.Default.Speed, null, Modifier.size(16.dp)) },
                            label = { Text(if (slowTempo) "Lento 0.65x" else "Normal ${instrument.practiceSongBpm} BPM") }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        instrument.practiceNotes.forEachIndexed { idx, (label, midi) ->
                            val highlighted = idx == activeStepIndex
                            Surface(
                                onClick = { InstrumentSoundEngine.playNote(midi, instrument.timbre, 480) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (highlighted) RoyalViolet else CardSurfaceHigh,
                                border = BorderStroke(1.dp, if (highlighted) NeonCyan else GlassBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (highlighted) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                if (songJob?.isActive == true) {
                                    songJob?.cancel()
                                    activeStepIndex = -1
                                } else {
                                    songJob = scope.launch {
                                        val beatMs = (60_000L / instrument.practiceSongBpm)
                                        val stepDelay = if (slowTempo) (beatMs * 1.5).toLong() else beatMs
                                        instrument.practiceNotes.forEachIndexed { idx, (_, midi) ->
                                            activeStepIndex = idx
                                            InstrumentSoundEngine.playNote(midi, instrument.timbre, (stepDelay * 0.9).toInt())
                                            delay(stepDelay)
                                        }
                                        activeStepIndex = -1
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (songJob?.isActive == true) Color(0xFFFF5370) else ElectricBlue
                            ),
                            modifier = Modifier.testTag("play_practice_song_button")
                        ) {
                            Icon(if (songJob?.isActive == true) Icons.Default.Stop else Icons.Default.PlayArrow, null)
                            Spacer(Modifier.width(6.dp))
                            Text(if (songJob?.isActive == true) "Detener" else "Reproducir Práctica")
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "Cursos de ${instrument.name}",
                subtitle = "Niveles Principiante, Intermedio y Avanzado"
            )
        }

        items(instrument.courses, key = { it.id }) { course ->
            GlassCard(
                onClick = { onOpenCourse(course.id) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(course.level.label, style = MaterialTheme.typography.labelMedium, color = NeonCyan)
                        Text(course.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            course.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    TierBadge(isPremium = course.premiumOnly)
                }
            }
        }
    }
}
