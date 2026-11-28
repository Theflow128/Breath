package com.example.core.model

import androidx.compose.runtime.Immutable
import com.example.core.util.PresetConstants
import com.example.playback.audio.SoundType

@Immutable
data class BreathSettingsState(
    val appLanguage: String = "en",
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
)
