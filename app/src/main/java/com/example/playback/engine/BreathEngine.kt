package com.example.playback.engine

import com.example.core.util.PresetConstants
import com.example.playback.audio.SoundType

/**
 * Pure state machine that encapsulates timer calculations, phase transitions, and cycle progression.
 */
object BreathEngine {

    sealed class TickResult {
        data class Progress(val newState: BreathSessionState) : TickResult()
        data class PhaseTransition(val newState: BreathSessionState, val newPhase: BreathPhase) : TickResult()
        data class Completed(val newState: BreathSessionState) : TickResult()
    }

    fun createInitialState(
        title: String,
        inhaleSec: Int,
        holdInhaleSec: Int,
        exhaleSec: Int,
        holdExhaleSec: Int,
        sessionMinutes: Int,
        clickVolume: Float,
        isSoundEnabled: Boolean,
        isVibrationEnabled: Boolean,
        vibrationIntensity: Float = PresetConstants.DEFAULT_VIBRATION_INTENSITY,
        vibrationDurationScale: Float = PresetConstants.DEFAULT_VIBRATION_DURATION_SCALE,
        inhaleSound: SoundType = SoundType.CLICK,
        holdInhaleSound: SoundType = SoundType.CLICK,
        exhaleSound: SoundType = SoundType.DROP,
        holdExhaleSound: SoundType = SoundType.CLICK,
        finishSound: SoundType = SoundType.ZEN_GONG
    ): BreathSessionState {
        return BreathSessionState(
            presetTitle = title,
            inhaleSec = inhaleSec,
            holdInhaleSec = holdInhaleSec,
            exhaleSec = exhaleSec,
            holdExhaleSec = holdExhaleSec,
            sessionMinutes = sessionMinutes,
            currentPhase = BreathPhase.INHALE,
            phaseSecondsRemaining = inhaleSec,
            phaseTotalSeconds = inhaleSec,
            totalElapsedSeconds = 0,
            cycleCount = 1,
            isRunning = true,
            isPaused = false,
            clickVolume = clickVolume,
            isSoundEnabled = isSoundEnabled,
            isVibrationEnabled = isVibrationEnabled,
            vibrationIntensity = vibrationIntensity,
            vibrationDurationScale = vibrationDurationScale,
            inhaleSound = inhaleSound,
            holdInhaleSound = holdInhaleSound,
            exhaleSound = exhaleSound,
            holdExhaleSound = holdExhaleSound,
            finishSound = finishSound
        )
    }

    fun processTick(state: BreathSessionState): TickResult {
        val newElapsed = state.totalElapsedSeconds + 1
        val newPhaseRemaining = state.phaseSecondsRemaining - 1

        if (!state.isInfinite && newElapsed >= state.targetTotalSeconds) {
            val completedState = state.copy(
                isRunning = false,
                isPaused = false,
                currentPhase = BreathPhase.FINISHED,
                phaseSecondsRemaining = 0,
                totalElapsedSeconds = newElapsed
            )
            return TickResult.Completed(completedState)
        }

        return if (newPhaseRemaining > 0) {
            TickResult.Progress(
                state.copy(
                    totalElapsedSeconds = newElapsed,
                    phaseSecondsRemaining = newPhaseRemaining
                )
            )
        } else {
            val updatedState = state.copy(totalElapsedSeconds = newElapsed)
            val (nextPhase, nextSecs, newCycle) = getNextPhaseInfo(updatedState)
            val transitionedState = updatedState.copy(
                currentPhase = nextPhase,
                phaseSecondsRemaining = nextSecs,
                phaseTotalSeconds = nextSecs,
                cycleCount = newCycle
            )
            TickResult.PhaseTransition(transitionedState, nextPhase)
        }
    }

    fun skipToNextPhase(state: BreathSessionState): BreathSessionState {
        val (nextPhase, nextSecs, newCycle) = getNextPhaseInfo(state)
        return state.copy(
            currentPhase = nextPhase,
            phaseSecondsRemaining = nextSecs,
            phaseTotalSeconds = nextSecs,
            cycleCount = newCycle
        )
    }

    fun getNextPhaseInfo(state: BreathSessionState): Triple<BreathPhase, Int, Int> {
        return when (state.currentPhase) {
            BreathPhase.INHALE -> {
                if (state.holdInhaleSec > 0) {
                    Triple(BreathPhase.HOLD_INHALE, state.holdInhaleSec, state.cycleCount)
                } else {
                    Triple(BreathPhase.EXHALE, state.exhaleSec, state.cycleCount)
                }
            }
            BreathPhase.HOLD_INHALE -> {
                Triple(BreathPhase.EXHALE, state.exhaleSec, state.cycleCount)
            }
            BreathPhase.EXHALE -> {
                if (state.holdExhaleSec > 0) {
                    Triple(BreathPhase.HOLD_EXHALE, state.holdExhaleSec, state.cycleCount)
                } else {
                    Triple(BreathPhase.INHALE, state.inhaleSec, state.cycleCount + 1)
                }
            }
            BreathPhase.HOLD_EXHALE,
            BreathPhase.FINISHED,
            BreathPhase.IDLE -> {
                Triple(BreathPhase.INHALE, state.inhaleSec, state.cycleCount + 1)
            }
        }
    }
}
