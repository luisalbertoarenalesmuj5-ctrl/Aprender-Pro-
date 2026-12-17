package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Usb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.InstrumentSoundEngine
import com.example.audio.MidiConnectionHelper
import com.example.audio.VocalPitchAndRecorderEngine
import com.example.data.InstrumentTimbre
import com.example.data.StudioProject
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CardSurfaceHigh
import com.example.ui.theme.CoralError
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.WorshipGold
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.json.JSONArray
import kotlin.math.roundToInt

@Composable
fun MusicStudioScreen(
    projects: List<StudioProject>,
    onSaveProject: (
        projectId: String?,
        title: String,
        bpm: Long,
        keySignature: String,
        instrumentPreset: String,
        patternJson: String,
        hasVocalRecording: Boolean,
        vocalFileName: String?,
        durationSeconds: Long
    ) -> Unit,
    onDeleteProject: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val audioEngine = remember(context) { VocalPitchAndRecorderEngine(context) }
    val midiHelper = remember(context) { MidiConnectionHelper(context) }

    val pitchState by audioEngine.pitchState.collectAsStateWithLifecycle()
    val recorderState by audioEngine.recorderState.collectAsStateWithLifecycle()
    val midiState by midiHelper.state.collectAsStateWithLifecycle()

    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }
    var pendingMicAction by remember { mutableStateOf<String?>(null) }
    val micLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
        if (granted) {
            when (pendingMicAction) {
                "record" -> audioEngine.startRecording()
                "tuner" -> audioEngine.startPitchDetection()
            }
        }
        pendingMicAction = null
    }

    var studioTab by remember { mutableStateOf("Secuenciador") }
    val studioTabs = listOf("Secuenciador", "Grabadora", "Metrónomo", "Afinador", "MIDI & Proyectos")

    // Sequencer & Mixer State
    var projectTitle by remember { mutableStateOf("Mi Alabanza Pro+") }
    var editingProjectId by remember { mutableStateOf<String?>(null) }
    var bpm by remember { mutableIntStateOf(110) }
    var selectedPreset by remember { mutableStateOf("Piano de Cola") }
    val presets = listOf(
        "Piano de Cola" to InstrumentTimbre.PIANO,
        "Guitarra Acústica" to InstrumentTimbre.ACOUSTIC_GUITAR,
        "Teclado Worship" to InstrumentTimbre.KEYBOARD,
        "Órgano" to InstrumentTimbre.ORGAN,
        "Arpa" to InstrumentTimbre.HARP
    )
    var melodyVolume by remember { mutableFloatStateOf(0.85f) }
    var bassVolume by remember { mutableFloatStateOf(0.8f) }
    var drumVolume by remember { mutableFloatStateOf(0.85f) }

    // 4 tracks x 8 steps
    val trackNames = listOf("Melodía", "Bajo", "Bombo", "Caja/Hat")
    val grid = remember {
        mutableStateListOf(
            BooleanArray(8) { it % 2 == 0 }, // Melody
            BooleanArray(8) { it == 0 || it == 4 }, // Bass
            BooleanArray(8) { it == 0 || it == 4 }, // Kick
            BooleanArray(8) { it == 2 || it == 6 }  // Snare
        )
    }
    var gridVersion by remember { mutableIntStateOf(0) }
    var currentStep by remember { mutableIntStateOf(-1) }
    var seqJob by remember { mutableStateOf<Job?>(null) }

    // Metronome State
    var metronomeRunning by remember { mutableStateOf(false) }
    var metroBeatsPerBar by remember { mutableIntStateOf(4) }
    var activeMetroBeat by remember { mutableIntStateOf(-1) }
    var metroJob by remember { mutableStateOf<Job?>(null) }

    DisposableEffect(Unit) {
        midiHelper.refreshDevices()
        onDispose {
            seqJob?.cancel()
            metroJob?.cancel()
            audioEngine.release()
            midiHelper.release()
        }
    }

    val melodyScale = listOf(60, 64, 67, 72, 71, 67, 65, 64)
    val bassLine = listOf(36, 36, 43, 43, 33, 33, 41, 43)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Estudio Musical",
                subtitle = "Crea canciones, graba voz, mezcla pistas, afina y conecta MIDI"
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(studioTabs) { tab ->
                    FilterChip(
                        selected = studioTab == tab,
                        onClick = { studioTab = tab },
                        label = { Text(tab) }
                    )
                }
            }
        }

        when (studioTab) {
            "Secuenciador" -> {
                item {
                    GlassCard(
                        accentBrush = Brush.linearGradient(listOf(RoyalViolet, ElectricBlue)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(
                                value = projectTitle,
                                onValueChange = { projectTitle = it },
                                label = { Text("Título de la canción") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(presets) { (name, timbre) ->
                                    FilterChip(
                                        selected = selectedPreset == name,
                                        onClick = {
                                            selectedPreset = name
                                            midiHelper.activeTimbre = timbre
                                        },
                                        label = { Text(name) }
                                    )
                                }
                            }

                            Text("Tempo: $bpm BPM", style = MaterialTheme.typography.labelLarge, color = NeonCyan)
                            Slider(
                                value = bpm.toFloat(),
                                onValueChange = { bpm = it.roundToInt() },
                                valueRange = 60f..180f
                            )

                            // Trigger recomposition cleanly via gridVersion
                            val triggerVersion = gridVersion
                            val activeTimbre = presets.firstOrNull { it.first == selectedPreset }?.second ?: InstrumentTimbre.PIANO

                            trackNames.forEachIndexed { rowIdx, trackLabel ->
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("$trackLabel (${triggerVersion - triggerVersion})", style = MaterialTheme.typography.labelMedium)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        for (stepIdx in 0 until 8) {
                                            val isOn = grid[rowIdx][stepIdx]
                                            val isPlayhead = currentStep == stepIdx
                                            val cellColor = when {
                                                isPlayhead && isOn -> NeonCyan
                                                isOn -> RoyalViolet
                                                isPlayhead -> ElectricBlue.copy(alpha = 0.35f)
                                                else -> CardSurfaceHigh
                                            }
                                            Surface(
                                                onClick = {
                                                    grid[rowIdx][stepIdx] = !isOn
                                                    gridVersion++
                                                    if (!isOn) {
                                                        when (rowIdx) {
                                                            0 -> InstrumentSoundEngine.playNote(melodyScale[stepIdx], activeTimbre, 280, melodyVolume)
                                                            1 -> InstrumentSoundEngine.playNote(bassLine[stepIdx], InstrumentTimbre.ELECTRIC_BASS, 280, bassVolume)
                                                            2 -> InstrumentSoundEngine.playDrumHit(36, drumVolume)
                                                            else -> InstrumentSoundEngine.playDrumHit(38, drumVolume)
                                                        }
                                                    }
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                color = cellColor,
                                                border = BorderStroke(1.dp, if (isOn) NeonCyan else GlassBorder),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = "${stepIdx + 1}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (isPlayhead && isOn) Color.Black else Color.White
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Text("Mezclador de Pistas", style = MaterialTheme.typography.titleMedium)
                            Text("Melodía: ${(melodyVolume * 100).toInt()}%", style = MaterialTheme.typography.labelSmall)
                            Slider(value = melodyVolume, onValueChange = { melodyVolume = it })
                            Text("Bajo: ${(bassVolume * 100).toInt()}%", style = MaterialTheme.typography.labelSmall)
                            Slider(value = bassVolume, onValueChange = { bassVolume = it })
                            Text("Batería: ${(drumVolume * 100).toInt()}%", style = MaterialTheme.typography.labelSmall)
                            Slider(value = drumVolume, onValueChange = { drumVolume = it })

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = {
                                        if (seqJob?.isActive == true) {
                                            seqJob?.cancel()
                                            currentStep = -1
                                        } else {
                                            seqJob = scope.launch {
                                                val stepMs = (60_000L / bpm) / 2L
                                                var step = 0
                                                while (isActive) {
                                                    currentStep = step
                                                    if (grid[0][step]) InstrumentSoundEngine.playNote(melodyScale[step], activeTimbre, 260, melodyVolume)
                                                    if (grid[1][step]) InstrumentSoundEngine.playNote(bassLine[step], InstrumentTimbre.ELECTRIC_BASS, 260, bassVolume)
                                                    if (grid[2][step]) InstrumentSoundEngine.playDrumHit(36, drumVolume)
                                                    if (grid[3][step]) InstrumentSoundEngine.playDrumHit(38, drumVolume)
                                                    delay(stepMs)
                                                    step = (step + 1) % 8
                                                }
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (seqJob?.isActive == true) CoralError else ElectricBlue
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("studio_play_loop_button")
                                ) {
                                    Icon(if (seqJob?.isActive == true) Icons.Default.Stop else Icons.Default.PlayArrow, null)
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (seqJob?.isActive == true) "Detener Loop" else "Reproducir")
                                }

                                Button(
                                    onClick = {
                                        val jsonArr = JSONArray().apply {
                                            grid.forEach { row ->
                                                put(JSONArray(row.toList()))
                                            }
                                        }
                                        onSaveProject(
                                            editingProjectId,
                                            projectTitle,
                                            bpm.toLong(),
                                            "Do Mayor (C)",
                                            selectedPreset,
                                            jsonArr.toString(),
                                            recorderState.savedFileName != null,
                                            recorderState.savedFileName,
                                            recorderState.elapsedSeconds.toLong()
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("studio_save_project_button")
                                ) {
                                    Icon(Icons.Default.Save, null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Guardar")
                                }
                            }
                        }
                    }
                }
            }

            "Grabadora" -> {
                item {
                    GlassCard(
                        accentBrush = Brush.linearGradient(listOf(CoralError, RoyalViolet)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Grabadora de Voz e Instrumentos (WAV)", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = when {
                                    recorderState.isRecording -> "Grabando... ${recorderState.elapsedSeconds}s"
                                    recorderState.savedFileName != null -> "Toma lista: ${recorderState.savedFileName}"
                                    else -> "Graba voz, guitarra o piano directamente desde el micrófono."
                                },
                                style = MaterialTheme.typography.bodyLarge,
                                color = NeonCyan
                            )
                            LinearProgressIndicator(
                                progress = { recorderState.amplitudeLevel },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = if (recorderState.isRecording) CoralError else RoyalViolet
                            )
                            if (recorderState.errorMessage != null) {
                                Text(recorderState.errorMessage!!, color = CoralError, style = MaterialTheme.typography.bodyMedium)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = {
                                        if (recorderState.isRecording) {
                                            audioEngine.stopRecording()
                                        } else if (hasMicPermission) {
                                            audioEngine.startRecording()
                                        } else {
                                            pendingMicAction = "record"
                                            micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (recorderState.isRecording) CoralError else RoyalViolet
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(if (recorderState.isRecording) Icons.Default.Stop else Icons.Default.Mic, null)
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (recorderState.isRecording) "Detener" else "Grabar")
                                }
                                OutlinedButton(
                                    onClick = { audioEngine.togglePlayback() },
                                    enabled = recorderState.savedFilePath != null && !recorderState.isRecording,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(if (recorderState.isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow, null)
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (recorderState.isPlaying) "Pausar" else "Escuchar Toma")
                                }
                            }
                        }
                    }
                }
            }

            "Metrónomo" -> {
                item {
                    GlassCard(
                        accentBrush = Brush.linearGradient(listOf(ElectricBlue, NeonCyan)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text("Metrónomo de Precisión", style = MaterialTheme.typography.titleLarge)
                            Text(
                                "$bpm BPM",
                                style = MaterialTheme.typography.displayLarge,
                                color = NeonCyan,
                                fontWeight = FontWeight.Bold
                            )
                            Slider(
                                value = bpm.toFloat(),
                                onValueChange = { bpm = it.roundToInt() },
                                valueRange = 40f..220f
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(3 to "3/4", 4 to "4/4", 6 to "6/8").forEach { (beats, label) ->
                                    FilterChip(
                                        selected = metroBeatsPerBar == beats,
                                        onClick = { metroBeatsPerBar = beats },
                                        label = { Text(label) }
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                for (b in 0 until metroBeatsPerBar) {
                                    val active = activeMetroBeat == b
                                    Surface(
                                        shape = CircleShape,
                                        color = when {
                                            active && b == 0 -> WorshipGold
                                            active -> NeonCyan
                                            else -> CardSurfaceHigh
                                        },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                "${b + 1}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (active) Color.Black else Color.White
                                            )
                                        }
                                    }
                                }
                            }
                            Button(
                                onClick = {
                                    if (metronomeRunning) {
                                        metronomeRunning = false
                                        metroJob?.cancel()
                                        activeMetroBeat = -1
                                    } else {
                                        metronomeRunning = true
                                        metroJob = scope.launch {
                                            var beat = 0
                                            while (isActive) {
                                                activeMetroBeat = beat
                                                InstrumentSoundEngine.playMetronomeClick(beat == 0)
                                                delay(60_000L / bpm)
                                                beat = (beat + 1) % metroBeatsPerBar
                                            }
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (metronomeRunning) CoralError else ElectricBlue
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(if (metronomeRunning) Icons.Default.Stop else Icons.Default.GraphicEq, null)
                                Spacer(Modifier.width(8.dp))
                                Text(if (metronomeRunning) "Detener Metrónomo" else "Iniciar Metrónomo")
                            }
                        }
                    }
                }
            }

            "Afinador" -> {
                item {
                    GlassCard(
                        accentBrush = Brush.linearGradient(listOf(RoyalViolet, EmeraldSuccess)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Afinador Cromático", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "${pitchState.noteName}  •  ${if (pitchState.frequencyHz > 0) String.format("%.1f Hz", pitchState.frequencyHz) else "-- Hz"}",
                                style = MaterialTheme.typography.headlineLarge,
                                color = NeonCyan
                            )
                            Text(pitchState.statusMessage, style = MaterialTheme.typography.bodyLarge)
                            Button(
                                onClick = {
                                    if (pitchState.isListening) {
                                        audioEngine.stopPitchDetection()
                                    } else if (hasMicPermission) {
                                        audioEngine.startPitchDetection()
                                    } else {
                                        pendingMicAction = "tuner"
                                        micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (pitchState.isListening) CoralError else ElectricBlue
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(if (pitchState.isListening) Icons.Default.Stop else Icons.Default.Mic, null)
                                Spacer(Modifier.width(8.dp))
                                Text(if (pitchState.isListening) "Pausar Afinador" else "Activar Afinador")
                            }

                            Text("Tonos de Referencia (Guitarra / La 440Hz)", style = MaterialTheme.typography.titleMedium)
                            val refNotes = listOf("La 440" to 69, "Mi2" to 40, "La2" to 45, "Re3" to 50, "Sol3" to 55, "Si3" to 59, "Mi4" to 64)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(refNotes) { (label, midi) ->
                                    OutlinedButton(onClick = { InstrumentSoundEngine.playNote(midi, InstrumentTimbre.ACOUSTIC_GUITAR, 1200) }) {
                                        Text(label)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                item {
                    GlassCard(
                        accentBrush = Brush.linearGradient(listOf(ElectricBlue, RoyalViolet)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Usb, null, tint = NeonCyan)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Conexión MIDI", style = MaterialTheme.typography.titleLarge)
                                }
                                IconButton(onClick = { midiHelper.refreshDevices() }) {
                                    Icon(Icons.Default.Refresh, "Buscar MIDI", tint = NeonCyan)
                                }
                            }
                            Text(midiState.statusText, style = MaterialTheme.typography.bodyMedium)
                            if (midiState.lastMidiNote != null) {
                                Text("Última nota MIDI recibida: ${midiState.lastMidiNote}", color = WorshipGold)
                            }
                        }
                    }
                }

                item {
                    SectionHeader(
                        title = "Mis Proyectos Guardados",
                        subtitle = "${projects.size} proyecto(s) sincronizados en la nube"
                    )
                }

                if (projects.isEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Aún no guardas proyectos. Crea un ritmo en el Secuenciador y pulsa Guardar.")
                        }
                    }
                } else {
                    items(projects, key = { it.id }) { proj ->
                        GlassCard(
                            onClick = {
                                editingProjectId = proj.id
                                projectTitle = proj.title
                                bpm = proj.bpm.toInt()
                                selectedPreset = proj.instrumentPreset
                                try {
                                    val arr = JSONArray(proj.patternJson)
                                    for (r in 0 until minOf(4, arr.length())) {
                                        val rowArr = arr.getJSONArray(r)
                                        for (c in 0 until minOf(8, rowArr.length())) {
                                            grid[r][c] = rowArr.getBoolean(c)
                                        }
                                    }
                                    gridVersion++
                                } catch (_: Exception) {
                                }
                                studioTab = "Secuenciador"
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(proj.title, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${proj.instrumentPreset} • ${proj.bpm} BPM • ${proj.keySignature}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onDeleteProject(proj.id) }) {
                                    Icon(Icons.Default.Delete, "Eliminar proyecto", tint = CoralError)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
