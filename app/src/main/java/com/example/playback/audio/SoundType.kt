package com.example.playback.audio

import androidx.annotation.StringRes
import com.example.R

enum class SoundType(
    val id: String,
    @StringRes val nameResId: Int,
    @StringRes val descResId: Int
) {
    CLICK("click", R.string.sound_click, R.string.sound_click_desc),
    BELL("bell", R.string.sound_bell, R.string.sound_bell_desc),
    DROP("drop", R.string.sound_drop, R.string.sound_drop_desc),
    MARIMBA("marimba", R.string.sound_marimba, R.string.sound_marimba_desc),
    ZEN_GONG("zen_gong", R.string.sound_zen_gong, R.string.sound_zen_gong_desc),
    DIGITAL_PIP("digital_pip", R.string.sound_digital_pip, R.string.sound_digital_pip_desc),
    SILENT("silent", R.string.sound_silent, R.string.sound_silent_desc);

    companion object {
        private val BY_ID = entries.associateBy { it.id.lowercase() }
        private val BY_NAME = entries.associateBy { it.name.uppercase() }

        fun fromId(id: String?): SoundType {
            if (id.isNullOrBlank()) return CLICK
            return BY_ID[id.lowercase()] ?: CLICK
        }

        fun fromString(value: String?): SoundType {
            if (value.isNullOrBlank()) return CLICK
            val trimmed = value.trim()
            return BY_ID[trimmed.lowercase()]
                ?: BY_NAME[trimmed.uppercase()]
                ?: CLICK
        }
    }
}
