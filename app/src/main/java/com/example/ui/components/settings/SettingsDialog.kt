package com.example.ui.components.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.util.PresetConstants
import com.example.playback.audio.SoundType
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkOutline
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.round

@Composable
fun SettingsDialog(
    appLanguage: String = "en",
    clickVolume: Float,
    isSoundEnabled: Boolean,
    isVibrationEnabled: Boolean,
    vibrationIntensity: Float = PresetConstants.DEFAULT_VIBRATION_INTENSITY,
    vibrationDurationScale: Float = PresetConstants.DEFAULT_VIBRATION_DURATION_SCALE,
    inhaleSound: SoundType,
    holdInhaleSound: SoundType,
    exhaleSound: SoundType,
    holdExhaleSound: SoundType,
    finishSound: SoundType,
    onLanguageChange: (String) -> Unit = {},
    onVolumeChange: (Float) -> Unit,
    onSoundToggle: (Boolean) -> Unit,
    onVibrationToggle: (Boolean) -> Unit,
    onVibrationIntensityChange: (Float) -> Unit = {},
    onVibrationDurationScaleChange: (Float) -> Unit = {},
    onInhaleSoundChange: (SoundType) -> Unit,
    onHoldInhaleSoundChange: (SoundType) -> Unit,
    onExhaleSoundChange: (SoundType) -> Unit,
    onHoldExhaleSoundChange: (SoundType) -> Unit,
    onFinishSoundChange: (SoundType) -> Unit,
    onPreviewSound: (SoundType) -> Unit,
    onPreviewVibration: (Float, Float) -> Unit = { _, _ -> },
    onDismiss: () -> Unit
) {
    val scrollState = rememberScrollState()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        shape = RoundedCornerShape(20.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    tint = CyanPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.settings_title),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
            }
        },
        text = {
            SettingsContent(
                appLanguage = appLanguage,
                clickVolume = clickVolume,
                isSoundEnabled = isSoundEnabled,
                isVibrationEnabled = isVibrationEnabled,
                vibrationIntensity = vibrationIntensity,
                vibrationDurationScale = vibrationDurationScale,
                inhaleSound = inhaleSound,
                holdInhaleSound = holdInhaleSound,
                exhaleSound = exhaleSound,
                holdExhaleSound = holdExhaleSound,
                finishSound = finishSound,
                onLanguageChange = onLanguageChange,
                onVolumeChange = onVolumeChange,
                onSoundToggle = onSoundToggle,
                onVibrationToggle = onVibrationToggle,
                onVibrationIntensityChange = onVibrationIntensityChange,
                onVibrationDurationScaleChange = onVibrationDurationScaleChange,
                onInhaleSoundChange = onInhaleSoundChange,
                onHoldInhaleSoundChange = onHoldInhaleSoundChange,
                onExhaleSoundChange = onExhaleSoundChange,
                onHoldExhaleSoundChange = onHoldExhaleSoundChange,
                onFinishSoundChange = onFinishSoundChange,
                onPreviewSound = onPreviewSound,
                onPreviewVibration = onPreviewVibration,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .verticalScroll(scrollState)
            )
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("close_settings_dialog_button")
            ) {
                Text(
                    text = stringResource(R.string.action_done),
                    color = DarkBackground,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsContent(
    appLanguage: String,
    clickVolume: Float,
    isSoundEnabled: Boolean,
    isVibrationEnabled: Boolean,
    vibrationIntensity: Float,
    vibrationDurationScale: Float,
    inhaleSound: SoundType,
    holdInhaleSound: SoundType,
    exhaleSound: SoundType,
    holdExhaleSound: SoundType,
    finishSound: SoundType,
    onLanguageChange: (String) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onSoundToggle: (Boolean) -> Unit,
    onVibrationToggle: (Boolean) -> Unit,
    onVibrationIntensityChange: (Float) -> Unit,
    onVibrationDurationScaleChange: (Float) -> Unit,
    onInhaleSoundChange: (SoundType) -> Unit,
    onHoldInhaleSoundChange: (SoundType) -> Unit,
    onExhaleSoundChange: (SoundType) -> Unit,
    onHoldExhaleSoundChange: (SoundType) -> Unit,
    onFinishSoundChange: (SoundType) -> Unit,
    onPreviewSound: (SoundType) -> Unit,
    onPreviewVibration: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = stringResource(R.string.settings_language_section),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = CyanPrimary
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.settings_language),
                fontSize = 14.sp,
                color = TextPrimary,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val isEn = appLanguage.lowercase() != "ru"

                FilterChip(
                    selected = isEn,
                    onClick = { onLanguageChange("en") },
                    label = {
                        Text(
                            text = stringResource(R.string.language_en),
                            fontSize = 12.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyanPrimary,
                        selectedLabelColor = DarkSurface,
                        containerColor = DarkSurfaceVariant,
                        labelColor = TextMuted
                    ),
                    modifier = Modifier.testTag("lang_chip_en")
                )

                FilterChip(
                    selected = !isEn,
                    onClick = { onLanguageChange("ru") },
                    label = {
                        Text(
                            text = stringResource(R.string.language_ru),
                            fontSize = 12.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyanPrimary,
                        selectedLabelColor = DarkSurface,
                        containerColor = DarkSurfaceVariant,
                        labelColor = TextMuted
                    ),
                    modifier = Modifier.testTag("lang_chip_ru")
                )
            }
        }

        HorizontalDivider(color = DarkOutline)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.VolumeUp,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.settings_enable_sound),
                    fontSize = 14.sp,
                    color = TextPrimary
                )
            }
            Switch(
                checked = isSoundEnabled,
                onCheckedChange = onSoundToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = DarkBackground,
                    checkedTrackColor = CyanPrimary,
                    uncheckedTrackColor = DarkSurfaceVariant
                ),
                modifier = Modifier.testTag("dialog_sound_switch")
            )
        }

        if (isSoundEnabled) {
            Column {
                val volumeLevel = round(clickVolume * 10).toInt()
                Text(
                    text = "${stringResource(R.string.settings_volume)}: $volumeLevel / 10",
                    fontSize = 12.sp,
                    color = TextMuted
                )
                Slider(
                    value = clickVolume,
                    onValueChange = { onVolumeChange(round(it * 10) / 10f) },
                    valueRange = 0f..1f,
                    steps = 9,
                    colors = SliderDefaults.colors(
                        thumbColor = CyanPrimary,
                        activeTrackColor = CyanPrimary,
                        inactiveTrackColor = DarkSurfaceVariant
                    ),
                    modifier = Modifier.testTag("dialog_volume_slider")
                )
            }

            HorizontalDivider(color = DarkSurfaceVariant.copy(alpha = 0.5f))

            Text(
                text = stringResource(R.string.settings_sound_section),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = CyanPrimary
            )

            PhaseSoundSelector(
                phaseLabel = stringResource(R.string.settings_sound_inhale),
                currentSound = inhaleSound,
                onSoundSelected = onInhaleSoundChange,
                onPreview = onPreviewSound
            )

            PhaseSoundSelector(
                phaseLabel = stringResource(R.string.settings_sound_hold_inhale),
                currentSound = holdInhaleSound,
                onSoundSelected = onHoldInhaleSoundChange,
                onPreview = onPreviewSound
            )

            PhaseSoundSelector(
                phaseLabel = stringResource(R.string.settings_sound_exhale),
                currentSound = exhaleSound,
                onSoundSelected = onExhaleSoundChange,
                onPreview = onPreviewSound
            )

            PhaseSoundSelector(
                phaseLabel = stringResource(R.string.settings_sound_hold_exhale),
                currentSound = holdExhaleSound,
                onSoundSelected = onHoldExhaleSoundChange,
                onPreview = onPreviewSound
            )

            PhaseSoundSelector(
                phaseLabel = stringResource(R.string.settings_sound_finish),
                currentSound = finishSound,
                onSoundSelected = onFinishSoundChange,
                onPreview = onPreviewSound
            )
        }

        HorizontalDivider(color = DarkSurfaceVariant.copy(alpha = 0.5f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Vibration,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.settings_enable_vibration),
                    fontSize = 14.sp,
                    color = TextPrimary
                )
            }
            Switch(
                checked = isVibrationEnabled,
                onCheckedChange = onVibrationToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = DarkBackground,
                    checkedTrackColor = CyanPrimary,
                    uncheckedTrackColor = DarkSurfaceVariant
                ),
                modifier = Modifier.testTag("dialog_vibration_switch")
            )
        }

        if (isVibrationEnabled) {
            Column(
                modifier = Modifier.padding(top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column {
                    Text(
                        text = "${stringResource(R.string.settings_vibration_intensity)}: ${(vibrationIntensity * 100).toInt()}%",
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                    Slider(
                        value = vibrationIntensity,
                        onValueChange = onVibrationIntensityChange,
                        onValueChangeFinished = {
                            onPreviewVibration(vibrationIntensity, vibrationDurationScale)
                        },
                        valueRange = PresetConstants.MIN_VIBRATION_INTENSITY..PresetConstants.MAX_VIBRATION_INTENSITY,
                        colors = SliderDefaults.colors(
                            thumbColor = CyanPrimary,
                            activeTrackColor = CyanPrimary,
                            inactiveTrackColor = DarkSurfaceVariant
                        ),
                        modifier = Modifier.testTag("dialog_vibration_intensity_slider")
                    )
                }

                Column {
                    Text(
                        text = "${stringResource(R.string.settings_vibration_duration)}: ${(vibrationDurationScale * 100).toInt()}%",
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                    Slider(
                        value = vibrationDurationScale,
                        onValueChange = onVibrationDurationScaleChange,
                        onValueChangeFinished = {
                            onPreviewVibration(vibrationIntensity, vibrationDurationScale)
                        },
                        valueRange = PresetConstants.MIN_VIBRATION_DURATION_SCALE..PresetConstants.MAX_VIBRATION_DURATION_SCALE,
                        colors = SliderDefaults.colors(
                            thumbColor = CyanPrimary,
                            activeTrackColor = CyanPrimary,
                            inactiveTrackColor = DarkSurfaceVariant
                        ),
                        modifier = Modifier.testTag("dialog_vibration_duration_slider")
                    )
                }

                Button(
                    onClick = { onPreviewVibration(vibrationIntensity, vibrationDurationScale) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DarkSurfaceVariant,
                        contentColor = CyanPrimary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 40.dp)
                        .testTag("preview_vibration_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Vibration,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_test),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun PhaseSoundSelector(
    phaseLabel: String,
    currentSound: SoundType,
    onSoundSelected: (SoundType) -> Unit,
    onPreview: (SoundType) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = phaseLabel,
            fontSize = 12.sp,
            color = TextSecondary,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(DarkSurfaceVariant)
                    .clickable { expanded = true }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(currentSound.nameResId),
                        fontSize = 13.sp,
                        color = TextPrimary,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 4.dp)
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = stringResource(R.string.cd_settings_icon),
                        tint = CyanPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.background(DarkSurface)
                ) {
                    SoundType.entries.forEach { sound ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(
                                        text = stringResource(sound.nameResId),
                                        fontSize = 13.sp,
                                        color = if (sound == currentSound) CyanPrimary else TextPrimary,
                                        fontWeight = if (sound == currentSound) FontWeight.Bold else FontWeight.Normal
                                    )
                                    Text(
                                        text = stringResource(sound.descResId),
                                        fontSize = 10.sp,
                                        color = TextMuted
                                    )
                                }
                            },
                            onClick = {
                                onSoundSelected(sound)
                                expanded = false
                                onPreview(sound)
                            }
                        )
                    }
                }
            }

            Surface(
                shape = CircleShape,
                color = CyanPrimary.copy(alpha = 0.15f),
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .clickable { onPreview(currentSound) }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = stringResource(R.string.action_test),
                        tint = CyanPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
