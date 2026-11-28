package com.example

import com.example.core.util.PresetConstants
import com.example.core.util.TimeFormatter
import com.example.playback.audio.AudioSynthHelper
import com.example.playback.audio.SoundType
import com.example.playback.engine.BreathEngine
import com.example.playback.engine.BreathPhase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class ExampleUnitTest {
    @Test
    fun testSoundTypeParsing() {
        // Test parsing by enum name
        assertEquals(SoundType.CLICK, SoundType.fromString("CLICK"))
        assertEquals(SoundType.BELL, SoundType.fromString("BELL"))
        assertEquals(SoundType.ZEN_GONG, SoundType.fromString("ZEN_GONG"))
        assertEquals(SoundType.DIGITAL_PIP, SoundType.fromString("DIGITAL_PIP"))

        // Test parsing by id (lowercase)
        assertEquals(SoundType.CLICK, SoundType.fromString("click"))
        assertEquals(SoundType.BELL, SoundType.fromString("bell"))
        assertEquals(SoundType.ZEN_GONG, SoundType.fromString("zen_gong"))
        assertEquals(SoundType.DIGITAL_PIP, SoundType.fromString("digital_pip"))
        assertEquals(SoundType.MARIMBA, SoundType.fromString("marimba"))

        // Test edge cases: null, empty, unknown
        assertEquals(SoundType.CLICK, SoundType.fromString(null))
        assertEquals(SoundType.CLICK, SoundType.fromString(""))
        assertEquals(SoundType.CLICK, SoundType.fromString("unknown_sample"))
        assertEquals(SoundType.CLICK, SoundType.fromId(null))
        assertEquals(SoundType.DROP, SoundType.fromId("drop"))
    }

    @Test
    fun testNormalizedAudioVolumeAndSilence() {
        for (type in SoundType.entries) {
            val (pcmFull, _) = AudioSynthHelper.createPcmDataForType(type, volume = 1.0f)
            val peak = pcmFull.maxOf { abs(it.toInt()) }
            if (type == SoundType.SILENT) {
                assertEquals(0, peak)
            } else {
                assertTrue("Expected loud normalized peak for $type, was $peak", peak >= 29000)
            }

            val (pcmZero, _) = AudioSynthHelper.createPcmDataForType(type, volume = 0.0f)
            assertEquals(0, pcmZero.maxOf { abs(it.toInt()) })
        }
    }

    @Test
    fun testAudioCacheIsolationAndHalfVolumeScaling() {
        val (fullA, durA) = AudioSynthHelper.createPcmDataForType(SoundType.CLICK, volume = 1.0f)
        val (fullB, durB) = AudioSynthHelper.createPcmDataForType(SoundType.CLICK, volume = 1.0f)
        assertEquals(durA, durB)
        assertNotSame(fullA, fullB)

        val (half, _) = AudioSynthHelper.createPcmDataForType(SoundType.CLICK, volume = 0.5f)
        val fullPeak = fullA.maxOf { abs(it.toInt()) }
        val halfPeak = half.maxOf { abs(it.toInt()) }
        assertTrue(
            "Expected half volume peak (~${fullPeak / 2}) to be proportional, was $halfPeak",
            abs(halfPeak - (fullPeak / 2)) <= 2
        )
    }

    @Test
    fun testTimeFormatter() {
        assertEquals("00:00", TimeFormatter.formatMmSs(-5))
        assertEquals("00:09", TimeFormatter.formatMmSs(9))
        assertEquals("01:05", TimeFormatter.formatMmSs(65))
        assertEquals("120:00", TimeFormatter.formatMmSs(7200))
        assertEquals("00", TimeFormatter.formatTwoDigits(-1))
        assertEquals("04", TimeFormatter.formatTwoDigits(4))
        assertEquals("15", TimeFormatter.formatTwoDigits(15))
    }

    @Test
    fun testPresetConstantsNormalizationAndBounds() {
        assertEquals(120, PresetConstants.MAX_SESSION_MINUTES)
        assertEquals("Квадратное дыхание", PresetConstants.normalizeTitle("Квадратное дыхание (4-4-4-4)"))
        assertEquals("Расслабление", PresetConstants.normalizeTitle("4-7-8 Расслабление"))
        assertEquals("My Custom", PresetConstants.normalizeTitle("My Custom"))
    }

    @Test
    fun testBreathEngineTransitionsAndCompletion() {
        var state = BreathEngine.createInitialState(
            title = "4-0-4-0",
            inhaleSec = 2,
            holdInhaleSec = 0,
            exhaleSec = 2,
            holdExhaleSec = 0,
            sessionMinutes = 1,
            clickVolume = 0.8f,
            isSoundEnabled = true,
            isVibrationEnabled = false
        )

        // 1s tick -> still INHALE
        val t1 = BreathEngine.processTick(state) as BreathEngine.TickResult.Progress
        state = t1.newState
        assertEquals(BreathPhase.INHALE, state.currentPhase)
        assertEquals(1, state.phaseSecondsRemaining)
        assertEquals(1, state.totalElapsedSeconds)

        // 2s tick -> skips 0s holdInhale directly to EXHALE
        val t2 = BreathEngine.processTick(state) as BreathEngine.TickResult.PhaseTransition
        state = t2.newState
        assertEquals(BreathPhase.EXHALE, t2.newPhase)
        assertEquals(2, state.phaseSecondsRemaining)
        assertEquals(1, state.cycleCount)

        // Advance through EXHALE -> skips 0s holdExhale to INHALE cycle 2
        state = (BreathEngine.processTick(state) as BreathEngine.TickResult.Progress).newState
        val t4 = BreathEngine.processTick(state) as BreathEngine.TickResult.PhaseTransition
        state = t4.newState
        assertEquals(BreathPhase.INHALE, t4.newPhase)
        assertEquals(2, state.cycleCount)

        // Final second of 1-minute session -> Completed with totalElapsedSeconds == 60
        val almostDone = state.copy(totalElapsedSeconds = 59, phaseSecondsRemaining = 1)
        val completed = BreathEngine.processTick(almostDone) as BreathEngine.TickResult.Completed
        assertEquals(BreathPhase.FINISHED, completed.newState.currentPhase)
        assertEquals(60, completed.newState.totalElapsedSeconds)
        assertEquals(0, completed.newState.phaseSecondsRemaining)
        assertEquals(false, completed.newState.isRunning)
    }
}
