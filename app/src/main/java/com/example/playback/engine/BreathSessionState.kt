package com.example.playback.engine

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.example.R
import com.example.core.util.PresetConstants
import com.example.playback.audio.SoundType

enum class BreathPhase(
    @StringRes val nameResId: Int,
    @StringRes val descResId: Int
) {
    INHALE(R.string.phase_inhale, R.string.phase_desc_inhale),
    HOLD_INHALE(R.string.phase_hold_inhale, R.string.phase_desc_hold_inhale),
    EXHALE(R.string.phase_exhale, R.string.phase_desc_exhale),
    HOLD_EXHALE(R.string.phase_hold_exhale, R.string.phase_desc_hold_exhale),
    FINISHED(R.string.phase_finished, R.string.phase_desc_finished),
    IDLE(R.string.phase_idle, R.string.phase_desc_idle)
}

@Immutable
data class BreathSessionState(
    val presetTitle: String = PresetConstants.CUSTOM_PRESET_TITLE,
    val inhaleSec: Int = PresetConstants.DEFAULT_PHASE_SEC,
    val holdInhaleSec: Int = PresetConstants.DEFAULT_PHASE_SEC,
    val exhaleSec: Int = PresetConstants.DEFAULT_PHASE_SEC,
    val holdExhaleSec: Int = PresetConstants.DEFAULT_PHASE_SEC,
    val sessionMinutes: Int = PresetConstants.DEFAULT_SESSION_MINUTES,
    val currentPhase: BreathPhase = BreathPhase.IDLE,
    val phaseSecondsRemaining: Int = 0,
    val phaseTotalSeconds: Int = 0,
    val totalElapsedSeconds: Int = 0,
    val cycleCount: Int = 0,
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val clickVolume: Float = PresetConstants.DEFAULT_VOLUME,
    val isSoundEnabled: Boolean = true,
    val isVibrationEnabled: Boolean = true,
    val vibrationIntensity: Float = PresetConstants.DEFAULT_VIBRATION_INTENSITY,
    val vibrationDurationScale: Float = PresetConstants.DEFAULT_VIBRATION_DURATION_SCALE,
    val inhaleSound: SoundType = SoundType.CLICK,
    val holdInhaleSound: SoundType = SoundType.CLICK,
    val exhaleSound: SoundType = SoundType.DROP,
    val holdExhaleSound: SoundType = SoundType.CLICK,
    val finishSound: SoundType = SoundType.ZEN_GONG
) {
    val isInfinite: Boolean
        get() = sessionMinutes == 0

    val targetTotalSeconds: Int
        get() = sessionMinutes * 60

    val cycleTotalSeconds: Int
        get() = inhaleSec + holdInhaleSec + exhaleSec + holdExhaleSec
}
