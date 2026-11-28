package com.example.ui.screens.session

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.util.TimeFormatter
import com.example.core.util.getLocalizedPresetTitle
import com.example.playback.engine.BreathSessionState
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.CyanPrimaryContainer
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber

@Composable
fun BreathSessionScreen(
    sessionState: BreathSessionState,
    onPauseToggle: () -> Unit,
    onStop: () -> Unit,
    onSkipPhase: () -> Unit,
    onSoundToggle: (Boolean) -> Unit,
    onVibrationToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        val isWide = maxWidth >= 600.dp || maxWidth > maxHeight
        val circleCalculatedSize = if (isWide) {
            minOf(maxHeight * 0.55f, 180.dp)
        } else {
            minOf(maxWidth * 0.65f, maxHeight * 0.38f, 220.dp)
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                ) {
                    Text(
                        text = getLocalizedPresetTitle(sessionState.presetTitle),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = if (sessionState.isPaused) {
                            stringResource(R.string.session_paused)
                        } else {
                            stringResource(R.string.session_in_progress)
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (sessionState.isPaused) WarningAmber else CyanPrimary
                    )
                }

                IconButton(
                    onClick = onStop,
                    colors = IconButtonDefaults.iconButtonColors(containerColor = DarkSurfaceVariant),
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("session_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.action_stop),
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            if (isWide) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1.1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        BreathAnimationCircle(
                            currentPhase = sessionState.currentPhase,
                            secondsRemaining = sessionState.phaseSecondsRemaining,
                            totalPhaseSeconds = sessionState.phaseTotalSeconds,
                            circleSize = circleCalculatedSize
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = stringResource(sessionState.currentPhase.descResId),
                            fontSize = 13.sp,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        BadgesRow(sessionState = sessionState)
                    }

                    Column(
                        modifier = Modifier.weight(0.9f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                SessionControlsRow(
                                    sessionState = sessionState,
                                    onSoundToggle = onSoundToggle,
                                    onPauseToggle = onPauseToggle,
                                    onSkipPhase = onSkipPhase,
                                    onVibrationToggle = onVibrationToggle
                                )

                                StopSessionButton(onStop = onStop)
                            }
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(8.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    BreathAnimationCircle(
                        currentPhase = sessionState.currentPhase,
                        secondsRemaining = sessionState.phaseSecondsRemaining,
                        totalPhaseSeconds = sessionState.phaseTotalSeconds,
                        circleSize = circleCalculatedSize
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = stringResource(sessionState.currentPhase.descResId),
                        fontSize = 14.sp,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    BadgesRow(sessionState = sessionState)
                }

                Spacer(modifier = Modifier.height(8.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    SessionControlsRow(
                        sessionState = sessionState,
                        onSoundToggle = onSoundToggle,
                        onPauseToggle = onPauseToggle,
                        onSkipPhase = onSkipPhase,
                        onVibrationToggle = onVibrationToggle
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    StopSessionButton(onStop = onStop)
                }
            }
        }
    }
}

@Composable
private fun StopSessionButton(onStop: () -> Unit) {
    Button(
        onClick = onStop,
        colors = ButtonDefaults.buttonColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(10.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        modifier = Modifier.testTag("session_stop_button")
    ) {
        Icon(
            imageVector = Icons.Default.Stop,
            contentDescription = null,
            tint = ErrorRed,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = stringResource(R.string.action_stop),
            color = TextPrimary,
            fontSize = 13.sp,
            maxLines = 1,
            softWrap = false
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BadgesRow(sessionState: BreathSessionState) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = DarkSurfaceVariant
        ) {
            Text(
                text = stringResource(R.string.session_cycle_count, sessionState.cycleCount),
                color = TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = DarkSurfaceVariant
        ) {
            val timeText = TimeFormatter.formatMmSs(sessionState.totalElapsedSeconds)
            val targetText = if (sessionState.isInfinite) {
                "∞"
            } else {
                TimeFormatter.formatMmSs(sessionState.targetTotalSeconds)
            }
            Text(
                text = "$timeText / $targetText",
                color = CyanPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun SessionControlsRow(
    sessionState: BreathSessionState,
    onSoundToggle: (Boolean) -> Unit,
    onPauseToggle: () -> Unit,
    onSkipPhase: () -> Unit,
    onVibrationToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = { onSoundToggle(!sessionState.isSoundEnabled) },
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = if (sessionState.isSoundEnabled) DarkSurfaceVariant else DarkSurface
            ),
            modifier = Modifier.testTag("session_sound_toggle")
        ) {
            Icon(
                imageVector = if (sessionState.isSoundEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                contentDescription = if (sessionState.isSoundEnabled) {
                    stringResource(R.string.session_sound_on)
                } else {
                    stringResource(R.string.session_sound_off)
                },
                tint = if (sessionState.isSoundEnabled) CyanPrimary else TextMuted
            )
        }

        FloatingActionButton(
            onClick = onPauseToggle,
            containerColor = CyanPrimary,
            contentColor = CyanPrimaryContainer,
            shape = CircleShape,
            modifier = Modifier
                .size(60.dp)
                .testTag("session_pause_resume_fab")
        ) {
            Icon(
                imageVector = if (sessionState.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                contentDescription = if (sessionState.isPaused) {
                    stringResource(R.string.action_resume)
                } else {
                    stringResource(R.string.action_pause)
                },
                modifier = Modifier.size(30.dp)
            )
        }

        IconButton(
            onClick = onSkipPhase,
            colors = IconButtonDefaults.iconButtonColors(containerColor = DarkSurfaceVariant),
            modifier = Modifier.testTag("session_skip_phase_button")
        ) {
            Icon(
                imageVector = Icons.Default.SkipNext,
                contentDescription = stringResource(R.string.action_skip_phase),
                tint = TextPrimary
            )
        }

        IconButton(
            onClick = { onVibrationToggle(!sessionState.isVibrationEnabled) },
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = if (sessionState.isVibrationEnabled) DarkSurfaceVariant else DarkSurface
            ),
            modifier = Modifier.testTag("session_vibe_toggle")
        ) {
            Icon(
                imageVector = Icons.Default.Vibration,
                contentDescription = if (sessionState.isVibrationEnabled) {
                    stringResource(R.string.session_vibration_on)
                } else {
                    stringResource(R.string.session_vibration_off)
                },
                tint = if (sessionState.isVibrationEnabled) CyanPrimary else TextMuted
            )
        }
    }
}
