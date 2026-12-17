package com.example.audio

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaPlayer
import android.media.MediaRecorder
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlin.math.ln
import kotlin.math.roundToInt
import kotlin.math.sqrt

data class PitchReading(
    val isListening: Boolean = false,
    val frequencyHz: Double = 0.0,
    val noteName: String = "--",
    val centsOffset: Int = 0,
    val volumeLevel: Float = 0f,
    val statusMessage: String = "Toca el micrófono para afinar tu voz o instrumento"
)

data class RecorderState(
    val isRecording: Boolean = false,
    val isPlaying: Boolean = false,
    val elapsedSeconds: Int = 0,
    val amplitudeLevel: Float = 0f,
    val savedFilePath: String? = null,
    val savedFileName: String? = null,
    val errorMessage: String? = null
)

class VocalPitchAndRecorderEngine(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var pitchJob: Job? = null
    private var recordJob: Job? = null
    private var mediaPlayer: MediaPlayer? = null

    private val _pitchState = MutableStateFlow(PitchReading())
    val pitchState: StateFlow<PitchReading> = _pitchState.asStateFlow()

    private val _recorderState = MutableStateFlow(RecorderState())
    val recorderState: StateFlow<RecorderState> = _recorderState.asStateFlow()

    fun hasMicPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

    fun startPitchDetection() {
        if (!hasMicPermission()) {
            _pitchState.value = PitchReading(statusMessage = "Se requiere permiso de micrófono para analizar afinación.")
            return
        }
        if (pitchJob?.isActive == true) return
        val sampleRate = 44100
        val bufferSize = AudioRecord.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)

        pitchJob = scope.launch {
            var recorder: AudioRecord? = null
            try {
                @Suppress("MissingPermission")
                recorder = AudioRecord(
                    MediaRecorder.AudioSource.MIC,
                    sampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    bufferSize
                )
                if (recorder.state != AudioRecord.STATE_INITIALIZED) {
                    _pitchState.value = PitchReading(statusMessage = "Micrófono ocupado o no disponible en este dispositivo.")
                    return@launch
                }
                recorder.startRecording()
                val buf = ShortArray(2048)
                _pitchState.value = PitchReading(isListening = true, statusMessage = "Escuchando afinación en vivo...")

                while (isActive) {
                    val read = recorder.read(buf, 0, buf.size)
                    if (read > 512) {
                        val rms = computeRms(buf, read)
                        if (rms < 0.015f) {
                            _pitchState.value = _pitchState.value.copy(
                                isListening = true,
                                volumeLevel = rms,
                                statusMessage = "Canta o toca una nota sostenida..."
                            )
                        } else {
                            val freq = detectPitchAutocorrelation(buf, read, sampleRate)
                            if (freq in 65.0..1200.0) {
                                val midiFloat = 69.0 + 12.0 * (ln(freq / 440.0) / ln(2.0))
                                val nearestMidi = midiFloat.roundToInt()
                                val cents = ((midiFloat - nearestMidi) * 100.0).roundToInt().coerceIn(-50, 50)
                                val noteName = InstrumentSoundEngine.midiToNoteName(nearestMidi)
                                val feedback = when {
                                    kotlin.math.abs(cents) <= 12 -> "¡Afinación excelente!"
                                    cents < -12 -> "Un poco grave (+ sube tono)"
                                    else -> "Un poco agudo (- baja tono)"
                                }
                                _pitchState.value = PitchReading(
                                    isListening = true,
                                    frequencyHz = freq,
                                    noteName = noteName,
                                    centsOffset = cents,
                                    volumeLevel = (rms * 4f).coerceIn(0f, 1f),
                                    statusMessage = feedback
                                )
                            } else {
                                _pitchState.value = _pitchState.value.copy(
                                    isListening = true,
                                    volumeLevel = (rms * 4f).coerceIn(0f, 1f)
                                )
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                _pitchState.value = PitchReading(
                    isListening = false,
                    statusMessage = "Error de micrófono: ${e.localizedMessage ?: "No disponible"}"
                )
            } finally {
                try {
                    recorder?.stop()
                } catch (_: Exception) {
                }
                recorder?.release()
            }
        }
    }

    fun stopPitchDetection() {
        pitchJob?.cancel()
        pitchJob = null
        _pitchState.value = PitchReading(isListening = false, statusMessage = "Afinador en pausa")
    }

    fun startRecording(filePrefix: String = "toma_aprendepro") {
        if (!hasMicPermission()) {
            _recorderState.value = _recorderState.value.copy(errorMessage = "Permiso de micrófono necesario para grabar.")
            return
        }
        if (recordJob?.isActive == true) return
        stopPlayback()

        val dir = File(context.filesDir, "recordings").apply { mkdirs() }
        val fileName = "${filePrefix}_${System.currentTimeMillis()}.wav"
        val targetFile = File(dir, fileName)
        val sampleRate = 44100
        val bufferSize = AudioRecord.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)

        recordJob = scope.launch {
            var recorder: AudioRecord? = null
            val pcmBytes = ByteArrayOutputStream()
            val startTime = System.currentTimeMillis()
            try {
                @Suppress("MissingPermission")
                recorder = AudioRecord(
                    MediaRecorder.AudioSource.MIC,
                    sampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    bufferSize
                )
                if (recorder.state != AudioRecord.STATE_INITIALIZED) {
                    _recorderState.value = _recorderState.value.copy(
                        isRecording = false,
                        errorMessage = "No se pudo inicializar el micrófono."
                    )
                    return@launch
                }
                recorder.startRecording()
                val buf = ShortArray(2048)
                _recorderState.value = _recorderState.value.copy(
                    isRecording = true,
                    elapsedSeconds = 0,
                    errorMessage = null
                )

                while (isActive) {
                    val read = recorder.read(buf, 0, buf.size)
                    if (read > 0) {
                        for (i in 0 until read) {
                            val s = buf[i].toInt()
                            pcmBytes.write(s and 0xFF)
                            pcmBytes.write((s shr 8) and 0xFF)
                        }
                        val rms = computeRms(buf, read)
                        val elapsed = ((System.currentTimeMillis() - startTime) / 1000L).toInt()
                        _recorderState.value = _recorderState.value.copy(
                            isRecording = true,
                            elapsedSeconds = elapsed,
                            amplitudeLevel = (rms * 5f).coerceIn(0f, 1f)
                        )
                    }
                }
            } catch (e: Exception) {
                _recorderState.value = _recorderState.value.copy(
                    isRecording = false,
                    errorMessage = e.localizedMessage ?: "Error al grabar audio"
                )
            } finally {
                try {
                    recorder?.stop()
                } catch (_: Exception) {
                }
                recorder?.release()
                val rawData = pcmBytes.toByteArray()
                if (rawData.isNotEmpty()) {
                    writeWavFile(targetFile, rawData, sampleRate)
                    _recorderState.value = _recorderState.value.copy(
                        isRecording = false,
                        amplitudeLevel = 0f,
                        savedFilePath = targetFile.absolutePath,
                        savedFileName = fileName
                    )
                } else {
                    _recorderState.value = _recorderState.value.copy(isRecording = false, amplitudeLevel = 0f)
                }
            }
        }
    }

    fun stopRecording() {
        recordJob?.cancel()
        recordJob = null
    }

    fun togglePlayback() {
        val path = _recorderState.value.savedFilePath ?: return
        if (_recorderState.value.isPlaying) {
            stopPlayback()
            return
        }
        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(path)
                prepare()
                setOnCompletionListener {
                    _recorderState.value = _recorderState.value.copy(isPlaying = false)
                }
                start()
            }
            mediaPlayer = player
            _recorderState.value = _recorderState.value.copy(isPlaying = true, errorMessage = null)
        } catch (e: Exception) {
            _recorderState.value = _recorderState.value.copy(
                isPlaying = false,
                errorMessage = "No se pudo reproducir: ${e.localizedMessage ?: "Archivo no válido"}"
            )
        }
    }

    fun stopPlayback() {
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        mediaPlayer?.release()
        mediaPlayer = null
        _recorderState.value = _recorderState.value.copy(isPlaying = false)
    }

    fun release() {
        stopPitchDetection()
        stopRecording()
        stopPlayback()
    }

    private fun computeRms(buf: ShortArray, count: Int): Float {
        var sum = 0.0
        for (i in 0 until count) {
            val n = buf[i] / 32768.0
            sum += n * n
        }
        return sqrt(sum / count).toFloat()
    }

    private fun detectPitchAutocorrelation(buf: ShortArray, count: Int, sampleRate: Int): Double {
        val minLag = sampleRate / 1100
        val maxLag = (sampleRate / 70).coerceAtMost(count / 2)
        if (maxLag <= minLag) return 0.0

        var bestLag = -1
        var bestCorr = 0.0
        var energy = 0.0
        for (i in 0 until count - maxLag) {
            energy += buf[i].toDouble() * buf[i].toDouble()
        }
        if (energy <= 0.0) return 0.0

        for (lag in minLag..maxLag) {
            var corr = 0.0
            for (i in 0 until count - maxLag) {
                corr += buf[i].toDouble() * buf[i + lag].toDouble()
            }
            val normalized = corr / energy
            if (normalized > bestCorr) {
                bestCorr = normalized
                bestLag = lag
            }
        }
        return if (bestLag > 0 && bestCorr > 0.35) sampleRate.toDouble() / bestLag else 0.0
    }

    private fun writeWavFile(file: File, pcmData: ByteArray, sampleRate: Int) {
        val totalAudioLen = pcmData.size.toLong()
        val totalDataLen = totalAudioLen + 36
        val byteRate = (sampleRate * 2).toLong()
        val header = ByteArray(44)

        header[0] = 'R'.code.toByte(); header[1] = 'I'.code.toByte()
        header[2] = 'F'.code.toByte(); header[3] = 'F'.code.toByte()
        header[4] = (totalDataLen and 0xff).toByte()
        header[5] = ((totalDataLen shr 8) and 0xff).toByte()
        header[6] = ((totalDataLen shr 16) and 0xff).toByte()
        header[7] = ((totalDataLen shr 24) and 0xff).toByte()
        header[8] = 'W'.code.toByte(); header[9] = 'A'.code.toByte()
        header[10] = 'V'.code.toByte(); header[11] = 'E'.code.toByte()
        header[12] = 'f'.code.toByte(); header[13] = 'm'.code.toByte()
        header[14] = 't'.code.toByte(); header[15] = ' '.code.toByte()
        header[16] = 16; header[17] = 0; header[18] = 0; header[19] = 0
        header[20] = 1; header[21] = 0
        header[22] = 1; header[23] = 0
        header[24] = (sampleRate and 0xff).toByte()
        header[25] = ((sampleRate shr 8) and 0xff).toByte()
        header[26] = ((sampleRate shr 16) and 0xff).toByte()
        header[27] = ((sampleRate shr 24) and 0xff).toByte()
        header[28] = (byteRate and 0xff).toByte()
        header[29] = ((byteRate shr 8) and 0xff).toByte()
        header[30] = ((byteRate shr 16) and 0xff).toByte()
        header[31] = ((byteRate shr 24) and 0xff).toByte()
        header[32] = 2; header[33] = 0
        header[34] = 16; header[35] = 0
        header[36] = 'd'.code.toByte(); header[37] = 'a'.code.toByte()
        header[38] = 't'.code.toByte(); header[39] = 'a'.code.toByte()
        header[40] = (totalAudioLen and 0xff).toByte()
        header[41] = ((totalAudioLen shr 8) and 0xff).toByte()
        header[42] = ((totalAudioLen shr 16) and 0xff).toByte()
        header[43] = ((totalAudioLen shr 24) and 0xff).toByte()

        FileOutputStream(file).use { out ->
            out.write(header)
            out.write(pcmData)
        }
    }
}
