package com.example.ui.state

import androidx.compose.runtime.Immutable
import com.example.core.model.BreathSettingsState
import com.example.core.util.PresetConstants
import com.example.data.BreathPreset
import com.example.playback.audio.SoundType
import com.example.playback.engine.BreathSessionState

@Immutable
data class BreathPresetState(
    val selectedTitle: String = PresetConstants.DEFAULT_PRESET_TITLE,
    val inhaleSec: Int = PresetConstants.DEFAULT_PHASE_SEC,
    val holdInhaleSec: Int = PresetConstants.DEFAULT_PHASE_SEC,
    val exhaleSec: Int = PresetConstants.DEFAULT_PHASE_SEC,
    val holdExhaleSec: Int = PresetConstants.DEFAULT_PHASE_SEC,
    val sessionMinutes: Int = PresetConstants.DEFAULT_SESSION_MINUTES,
    val presetsList: List<BreathPreset> = emptyList()
)

sealed interface ActiveDialogState {
    data object None : ActiveDialogState
    data object SavePreset : ActiveDialogState
    data object PresetsList : ActiveDialogState
    data object Settings : ActiveDialogState
    data class EditPreset(val preset: BreathPreset) : ActiveDialogState
}

@Immutable
data class BreathUiState(
    val preset: BreathPresetState = BreathPresetState(),
    val settings: BreathSettingsState = BreathSettingsState(),
    val session: BreathSessionState = BreathSessionState(),
    val dialogState: ActiveDialogState = ActiveDialogState.None
)

sealed interface BreathUiIntent {
    data class SelectPreset(val preset: BreathPreset) : BreathUiIntent
    data class SetInhale(val sec: Int) : BreathUiIntent
    data class SetHoldInhale(val sec: Int) : BreathUiIntent
    data class SetExhale(val sec: Int) : BreathUiIntent
    data class SetHoldExhale(val sec: Int) : BreathUiIntent
    data class SetSessionMinutes(val mins: Int) : BreathUiIntent
    data class SavePreset(val title: String) : BreathUiIntent
    data class UpdatePreset(val preset: BreathPreset) : BreathUiIntent
    data class DeletePreset(val preset: BreathPreset) : BreathUiIntent
    data class MovePreset(val preset: BreathPreset, val isUp: Boolean) : BreathUiIntent
    data object StartSession : BreathUiIntent
    data object TogglePause : BreathUiIntent
    data object StopSession : BreathUiIntent
    data object SkipPhase : BreathUiIntent
    data class SetAppLanguage(val lang: String) : BreathUiIntent
    data class SetClickVolume(val volume: Float) : BreathUiIntent
    data class SetSoundEnabled(val enabled: Boolean) : BreathUiIntent
    data class SetVibrationEnabled(val enabled: Boolean) : BreathUiIntent
    data class SetVibrationIntensity(val intensity: Float) : BreathUiIntent
    data class SetVibrationDurationScale(val scale: Float) : BreathUiIntent
    data class SetInhaleSound(val type: SoundType) : BreathUiIntent
    data class SetHoldInhaleSound(val type: SoundType) : BreathUiIntent
    data class SetExhaleSound(val type: SoundType) : BreathUiIntent
    data class SetHoldExhaleSound(val type: SoundType) : BreathUiIntent
    data class SetFinishSound(val type: SoundType) : BreathUiIntent
    data class PreviewSound(val type: SoundType) : BreathUiIntent
    data class PreviewVibration(val intensity: Float, val durationScale: Float) : BreathUiIntent
    data class ShowDialog(val dialog: ActiveDialogState) : BreathUiIntent
    data object DismissDialog : BreathUiIntent
}
