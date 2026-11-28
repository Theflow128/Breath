package com.example.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.BreathApp
import com.example.core.util.PresetConstants
import com.example.data.BreathPreset
import com.example.data.repository.PresetRepository
import com.example.data.repository.SettingsRepository
import com.example.di.DefaultAppContainer
import com.example.playback.service.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BreathViewModel(
    application: Application,
    private val presetRepo: PresetRepository,
    private val settingsRepo: SettingsRepository,
    private val sessionManager: SessionManager
) : AndroidViewModel(application) {

    private val _presetState = MutableStateFlow(
        BreathPresetState(
            selectedTitle = settingsRepo.getLastPresetTitle(),
            inhaleSec = settingsRepo.getCustomInhale(),
            holdInhaleSec = settingsRepo.getCustomHoldInhale(),
            exhaleSec = settingsRepo.getCustomExhale(),
            holdExhaleSec = settingsRepo.getCustomHoldExhale(),
            sessionMinutes = settingsRepo.sessionMinutes.value
        )
    )

    private val _dialogState = MutableStateFlow<ActiveDialogState>(ActiveDialogState.None)

    val uiState: StateFlow<BreathUiState> = combine(
        presetRepo.getAllPresets(),
        _presetState,
        settingsRepo.settingsState,
        sessionManager.sessionState,
        _dialogState
    ) { presets, presetState, settings, session, dialog ->
        BreathUiState(
            preset = presetState.copy(presetsList = presets),
            settings = settings,
            session = session,
            dialogState = dialog
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BreathUiState(
            preset = _presetState.value,
            settings = settingsRepo.settingsState.value,
            dialogState = _dialogState.value
        )
    )

    init {
        syncSettingsToService()
    }

    fun onIntent(intent: BreathUiIntent) {
        when (intent) {
            is BreathUiIntent.SelectPreset -> selectPreset(intent.preset)
            is BreathUiIntent.SetInhale -> updateCustomPhase(
                value = intent.sec.coerceIn(PresetConstants.MIN_INHALE_SEC, PresetConstants.MAX_PHASE_SEC),
                persist = settingsRepo::setCustomInhale
            ) { copy(inhaleSec = it, selectedTitle = PresetConstants.CUSTOM_PRESET_TITLE) }
            is BreathUiIntent.SetHoldInhale -> updateCustomPhase(
                value = intent.sec.coerceIn(PresetConstants.MIN_HOLD_SEC, PresetConstants.MAX_PHASE_SEC),
                persist = settingsRepo::setCustomHoldInhale
            ) { copy(holdInhaleSec = it, selectedTitle = PresetConstants.CUSTOM_PRESET_TITLE) }
            is BreathUiIntent.SetExhale -> updateCustomPhase(
                value = intent.sec.coerceIn(PresetConstants.MIN_EXHALE_SEC, PresetConstants.MAX_PHASE_SEC),
                persist = settingsRepo::setCustomExhale
            ) { copy(exhaleSec = it, selectedTitle = PresetConstants.CUSTOM_PRESET_TITLE) }
            is BreathUiIntent.SetHoldExhale -> updateCustomPhase(
                value = intent.sec.coerceIn(PresetConstants.MIN_HOLD_SEC, PresetConstants.MAX_PHASE_SEC),
                persist = settingsRepo::setCustomHoldExhale
            ) { copy(holdExhaleSec = it, selectedTitle = PresetConstants.CUSTOM_PRESET_TITLE) }
            is BreathUiIntent.SetSessionMinutes -> setSessionMinutes(intent.mins)
            is BreathUiIntent.SavePreset -> savePreset(intent.title)
            is BreathUiIntent.UpdatePreset -> updatePreset(intent.preset)
            is BreathUiIntent.DeletePreset -> deletePreset(intent.preset)
            is BreathUiIntent.MovePreset -> movePreset(intent.preset, intent.isUp)
            is BreathUiIntent.StartSession -> startSession()
            is BreathUiIntent.TogglePause -> sessionManager.togglePause()
            is BreathUiIntent.StopSession -> sessionManager.stopSession()
            is BreathUiIntent.SkipPhase -> sessionManager.skipPhase()
            is BreathUiIntent.SetAppLanguage -> settingsRepo.setAppLanguage(intent.lang)
            is BreathUiIntent.SetClickVolume -> updateAudioSetting { settingsRepo.setClickVolume(intent.volume) }
            is BreathUiIntent.SetSoundEnabled -> updateAudioSetting { settingsRepo.setSoundEnabled(intent.enabled) }
            is BreathUiIntent.SetVibrationEnabled -> updateAudioSetting { settingsRepo.setVibrationEnabled(intent.enabled) }
            is BreathUiIntent.SetVibrationIntensity -> updateAudioSetting { settingsRepo.setVibrationIntensity(intent.intensity) }
            is BreathUiIntent.SetVibrationDurationScale -> updateAudioSetting { settingsRepo.setVibrationDurationScale(intent.scale) }
            is BreathUiIntent.SetInhaleSound -> updateAudioSetting { settingsRepo.setInhaleSound(intent.type) }
            is BreathUiIntent.SetHoldInhaleSound -> updateAudioSetting { settingsRepo.setHoldInhaleSound(intent.type) }
            is BreathUiIntent.SetExhaleSound -> updateAudioSetting { settingsRepo.setExhaleSound(intent.type) }
            is BreathUiIntent.SetHoldExhaleSound -> updateAudioSetting { settingsRepo.setHoldExhaleSound(intent.type) }
            is BreathUiIntent.SetFinishSound -> updateAudioSetting { settingsRepo.setFinishSound(intent.type) }
            is BreathUiIntent.PreviewSound -> sessionManager.previewSound(
                intent.type,
                settingsRepo.settingsState.value.clickVolume
            )
            is BreathUiIntent.PreviewVibration -> sessionManager.previewVibration(
                intent.intensity,
                intent.durationScale
            )
            is BreathUiIntent.ShowDialog -> _dialogState.value = intent.dialog
            is BreathUiIntent.DismissDialog -> _dialogState.value = ActiveDialogState.None
        }
    }

    private inline fun updateCustomPhase(
        value: Int,
        persist: (Int) -> Unit,
        crossinline transform: BreathPresetState.(Int) -> BreathPresetState
    ) {
        _presetState.update { it.transform(value) }
        persist(value)
        settingsRepo.setLastPresetTitle(PresetConstants.CUSTOM_PRESET_TITLE)
    }

    private inline fun updateAudioSetting(block: () -> Unit) {
        block()
        syncSettingsToService()
    }

    private fun selectPreset(preset: BreathPreset) {
        _presetState.update {
            it.copy(
                selectedTitle = preset.title,
                inhaleSec = preset.inhaleSec,
                holdInhaleSec = preset.holdInhaleSec,
                exhaleSec = preset.exhaleSec,
                holdExhaleSec = preset.holdExhaleSec
            )
        }
        settingsRepo.setLastPresetTitle(preset.title)
        settingsRepo.setCustomInhale(preset.inhaleSec)
        settingsRepo.setCustomHoldInhale(preset.holdInhaleSec)
        settingsRepo.setCustomExhale(preset.exhaleSec)
        settingsRepo.setCustomHoldExhale(preset.holdExhaleSec)
    }

    private fun setSessionMinutes(mins: Int) {
        val clamped = mins.coerceIn(
            PresetConstants.MIN_SESSION_MINUTES,
            PresetConstants.MAX_SESSION_MINUTES
        )
        _presetState.update { it.copy(sessionMinutes = clamped) }
        settingsRepo.setSessionMinutes(clamped)
    }

    private fun savePreset(title: String) {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val pState = _presetState.value
            val preset = BreathPreset(
                title = trimmed,
                inhaleSec = pState.inhaleSec,
                holdInhaleSec = pState.holdInhaleSec,
                exhaleSec = pState.exhaleSec,
                holdExhaleSec = pState.holdExhaleSec,
                sessionMinutes = pState.sessionMinutes,
                isDefault = false
            )
            presetRepo.insertPreset(preset)
            _presetState.update { it.copy(selectedTitle = preset.title) }
            settingsRepo.setLastPresetTitle(preset.title)
            _dialogState.value = ActiveDialogState.None
        }
    }

    private fun updatePreset(preset: BreathPreset) {
        viewModelScope.launch {
            presetRepo.updatePreset(preset)
            if (_presetState.value.selectedTitle == preset.title) {
                selectPreset(preset)
            }
            _dialogState.value = ActiveDialogState.None
        }
    }

    private fun deletePreset(preset: BreathPreset) {
        viewModelScope.launch {
            presetRepo.deletePreset(preset)
            if (_presetState.value.selectedTitle == preset.title) {
                val remaining = uiState.value.preset.presetsList.filter { it.id != preset.id }
                if (remaining.isNotEmpty()) {
                    selectPreset(remaining.first())
                } else {
                    val def = PresetConstants.DEFAULT_PHASE_SEC
                    _presetState.update {
                        it.copy(
                            selectedTitle = PresetConstants.CUSTOM_PRESET_TITLE,
                            inhaleSec = def,
                            holdInhaleSec = def,
                            exhaleSec = def,
                            holdExhaleSec = def
                        )
                    }
                    settingsRepo.setLastPresetTitle(PresetConstants.CUSTOM_PRESET_TITLE)
                    settingsRepo.setCustomInhale(def)
                    settingsRepo.setCustomHoldInhale(def)
                    settingsRepo.setCustomExhale(def)
                    settingsRepo.setCustomHoldExhale(def)
                }
            }
        }
    }

    private fun movePreset(preset: BreathPreset, isUp: Boolean) {
        viewModelScope.launch {
            val list = uiState.value.preset.presetsList
            val index = list.indexOfFirst { it.id == preset.id }
            if (index == -1) return@launch
            val targetIndex = if (isUp) index - 1 else index + 1
            if (targetIndex !in list.indices) return@launch

            val updatedList = list.toMutableList()
            val currentItem = updatedList[index]
            updatedList[index] = updatedList[targetIndex]
            updatedList[targetIndex] = currentItem

            val reindexed = updatedList.mapIndexed { idx, p ->
                p.copy(orderIndex = idx)
            }
            presetRepo.updateAll(reindexed)
        }
    }

    private fun startSession() {
        val p = _presetState.value
        val s = settingsRepo.settingsState.value
        sessionManager.startSession(
            title = p.selectedTitle,
            inhaleSec = p.inhaleSec,
            holdInhaleSec = p.holdInhaleSec,
            exhaleSec = p.exhaleSec,
            holdExhaleSec = p.holdExhaleSec,
            sessionMinutes = p.sessionMinutes,
            clickVolume = s.clickVolume,
            isSoundEnabled = s.isSoundEnabled,
            isVibrationEnabled = s.isVibrationEnabled,
            vibrationIntensity = s.vibrationIntensity,
            vibrationDurationScale = s.vibrationDurationScale,
            inhaleSound = s.inhaleSound,
            holdInhaleSound = s.holdInhaleSound,
            exhaleSound = s.exhaleSound,
            holdExhaleSound = s.holdExhaleSound,
            finishSound = s.finishSound
        )
    }

    private fun syncSettingsToService() {
        val s = settingsRepo.settingsState.value
        sessionManager.updateSettings(
            clickVolume = s.clickVolume,
            isSoundEnabled = s.isSoundEnabled,
            isVibrationEnabled = s.isVibrationEnabled,
            vibrationIntensity = s.vibrationIntensity,
            vibrationDurationScale = s.vibrationDurationScale,
            inhaleSound = s.inhaleSound,
            holdInhaleSound = s.holdInhaleSound,
            exhaleSound = s.exhaleSound,
            holdExhaleSound = s.holdExhaleSound,
            finishSound = s.finishSound
        )
    }

    override fun onCleared() {
        super.onCleared()
        sessionManager.release()
    }

    companion object {
        fun Factory(application: Application): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val container = (application as? BreathApp)?.container
                        ?: DefaultAppContainer(application)
                    return BreathViewModel(
                        application = application,
                        presetRepo = container.presetRepository,
                        settingsRepo = container.settingsRepository,
                        sessionManager = container.sessionManager
                    ) as T
                }
            }
    }
}
