package com.example.core.util

object PresetConstants {
    const val DEFAULT_PRESET_TITLE = "Квадратное дыхание"
    const val CUSTOM_PRESET_TITLE = "Пользовательский пресет"

    const val DEFAULT_PHASE_SEC = 4
    const val MIN_INHALE_SEC = 1
    const val MIN_EXHALE_SEC = 1
    const val MIN_HOLD_SEC = 0
    const val MAX_PHASE_SEC = 30

    const val DEFAULT_SESSION_MINUTES = 5
    const val MIN_SESSION_MINUTES = 0
    const val MAX_SESSION_MINUTES = 120

    const val DEFAULT_VOLUME = 0.8f
    const val DEFAULT_VIBRATION_INTENSITY = 0.8f
    const val MIN_VIBRATION_INTENSITY = 0.1f
    const val MAX_VIBRATION_INTENSITY = 1.0f
    const val DEFAULT_VIBRATION_DURATION_SCALE = 1.0f
    const val MIN_VIBRATION_DURATION_SCALE = 0.5f
    const val MAX_VIBRATION_DURATION_SCALE = 2.0f

    private val LEGACY_TITLE_MAP = mapOf(
        "Квадратное дыхание (4-4-4-4)" to "Квадратное дыхание",
        "4-7-8 Расслабление" to "Расслабление",
        "Успокаивающее 4-6" to "Успокаивающее",
        "Когерентное 5-5" to "Когерентное",
        "Энергизирующее 4-2-2-0" to "Энергизирующее"
    )

    fun normalizeTitle(title: String): String = LEGACY_TITLE_MAP[title] ?: title
}
