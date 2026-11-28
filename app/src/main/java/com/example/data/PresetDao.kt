package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PresetDao {
    @Query("SELECT * FROM breathing_presets ORDER BY orderIndex ASC, id ASC")
    fun getAllPresets(): Flow<List<BreathPreset>>

    @Query("SELECT * FROM breathing_presets WHERE id = :id LIMIT 1")
    suspend fun getPresetById(id: Long): BreathPreset?

    @Query("SELECT MAX(orderIndex) FROM breathing_presets")
    suspend fun getMaxOrderIndex(): Int?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPreset(preset: BreathPreset): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(presets: List<BreathPreset>)

    @Update
    suspend fun updatePreset(preset: BreathPreset)

    @Update
    suspend fun updateAll(presets: List<BreathPreset>)

    @Delete
    suspend fun deletePreset(preset: BreathPreset)
}
