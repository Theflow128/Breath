package com.example.playback.service

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Build
import android.os.IBinder
import androidx.core.content.ContextCompat
import com.example.playback.audio.SoundType
import com.example.playback.engine.BreathSessionState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

interface SessionManager {
    val sessionState: StateFlow<BreathSessionState>
    fun startSession(
        title: String,
        inhaleSec: Int,
        holdInhaleSec: Int,
        exhaleSec: Int,
        holdExhaleSec: Int,
        sessionMinutes: Int,
        clickVolume: Float,
        isSoundEnabled: Boolean,
        isVibrationEnabled: Boolean,
        vibrationIntensity: Float,
        vibrationDurationScale: Float,
        inhaleSound: SoundType,
        holdInhaleSound: SoundType,
        exhaleSound: SoundType,
        holdExhaleSound: SoundType,
        finishSound: SoundType
    )
    fun togglePause()
    fun stopSession()
    fun skipPhase()
    fun previewSound(type: SoundType, volume: Float? = null)
    fun previewVibration(intensity: Float, durationScale: Float)
    fun updateSettings(
        clickVolume: Float,
        isSoundEnabled: Boolean,
        isVibrationEnabled: Boolean,
        vibrationIntensity: Float,
        vibrationDurationScale: Float,
        inhaleSound: SoundType,
        holdInhaleSound: SoundType,
        exhaleSound: SoundType,
        holdExhaleSound: SoundType,
        finishSound: SoundType
    )
    fun release()
}

class SessionManagerImpl(
    private val application: Application
) : SessionManager {

    private val managerScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var stateCollectorJob: Job? = null

    private val _sessionState = MutableStateFlow(BreathSessionState())
    override val sessionState: StateFlow<BreathSessionState> = _sessionState.asStateFlow()

    private var breathService: BreathService? = null
    private var isBound = false
    private var pendingSettings: PendingSettings? = null

    private data class PendingSettings(
        val clickVolume: Float,
        val isSoundEnabled: Boolean,
        val isVibrationEnabled: Boolean,
        val vibrationIntensity: Float,
        val vibrationDurationScale: Float,
        val inhaleSound: SoundType,
        val holdInhaleSound: SoundType,
        val exhaleSound: SoundType,
        val holdExhaleSound: SoundType,
        val finishSound: SoundType
    )

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as? BreathService.LocalBinder ?: return
            val s = binder.getService()
            breathService = s
            isBound = true

            pendingSettings?.let { pending ->
                if (!s.sessionState.value.isRunning) {
                    s.updateSettings(
                        clickVolume = pending.clickVolume,
                        isSoundEnabled = pending.isSoundEnabled,
                        isVibrationEnabled = pending.isVibrationEnabled,
                        vibrationIntensity = pending.vibrationIntensity,
                        vibrationDurationScale = pending.vibrationDurationScale,
                        inhaleSound = pending.inhaleSound,
                        holdInhaleSound = pending.holdInhaleSound,
                        exhaleSound = pending.exhaleSound,
                        holdExhaleSound = pending.holdExhaleSound,
                        finishSound = pending.finishSound
                    )
                }
            }

            stateCollectorJob?.cancel()
            stateCollectorJob = managerScope.launch {
                s.sessionState.collectLatest { state ->
                    _sessionState.value = state
                }
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            stateCollectorJob?.cancel()
            stateCollectorJob = null
            breathService = null
            isBound = false
        }
    }

    init {
        bindService()
    }

    private fun bindService() {
        val intent = Intent(application, BreathService::class.java)
        application.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
    }

    override fun startSession(
        title: String,
        inhaleSec: Int,
        holdInhaleSec: Int,
        exhaleSec: Int,
        holdExhaleSec: Int,
        sessionMinutes: Int,
        clickVolume: Float,
        isSoundEnabled: Boolean,
        isVibrationEnabled: Boolean,
        vibrationIntensity: Float,
        vibrationDurationScale: Float,
        inhaleSound: SoundType,
        holdInhaleSound: SoundType,
        exhaleSound: SoundType,
        holdExhaleSound: SoundType,
        finishSound: SoundType
    ) {
        val intent = Intent(application, BreathService::class.java).apply {
            action = BreathService.ACTION_START
            putExtra(BreathService.EXTRA_TITLE, title)
            putExtra(BreathService.EXTRA_INHALE, inhaleSec)
            putExtra(BreathService.EXTRA_HOLD_INHALE, holdInhaleSec)
            putExtra(BreathService.EXTRA_EXHALE, exhaleSec)
            putExtra(BreathService.EXTRA_HOLD_EXHALE, holdExhaleSec)
            putExtra(BreathService.EXTRA_MINUTES, sessionMinutes)
            putExtra(BreathService.EXTRA_VOLUME, clickVolume)
            putExtra(BreathService.EXTRA_SOUND, isSoundEnabled)
            putExtra(BreathService.EXTRA_VIBE, isVibrationEnabled)
            putExtra(BreathService.EXTRA_VIBE_INTENSITY, vibrationIntensity)
            putExtra(BreathService.EXTRA_VIBE_DURATION, vibrationDurationScale)
            putExtra(BreathService.EXTRA_INHALE_SOUND, inhaleSound.name)
            putExtra(BreathService.EXTRA_HOLD_INHALE_SOUND, holdInhaleSound.name)
            putExtra(BreathService.EXTRA_EXHALE_SOUND, exhaleSound.name)
            putExtra(BreathService.EXTRA_HOLD_EXHALE_SOUND, holdExhaleSound.name)
            putExtra(BreathService.EXTRA_FINISH_SOUND, finishSound.name)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            ContextCompat.startForegroundService(application, intent)
        } else {
            application.startService(intent)
        }
    }

    override fun togglePause() {
        breathService?.let {
            if (it.sessionState.value.isPaused) {
                it.resumeSession()
            } else {
                it.pauseSession()
            }
        }
    }

    override fun stopSession() {
        breathService?.stopSession()
    }

    override fun skipPhase() {
        breathService?.skipPhase()
    }

    override fun previewSound(type: SoundType, volume: Float?) {
        breathService?.previewSound(type, volume)
    }

    override fun previewVibration(intensity: Float, durationScale: Float) {
        breathService?.previewVibration(intensity, durationScale)
    }

    override fun updateSettings(
        clickVolume: Float,
        isSoundEnabled: Boolean,
        isVibrationEnabled: Boolean,
        vibrationIntensity: Float,
        vibrationDurationScale: Float,
        inhaleSound: SoundType,
        holdInhaleSound: SoundType,
        exhaleSound: SoundType,
        holdExhaleSound: SoundType,
        finishSound: SoundType
    ) {
        pendingSettings = PendingSettings(
            clickVolume = clickVolume,
            isSoundEnabled = isSoundEnabled,
            isVibrationEnabled = isVibrationEnabled,
            vibrationIntensity = vibrationIntensity,
            vibrationDurationScale = vibrationDurationScale,
            inhaleSound = inhaleSound,
            holdInhaleSound = holdInhaleSound,
            exhaleSound = exhaleSound,
            holdExhaleSound = holdExhaleSound,
            finishSound = finishSound
        )
        breathService?.updateSettings(
            clickVolume,
            isSoundEnabled,
            isVibrationEnabled,
            vibrationIntensity,
            vibrationDurationScale,
            inhaleSound,
            holdInhaleSound,
            exhaleSound,
            holdExhaleSound,
            finishSound
        )
    }

    override fun release() {
        stateCollectorJob?.cancel()
        stateCollectorJob = null
        if (isBound) {
            runCatching { application.unbindService(serviceConnection) }
            isBound = false
        }
        breathService = null
        managerScope.cancel()
    }
}
