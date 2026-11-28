package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.core.model.BreathSettingsState
import com.example.core.util.PresetConstants
import com.example.playback.audio.SoundType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SettingsRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settingsState = MutableStateFlow(readInitialSettingsState())
    val settingsState: StateFlow<BreathSettingsState> = _settingsState.asStateFlow()

    private val _clickVolume = MutableStateFlow(_settingsState.value.clickVolume)
    val clickVolume: StateFlow<Float> = _clickVolume.asStateFlow()

    private val _isSoundEnabled = MutableStateFlow(_settingsState.value.isSoundEnabled)
    val isSoundEnabled: StateFlow<Boolean> = _isSoundEnabled.asStateFlow()

    private val _isVibrationEnabled = MutableStateFlow(_settingsState.value.isVibrationEnabled)
    val isVibrationEnabled: StateFlow<Boolean> = _isVibrationEnabled.asStateFlow()

    private val _sessionMinutes = MutableStateFlow(
        prefs.getInt(KEY_SESSION_MINUTES, PresetConstants.DEFAULT_SESSION_MINUTES)
            .coerceIn(PresetConstants.MIN_SESSION_MINUTES, PresetConstants.MAX_SESSION_MINUTES)
    )
    val sessionMinutes: StateFlow<Int> = _sessionMinutes.asStateFlow()

    private fun readInitialSettingsState(): BreathSettingsState {
        return BreathSettingsState(
            appLanguage = normalizeLang(prefs.getString(KEY_APP_LANGUAGE, "en")),
            clickVolume = prefs.getFloat(KEY_VOLUME, PresetConstants.DEFAULT_VOLUME)
                .coerceIn(0.0f, 1.0f),
            isSoundEnabled = prefs.getBoolean(KEY_SOUND, true),
            isVibrationEnabled = prefs.getBoolean(KEY_VIBRATION, true),
            vibrationIntensity = prefs.getFloat(
                KEY_VIBRATION_INTENSITY,
                PresetConstants.DEFAULT_VIBRATION_INTENSITY
            ).coerceIn(PresetConstants.MIN_VIBRATION_INTENSITY, PresetConstants.MAX_VIBRATION_INTENSITY),
            vibrationDurationScale = prefs.getFloat(
                KEY_VIBRATION_DURATION,
                PresetConstants.DEFAULT_VIBRATION_DURATION_SCALE
            ).coerceIn(PresetConstants.MIN_VIBRATION_DURATION_SCALE, PresetConstants.MAX_VIBRATION_DURATION_SCALE),
            inhaleSound = readSound(KEY_INHALE_SOUND, SoundType.CLICK),
            holdInhaleSound = readSound(KEY_HOLD_INHALE_SOUND, SoundType.CLICK),
            exhaleSound = readSound(KEY_EXHALE_SOUND, SoundType.DROP),
            holdExhaleSound = readSound(KEY_HOLD_EXHALE_SOUND, SoundType.CLICK),
            finishSound = readSound(KEY_FINISH_SOUND, SoundType.ZEN_GONG)
        )
    }

    fun setAppLanguage(lang: String) {
        val normalized = normalizeLang(lang)
        prefs.edit().putString(KEY_APP_LANGUAGE, normalized).apply()
        _settingsState.update { it.copy(appLanguage = normalized) }
    }

    fun setClickVolume(volume: Float) {
        val clamped = volume.coerceIn(0.0f, 1.0f)
        prefs.edit().putFloat(KEY_VOLUME, clamped).apply()
        _clickVolume.value = clamped
        _settingsState.update { it.copy(clickVolume = clamped) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SOUND, enabled).apply()
        _isSoundEnabled.value = enabled
        _settingsState.update { it.copy(isSoundEnabled = enabled) }
    }

    fun setVibrationEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_VIBRATION, enabled).apply()
        _isVibrationEnabled.value = enabled
        _settingsState.update { it.copy(isVibrationEnabled = enabled) }
    }

    fun setInhaleSound(type: SoundType) = updateSound(KEY_INHALE_SOUND, type) { copy(inhaleSound = it) }

    fun setHoldInhaleSound(type: SoundType) = updateSound(KEY_HOLD_INHALE_SOUND, type) { copy(holdInhaleSound = it) }

    fun setExhaleSound(type: SoundType) = updateSound(KEY_EXHALE_SOUND, type) { copy(exhaleSound = it) }

    fun setHoldExhaleSound(type: SoundType) = updateSound(KEY_HOLD_EXHALE_SOUND, type) { copy(holdExhaleSound = it) }

    fun setFinishSound(type: SoundType) = updateSound(KEY_FINISH_SOUND, type) { copy(finishSound = it) }

    fun setSessionMinutes(mins: Int) {
        val clamped = mins.coerceIn(PresetConstants.MIN_SESSION_MINUTES, PresetConstants.MAX_SESSION_MINUTES)
        _sessionMinutes.value = clamped
        prefs.edit().putInt(KEY_SESSION_MINUTES, clamped).apply()
    }

    fun setVibrationIntensity(intensity: Float) {
        val clamped = intensity.coerceIn(
            PresetConstants.MIN_VIBRATION_INTENSITY,
            PresetConstants.MAX_VIBRATION_INTENSITY
        )
        prefs.edit().putFloat(KEY_VIBRATION_INTENSITY, clamped).apply()
        _settingsState.update { it.copy(vibrationIntensity = clamped) }
    }

    fun setVibrationDurationScale(scale: Float) {
        val clamped = scale.coerceIn(
            PresetConstants.MIN_VIBRATION_DURATION_SCALE,
            PresetConstants.MAX_VIBRATION_DURATION_SCALE
        )
        prefs.edit().putFloat(KEY_VIBRATION_DURATION, clamped).apply()
        _settingsState.update { it.copy(vibrationDurationScale = clamped) }
    }

    fun getLastPresetTitle(): String {
        val title = prefs.getString(KEY_LAST_PRESET_TITLE, PresetConstants.DEFAULT_PRESET_TITLE)
            ?: PresetConstants.DEFAULT_PRESET_TITLE
        return PresetConstants.normalizeTitle(title)
    }

    fun setLastPresetTitle(title: String) {
        prefs.edit().putString(KEY_LAST_PRESET_TITLE, title).apply()
    }

    fun getCustomInhale(): Int =
        prefs.getInt(KEY_CUSTOM_INHALE, PresetConstants.DEFAULT_PHASE_SEC)
            .coerceIn(PresetConstants.MIN_INHALE_SEC, PresetConstants.MAX_PHASE_SEC)

    fun setCustomInhale(sec: Int) {
        prefs.edit().putInt(
            KEY_CUSTOM_INHALE,
            sec.coerceIn(PresetConstants.MIN_INHALE_SEC, PresetConstants.MAX_PHASE_SEC)
        ).apply()
    }

    fun getCustomHoldInhale(): Int =
        prefs.getInt(KEY_CUSTOM_HOLD_INHALE, PresetConstants.DEFAULT_PHASE_SEC)
            .coerceIn(PresetConstants.MIN_HOLD_SEC, PresetConstants.MAX_PHASE_SEC)

    fun setCustomHoldInhale(sec: Int) {
        prefs.edit().putInt(
            KEY_CUSTOM_HOLD_INHALE,
            sec.coerceIn(PresetConstants.MIN_HOLD_SEC, PresetConstants.MAX_PHASE_SEC)
        ).apply()
    }

    fun getCustomExhale(): Int =
        prefs.getInt(KEY_CUSTOM_EXHALE, PresetConstants.DEFAULT_PHASE_SEC)
            .coerceIn(PresetConstants.MIN_EXHALE_SEC, PresetConstants.MAX_PHASE_SEC)

    fun setCustomExhale(sec: Int) {
        prefs.edit().putInt(
            KEY_CUSTOM_EXHALE,
            sec.coerceIn(PresetConstants.MIN_EXHALE_SEC, PresetConstants.MAX_PHASE_SEC)
        ).apply()
    }

    fun getCustomHoldExhale(): Int =
        prefs.getInt(KEY_CUSTOM_HOLD_EXHALE, PresetConstants.DEFAULT_PHASE_SEC)
            .coerceIn(PresetConstants.MIN_HOLD_SEC, PresetConstants.MAX_PHASE_SEC)

    fun setCustomHoldExhale(sec: Int) {
        prefs.edit().putInt(
            KEY_CUSTOM_HOLD_EXHALE,
            sec.coerceIn(PresetConstants.MIN_HOLD_SEC, PresetConstants.MAX_PHASE_SEC)
        ).apply()
    }

    private fun readSound(key: String, default: SoundType): SoundType {
        val raw = prefs.getString(key, default.id) ?: default.id
        return SoundType.fromId(raw)
    }

    private inline fun updateSound(
        key: String,
        type: SoundType,
        crossinline transform: BreathSettingsState.(SoundType) -> BreathSettingsState
    ) {
        prefs.edit().putString(key, type.id).apply()
        _settingsState.update { it.transform(type) }
    }

    private fun normalizeLang(lang: String?): String =
        if (lang?.lowercase() == "ru") "ru" else "en"

    companion object {
        private const val PREFS_NAME = "breathing_settings"
        private const val KEY_APP_LANGUAGE = "app_language"
        private const val KEY_VOLUME = "click_volume"
        private const val KEY_SOUND = "sound_enabled"
        private const val KEY_VIBRATION = "vibration_enabled"
        private const val KEY_INHALE_SOUND = "sound_inhale"
        private const val KEY_HOLD_INHALE_SOUND = "sound_hold_inhale"
        private const val KEY_EXHALE_SOUND = "sound_exhale"
        private const val KEY_HOLD_EXHALE_SOUND = "sound_hold_exhale"
        private const val KEY_FINISH_SOUND = "sound_finish"
        private const val KEY_SESSION_MINUTES = "session_minutes"
        private const val KEY_VIBRATION_INTENSITY = "vibration_intensity"
        private const val KEY_VIBRATION_DURATION = "vibration_duration"
        private const val KEY_LAST_PRESET_TITLE = "last_preset_title"
        private const val KEY_CUSTOM_INHALE = "custom_inhale"
        private const val KEY_CUSTOM_HOLD_INHALE = "custom_hold_inhale"
        private const val KEY_CUSTOM_EXHALE = "custom_exhale"
        private const val KEY_CUSTOM_HOLD_EXHALE = "custom_hold_exhale"
    }
}
