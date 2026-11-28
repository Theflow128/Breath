package com.example.ui.screens.session

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.util.TimeFormatter
import com.example.playback.engine.BreathPhase
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.ExhaleRose
import com.example.ui.theme.HoldAmber
import com.example.ui.theme.HoldPurple
import com.example.ui.theme.InhaleTeal
import com.example.ui.theme.TextPrimary

@Composable
fun BreathAnimationCircle(
    currentPhase: BreathPhase,
    secondsRemaining: Int,
    totalPhaseSeconds: Int,
    modifier: Modifier = Modifier,
    circleSize: Dp = 210.dp
) {
    val phaseColor by animateColorAsState(
        targetValue = when (currentPhase) {
            BreathPhase.INHALE -> InhaleTeal
            BreathPhase.HOLD_INHALE -> HoldPurple
            BreathPhase.EXHALE -> ExhaleRose
            BreathPhase.HOLD_EXHALE -> HoldAmber
            BreathPhase.FINISHED,
            BreathPhase.IDLE -> CyanPrimary
        },
        animationSpec = tween(600),
        label = "phaseColor"
    )

    val targetScale = when (currentPhase) {
        BreathPhase.INHALE,
        BreathPhase.HOLD_INHALE -> 1.0f
        BreathPhase.EXHALE,
        BreathPhase.HOLD_EXHALE -> 0.35f
        BreathPhase.FINISHED,
        BreathPhase.IDLE -> 0.7f
    }

    val phaseAnimDuration = (totalPhaseSeconds * 1000).coerceAtLeast(300)
    val animatedScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(
            durationMillis = if (currentPhase == BreathPhase.HOLD_INHALE || currentPhase == BreathPhase.HOLD_EXHALE) 300 else phaseAnimDuration,
            easing = LinearEasing
        ),
        label = "circleScale"
    )

    val density = LocalDensity.current
    val outerStroke = remember(density) { Stroke(width = with(density) { 2.dp.toPx() }) }
    val innerStroke = remember(density) { Stroke(width = with(density) { 3.dp.toPx() }) }

    val countFontSize = (circleSize.value * 0.20f).coerceIn(24f, 44f).sp
    val labelFontSize = (circleSize.value * 0.076f).coerceIn(12f, 16f).sp

    Box(
        modifier = modifier
            .size(circleSize)
            .testTag("breathing_circle_container"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = this.center
            val maxRadius = size.minDimension / 2f
            val baseRadius = maxRadius * 0.85f
            val currentRadius = baseRadius * (0.35f + animatedScale * 0.65f)
            val glowRadius = (currentRadius * 1.35f).coerceAtLeast(1f)

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(phaseColor.copy(alpha = 0.25f), Color.Transparent),
                    center = center,
                    radius = glowRadius
                ),
                radius = glowRadius,
                center = center
            )

            drawCircle(
                color = phaseColor.copy(alpha = 0.15f),
                radius = currentRadius * 1.15f,
                center = center,
                style = outerStroke
            )

            drawCircle(
                color = phaseColor.copy(alpha = 0.35f),
                radius = currentRadius,
                center = center,
                style = innerStroke
            )

            drawCircle(
                color = phaseColor.copy(alpha = 0.12f),
                radius = currentRadius,
                center = center
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (currentPhase == BreathPhase.FINISHED || currentPhase == BreathPhase.IDLE) {
                    "—"
                } else {
                    TimeFormatter.formatTwoDigits(secondsRemaining)
                },
                fontSize = countFontSize,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary,
                modifier = Modifier.testTag("phase_countdown_text")
            )
            Text(
                text = stringResource(currentPhase.nameResId),
                fontSize = labelFontSize,
                fontWeight = FontWeight.SemiBold,
                color = phaseColor,
                textAlign = TextAlign.Center,
                maxLines = 2,
                modifier = Modifier
                    .padding(top = 2.dp, start = 12.dp, end = 12.dp)
                    .testTag("phase_label_text")
            )
        }
    }
}
