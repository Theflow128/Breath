package com.example.core.util

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.R

@StringRes
private fun resolvePresetTitleRes(title: String): Int? = when (PresetConstants.normalizeTitle(title)) {
    "Квадратное дыхание", "Square Breathing", "Box Breathing" -> R.string.preset_square
    "Расслабление", "Relaxation" -> R.string.preset_relax
    "Успокаивающее", "Calming" -> R.string.preset_calm
    "Когерентное", "Coherent" -> R.string.preset_coherent
    "Энергизирующее", "Energizing" -> R.string.preset_energize
    PresetConstants.CUSTOM_PRESET_TITLE, "Custom Preset" -> R.string.preset_custom
    else -> null
}

@Composable
fun getLocalizedPresetTitle(title: String): String {
    val resId = resolvePresetTitleRes(title)
    return if (resId != null) stringResource(resId) else title
}

fun getLocalizedPresetTitle(context: Context, title: String): String {
    val resId = resolvePresetTitleRes(title)
    return if (resId != null) context.getString(resId) else title
}
