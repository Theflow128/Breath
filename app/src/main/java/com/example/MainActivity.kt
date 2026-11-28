package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.playback.engine.BreathPhase
import com.example.ui.components.presets.EditPresetDialog
import com.example.ui.components.presets.PresetsWindow
import com.example.ui.components.presets.SavePresetDialog
import com.example.ui.components.settings.SettingsDialog
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.session.BreathSessionScreen
import com.example.ui.state.ActiveDialogState
import com.example.ui.state.BreathUiIntent
import com.example.ui.state.BreathViewModel
import com.example.ui.theme.MyApplicationTheme
import java.util.Locale

class MainActivity : ComponentActivity() {

    private val requestNotificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        checkAndRequestPermissions()

        setContent {
            val viewModel: BreathViewModel = viewModel(
                factory = BreathViewModel.Factory(application)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val sessionState = uiState.session
            val presetState = uiState.preset
            val settingsState = uiState.settings

            val currentContext = LocalContext.current
            val localizedContext = remember(settingsState.appLanguage, currentContext) {
                val locale = Locale(settingsState.appLanguage)
                val config = Configuration(currentContext.resources.configuration).apply {
                    setLocale(locale)
                }
                currentContext.createConfigurationContext(config)
            }

            CompositionLocalProvider(
                LocalContext provides localizedContext,
                LocalConfiguration provides localizedContext.resources.configuration
            ) {
                MyApplicationTheme {
                    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                        val isActiveSession = sessionState.isRunning ||
                            (sessionState.currentPhase != BreathPhase.IDLE &&
                                sessionState.currentPhase != BreathPhase.FINISHED)

                        if (isActiveSession) {
                            BreathSessionScreen(
                                sessionState = sessionState,
                                onPauseToggle = { viewModel.onIntent(BreathUiIntent.TogglePause) },
                                onStop = { viewModel.onIntent(BreathUiIntent.StopSession) },
                                onSkipPhase = { viewModel.onIntent(BreathUiIntent.SkipPhase) },
                                onSoundToggle = { viewModel.onIntent(BreathUiIntent.SetSoundEnabled(it)) },
                                onVibrationToggle = { viewModel.onIntent(BreathUiIntent.SetVibrationEnabled(it)) },
                                modifier = Modifier.padding(innerPadding)
                            )
                        } else {
                            HomeScreen(
                                appLanguage = settingsState.appLanguage,
                                selectedPresetTitle = presetState.selectedTitle,
                                inhaleSec = presetState.inhaleSec,
                                holdInhaleSec = presetState.holdInhaleSec,
                                exhaleSec = presetState.exhaleSec,
                                holdExhaleSec = presetState.holdExhaleSec,
                                sessionMinutes = presetState.sessionMinutes,
                                presets = presetState.presetsList,
                                clickVolume = settingsState.clickVolume,
                                isSoundEnabled = settingsState.isSoundEnabled,
                                isVibrationEnabled = settingsState.isVibrationEnabled,
                                vibrationIntensity = settingsState.vibrationIntensity,
                                vibrationDurationScale = settingsState.vibrationDurationScale,
                                inhaleSound = settingsState.inhaleSound,
                                holdInhaleSound = settingsState.holdInhaleSound,
                                exhaleSound = settingsState.exhaleSound,
                                holdExhaleSound = settingsState.holdExhaleSound,
                                finishSound = settingsState.finishSound,
                                onLanguageChange = { viewModel.onIntent(BreathUiIntent.SetAppLanguage(it)) },
                                onInhaleChange = { viewModel.onIntent(BreathUiIntent.SetInhale(it)) },
                                onHoldInhaleChange = { viewModel.onIntent(BreathUiIntent.SetHoldInhale(it)) },
                                onExhaleChange = { viewModel.onIntent(BreathUiIntent.SetExhale(it)) },
                                onHoldExhaleChange = { viewModel.onIntent(BreathUiIntent.SetHoldExhale(it)) },
                                onMinutesChange = { viewModel.onIntent(BreathUiIntent.SetSessionMinutes(it)) },
                                onSelectPreset = { viewModel.onIntent(BreathUiIntent.SelectPreset(it)) },
                                onEditPresetClick = {
                                    viewModel.onIntent(BreathUiIntent.ShowDialog(ActiveDialogState.EditPreset(it)))
                                },
                                onDeletePreset = { viewModel.onIntent(BreathUiIntent.DeletePreset(it)) },
                                onMovePreset = { preset, isUp ->
                                    viewModel.onIntent(BreathUiIntent.MovePreset(preset, isUp))
                                },
                                onStartSession = { viewModel.onIntent(BreathUiIntent.StartSession) },
                                onSavePresetClick = {
                                    viewModel.onIntent(BreathUiIntent.ShowDialog(ActiveDialogState.SavePreset))
                                },
                                onOpenPresets = {
                                    viewModel.onIntent(BreathUiIntent.ShowDialog(ActiveDialogState.PresetsList))
                                },
                                onOpenSettings = {
                                    viewModel.onIntent(BreathUiIntent.ShowDialog(ActiveDialogState.Settings))
                                },
                                onVolumeChange = { viewModel.onIntent(BreathUiIntent.SetClickVolume(it)) },
                                onSoundToggle = { viewModel.onIntent(BreathUiIntent.SetSoundEnabled(it)) },
                                onVibrationToggle = { viewModel.onIntent(BreathUiIntent.SetVibrationEnabled(it)) },
                                onVibrationIntensityChange = {
                                    viewModel.onIntent(BreathUiIntent.SetVibrationIntensity(it))
                                },
                                onVibrationDurationScaleChange = {
                                    viewModel.onIntent(BreathUiIntent.SetVibrationDurationScale(it))
                                },
                                onInhaleSoundChange = { viewModel.onIntent(BreathUiIntent.SetInhaleSound(it)) },
                                onHoldInhaleSoundChange = { viewModel.onIntent(BreathUiIntent.SetHoldInhaleSound(it)) },
                                onExhaleSoundChange = { viewModel.onIntent(BreathUiIntent.SetExhaleSound(it)) },
                                onHoldExhaleSoundChange = { viewModel.onIntent(BreathUiIntent.SetHoldExhaleSound(it)) },
                                onFinishSoundChange = { viewModel.onIntent(BreathUiIntent.SetFinishSound(it)) },
                                onPreviewSound = { viewModel.onIntent(BreathUiIntent.PreviewSound(it)) },
                                onPreviewVibration = { intensity, durationScale ->
                                    viewModel.onIntent(BreathUiIntent.PreviewVibration(intensity, durationScale))
                                },
                                modifier = Modifier.padding(innerPadding)
                            )

                            when (val dialog = uiState.dialogState) {
                                is ActiveDialogState.SavePreset -> {
                                    SavePresetDialog(
                                        onDismiss = { viewModel.onIntent(BreathUiIntent.DismissDialog) },
                                        onSave = { title -> viewModel.onIntent(BreathUiIntent.SavePreset(title)) }
                                    )
                                }
                                is ActiveDialogState.PresetsList -> {
                                    PresetsWindow(
                                        selectedPresetTitle = presetState.selectedTitle,
                                        presets = presetState.presetsList,
                                        customInhale = presetState.inhaleSec,
                                        customHoldInhale = presetState.holdInhaleSec,
                                        customExhale = presetState.exhaleSec,
                                        customHoldExhale = presetState.holdExhaleSec,
                                        onInhaleChange = { viewModel.onIntent(BreathUiIntent.SetInhale(it)) },
                                        onHoldInhaleChange = { viewModel.onIntent(BreathUiIntent.SetHoldInhale(it)) },
                                        onExhaleChange = { viewModel.onIntent(BreathUiIntent.SetExhale(it)) },
                                        onHoldExhaleChange = { viewModel.onIntent(BreathUiIntent.SetHoldExhale(it)) },
                                        onSelectPreset = { viewModel.onIntent(BreathUiIntent.SelectPreset(it)) },
                                        onEditPreset = {
                                            viewModel.onIntent(
                                                BreathUiIntent.ShowDialog(ActiveDialogState.EditPreset(it))
                                            )
                                        },
                                        onDeletePreset = { viewModel.onIntent(BreathUiIntent.DeletePreset(it)) },
                                        onMovePreset = { preset, isUp ->
                                            viewModel.onIntent(BreathUiIntent.MovePreset(preset, isUp))
                                        },
                                        onSaveNewPreset = {
                                            viewModel.onIntent(BreathUiIntent.ShowDialog(ActiveDialogState.SavePreset))
                                        },
                                        onDismiss = { viewModel.onIntent(BreathUiIntent.DismissDialog) }
                                    )
                                }
                                is ActiveDialogState.Settings -> {
                                    SettingsDialog(
                                        appLanguage = settingsState.appLanguage,
                                        clickVolume = settingsState.clickVolume,
                                        isSoundEnabled = settingsState.isSoundEnabled,
                                        isVibrationEnabled = settingsState.isVibrationEnabled,
                                        vibrationIntensity = settingsState.vibrationIntensity,
                                        vibrationDurationScale = settingsState.vibrationDurationScale,
                                        inhaleSound = settingsState.inhaleSound,
                                        holdInhaleSound = settingsState.holdInhaleSound,
                                        exhaleSound = settingsState.exhaleSound,
                                        holdExhaleSound = settingsState.holdExhaleSound,
                                        finishSound = settingsState.finishSound,
                                        onLanguageChange = { viewModel.onIntent(BreathUiIntent.SetAppLanguage(it)) },
                                        onVolumeChange = { viewModel.onIntent(BreathUiIntent.SetClickVolume(it)) },
                                        onSoundToggle = { viewModel.onIntent(BreathUiIntent.SetSoundEnabled(it)) },
                                        onVibrationToggle = {
                                            viewModel.onIntent(BreathUiIntent.SetVibrationEnabled(it))
                                        },
                                        onVibrationIntensityChange = {
                                            viewModel.onIntent(BreathUiIntent.SetVibrationIntensity(it))
                                        },
                                        onVibrationDurationScaleChange = {
                                            viewModel.onIntent(BreathUiIntent.SetVibrationDurationScale(it))
                                        },
                                        onInhaleSoundChange = { viewModel.onIntent(BreathUiIntent.SetInhaleSound(it)) },
                                        onHoldInhaleSoundChange = {
                                            viewModel.onIntent(BreathUiIntent.SetHoldInhaleSound(it))
                                        },
                                        onExhaleSoundChange = { viewModel.onIntent(BreathUiIntent.SetExhaleSound(it)) },
                                        onHoldExhaleSoundChange = {
                                            viewModel.onIntent(BreathUiIntent.SetHoldExhaleSound(it))
                                        },
                                        onFinishSoundChange = { viewModel.onIntent(BreathUiIntent.SetFinishSound(it)) },
                                        onPreviewSound = { viewModel.onIntent(BreathUiIntent.PreviewSound(it)) },
                                        onPreviewVibration = { intensity, durationScale ->
                                            viewModel.onIntent(
                                                BreathUiIntent.PreviewVibration(intensity, durationScale)
                                            )
                                        },
                                        onDismiss = { viewModel.onIntent(BreathUiIntent.DismissDialog) }
                                    )
                                }
                                is ActiveDialogState.EditPreset -> {
                                    EditPresetDialog(
                                        preset = dialog.preset,
                                        onDismiss = { viewModel.onIntent(BreathUiIntent.DismissDialog) },
                                        onSave = { updated ->
                                            viewModel.onIntent(BreathUiIntent.UpdatePreset(updated))
                                        }
                                    )
                                }
                                ActiveDialogState.None -> Unit
                            }
                        }
                    }
                }
            }
        }
    }

    private fun checkAndRequestPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
