package com.example.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.util.getLocalizedPresetTitle
import com.example.ui.components.presets.PhasePill
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.DarkOutline
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.ExhaleRose
import com.example.ui.theme.HoldAmber
import com.example.ui.theme.HoldPurple
import com.example.ui.theme.InhaleTeal
import com.example.ui.theme.TextPrimary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ActivePresetCard(
    selectedPresetTitle: String,
    inhaleSec: Int,
    holdInhaleSec: Int,
    exhaleSec: Int,
    holdExhaleSec: Int,
    onOpenPresets: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, DarkOutline.copy(alpha = 0.3f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("active_preset_card")
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.home_active_preset).uppercase(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyanPrimary,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                )

                TextButton(
                    onClick = onOpenPresets,
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                    modifier = Modifier.testTag("change_preset_link")
                ) {
                    Text(
                        text = stringResource(R.string.action_edit),
                        fontSize = 12.sp,
                        color = CyanPrimary,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = getLocalizedPresetTitle(selectedPresetTitle),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            val secUnit = stringResource(R.string.unit_sec_short)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PhasePill(stringResource(R.string.stepper_inhale), "$inhaleSec$secUnit", InhaleTeal)
                if (holdInhaleSec > 0) {
                    PhasePill(stringResource(R.string.phase_hold_inhale), "$holdInhaleSec$secUnit", HoldPurple)
                }
                PhasePill(stringResource(R.string.stepper_exhale), "$exhaleSec$secUnit", ExhaleRose)
                if (holdExhaleSec > 0) {
                    PhasePill(stringResource(R.string.phase_hold_exhale), "$holdExhaleSec$secUnit", HoldAmber)
                }
            }
        }
    }
}
