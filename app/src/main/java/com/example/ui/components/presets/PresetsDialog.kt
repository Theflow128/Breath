package com.example.ui.components.presets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.util.PresetConstants
import com.example.core.util.getLocalizedPresetTitle
import com.example.data.BreathPreset
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkOutline
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.ExhaleRose
import com.example.ui.theme.HoldAmber
import com.example.ui.theme.HoldPurple
import com.example.ui.theme.InhaleTeal
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PresetsWindow(
    selectedPresetTitle: String,
    presets: List<BreathPreset>,
    customInhale: Int,
    customHoldInhale: Int,
    customExhale: Int,
    customHoldExhale: Int,
    onInhaleChange: (Int) -> Unit,
    onHoldInhaleChange: (Int) -> Unit,
    onExhaleChange: (Int) -> Unit,
    onHoldExhaleChange: (Int) -> Unit,
    onSelectPreset: (BreathPreset) -> Unit,
    onEditPreset: (BreathPreset) -> Unit,
    onDeletePreset: (BreathPreset) -> Unit,
    onMovePreset: (BreathPreset, Boolean) -> Unit,
    onSaveNewPreset: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DarkSurface,
        scrimColor = DarkBackground.copy(alpha = 0.6f),
        modifier = Modifier.testTag("presets_modal_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 16.dp)
                .padding(bottom = 20.dp)
        ) {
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
                        imageVector = Icons.Default.Tune,
                        contentDescription = null,
                        tint = CyanPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.presets_title),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_presets_sheet")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.action_close),
                        tint = TextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxHeight(0.88f)
            ) {
                item(key = "constructor_header") {
                    Text(
                        text = stringResource(R.string.presets_custom_constructor),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyanPrimary,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }

                item(key = "constructor_card") {
                    BreathConstructorCard(
                        customInhale = customInhale,
                        customHoldInhale = customHoldInhale,
                        customExhale = customExhale,
                        customHoldExhale = customHoldExhale,
                        onInhaleChange = onInhaleChange,
                        onHoldInhaleChange = onHoldInhaleChange,
                        onExhaleChange = onExhaleChange,
                        onHoldExhaleChange = onHoldExhaleChange,
                        onSaveNewPreset = onSaveNewPreset
                    )
                }

                item(key = "presets_header") {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.presets_saved_list),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyanPrimary,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }

                itemsIndexed(presets, key = { _, preset -> preset.id }) { index, preset ->
                    PresetItemRow(
                        preset = preset,
                        isSelected = selectedPresetTitle == preset.title,
                        canMoveUp = index > 0,
                        canMoveDown = index < presets.size - 1,
                        onMoveUp = { onMovePreset(preset, true) },
                        onMoveDown = { onMovePreset(preset, false) },
                        onSelect = {
                            onSelectPreset(preset)
                            onDismiss()
                        },
                        onEdit = { onEditPreset(preset) },
                        onDelete = { onDeletePreset(preset) }
                    )
                }
            }
        }
    }
}

@Composable
fun BreathConstructorCard(
    customInhale: Int,
    customHoldInhale: Int,
    customExhale: Int,
    customHoldExhale: Int,
    onInhaleChange: (Int) -> Unit,
    onHoldInhaleChange: (Int) -> Unit,
    onExhaleChange: (Int) -> Unit,
    onHoldExhaleChange: (Int) -> Unit,
    onSaveNewPreset: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CompactPhaseTile(
                    label = stringResource(R.string.stepper_inhale),
                    value = customInhale,
                    minVal = PresetConstants.MIN_INHALE_SEC,
                    maxVal = PresetConstants.MAX_PHASE_SEC,
                    accentColor = InhaleTeal,
                    onValueChange = onInhaleChange,
                    testTagPrefix = "dialog_inhale",
                    modifier = Modifier.weight(1f)
                )

                CompactPhaseTile(
                    label = stringResource(R.string.stepper_hold_inhale),
                    value = customHoldInhale,
                    minVal = PresetConstants.MIN_HOLD_SEC,
                    maxVal = PresetConstants.MAX_PHASE_SEC,
                    accentColor = HoldPurple,
                    onValueChange = onHoldInhaleChange,
                    testTagPrefix = "dialog_hold_inhale",
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CompactPhaseTile(
                    label = stringResource(R.string.stepper_exhale),
                    value = customExhale,
                    minVal = PresetConstants.MIN_EXHALE_SEC,
                    maxVal = PresetConstants.MAX_PHASE_SEC,
                    accentColor = ExhaleRose,
                    onValueChange = onExhaleChange,
                    testTagPrefix = "dialog_exhale",
                    modifier = Modifier.weight(1f)
                )

                CompactPhaseTile(
                    label = stringResource(R.string.stepper_hold_exhale),
                    value = customHoldExhale,
                    minVal = PresetConstants.MIN_HOLD_SEC,
                    maxVal = PresetConstants.MAX_PHASE_SEC,
                    accentColor = HoldAmber,
                    onValueChange = onHoldExhaleChange,
                    testTagPrefix = "dialog_hold_exhale",
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedButton(
                onClick = onSaveNewPreset,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, DarkOutline.copy(alpha = 0.6f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = CyanPrimary),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 36.dp)
                    .testTag("dialog_save_preset_button")
            ) {
                Icon(
                    imageVector = Icons.Default.BookmarkAdd,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.action_save_as_preset),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
fun PresetItemRow(
    preset: BreathPreset,
    isSelected: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val secUnit = stringResource(R.string.unit_sec_short)
    val formula = remember(
        preset.inhaleSec,
        preset.holdInhaleSec,
        preset.exhaleSec,
        preset.holdExhaleSec,
        secUnit
    ) {
        buildString {
            append("${preset.inhaleSec}$secUnit")
            if (preset.holdInhaleSec > 0) append("\u00A0-\u00A0${preset.holdInhaleSec}$secUnit")
            append("\u00A0-\u00A0${preset.exhaleSec}$secUnit")
            if (preset.holdExhaleSec > 0) append("\u00A0-\u00A0${preset.holdExhaleSec}$secUnit")
        }
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) DarkSurfaceVariant else DarkSurfaceVariant.copy(alpha = 0.55f)
        ),
        shape = RoundedCornerShape(10.dp),
        border = if (isSelected) BorderStroke(1.2.dp, CyanPrimary) else null,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() }
            .testTag("preset_row_${preset.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = getLocalizedPresetTitle(preset.title),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                )

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isSelected) CyanPrimary else DarkSurface,
                    modifier = Modifier
                        .clickable { onSelect() }
                        .testTag("select_preset_${preset.id}")
                ) {
                    Text(
                        text = if (isSelected) stringResource(R.string.presets_default_badge) else stringResource(R.string.home_choose_preset),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) DarkBackground else TextPrimary,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formula,
                    fontSize = 12.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = onMoveUp,
                        enabled = canMoveUp,
                        modifier = Modifier
                            .size(26.dp)
                            .testTag("move_up_preset_${preset.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowUp,
                            contentDescription = stringResource(R.string.cd_move_up),
                            tint = if (canMoveUp) CyanPrimary else TextMuted.copy(alpha = 0.25f),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = onMoveDown,
                        enabled = canMoveDown,
                        modifier = Modifier
                            .size(26.dp)
                            .testTag("move_down_preset_${preset.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = stringResource(R.string.cd_move_down),
                            tint = if (canMoveDown) CyanPrimary else TextMuted.copy(alpha = 0.25f),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .size(26.dp)
                            .testTag("edit_preset_icon_${preset.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = stringResource(R.string.cd_edit_preset),
                            tint = CyanPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                    }

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(26.dp)
                            .testTag("delete_preset_${preset.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = stringResource(R.string.cd_delete_preset),
                            tint = TextMuted,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}
