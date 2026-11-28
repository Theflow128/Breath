package com.example.ui.screens.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.util.PresetConstants
import com.example.data.BreathPreset
import com.example.playback.audio.SoundType
import com.example.ui.components.presets.BreathConstructorCard
import com.example.ui.components.presets.PresetItemRow
import com.example.ui.components.settings.SettingsContent
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkOutline
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    appLanguage: String = "en",
    selectedPresetTitle: String,
    inhaleSec: Int,
    holdInhaleSec: Int,
    exhaleSec: Int,
    holdExhaleSec: Int,
    sessionMinutes: Int,
    presets: List<BreathPreset>,
    clickVolume: Float,
    isSoundEnabled: Boolean,
    isVibrationEnabled: Boolean,
    vibrationIntensity: Float = PresetConstants.DEFAULT_VIBRATION_INTENSITY,
    vibrationDurationScale: Float = PresetConstants.DEFAULT_VIBRATION_DURATION_SCALE,
    inhaleSound: SoundType = SoundType.CLICK,
    holdInhaleSound: SoundType = SoundType.CLICK,
    exhaleSound: SoundType = SoundType.DROP,
    holdExhaleSound: SoundType = SoundType.CLICK,
    finishSound: SoundType = SoundType.ZEN_GONG,
    onLanguageChange: (String) -> Unit = {},
    onInhaleChange: (Int) -> Unit,
    onHoldInhaleChange: (Int) -> Unit,
    onExhaleChange: (Int) -> Unit,
    onHoldExhaleChange: (Int) -> Unit,
    onMinutesChange: (Int) -> Unit,
    onSelectPreset: (BreathPreset) -> Unit,
    onEditPresetClick: (BreathPreset) -> Unit = {},
    onDeletePreset: (BreathPreset) -> Unit,
    onMovePreset: (BreathPreset, Boolean) -> Unit = { _, _ -> },
    onStartSession: () -> Unit,
    onSavePresetClick: () -> Unit,
    onOpenPresets: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onVolumeChange: (Float) -> Unit,
    onSoundToggle: (Boolean) -> Unit,
    onVibrationToggle: (Boolean) -> Unit,
    onVibrationIntensityChange: (Float) -> Unit = {},
    onVibrationDurationScaleChange: (Float) -> Unit = {},
    onInhaleSoundChange: (SoundType) -> Unit = {},
    onHoldInhaleSoundChange: (SoundType) -> Unit = {},
    onExhaleSoundChange: (SoundType) -> Unit = {},
    onHoldExhaleSoundChange: (SoundType) -> Unit = {},
    onFinishSoundChange: (SoundType) -> Unit = {},
    onPreviewSound: (SoundType) -> Unit = {},
    onPreviewVibration: (Float, Float) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    var selectedRailTab by remember { mutableIntStateOf(0) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        val isTabletOrExpanded = maxWidth >= 840.dp
        val isWide = maxWidth >= 600.dp || maxWidth > maxHeight

        if (isTabletOrExpanded) {
            if (selectedRailTab != 0) {
                BackHandler { selectedRailTab = 0 }
            }

            Row(modifier = Modifier.fillMaxSize()) {
                val railColors = NavigationRailItemDefaults.colors(
                    selectedIconColor = DarkBackground,
                    selectedTextColor = CyanPrimary,
                    indicatorColor = CyanPrimary,
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextMuted
                )

                NavigationRail(
                    containerColor = DarkSurface,
                    contentColor = TextPrimary,
                    header = {
                        Surface(
                            shape = CircleShape,
                            color = CyanPrimary.copy(alpha = 0.15f),
                            modifier = Modifier
                                .size(44.dp)
                                .padding(top = 8.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.SelfImprovement,
                                    contentDescription = stringResource(R.string.cd_app_icon),
                                    tint = CyanPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxHeight()
                        .testTag("tablet_navigation_rail")
                ) {
                    Spacer(modifier = Modifier.height(16.dp))
                    NavigationRailItem(
                        selected = selectedRailTab == 0,
                        onClick = { selectedRailTab = 0 },
                        icon = { Icon(Icons.Default.SelfImprovement, contentDescription = null) },
                        label = {
                            Text(
                                text = stringResource(R.string.nav_home),
                                fontSize = 11.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        },
                        colors = railColors,
                        modifier = Modifier.testTag("nav_rail_home")
                    )
                    NavigationRailItem(
                        selected = selectedRailTab == 1,
                        onClick = { selectedRailTab = 1 },
                        icon = { Icon(Icons.Default.Tune, contentDescription = null) },
                        label = {
                            Text(
                                text = stringResource(R.string.nav_presets),
                                fontSize = 11.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        },
                        colors = railColors,
                        modifier = Modifier.testTag("nav_rail_presets")
                    )
                    NavigationRailItem(
                        selected = selectedRailTab == 2,
                        onClick = { selectedRailTab = 2 },
                        icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                        label = {
                            Text(
                                text = stringResource(R.string.nav_settings),
                                fontSize = 11.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        },
                        colors = railColors,
                        modifier = Modifier.testTag("nav_rail_settings")
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                ) {
                    when (selectedRailTab) {
                        0 -> {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.spacedBy(24.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    ActivePresetCard(
                                        selectedPresetTitle = selectedPresetTitle,
                                        inhaleSec = inhaleSec,
                                        holdInhaleSec = holdInhaleSec,
                                        exhaleSec = exhaleSec,
                                        holdExhaleSec = holdExhaleSec,
                                        onOpenPresets = { selectedRailTab = 1 }
                                    )

                                    StartSessionButton(onStartSession = onStartSession)
                                }

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    SessionDurationCard(
                                        sessionMinutes = sessionMinutes,
                                        onMinutesChange = onMinutesChange
                                    )
                                }
                            }
                        }
                        1 -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                LazyColumn(
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .widthIn(max = 760.dp)
                                        .fillMaxHeight()
                                ) {
                                    item(key = "tablet_constructor_header") {
                                        Text(
                                            text = stringResource(R.string.presets_custom_constructor),
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CyanPrimary,
                                            modifier = Modifier.padding(bottom = 2.dp)
                                        )
                                    }

                                    item(key = "tablet_constructor_card") {
                                        BreathConstructorCard(
                                            customInhale = inhaleSec,
                                            customHoldInhale = holdInhaleSec,
                                            customExhale = exhaleSec,
                                            customHoldExhale = holdExhaleSec,
                                            onInhaleChange = onInhaleChange,
                                            onHoldInhaleChange = onHoldInhaleChange,
                                            onExhaleChange = onExhaleChange,
                                            onHoldExhaleChange = onHoldExhaleChange,
                                            onSaveNewPreset = onSavePresetClick
                                        )
                                    }

                                    item(key = "tablet_presets_header") {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = stringResource(R.string.presets_saved_list),
                                            fontSize = 16.sp,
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
                                            onSelect = { onSelectPreset(preset) },
                                            onEdit = { onEditPresetClick(preset) },
                                            onDelete = { onDeletePreset(preset) }
                                        )
                                    }
                                }
                            }
                        }
                        2 -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .widthIn(max = 680.dp)
                                        .verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.settings_title),
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = DarkSurface),
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(1.dp, DarkOutline.copy(alpha = 0.3f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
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
                                                .padding(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            val scrollState = rememberScrollState()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = if (isWide) 24.dp else 16.dp)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Spacer(modifier = Modifier.height(12.dp))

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
                            Surface(
                                shape = CircleShape,
                                color = CyanPrimary.copy(alpha = 0.15f),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.SelfImprovement,
                                        contentDescription = stringResource(R.string.cd_app_icon),
                                        tint = CyanPrimary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = stringResource(R.string.app_subtitle),
                                    fontSize = 11.sp,
                                    color = TextMuted
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedButton(
                                onClick = onOpenPresets,
                                shape = RoundedCornerShape(20.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = DarkSurfaceVariant.copy(alpha = 0.6f),
                                    contentColor = CyanPrimary
                                ),
                                border = BorderStroke(1.dp, DarkOutline.copy(alpha = 0.4f)),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("open_presets_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = stringResource(R.string.cd_presets_icon),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.action_presets),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }

                            IconButton(
                                onClick = onOpenSettings,
                                colors = IconButtonDefaults.iconButtonColors(
                                    containerColor = DarkSurfaceVariant.copy(alpha = 0.6f),
                                    contentColor = TextPrimary
                                ),
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("open_settings_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = stringResource(R.string.cd_settings_icon),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (isWide) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                ActivePresetCard(
                                    selectedPresetTitle = selectedPresetTitle,
                                    inhaleSec = inhaleSec,
                                    holdInhaleSec = holdInhaleSec,
                                    exhaleSec = exhaleSec,
                                    holdExhaleSec = holdExhaleSec,
                                    onOpenPresets = onOpenPresets
                                )

                                StartSessionButton(onStartSession = onStartSession)
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                SessionDurationCard(
                                    sessionMinutes = sessionMinutes,
                                    onMinutesChange = onMinutesChange
                                )

                                Text(
                                    text = stringResource(R.string.home_duration_hint),
                                    fontSize = 12.sp,
                                    color = TextMuted,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    } else {
                        ActivePresetCard(
                            selectedPresetTitle = selectedPresetTitle,
                            inhaleSec = inhaleSec,
                            holdInhaleSec = holdInhaleSec,
                            exhaleSec = exhaleSec,
                            holdExhaleSec = holdExhaleSec,
                            onOpenPresets = onOpenPresets
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        SessionDurationCard(
                            sessionMinutes = sessionMinutes,
                            onMinutesChange = onMinutesChange
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        StartSessionButton(onStartSession = onStartSession)
                    }
                }

                if (!isWide) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.home_duration_hint),
                            fontSize = 12.sp,
                            color = TextMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}
