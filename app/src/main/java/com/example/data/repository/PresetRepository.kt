package com.example.data.repository

import com.example.core.util.PresetConstants
import com.example.data.BreathPreset
import com.example.data.PresetDao
import kotlinx.coroutines.flow.Flow

interface PresetRepository {
    fun getAllPresets(): Flow<List<BreathPreset>>
    suspend fun getPresetById(id: Long): BreathPreset?
    suspend fun insertPreset(preset: BreathPreset): Long
    suspend fun updatePreset(preset: BreathPreset)
    suspend fun updateAll(presets: List<BreathPreset>)
    suspend fun deletePreset(preset: BreathPreset)
    fun validatePreset(inhale: Int, holdInhale: Int, exhale: Int, holdExhale: Int): Boolean
}

class PresetRepositoryImpl(
    private val presetDao: PresetDao
) : PresetRepository {

    override fun getAllPresets(): Flow<List<BreathPreset>> = presetDao.getAllPresets()

    override suspend fun getPresetById(id: Long): BreathPreset? = presetDao.getPresetById(id)

    override suspend fun insertPreset(preset: BreathPreset): Long {
        val nextOrder = if (preset.orderIndex == 0) {
            (presetDao.getMaxOrderIndex() ?: 0) + 1
        } else {
            preset.orderIndex
        }
        return presetDao.insertPreset(sanitize(preset).copy(orderIndex = nextOrder))
    }

    override suspend fun updatePreset(preset: BreathPreset) {
        presetDao.updatePreset(sanitize(preset))
    }

    override suspend fun updateAll(presets: List<BreathPreset>) {
        presetDao.updateAll(presets)
    }

    override suspend fun deletePreset(preset: BreathPreset) {
        presetDao.deletePreset(preset)
    }

    override fun validatePreset(inhale: Int, holdInhale: Int, exhale: Int, holdExhale: Int): Boolean {
        return inhale in PresetConstants.MIN_INHALE_SEC..PresetConstants.MAX_PHASE_SEC &&
            holdInhale in PresetConstants.MIN_HOLD_SEC..PresetConstants.MAX_PHASE_SEC &&
            exhale in PresetConstants.MIN_EXHALE_SEC..PresetConstants.MAX_PHASE_SEC &&
            holdExhale in PresetConstants.MIN_HOLD_SEC..PresetConstants.MAX_PHASE_SEC
    }

    private fun sanitize(preset: BreathPreset): BreathPreset = preset.copy(
        title = preset.title.trim().ifEmpty { PresetConstants.CUSTOM_PRESET_TITLE },
        inhaleSec = preset.inhaleSec.coerceIn(PresetConstants.MIN_INHALE_SEC, PresetConstants.MAX_PHASE_SEC),
        holdInhaleSec = preset.holdInhaleSec.coerceIn(PresetConstants.MIN_HOLD_SEC, PresetConstants.MAX_PHASE_SEC),
        exhaleSec = preset.exhaleSec.coerceIn(PresetConstants.MIN_EXHALE_SEC, PresetConstants.MAX_PHASE_SEC),
        holdExhaleSec = preset.holdExhaleSec.coerceIn(PresetConstants.MIN_HOLD_SEC, PresetConstants.MAX_PHASE_SEC),
        sessionMinutes = preset.sessionMinutes.coerceIn(
            PresetConstants.MIN_SESSION_MINUTES,
            PresetConstants.MAX_SESSION_MINUTES
        )
    )
}
