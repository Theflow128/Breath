package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "breathing_presets")
data class BreathPreset(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val inhaleSec: Int = 4,
    val holdInhaleSec: Int = 4,
    val exhaleSec: Int = 4,
    val holdExhaleSec: Int = 4,
    val sessionMinutes: Int = 5, // 0 for infinite, 1-120 for timed
    val isDefault: Boolean = false,
    val orderIndex: Int = 0
) {
    val totalCycleSec: Int
        get() = inhaleSec + holdInhaleSec + exhaleSec + holdExhaleSec
}
