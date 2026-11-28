package com.example.playback.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.ServiceInfo
import android.content.res.Configuration
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.SystemClock
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.example.MainActivity
import com.example.R
import com.example.core.util.PresetConstants
import com.example.core.util.TimeFormatter
import com.example.core.util.getLocalizedPresetTitle
import com.example.playback.audio.SoundAndHapticManager
import com.example.playback.audio.SoundType
import com.example.playback.engine.BreathEngine
import com.example.playback.engine.BreathPhase
import com.example.playback.engine.BreathSessionState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale

class BreathService : Service() {

    private val binder = LocalBinder()
    private val serviceJob = SupervisorJob()
    private val timerScope = CoroutineScope(Dispatchers.Default + serviceJob)

    private var timerJob: Job? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private lateinit var soundAndHapticManager: SoundAndHapticManager

    private val settingsPrefs: SharedPreferences by lazy {
        getSharedPreferences("breathing_settings", Context.MODE_PRIVATE)
    }

    private val notificationManager: NotificationManager by lazy {
        getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    }

    private var cachedLanguage: String? = null
    private var cachedLocalizedContext: Context? = null

    private val contentPendingIntent: PendingIntent by lazy {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private val togglePausePendingIntent: PendingIntent by lazy {
        val intent = Intent(this, BreathService::class.java).apply {
            action = ACTION_TOGGLE_PAUSE
        }
        PendingIntent.getService(
            this,
            1,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private val stopPendingIntent: PendingIntent by lazy {
        val intent = Intent(this, BreathService::class.java).apply {
            action = ACTION_STOP
        }
        PendingIntent.getService(
            this,
            2,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private val _sessionState = MutableStateFlow(BreathSessionState())
    val sessionState: StateFlow<BreathSessionState> = _sessionState.asStateFlow()

    inner class LocalBinder : Binder() {
        fun getService(): BreathService = this@BreathService
    }

    override fun onCreate() {
        super.onCreate()
        soundAndHapticManager = SoundAndHapticManager(this)
        createNotificationChannel()

        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "BreathService::WakeLock")
    }

    override fun onBind(intent: Intent?): IBinder = binder

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val title = intent.getStringExtra(EXTRA_TITLE) ?: PresetConstants.DEFAULT_PRESET_TITLE
                val inhale = intent.getIntExtra(EXTRA_INHALE, PresetConstants.DEFAULT_PHASE_SEC)
                val holdInhale = intent.getIntExtra(EXTRA_HOLD_INHALE, PresetConstants.DEFAULT_PHASE_SEC)
                val exhale = intent.getIntExtra(EXTRA_EXHALE, PresetConstants.DEFAULT_PHASE_SEC)
                val holdExhale = intent.getIntExtra(EXTRA_HOLD_EXHALE, PresetConstants.DEFAULT_PHASE_SEC)
                val minutes = intent.getIntExtra(EXTRA_MINUTES, PresetConstants.DEFAULT_SESSION_MINUTES)
                val vol = intent.getFloatExtra(EXTRA_VOLUME, PresetConstants.DEFAULT_VOLUME)
                val sound = intent.getBooleanExtra(EXTRA_SOUND, true)
                val vibe = intent.getBooleanExtra(EXTRA_VIBE, true)
                val vibrationIntensity = intent.getFloatExtra(
                    EXTRA_VIBE_INTENSITY,
                    PresetConstants.DEFAULT_VIBRATION_INTENSITY
                )
                val vibrationDurationScale = intent.getFloatExtra(
                    EXTRA_VIBE_DURATION,
                    PresetConstants.DEFAULT_VIBRATION_DURATION_SCALE
                )
                val inhaleSoundName = intent.getStringExtra(EXTRA_INHALE_SOUND)
                val holdInhaleSoundName = intent.getStringExtra(EXTRA_HOLD_INHALE_SOUND)
                val exhaleSoundName = intent.getStringExtra(EXTRA_EXHALE_SOUND)
                val holdExhaleSoundName = intent.getStringExtra(EXTRA_HOLD_EXHALE_SOUND)
                val finishSoundName = intent.getStringExtra(EXTRA_FINISH_SOUND)

                startSession(
                    title = title,
                    inhaleSec = inhale,
                    holdInhaleSec = holdInhale,
                    exhaleSec = exhale,
                    holdExhaleSec = holdExhale,
                    sessionMinutes = minutes,
                    clickVolume = vol,
                    isSoundEnabled = sound,
                    isVibrationEnabled = vibe,
                    vibrationIntensity = vibrationIntensity,
                    vibrationDurationScale = vibrationDurationScale,
                    inhaleSound = SoundType.fromString(inhaleSoundName),
                    holdInhaleSound = SoundType.fromString(holdInhaleSoundName),
                    exhaleSound = if (exhaleSoundName != null) SoundType.fromString(exhaleSoundName) else SoundType.DROP,
                    holdExhaleSound = SoundType.fromString(holdExhaleSoundName),
                    finishSound = if (finishSoundName != null) SoundType.fromString(finishSoundName) else SoundType.ZEN_GONG
                )
            }
            ACTION_TOGGLE_PAUSE -> {
                if (_sessionState.value.isPaused) {
                    resumeSession()
                } else {
                    pauseSession()
                }
            }
            ACTION_STOP -> stopSession()
        }
        return START_NOT_STICKY
    }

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
        vibrationIntensity: Float = PresetConstants.DEFAULT_VIBRATION_INTENSITY,
        vibrationDurationScale: Float = PresetConstants.DEFAULT_VIBRATION_DURATION_SCALE,
        inhaleSound: SoundType = SoundType.CLICK,
        holdInhaleSound: SoundType = SoundType.CLICK,
        exhaleSound: SoundType = SoundType.DROP,
        holdExhaleSound: SoundType = SoundType.CLICK,
        finishSound: SoundType = SoundType.ZEN_GONG
    ) {
        timerJob?.cancel()

        val initialState = BreathEngine.createInitialState(
            title = title,
            inhaleSec = inhaleSec,
            holdInhaleSec = holdInhaleSec,
            exhaleSec = exhaleSec,
            holdExhaleSec = holdExhaleSec,
            sessionMinutes = sessionMinutes,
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
        _sessionState.value = initialState

        val targetDurationSec = if (sessionMinutes > 0) sessionMinutes * 60 else 60 * 60
        acquireWakeLock((targetDurationSec + 30) * 1000L)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ServiceCompat.startForeground(
                    this,
                    NOTIFICATION_ID,
                    buildNotification(initialState),
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                    } else {
                        0
                    }
                )
            } else {
                startForeground(NOTIFICATION_ID, buildNotification(initialState))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start foreground service", e)
        }

        triggerPhaseFeedback(BreathPhase.INHALE, initialState)
        runTimerLoop()
    }

    fun pauseSession() {
        val current = _sessionState.value
        if (!current.isRunning || current.isPaused) return
        val pausedState = current.copy(isPaused = true)
        _sessionState.value = pausedState
        timerJob?.cancel()
        releaseWakeLock()
        updateNotification(pausedState)
    }

    fun resumeSession() {
        val current = _sessionState.value
        if (!current.isRunning || !current.isPaused) return
        val remainingSec = if (current.sessionMinutes > 0) {
            val totalSec = current.sessionMinutes * 60
            (totalSec - current.totalElapsedSeconds).coerceAtLeast(30)
        } else {
            30 * 60
        }
        acquireWakeLock((remainingSec + 15) * 1000L)
        val resumedState = current.copy(isPaused = false)
        _sessionState.value = resumedState
        runTimerLoop()
        updateNotification(resumedState)
    }

    fun stopSession() {
        timerJob?.cancel()
        releaseWakeLock()
        _sessionState.value = _sessionState.value.copy(
            isRunning = false,
            isPaused = false,
            currentPhase = BreathPhase.IDLE
        )
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    fun skipPhase() {
        val current = _sessionState.value
        if (!current.isRunning) return
        val newState = BreathEngine.skipToNextPhase(current)
        _sessionState.value = newState
        triggerPhaseFeedback(newState.currentPhase, newState)
        updateNotification(newState)
    }

    fun updateSettings(
        clickVolume: Float,
        isSoundEnabled: Boolean,
        isVibrationEnabled: Boolean,
        vibrationIntensity: Float = _sessionState.value.vibrationIntensity,
        vibrationDurationScale: Float = _sessionState.value.vibrationDurationScale,
        inhaleSound: SoundType = _sessionState.value.inhaleSound,
        holdInhaleSound: SoundType = _sessionState.value.holdInhaleSound,
        exhaleSound: SoundType = _sessionState.value.exhaleSound,
        holdExhaleSound: SoundType = _sessionState.value.holdExhaleSound,
        finishSound: SoundType = _sessionState.value.finishSound
    ) {
        _sessionState.value = _sessionState.value.copy(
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
    }

    fun previewSound(soundType: SoundType, volume: Float? = null) {
        soundAndHapticManager.playSound(soundType, volume ?: _sessionState.value.clickVolume)
    }

    fun previewVibration(intensity: Float, durationScale: Float) {
        soundAndHapticManager.previewVibration(intensity, durationScale)
    }

    private fun runTimerLoop() {
        timerJob?.cancel()
        timerJob = timerScope.launch {
            var nextTickTime = SystemClock.elapsedRealtime() + TICK_INTERVAL_MS
            while (isActive) {
                val current = _sessionState.value
                if (!current.isRunning || current.isPaused) break

                val now = SystemClock.elapsedRealtime()
                val sleepTime = (nextTickTime - now).coerceAtLeast(0L)
                if (sleepTime > 0L) {
                    delay(sleepTime)
                }

                val activeState = _sessionState.value
                if (!isActive || !activeState.isRunning || activeState.isPaused) {
                    break
                }

                val afterSleep = SystemClock.elapsedRealtime()
                nextTickTime = maxOf(nextTickTime + TICK_INTERVAL_MS, afterSleep + TICK_INTERVAL_MS)

                when (val result = BreathEngine.processTick(activeState)) {
                    is BreathEngine.TickResult.Progress -> {
                        _sessionState.value = result.newState
                    }
                    is BreathEngine.TickResult.PhaseTransition -> {
                        _sessionState.value = result.newState
                        triggerPhaseFeedback(result.newPhase, result.newState)
                        updateNotification(result.newState)
                    }
                    is BreathEngine.TickResult.Completed -> {
                        onSessionComplete(result.newState)
                        break
                    }
                }
            }
        }
    }

    private fun triggerPhaseFeedback(phase: BreathPhase, state: BreathSessionState) {
        val vol = state.clickVolume

        if (state.isSoundEnabled) {
            when (phase) {
                BreathPhase.INHALE -> soundAndHapticManager.playSound(state.inhaleSound, vol)
                BreathPhase.HOLD_INHALE -> soundAndHapticManager.playSound(state.holdInhaleSound, vol)
                BreathPhase.EXHALE -> soundAndHapticManager.playSound(state.exhaleSound, vol)
                BreathPhase.HOLD_EXHALE -> soundAndHapticManager.playSound(state.holdExhaleSound, vol)
                BreathPhase.FINISHED -> soundAndHapticManager.playSound(state.finishSound, vol)
                BreathPhase.IDLE -> Unit
            }
        }

        if (state.isVibrationEnabled) {
            val intensity = state.vibrationIntensity
            val durationScale = state.vibrationDurationScale
            when (phase) {
                BreathPhase.INHALE -> soundAndHapticManager.vibrateInhale(intensity, durationScale)
                BreathPhase.HOLD_INHALE -> soundAndHapticManager.vibrateHold(intensity, durationScale)
                BreathPhase.EXHALE -> soundAndHapticManager.vibrateExhale(intensity, durationScale)
                BreathPhase.HOLD_EXHALE -> soundAndHapticManager.vibrateHold(intensity, durationScale)
                BreathPhase.FINISHED -> soundAndHapticManager.vibrateFinish(intensity, durationScale)
                BreathPhase.IDLE -> Unit
            }
        }
    }

    private fun onSessionComplete(completedState: BreathSessionState) {
        timerJob?.cancel()
        releaseWakeLock()
        _sessionState.value = completedState

        triggerPhaseFeedback(BreathPhase.FINISHED, completedState)
        updateNotification(completedState)
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_DETACH)
    }

    @Synchronized
    private fun getLocalizedContext(): Context {
        val lang = settingsPrefs.getString("app_language", "en") ?: "en"
        val normalizedLang = if (lang.lowercase() == "ru") "ru" else "en"
        val existing = cachedLocalizedContext
        if (existing != null && cachedLanguage == normalizedLang) {
            return existing
        }
        val locale = Locale(normalizedLang)
        val config = Configuration(resources.configuration)
        config.setLocale(locale)
        val localized = createConfigurationContext(config)
        cachedLanguage = normalizedLang
        cachedLocalizedContext = localized
        return localized
    }

    private fun buildNotification(state: BreathSessionState): Notification {
        val locCtx = getLocalizedContext()
        val timeStr = TimeFormatter.formatMmSs(state.totalElapsedSeconds)
        val presetTitleLocalized = getLocalizedPresetTitle(locCtx, state.presetTitle)
        val phaseLabel = locCtx.getString(state.currentPhase.nameResId)
        val titleText = "$presetTitleLocalized • $phaseLabel"

        val contentText = if (state.currentPhase == BreathPhase.FINISHED) {
            locCtx.getString(R.string.notif_session_completed, timeStr)
        } else {
            val secUnit = locCtx.getString(R.string.unit_sec_short)
            locCtx.getString(
                R.string.notif_session_status,
                phaseLabel,
                state.phaseSecondsRemaining,
                secUnit,
                state.cycleCount,
                timeStr
            )
        }

        val pauseResumeLabel = if (state.isPaused) {
            locCtx.getString(R.string.action_resume)
        } else {
            locCtx.getString(R.string.action_pause)
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(titleText)
            .setContentText(contentText)
            .setSmallIcon(R.drawable.ic_stat_breathing)
            .setOngoing(state.isRunning)
            .setOnlyAlertOnce(true)
            .setContentIntent(contentPendingIntent)
            .addAction(
                android.R.drawable.ic_media_pause,
                pauseResumeLabel,
                togglePausePendingIntent
            )
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                locCtx.getString(R.string.action_stop),
                stopPendingIntent
            )
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun updateNotification(state: BreathSessionState) {
        notificationManager.notify(NOTIFICATION_ID, buildNotification(state))
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val locCtx = getLocalizedContext()
            val channel = NotificationChannel(
                CHANNEL_ID,
                locCtx.getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = locCtx.getString(R.string.notif_channel_desc)
                setSound(null, null)
                enableVibration(false)
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun acquireWakeLock(timeoutMs: Long = 60 * 60 * 1000L) {
        runCatching {
            if (wakeLock?.isHeld == true) {
                wakeLock?.release()
            }
            wakeLock?.acquire(timeoutMs)
        }.onFailure { e ->
            Log.e(TAG, "Failed to acquire wakeLock", e)
        }
    }

    private fun releaseWakeLock() {
        runCatching {
            if (wakeLock?.isHeld == true) {
                wakeLock?.release()
            }
        }.onFailure { e ->
            Log.e(TAG, "Failed to release wakeLock", e)
        }
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        if (!_sessionState.value.isRunning) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceJob.cancel()
        releaseWakeLock()
        soundAndHapticManager.release()
    }

    companion object {
        private const val TAG = "BreathService"
        private const val TICK_INTERVAL_MS = 1000L

        const val CHANNEL_ID = "breathing_service_channel"
        const val NOTIFICATION_ID = 1001

        const val ACTION_START = "com.example.action.START_SESSION"
        const val ACTION_TOGGLE_PAUSE = "com.example.action.TOGGLE_PAUSE"
        const val ACTION_STOP = "com.example.action.STOP_SESSION"

        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_INHALE = "extra_inhale"
        const val EXTRA_HOLD_INHALE = "extra_hold_inhale"
        const val EXTRA_EXHALE = "extra_exhale"
        const val EXTRA_HOLD_EXHALE = "extra_hold_exhale"
        const val EXTRA_MINUTES = "extra_minutes"
        const val EXTRA_VOLUME = "extra_volume"
        const val EXTRA_SOUND = "extra_sound"
        const val EXTRA_VIBE = "extra_vibe"
        const val EXTRA_VIBE_INTENSITY = "extra_vibe_intensity"
        const val EXTRA_VIBE_DURATION = "extra_vibe_duration"
        const val EXTRA_INHALE_SOUND = "extra_inhale_sound"
        const val EXTRA_HOLD_INHALE_SOUND = "extra_hold_inhale_sound"
        const val EXTRA_EXHALE_SOUND = "extra_exhale_sound"
        const val EXTRA_HOLD_EXHALE_SOUND = "extra_hold_exhale_sound"
        const val EXTRA_FINISH_SOUND = "extra_finish_sound"
    }
}
