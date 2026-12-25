package com.ultron.assistant.audio

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothHeadset
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioFocusRequest
import android.media.AudioManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AudioSessionRouter(private val context: Context) {
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var focusRequest: AudioFocusRequest? = null
    private var receiverRegistered = false

    private val _bluetoothConnected = MutableStateFlow(false)
    val bluetoothConnected: StateFlow<Boolean> = _bluetoothConnected

    private val btReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            val state = intent?.getIntExtra(BluetoothAdapter.EXTRA_CONNECTION_STATE, -1)
            val connected = state == BluetoothAdapter.STATE_CONNECTED || isBluetoothAudioActive()
            _bluetoothConnected.value = connected
            if (connected) routeToBluetoothIfAvailable()
        }
    }

    fun register() {
        if (receiverRegistered) return
        val filter = IntentFilter().apply {
            addAction(BluetoothHeadset.ACTION_CONNECTION_STATE_CHANGED)
            addAction(AudioManager.ACTION_HEADSET_PLUG)
        }
        context.registerReceiver(btReceiver, filter)
        receiverRegistered = true
        _bluetoothConnected.value = isBluetoothAudioActive()
    }

    fun unregister() {
        if (!receiverRegistered) return
        runCatching { context.unregisterReceiver(btReceiver) }
        receiverRegistered = false
        abandonFocus()
    }

    fun requestVoiceFocus(): Boolean {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
        val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
            .setAudioAttributes(attrs)
            .setOnAudioFocusChangeListener { /* handled by session controller */ }
            .build()
        focusRequest = req
        return audioManager.requestAudioFocus(req) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
    }

    fun abandonFocus() {
        focusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
        focusRequest = null
    }

    fun setWhisperDucking(whispering: Boolean) {
        if (!whispering) return
        val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        if (current > 2) {
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, (current * 0.6f).toInt().coerceAtLeast(1), 0)
        }
    }

    fun isBluetoothAudioActive(): Boolean {
        val outputs = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        return outputs.any {
            it.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO ||
                it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
                it.type == AudioDeviceInfo.TYPE_BLE_HEADSET
        }
    }

    private fun routeToBluetoothIfAvailable() {
        val devices = audioManager.availableCommunicationDevices
        val bt = devices.firstOrNull {
            it.type == AudioDeviceInfo.TYPE_BLE_HEADSET || it.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO
        }
        if (bt != null) {
            audioManager.setCommunicationDevice(bt)
        }
    }
}
