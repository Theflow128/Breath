package com.example.playback.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.ConcurrentHashMap

class SoundAndHapticManager(private val context: Context) {

    private var soundPool: SoundPool? = null
    private val soundIdsMap = ConcurrentHashMap<SoundType, Int>()
    private val loadedSampleIds = ConcurrentHashMap.newKeySet<Int>()

    private val managerJob = SupervisorJob()
    private val managerScope = CoroutineScope(Dispatchers.IO + managerJob)

    private var fallbackAudioTrack: AudioTrack? = null
    private val audioLock = Any()

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vibratorManager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    init {
        managerScope.launch {
            initSoundPool()
        }
    }

    private fun initSoundPool() {
        try {
            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()

            val pool = SoundPool.Builder()
                .setMaxStreams(8)
                .setAudioAttributes(audioAttributes)
                .build()

            pool.setOnLoadCompleteListener { _, sampleId, status ->
                if (status == 0) {
                    loadedSampleIds.add(sampleId)
                }
            }
            soundPool = pool

            val cacheDir = context.cacheDir
            LEGACY_CACHE_FILES.forEach { oldName ->
                runCatching { File(cacheDir, oldName).delete() }
            }

            SOUND_CACHE_FILES.forEach { (soundType, fileName) ->
                val wavFile = AudioSynthHelper.generateWavFileForType(File(cacheDir, fileName), soundType)
                soundIdsMap[soundType] = pool.load(wavFile.absolutePath, 1)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing SoundPool", e)
        }
    }

    fun playSound(soundType: SoundType, volume: Float) {
        if (soundType == SoundType.SILENT) return
        val clampedVol = volume.coerceIn(0.0f, 1.0f)
        if (clampedVol <= 0.001f) return

        val soundId = soundIdsMap[soundType] ?: 0
        val pool = soundPool
        if (pool != null && soundId != 0 && loadedSampleIds.contains(soundId)) {
            pool.play(soundId, clampedVol, clampedVol, 1, 0, 1.0f)
        } else {
            playFallbackPcm(soundType, clampedVol)
        }
    }

    private fun getOrCreateFallbackTrack(sampleRate: Int = DEFAULT_SAMPLE_RATE): AudioTrack? {
        fallbackAudioTrack?.let { existing ->
            val state = runCatching { existing.state }.getOrDefault(AudioTrack.STATE_UNINITIALIZED)
            if (state == AudioTrack.STATE_INITIALIZED) {
                return existing
            }
            runCatching { existing.release() }
            fallbackAudioTrack = null
        }

        return try {
            val minBufSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(sampleRate / 4)

            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBufSize)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            if (track.state == AudioTrack.STATE_INITIALIZED) {
                track.play()
                fallbackAudioTrack = track
                track
            } else {
                track.release()
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to create fallback AudioTrack", e)
            null
        }
    }

    private fun playFallbackPcm(soundType: SoundType, clampedVol: Float) {
        managerScope.launch {
            try {
                val (pcmData, _) = AudioSynthHelper.createPcmDataForType(soundType, DEFAULT_SAMPLE_RATE, clampedVol)
                synchronized(audioLock) {
                    val track = getOrCreateFallbackTrack(DEFAULT_SAMPLE_RATE)
                    if (track != null && track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                        track.write(pcmData, 0, pcmData.size)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error writing fallback PCM data", e)
            }
        }
    }

    fun vibrateInhale(intensity: Float = 0.8f, durationScale: Float = 1.0f) {
        val durationMs = (350 * durationScale).toLong().coerceAtLeast(30L)
        vibrateOneShot(durationMs, toAmplitude(intensity))
    }

    fun vibrateHold(intensity: Float = 0.8f, durationScale: Float = 1.0f) {
        val d1 = (200 * durationScale).toLong().coerceAtLeast(10L)
        val d2 = (150 * durationScale).toLong().coerceAtLeast(10L)
        val d3 = (200 * durationScale).toLong().coerceAtLeast(10L)
        val amplitude = toAmplitude(intensity)
        vibrateWaveform(
            timings = longArrayOf(0, d1, d2, d3),
            amplitudes = intArrayOf(0, amplitude, 0, amplitude)
        )
    }

    fun vibrateExhale(intensity: Float = 0.8f, durationScale: Float = 1.0f) {
        val durationMs = (500 * durationScale).toLong().coerceAtLeast(30L)
        vibrateOneShot(durationMs, toAmplitude(intensity))
    }

    fun vibrateFinish(intensity: Float = 0.8f, durationScale: Float = 1.0f) {
        val d1 = (400 * durationScale).toLong().coerceAtLeast(10L)
        val d2 = (150 * durationScale).toLong().coerceAtLeast(10L)
        val d3 = (400 * durationScale).toLong().coerceAtLeast(10L)
        val d4 = (150 * durationScale).toLong().coerceAtLeast(10L)
        val d5 = (800 * durationScale).toLong().coerceAtLeast(10L)
        val amplitude = toAmplitude(intensity)
        vibrateWaveform(
            timings = longArrayOf(0, d1, d2, d3, d4, d5),
            amplitudes = intArrayOf(0, amplitude, 0, amplitude, 0, amplitude)
        )
    }

    fun previewVibration(intensity: Float = 0.8f, durationScale: Float = 1.0f) {
        vibrateInhale(intensity, durationScale)
    }

    private fun toAmplitude(intensity: Float): Int =
        (intensity * 255).toInt().coerceIn(1, 255)

    private fun vibrateOneShot(durationMs: Long, amplitude: Int) {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            v.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
        } else {
            @Suppress("DEPRECATION")
            v.vibrate(durationMs)
        }
    }

    private fun vibrateWaveform(timings: LongArray, amplitudes: IntArray) {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            v.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
        } else {
            @Suppress("DEPRECATION")
            v.vibrate(timings, -1)
        }
    }

    fun release() {
        managerJob.cancel()
        synchronized(audioLock) {
            runCatching {
                fallbackAudioTrack?.stop()
                fallbackAudioTrack?.release()
            }
            fallbackAudioTrack = null
        }
        soundPool?.release()
        soundPool = null
        loadedSampleIds.clear()
        soundIdsMap.clear()
    }

    companion object {
        private const val TAG = "SoundAndHaptic"
        private const val DEFAULT_SAMPLE_RATE = 44100

        private val LEGACY_CACHE_FILES = listOf(
            "snd_click_v3.wav",
            "snd_bell_v3.wav",
            "snd_drop_v3.wav",
            "snd_marimba_v3.wav",
            "snd_gong_v3.wav",
            "snd_pip_v3.wav"
        )

        private val SOUND_CACHE_FILES = mapOf(
            SoundType.CLICK to "snd_click_v4.wav",
            SoundType.BELL to "snd_bell_v4.wav",
            SoundType.DROP to "snd_drop_v4.wav",
            SoundType.MARIMBA to "snd_marimba_v4.wav",
            SoundType.ZEN_GONG to "snd_gong_v4.wav",
            SoundType.DIGITAL_PIP to "snd_pip_v4.wav"
        )
    }
}
