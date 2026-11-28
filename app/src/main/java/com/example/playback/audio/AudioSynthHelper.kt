package com.example.playback.audio

import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh

object AudioSynthHelper {

    private const val TWO_PI = 2.0 * Math.PI
    private const val WAV_HEADER_SIZE = 44

    // Unit-gain normalized PCM cache keyed by (SoundType, sampleRate)
    private val unitPcmCache = ConcurrentHashMap<Pair<SoundType, Int>, ShortArray>()

    fun generateWavFileForType(outFile: File, soundType: SoundType, sampleRate: Int = 44100): File {
        if (outFile.exists() && outFile.length() > WAV_HEADER_SIZE) return outFile
        val (pcmData, _) = createPcmDataForType(soundType, sampleRate, 1.0f)
        return writeWavHeaderAndData(outFile, pcmData, sampleRate)
    }

    fun createPcmDataForType(
        soundType: SoundType,
        sampleRate: Int = 44100,
        volume: Float = 1.0f
    ): Pair<ShortArray, Int> {
        val durationMs = durationMsFor(soundType)
        val numSamples = (sampleRate * durationMs) / 1000
        if (soundType == SoundType.SILENT || numSamples <= 0) {
            return ShortArray(numSamples.coerceAtLeast(0)) to durationMs
        }

        val clampedVol = volume.coerceIn(0.0f, 1.0f)
        if (clampedVol <= 0.001f) {
            return ShortArray(numSamples) to durationMs
        }

        val unitPcm = unitPcmCache.getOrPut(soundType to sampleRate) {
            synthesizeUnitPcm(soundType, sampleRate, durationMs, numSamples)
        }

        if (clampedVol >= 0.999f) {
            return unitPcm.copyOf() to durationMs
        }

        val scaled = ShortArray(unitPcm.size)
        for (i in unitPcm.indices) {
            scaled[i] = (unitPcm[i] * clampedVol).toInt().coerceIn(-32768, 32767).toShort()
        }
        return scaled to durationMs
    }

    private fun durationMsFor(soundType: SoundType): Int = when (soundType) {
        SoundType.CLICK -> 40
        SoundType.BELL -> 200
        SoundType.DROP -> 55
        SoundType.MARIMBA -> 130
        SoundType.ZEN_GONG -> 320
        SoundType.DIGITAL_PIP -> 35
        SoundType.SILENT -> 10
    }

    private fun synthesizeUnitPcm(
        soundType: SoundType,
        sampleRate: Int,
        durationMs: Int,
        numSamples: Int
    ): ShortArray {
        val rawSamples = DoubleArray(numSamples)
        val fadeInSamples = when (soundType) {
            SoundType.CLICK, SoundType.DIGITAL_PIP -> (sampleRate * 0.0004).toInt().coerceAtLeast(1)
            else -> (sampleRate * 0.0015).toInt().coerceAtLeast(1)
        }
        val fadeOutSamples = (sampleRate * 0.005).toInt().coerceAtLeast(1)
        val invSampleRate = 1.0 / sampleRate
        val durationSec = durationMs / 1000.0

        val drive = when (soundType) {
            SoundType.CLICK -> 2.1
            SoundType.BELL -> 1.8
            SoundType.DROP -> 2.0
            SoundType.MARIMBA -> 1.9
            SoundType.ZEN_GONG -> 2.2
            SoundType.DIGITAL_PIP -> 2.1
            SoundType.SILENT -> 1.0
        }

        var maxAbs = 0.0
        for (i in 0 until numSamples) {
            val t = i * invSampleRate
            val baseVal: Double = when (soundType) {
                SoundType.CLICK -> {
                    val envelope = exp(-t * 75.0)
                    (sin(TWO_PI * 1000.0 * t) + 0.25 * sin(TWO_PI * 2000.0 * t)) * envelope
                }
                SoundType.BELL -> {
                    val envelope = exp(-t * 14.0)
                    (sin(TWO_PI * 1400.0 * t) + 0.4 * sin(TWO_PI * 2800.0 * t)) * envelope
                }
                SoundType.DROP -> {
                    val currentFreq = 400.0 + (t / durationSec) * 800.0
                    val envelope = exp(-t * 36.0)
                    sin(TWO_PI * currentFreq * t) * envelope
                }
                SoundType.MARIMBA -> {
                    val envelope = exp(-t * 19.0)
                    (0.6 * sin(TWO_PI * 523.25 * t) + 0.5 * sin(TWO_PI * 659.25 * t)) * envelope
                }
                SoundType.ZEN_GONG -> {
                    val envelope = exp(-t * 8.0)
                    (0.5 * sin(TWO_PI * 300.0 * t) +
                        0.35 * sin(TWO_PI * 450.0 * t) +
                        0.25 * sin(TWO_PI * 600.0 * t)) * envelope
                }
                SoundType.DIGITAL_PIP -> {
                    val envelope = exp(-t * 75.0)
                    sin(TWO_PI * 1800.0 * t) * envelope
                }
                SoundType.SILENT -> 0.0
            }

            var shaped = tanh(baseVal * drive)

            if (i < fadeInSamples) {
                shaped *= i.toDouble() / fadeInSamples
            }
            val remaining = numSamples - 1 - i
            if (remaining < fadeOutSamples) {
                shaped *= remaining.toDouble() / fadeOutSamples
            }

            rawSamples[i] = shaped
            val absVal = abs(shaped)
            if (absVal > maxAbs) {
                maxAbs = absVal
            }
        }

        val targetPeak = when (soundType) {
            SoundType.CLICK, SoundType.DIGITAL_PIP, SoundType.DROP -> 0.98
            SoundType.MARIMBA, SoundType.ZEN_GONG -> 0.94
            SoundType.BELL -> 0.92
            SoundType.SILENT -> 0.0
        }

        val pcmData = ShortArray(numSamples)
        val normFactor = if (maxAbs > 1e-6) (targetPeak / maxAbs) * 32767.0 else 0.0
        for (i in 0 until numSamples) {
            pcmData[i] = (rawSamples[i] * normFactor)
                .toInt()
                .coerceIn(-32768, 32767)
                .toShort()
        }
        return pcmData
    }

    private fun writeWavHeaderAndData(outFile: File, pcmData: ShortArray, sampleRate: Int): File {
        val byteDataLength = pcmData.size * 2
        val totalDataLength = byteDataLength + 36
        val byteRate = sampleRate * 2

        BufferedOutputStream(FileOutputStream(outFile)).use { bos ->
            // 44-byte PCM WAV header (little-endian)
            bos.write('R'.code)
            bos.write('I'.code)
            bos.write('F'.code)
            bos.write('F'.code)
            writeIntLE(bos, totalDataLength)
            bos.write('W'.code)
            bos.write('A'.code)
            bos.write('V'.code)
            bos.write('E'.code)
            bos.write('f'.code)
            bos.write('m'.code)
            bos.write('t'.code)
            bos.write(' '.code)
            writeIntLE(bos, 16)
            writeShortLE(bos, 1)
            writeShortLE(bos, 1)
            writeIntLE(bos, sampleRate)
            writeIntLE(bos, byteRate)
            writeShortLE(bos, 2)
            writeShortLE(bos, 16)
            bos.write('d'.code)
            bos.write('a'.code)
            bos.write('t'.code)
            bos.write('a'.code)
            writeIntLE(bos, byteDataLength)

            for (sample in pcmData) {
                val s = sample.toInt()
                bos.write(s and 0xFF)
                bos.write((s shr 8) and 0xFF)
            }
            bos.flush()
        }
        return outFile
    }

    private fun writeIntLE(bos: BufferedOutputStream, value: Int) {
        bos.write(value and 0xFF)
        bos.write((value shr 8) and 0xFF)
        bos.write((value shr 16) and 0xFF)
        bos.write((value shr 24) and 0xFF)
    }

    private fun writeShortLE(bos: BufferedOutputStream, value: Int) {
        bos.write(value and 0xFF)
        bos.write((value shr 8) and 0xFF)
    }
}
