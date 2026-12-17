package com.example.audio

import android.content.Context
import android.content.pm.PackageManager
import android.media.midi.MidiDevice
import android.media.midi.MidiDeviceInfo
import android.media.midi.MidiManager
import android.media.midi.MidiOutputPort
import android.media.midi.MidiReceiver
import android.os.Handler
import android.os.Looper
import com.example.data.InstrumentTimbre
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class MidiStatusState(
    val isSupported: Boolean = false,
    val connectedDevices: List<String> = emptyList(),
    val lastMidiNote: String? = null,
    val statusText: String = "Escaneando dispositivos MIDI..."
)

class MidiConnectionHelper(private val context: Context) {
    private val midiManager: MidiManager? =
        if (context.packageManager.hasSystemFeature(PackageManager.FEATURE_MIDI)) {
            context.getSystemService(Context.MIDI_SERVICE) as? MidiManager
        } else null

    private val _state = MutableStateFlow(
        MidiStatusState(
            isSupported = midiManager != null,
            statusText = if (midiManager != null) {
                "Listo para conectar teclados o controladores MIDI USB/BLE"
            } else {
                "Este dispositivo no reporta hardware MIDI nativo (puedes usar el teclado táctil)"
            }
        )
    )
    val state: StateFlow<MidiStatusState> = _state.asStateFlow()

    private var activeDevice: MidiDevice? = null
    private var activePort: MidiOutputPort? = null
    var activeTimbre: InstrumentTimbre = InstrumentTimbre.PIANO

    @Suppress("DEPRECATION")
    fun refreshDevices() {
        val mgr = midiManager ?: return
        val devices = mgr.devices.toList()
        val names = devices.map { info ->
            val props = info.properties
            props.getString(MidiDeviceInfo.PROPERTY_NAME)
                ?: props.getString(MidiDeviceInfo.PROPERTY_PRODUCT)
                ?: "Dispositivo MIDI #${info.id}"
        }
        _state.value = _state.value.copy(
            connectedDevices = names,
            statusText = if (names.isEmpty()) {
                "Ningún controlador MIDI conectado. Conecta un teclado por USB OTG."
            } else {
                "${names.size} dispositivo(s) MIDI detectado(s)"
            }
        )
        devices.firstOrNull { it.outputPortCount > 0 }?.let { info ->
            connectToDevice(mgr, info)
        }
    }

    private fun connectToDevice(mgr: MidiManager, info: MidiDeviceInfo) {
        if (activeDevice != null) return
        mgr.openDevice(info, { device ->
            activeDevice = device
            if (device != null && info.outputPortCount > 0) {
                val port = device.openOutputPort(0)
                activePort = port
                port?.connect(object : MidiReceiver() {
                    override fun onSend(msg: ByteArray, offset: Int, count: Int, timestamp: Long) {
                        if (count >= 3) {
                            val status = msg[offset].toInt() and 0xF0
                            val note = msg[offset + 1].toInt() and 0x7F
                            val velocity = msg[offset + 2].toInt() and 0x7F
                            if (status == 0x90 && velocity > 0) {
                                InstrumentSoundEngine.playNote(note, activeTimbre, 450, (velocity / 127f).coerceIn(0.3f, 1f))
                                _state.value = _state.value.copy(
                                    lastMidiNote = InstrumentSoundEngine.midiToNoteName(note)
                                )
                            }
                        }
                    }
                })
            }
        }, Handler(Looper.getMainLooper()))
    }

    fun release() {
        try {
            activePort?.close()
            activeDevice?.close()
        } catch (_: Exception) {
        }
        activePort = null
        activeDevice = null
    }
}
