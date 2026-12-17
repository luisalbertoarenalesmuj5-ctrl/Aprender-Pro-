package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.data.InstrumentTimbre
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

object InstrumentSoundEngine {
    private const val SAMPLE_RATE = 44100
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    @Volatile
    var soundEnabled: Boolean = true

    fun midiToFrequency(midi: Int): Double = 440.0 * 2.0.pow((midi - 69) / 12.0)

    fun midiToNoteName(midi: Int): String {
        val names = listOf("Do", "Do#", "Re", "Re#", "Mi", "Fa", "Fa#", "Sol", "Sol#", "La", "La#", "Si")
        val note = names[((midi % 12) + 12) % 12]
        val octave = (midi / 12) - 1
        return "$note$octave"
    }

    fun playNote(midi: Int, timbre: InstrumentTimbre = InstrumentTimbre.PIANO, durationMs: Int = 520, volume: Float = 0.85f) {
        if (!soundEnabled) return
        scope.launch {
            val samples = synthesizeNotes(listOf(midi), timbre, durationMs, volume)
            playPcm(samples)
        }
    }

    fun playChord(midiNotes: List<Int>, timbre: InstrumentTimbre = InstrumentTimbre.PIANO, durationMs: Int = 850, volume: Float = 0.8f) {
        if (!soundEnabled || midiNotes.isEmpty()) return
        scope.launch {
            val samples = synthesizeNotes(midiNotes, timbre, durationMs, volume)
            playPcm(samples)
        }
    }

    fun playMetronomeClick(accented: Boolean) {
        if (!soundEnabled) return
        scope.launch {
            val count = (SAMPLE_RATE * 0.045).toInt()
            val buf = ShortArray(count)
            val freq = if (accented) 1320.0 else 880.0
            for (i in 0 until count) {
                val t = i.toDouble() / SAMPLE_RATE
                val env = exp(-t * 95.0)
                val s = sin(2.0 * PI * freq * t) * env * 0.75
                buf[i] = (s * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            playPcm(buf)
        }
    }

    fun playDrumHit(drumMidi: Int, volume: Float = 0.9f) {
        if (!soundEnabled) return
        scope.launch {
            val samples = synthesizeDrum(drumMidi, volume)
            playPcm(samples)
        }
    }

    private fun synthesizeDrum(midi: Int, volume: Float): ShortArray {
        val durationSec = when (midi) {
            49 -> 0.45 // crash
            36 -> 0.22 // kick
            else -> 0.16
        }
        val count = (SAMPLE_RATE * durationSec).toInt()
        val buf = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val sample = when (midi) {
                36 -> { // Kick: pitch drop 135Hz -> 46Hz
                    val f = 46.0 + 95.0 * exp(-t * 28.0)
                    sin(2.0 * PI * f * t) * exp(-t * 14.0)
                }
                38, 40 -> { // Snare / Slap
                    val body = sin(2.0 * PI * 185.0 * t) * exp(-t * 22.0)
                    val noise = (Random.nextDouble() * 2.0 - 1.0) * exp(-t * 26.0)
                    body * 0.45 + noise * 0.65
                }
                42, 54 -> { // Hi-hat / Tambourine
                    val metallic = sin(2.0 * PI * 5400.0 * t) * 0.25 + (Random.nextDouble() * 2.0 - 1.0) * 0.75
                    metallic * exp(-t * 48.0)
                }
                49 -> { // Crash cymbal
                    val metallic = (Random.nextDouble() * 2.0 - 1.0) * 0.8 + sin(2.0 * PI * 3200.0 * t) * 0.2
                    metallic * exp(-t * 7.5)
                }
                75 -> { // Clave
                    sin(2.0 * PI * 2450.0 * t) * exp(-t * 45.0)
                }
                else -> { // Tom
                    val f = 110.0 + 45.0 * exp(-t * 18.0)
                    sin(2.0 * PI * f * t) * exp(-t * 14.0)
                }
            }
            val scaled = (sample * volume).coerceIn(-1.0, 1.0)
            buf[i] = (scaled * Short.MAX_VALUE).toInt().toShort()
        }
        return buf
    }

    private fun synthesizeNotes(
        midiNotes: List<Int>,
        timbre: InstrumentTimbre,
        durationMs: Int,
        volume: Float
    ): ShortArray {
        if (timbre == InstrumentTimbre.DRUMS || timbre == InstrumentTimbre.PERCUSSION) {
            if (midiNotes.size == 1 && midiNotes[0] in listOf(36, 38, 40, 42, 45, 49, 54, 75)) {
                return synthesizeDrum(midiNotes[0], volume)
            }
        }
        val count = (SAMPLE_RATE * (durationMs / 1000.0)).toInt().coerceAtLeast(512)
        val mix = DoubleArray(count)
        val normFactor = 1.0 / kotlin.math.sqrt(midiNotes.size.toDouble().coerceAtLeast(1.0))

        for (midi in midiNotes) {
            val freq = midiToFrequency(midi)
            for (i in 0 until count) {
                val t = i.toDouble() / SAMPLE_RATE
                val progress = i.toDouble() / count
                val release = if (progress > 0.82) (1.0 - (progress - 0.82) / 0.18).coerceIn(0.0, 1.0) else 1.0
                val attack = (t / 0.015).coerceIn(0.0, 1.0)

                val wave = when (timbre) {
                    InstrumentTimbre.PIANO -> {
                        val env = exp(-t * 4.2) * attack * release
                        (sin(2 * PI * freq * t) + 0.45 * sin(2 * PI * freq * 2 * t) + 0.18 * sin(2 * PI * freq * 3 * t)) * env
                    }
                    InstrumentTimbre.ACOUSTIC_GUITAR, InstrumentTimbre.UKULELE, InstrumentTimbre.HARP -> {
                        val decay = if (timbre == InstrumentTimbre.HARP) 2.8 else 5.2
                        val env = exp(-t * decay) * attack * release
                        (sin(2 * PI * freq * t) + 0.55 * sin(2 * PI * freq * 2 * t) * exp(-t * 3.0) + 0.25 * sin(2 * PI * freq * 3 * t) * exp(-t * 6.0)) * env
                    }
                    InstrumentTimbre.ELECTRIC_GUITAR -> {
                        val env = exp(-t * 3.0) * attack * release
                        val raw = sin(2 * PI * freq * t) + 0.5 * sin(2 * PI * freq * 2 * t) + 0.3 * sin(2 * PI * freq * 3 * t)
                        tanh(raw * 2.2) * 0.65 * env
                    }
                    InstrumentTimbre.ELECTRIC_BASS -> {
                        val env = exp(-t * 3.5) * attack * release
                        (sin(2 * PI * freq * t) * 1.1 + 0.4 * sin(2 * PI * freq * 2 * t)) * env
                    }
                    InstrumentTimbre.VIOLIN -> {
                        val bowAttack = (t / 0.08).coerceIn(0.0, 1.0)
                        val vibrato = 1.0 + 0.005 * sin(2 * PI * 5.5 * t)
                        val f = freq * vibrato
                        val saw = (sin(2 * PI * f * t) + 0.48 * sin(2 * PI * f * 2 * t) + 0.28 * sin(2 * PI * f * 3 * t) + 0.16 * sin(2 * PI * f * 4 * t)) * 0.6
                        saw * bowAttack * release
                    }
                    InstrumentTimbre.SAXOPHONE, InstrumentTimbre.TRUMPET -> {
                        val brassAttack = (t / 0.05).coerceIn(0.0, 1.0)
                        val vibrato = 1.0 + 0.004 * sin(2 * PI * 5.0 * t)
                        val f = freq * vibrato
                        val harmonics = sin(2 * PI * f * t) + 0.6 * sin(2 * PI * f * 2 * t) + 0.45 * sin(2 * PI * f * 3 * t) + 0.25 * sin(2 * PI * f * 4 * t)
                        harmonics * 0.52 * brassAttack * release
                    }
                    InstrumentTimbre.FLUTE -> {
                        val breathAttack = (t / 0.06).coerceIn(0.0, 1.0)
                        val breathNoise = (Random.nextDouble() * 2.0 - 1.0) * 0.03
                        (sin(2 * PI * freq * t) + 0.18 * sin(2 * PI * freq * 2 * t) + breathNoise) * breathAttack * release
                    }
                    InstrumentTimbre.ACCORDION, InstrumentTimbre.ORGAN -> {
                        val organAttack = (t / 0.025).coerceIn(0.0, 1.0)
                        (sin(2 * PI * freq * t) + 0.5 * sin(2 * PI * freq * 2 * t) + 0.35 * sin(2 * PI * freq * 4 * t)) * 0.55 * organAttack * release
                    }
                    InstrumentTimbre.KEYBOARD -> {
                        val padAttack = (t / 0.09).coerceIn(0.0, 1.0)
                        val detune = sin(2 * PI * (freq * 1.003) * t)
                        (sin(2 * PI * freq * t) * 0.6 + detune * 0.4 + 0.2 * sin(2 * PI * freq * 2 * t)) * padAttack * release
                    }
                    InstrumentTimbre.DRUMS, InstrumentTimbre.PERCUSSION -> {
                        sin(2 * PI * freq * t) * exp(-t * 8.0) * release
                    }
                }
                mix[i] += wave * normFactor
            }
        }

        val out = ShortArray(count)
        for (i in 0 until count) {
            val s = (mix[i] * volume * 0.72).coerceIn(-1.0, 1.0)
            out[i] = (s * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun playPcm(samples: ShortArray) {
        if (samples.isEmpty()) return
        val minBuf = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(samples.size * 2)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(maxOf(minBuf, samples.size * 2))
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        try {
            track.write(samples, 0, samples.size)
            track.play()
            val sleepMs = ((samples.size.toDouble() / SAMPLE_RATE) * 1000.0).toLong() + 40L
            Thread.sleep(sleepMs)
        } catch (_: Exception) {
        } finally {
            try {
                track.stop()
            } catch (_: Exception) {
            }
            track.release()
        }
    }
}
