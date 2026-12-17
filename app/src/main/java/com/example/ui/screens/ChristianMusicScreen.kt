package com.example.ui.screens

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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.InstrumentSoundEngine
import com.example.data.ChristianMusicCatalog
import com.example.data.ChristianSong
import com.example.data.InstrumentTimbre
import com.example.data.LessonProgress
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.TierBadge
import com.example.ui.theme.CardSurfaceHigh
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.WorshipGold
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ChristianMusicScreen(
    progressList: List<LessonProgress>,
    isPremiumUser: Boolean,
    onCompleteSongPractice: (ChristianSong) -> Unit,
    onToggleFavorite: (ChristianSong) -> Unit,
    onAskAiTutor: (String) -> Unit
) {
    var selectedCategory by remember { mutableStateOf("Todos") }
    var selectedSong by remember { mutableStateOf(ChristianMusicCatalog.songs.first()) }
    var selectedTimbre by remember { mutableStateOf(InstrumentTimbre.PIANO) }
    var slowMode by remember { mutableStateOf(false) }
    var activeNoteIdx by remember { mutableIntStateOf(-1) }
    var playJob by remember { mutableStateOf<Job?>(null) }
    val scope = rememberCoroutineScope()

    DisposableEffect(Unit) {
        onDispose { playJob?.cancel() }
    }

    val practiceInstruments = listOf(
        "Piano" to InstrumentTimbre.PIANO,
        "Guitarra" to InstrumentTimbre.ACOUSTIC_GUITAR,
        "Órgano" to InstrumentTimbre.ORGAN,
        "Teclado" to InstrumentTimbre.KEYBOARD,
        "Arpa" to InstrumentTimbre.HARP,
        "Violín" to InstrumentTimbre.VIOLIN
    )

    val favIds = remember(progressList) {
        progressList.filter { it.favorite && it.courseId == "musica_cristiana" }.map { it.lessonId }.toSet()
    }

    val filteredSongs = remember(selectedCategory) {
        if (selectedCategory == "Todos") ChristianMusicCatalog.songs
        else ChristianMusicCatalog.songs.filter { it.category == selectedCategory }
    }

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
                    painter = painterResource(id = R.drawable.img_christian_worship),
                    contentDescription = "Música Cristiana Para Dios",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, ObsidianBlack.copy(alpha = 0.9f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = "MÚSICA CRISTIANA • PARA DIOS",
                        style = MaterialTheme.typography.labelMedium,
                        color = WorshipGold
                    )
                    Text(
                        text = "Coros, Alabanzas, Adoración e Himnos",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                }
            }
        }

        // All 9 Categories
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ChristianMusicCatalog.categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) }
                    )
                }
            }
        }

        // Active Worship Song Studio
        item {
            val locked = selectedSong.premiumOnly && !isPremiumUser
            GlassCard(
                accentBrush = Brush.linearGradient(listOf(WorshipGold, RoyalViolet)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(selectedSong.category, style = MaterialTheme.typography.labelMedium, color = WorshipGold)
                            Text(selectedSong.title, style = MaterialTheme.typography.titleLarge)
                            Text(
                                "${selectedSong.keySignature} • ${selectedSong.bpm} BPM • ${selectedSong.rhythmPattern}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = NeonCyan
                            )
                        }
                        IconButton(onClick = { onToggleFavorite(selectedSong) }) {
                            Icon(
                                imageVector = if (selectedSong.id in favIds) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favorito",
                                tint = if (selectedSong.id in favIds) WorshipGold else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Instrument selector
                    Text("Instrumento de práctica:", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(practiceInstruments) { (label, timbre) ->
                            FilterChip(
                                selected = selectedTimbre == timbre,
                                onClick = { selectedTimbre = timbre },
                                label = { Text(label) }
                            )
                        }
                    }

                    // Chords strip
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        selectedSong.chords.forEach { chord ->
                            Surface(
                                onClick = { InstrumentSoundEngine.playChord(listOf(60, 64, 67), selectedTimbre, 750) },
                                shape = RoundedCornerShape(10.dp),
                                color = ElectricBlue.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = chord,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = NeonCyan,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    if (!locked) {
                        // Lyrics & Chords
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = CardSurfaceHigh,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                selectedSong.lyricsLines.forEach { (chordsLine, lyricLine) ->
                                    Column {
                                        Text(
                                            text = chordsLine,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontFamily = FontFamily.Monospace,
                                            color = WorshipGold
                                        )
                                        Text(
                                            text = lyricLine,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        // Step by Step Tutorial
                        Text("Tutorial Paso a Paso", style = MaterialTheme.typography.titleMedium)
                        selectedSong.tutorialSteps.forEach { step ->
                            Text(step, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        // Playback Controls (Lento vs Normal)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilterChip(
                                selected = slowMode,
                                onClick = { slowMode = !slowMode },
                                leadingIcon = { Icon(Icons.Default.Speed, null, Modifier.size(16.dp)) },
                                label = { Text(if (slowMode) "Lento 0.65x" else "Normal") }
                            )
                            Button(
                                onClick = {
                                    if (playJob?.isActive == true) {
                                        playJob?.cancel()
                                        activeNoteIdx = -1
                                    } else {
                                        playJob = scope.launch {
                                            val beatMs = 60_000L / selectedSong.bpm
                                            val stepMs = if (slowMode) (beatMs * 1.5).toLong() else beatMs
                                            selectedSong.melodyNotes.forEachIndexed { idx, midi ->
                                                activeNoteIdx = idx
                                                InstrumentSoundEngine.playNote(midi, selectedTimbre, (stepMs * 0.92).toInt())
                                                delay(stepMs)
                                            }
                                            activeNoteIdx = -1
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (playJob?.isActive == true) Color(0xFFFF5370) else ElectricBlue
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("play_worship_song_button")
                            ) {
                                Icon(if (playJob?.isActive == true) Icons.Default.Stop else Icons.Default.PlayArrow, null)
                                Spacer(Modifier.width(6.dp))
                                Text(if (playJob?.isActive == true) "Detener" else "Reproducir")
                            }
                        }

                        if (activeNoteIdx >= 0) {
                            Text(
                                text = "Nota actual: ${InstrumentSoundEngine.midiToNoteName(selectedSong.melodyNotes[activeNoteIdx])}",
                                style = MaterialTheme.typography.labelMedium,
                                color = NeonCyan
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onAskAiTutor("Enséñame a tocar y armonizar '${selectedSong.title}' (${selectedSong.category}) con acordes ${selectedSong.chords.joinToString("-")}")
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.AutoAwesome, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Tutorial IA")
                            }
                            Button(
                                onClick = { onCompleteSongPractice(selectedSong) },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.CheckCircle, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Marcar Practicado")
                            }
                        }
                    } else {
                        Text(
                            "Esta pieza instrumental avanzada está disponible en Aprende Pro+ Premium.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = WorshipGold
                        )
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "Repertorio ($selectedCategory)",
                subtitle = "Toca una alabanza o coro para abrir su cifrado y audio"
            )
        }

        items(filteredSongs, key = { it.id }) { song ->
            val isSelected = song.id == selectedSong.id
            GlassCard(
                onClick = {
                    playJob?.cancel()
                    activeNoteIdx = -1
                    selectedSong = song
                },
                accentBrush = if (isSelected) Brush.linearGradient(listOf(WorshipGold, ElectricBlue)) else null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.MusicNote, null, tint = WorshipGold, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(song.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${song.category} • ${song.keySignature} • ${song.chords.joinToString(" ")}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    TierBadge(isPremium = song.premiumOnly)
                }
            }
        }
    }
}
