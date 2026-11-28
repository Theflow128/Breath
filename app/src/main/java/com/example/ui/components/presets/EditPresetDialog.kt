package com.example.ui.components.presets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.util.PresetConstants
import com.example.data.BreathPreset
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.DarkOutline
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.ExhaleRose
import com.example.ui.theme.HoldAmber
import com.example.ui.theme.HoldPurple
import com.example.ui.theme.InhaleTeal
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@Composable
fun EditPresetDialog(
    preset: BreathPreset,
    onDismiss: () -> Unit,
    onSave: (BreathPreset) -> Unit
) {
    var titleText by remember(preset.id) { mutableStateOf(preset.title) }
    var inhaleSec by remember(preset.id) { mutableIntStateOf(preset.inhaleSec) }
    var holdInhaleSec by remember(preset.id) { mutableIntStateOf(preset.holdInhaleSec) }
    var exhaleSec by remember(preset.id) { mutableIntStateOf(preset.exhaleSec) }
    var holdExhaleSec by remember(preset.id) { mutableIntStateOf(preset.holdExhaleSec) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = stringResource(R.string.presets_edit_dialog_title),
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.padding(top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = titleText,
                    onValueChange = { titleText = it },
                    label = {
                        Text(
                            text = stringResource(R.string.presets_name_label),
                            color = TextMuted
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanPrimary,
                        unfocusedBorderColor = DarkOutline,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_preset_title_input")
                )

                Spacer(modifier = Modifier.height(4.dp))

                PhaseStepper(
                    label = stringResource(R.string.stepper_inhale),
                    value = inhaleSec,
                    minVal = PresetConstants.MIN_INHALE_SEC,
                    maxVal = PresetConstants.MAX_PHASE_SEC,
                    accentColor = InhaleTeal,
                    onValueChange = { inhaleSec = it },
                    testTagPrefix = "edit_inhale"
                )

                PhaseStepper(
                    label = stringResource(R.string.stepper_hold_inhale),
                    value = holdInhaleSec,
                    minVal = PresetConstants.MIN_HOLD_SEC,
                    maxVal = PresetConstants.MAX_PHASE_SEC,
                    accentColor = HoldPurple,
                    onValueChange = { holdInhaleSec = it },
                    testTagPrefix = "edit_hold_inhale"
                )

                PhaseStepper(
                    label = stringResource(R.string.stepper_exhale),
                    value = exhaleSec,
                    minVal = PresetConstants.MIN_EXHALE_SEC,
                    maxVal = PresetConstants.MAX_PHASE_SEC,
                    accentColor = ExhaleRose,
                    onValueChange = { exhaleSec = it },
                    testTagPrefix = "edit_exhale"
                )

                PhaseStepper(
                    label = stringResource(R.string.stepper_hold_exhale),
                    value = holdExhaleSec,
                    minVal = PresetConstants.MIN_HOLD_SEC,
                    maxVal = PresetConstants.MAX_PHASE_SEC,
                    accentColor = HoldAmber,
                    onValueChange = { holdExhaleSec = it },
                    testTagPrefix = "edit_hold_exhale"
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (titleText.isNotBlank()) {
                        onSave(
                            preset.copy(
                                title = titleText.trim(),
                                inhaleSec = inhaleSec,
                                holdInhaleSec = holdInhaleSec,
                                exhaleSec = exhaleSec,
                                holdExhaleSec = holdExhaleSec
                            )
                        )
                    }
                },
                enabled = titleText.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("edit_preset_save_button")
            ) {
                Text(
                    text = stringResource(R.string.action_save),
                    color = DarkSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    maxLines = 1,
                    softWrap = false
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("edit_preset_cancel_button")
            ) {
                Text(
                    text = stringResource(R.string.action_cancel),
                    color = TextMuted,
                    fontSize = 13.sp,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    )
}
