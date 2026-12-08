package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin

/**
 * Zero-latency native APK SoundPool + polyphonic marimba/bell synthesizer and haptic feedback engine.
 * Synthesizes 44.1kHz WAV SFX once to cacheDir for instant <5ms playback like Duolingo,
 * with combo-based pitch escalation and crisp tactile vibrations.
 */
object SoundEngine {
    private const val SAMPLE_RATE = 44100
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val initialized = AtomicBoolean(false)

    @Volatile
    var isEnabled: Boolean = true

    private enum class SfxKey(val fileName: String) {
        TAP("tap.wav"),
        CHIP("chip.wav"),
        CORRECT("correct.wav"),
        WRONG("wrong.wav"),
        CHEST("chest.wav"),
        LESSON_COMPLETE("lesson_complete.wav"),
        LEVEL_UP("level_up.wav"),
    }

    private var soundPool: SoundPool? = null
    private val soundIds = ConcurrentHashMap<SfxKey, Int>()
    private val loadedIds = ConcurrentHashMap<Int, Boolean>()
    private val pcmCache = ConcurrentHashMap<SfxKey, ShortArray>()

    @Volatile
    private var vibrator: Vibrator? = null

    fun init(context: Context) {
        val appCtx = context.applicationContext
        if (vibrator == null) {
            vibrator = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    appCtx.getSystemService(VibratorManager::class.java)?.defaultVibrator
                } else {
                    @Suppress("DEPRECATION")
                    appCtx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                }
            } catch (_: Throwable) {
                null
            }
        }

        if (!initialized.compareAndSet(false, true)) return

        scope.launch {
            try {
                val pool = SoundPool.Builder()
                    .setMaxStreams(8)
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .build()
                pool.setOnLoadCompleteListener { _, sampleId, status ->
                    if (status == 0) loadedIds[sampleId] = true
                }
                soundPool = pool

                val dir = File(appCtx.cacheDir, "hooshina_sfx_v2").apply { mkdirs() }
                SfxKey.entries.forEach { key ->
                    val pcm = synthesizeSfx(key)
                    pcmCache[key] = pcm
                    val wavFile = File(dir, key.fileName)
                    if (!wavFile.exists() || wavFile.length() < 44L) {
                        wavFile.writeBytes(encodeWav(pcm, SAMPLE_RATE))
                    }
                    val sid = pool.load(wavFile.absolutePath, 1)
                    soundIds[key] = sid
                }
            } catch (_: Throwable) {
                // Keep AudioTrack fallback if SoundPool initialization fails
            }
        }
    }

    fun playTap() {
        hapticTick(10L, 55)
        if (!isEnabled) return
        playSfx(SfxKey.TAP, volume = 0.55f, rate = 1.0f)
    }

    fun playChipTap() {
        hapticTick(12L, 70)
        if (!isEnabled) return
        playSfx(SfxKey.CHIP, volume = 0.65f, rate = 1.0f)
    }

    fun playCorrect(comboStreak: Int = 1) {
        hapticSuccess()
        if (!isEnabled) return
        // Duolingo-inspired pitch escalation on consecutive right answers
        val semitones = (comboStreak - 1).coerceIn(0, 6)
        val rate = 2.0.pow(semitones / 12.0).toFloat()
        playSfx(SfxKey.CORRECT, volume = 0.90f, rate = rate)
    }

    fun playWrong() {
        hapticError()
        if (!isEnabled) return
        playSfx(SfxKey.WRONG, volume = 0.85f, rate = 1.0f)
    }

    fun playChestOpen() {
        hapticCelebration()
        if (!isEnabled) return
        playSfx(SfxKey.CHEST, volume = 0.95f, rate = 1.0f)
    }

    fun playLessonComplete() {
        hapticCelebration()
        if (!isEnabled) return
        playSfx(SfxKey.LESSON_COMPLETE, volume = 0.95f, rate = 1.0f)
    }

    fun playLevelUp() {
        hapticCelebration()
        if (!isEnabled) return
        playSfx(SfxKey.LEVEL_UP, volume = 1.0f, rate = 1.0f)
    }

    private fun playSfx(key: SfxKey, volume: Float, rate: Float) {
        val pool = soundPool
        val sid = soundIds[key]
        if (pool != null && sid != null && loadedIds[sid] == true) {
            pool.play(sid, volume, volume, 1, 0, rate)
            return
        }
        // Fallback while SoundPool loads or in test environments
        scope.launch {
            val pcm = pcmCache[key] ?: synthesizeSfx(key).also { pcmCache[key] = it }
            playPcmViaAudioTrack(pcm)
        }
    }

    // ==================== HAPTIC FEEDBACK ====================

    private fun hapticTick(durationMs: Long, amplitude: Int) {
        val v = vibrator ?: return
        try {
            if (!v.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(durationMs)
            }
        } catch (_: Throwable) {
        }
    }

    private fun hapticSuccess() {
        val v = vibrator ?: return
        try {
            if (!v.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(
                    VibrationEffect.createWaveform(
                        longArrayOf(0, 16, 36, 26),
                        intArrayOf(0, 95, 0, 150),
                        -1,
                    )
                )
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(25L)
            }
        } catch (_: Throwable) {
        }
    }

    private fun hapticError() {
        val v = vibrator ?: return
        try {
            if (!v.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(
                    VibrationEffect.createWaveform(
                        longArrayOf(0, 32, 30, 42),
                        intArrayOf(0, 140, 0, 180),
                        -1,
                    )
                )
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(45L)
            }
        } catch (_: Throwable) {
        }
    }

    private fun hapticCelebration() {
        val v = vibrator ?: return
        try {
            if (!v.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(
                    VibrationEffect.createWaveform(
                        longArrayOf(0, 18, 40, 22, 40, 35),
                        intArrayOf(0, 110, 0, 150, 0, 210),
                        -1,
                    )
                )
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(50L)
            }
        } catch (_: Throwable) {
        }
    }

    // ==================== POLYPHONIC MARIMBA / BELL SYNTHESIS ====================

    private data class SynthNote(
        val startMs: Int,
        val durationMs: Int,
        val startFreqHz: Double,
        val endFreqHz: Double = startFreqHz,
        val gain: Float = 0.28f,
        val warmThud: Boolean = false,
    )

    private fun synthesizeSfx(key: SfxKey): ShortArray {
        val notes = when (key) {
            SfxKey.TAP -> listOf(
                SynthNote(startMs = 0, durationMs = 42, startFreqHz = 450.0, endFreqHz = 680.0, gain = 0.22f)
            )
            SfxKey.CHIP -> listOf(
                SynthNote(startMs = 0, durationMs = 48, startFreqHz = 560.0, endFreqHz = 840.0, gain = 0.26f)
            )
            SfxKey.CORRECT -> listOf(
                // Warm bright two-note chime + sparkle fifth
                SynthNote(startMs = 0, durationMs = 170, startFreqHz = 523.25, gain = 0.30f), // C5
                SynthNote(startMs = 75, durationMs = 290, startFreqHz = 659.25, gain = 0.34f), // E5
                SynthNote(startMs = 95, durationMs = 310, startFreqHz = 783.99, gain = 0.20f), // G5 sparkle
            )
            SfxKey.WRONG -> listOf(
                // Gentle double muted thump ("bonk-bonk")
                SynthNote(startMs = 0, durationMs = 135, startFreqHz = 215.0, endFreqHz = 185.0, gain = 0.36f, warmThud = true),
                SynthNote(startMs = 115, durationMs = 220, startFreqHz = 175.0, endFreqHz = 142.0, gain = 0.38f, warmThud = true),
            )
            SfxKey.CHEST -> listOf(
                SynthNote(startMs = 0, durationMs = 150, startFreqHz = 587.33, gain = 0.26f), // D5
                SynthNote(startMs = 65, durationMs = 160, startFreqHz = 739.99, gain = 0.28f), // F#5
                SynthNote(startMs = 130, durationMs = 180, startFreqHz = 880.00, gain = 0.30f), // A5
                SynthNote(startMs = 195, durationMs = 380, startFreqHz = 1174.66, gain = 0.34f), // D6
            )
            SfxKey.LESSON_COMPLETE -> listOf(
                SynthNote(startMs = 0, durationMs = 160, startFreqHz = 523.25, gain = 0.26f), // C5
                SynthNote(startMs = 80, durationMs = 170, startFreqHz = 659.25, gain = 0.28f), // E5
                SynthNote(startMs = 160, durationMs = 190, startFreqHz = 783.99, gain = 0.30f), // G5
                SynthNote(startMs = 240, durationMs = 520, startFreqHz = 1046.50, gain = 0.34f), // C6
                SynthNote(startMs = 240, durationMs = 520, startFreqHz = 523.25, gain = 0.20f), // C5 chord pad
                SynthNote(startMs = 240, durationMs = 520, startFreqHz = 659.25, gain = 0.18f), // E5 chord pad
            )
            SfxKey.LEVEL_UP -> listOf(
                SynthNote(startMs = 0, durationMs = 150, startFreqHz = 440.00, gain = 0.25f), // A4
                SynthNote(startMs = 70, durationMs = 150, startFreqHz = 554.37, gain = 0.26f), // C#5
                SynthNote(startMs = 140, durationMs = 160, startFreqHz = 659.25, gain = 0.28f), // E5
                SynthNote(startMs = 210, durationMs = 210, startFreqHz = 880.00, gain = 0.30f), // A5
                SynthNote(startMs = 290, durationMs = 540, startFreqHz = 1108.73, gain = 0.34f), // C#6
                SynthNote(startMs = 290, durationMs = 540, startFreqHz = 659.25, gain = 0.20f), // E5 chord
                SynthNote(startMs = 290, durationMs = 540, startFreqHz = 880.00, gain = 0.20f), // A5 chord
            )
        }

        val totalMs = notes.maxOf { it.startMs + it.durationMs } + 25
        val totalSamples = (SAMPLE_RATE * totalMs) / 1000
        val mix = DoubleArray(totalSamples)

        for (note in notes) {
            val startIdx = (SAMPLE_RATE * note.startMs) / 1000
            val count = ((SAMPLE_RATE * note.durationMs) / 1000).coerceAtLeast(1)
            val attackSamples = (SAMPLE_RATE * 0.004).coerceAtLeast(1.0) // 4ms soft attack
            val releaseSamples = (SAMPLE_RATE * 0.014).coerceAtLeast(1.0) // 14ms zero-click tail
            var phase = 0.0

            for (i in 0 until count) {
                val idx = startIdx + i
                if (idx >= totalSamples) break
                val progress = i.toDouble() / count
                val freq = note.startFreqHz + (note.endFreqHz - note.startFreqHz) * progress
                phase += 2.0 * PI * freq / SAMPLE_RATE

                val attackEnv = if (i < attackSamples) {
                    0.5 * (1.0 - cos(PI * i / attackSamples))
                } else 1.0
                val tailRemaining = count - 1 - i
                val releaseEnv = if (tailRemaining < releaseSamples) {
                    0.5 * (1.0 - cos(PI * tailRemaining / releaseSamples))
                } else 1.0

                val decayEnv = exp((if (note.warmThud) -6.5 else -4.2) * progress)
                val wave = if (note.warmThud) {
                    // Warm muted bass thump: fundamental + gentle 2nd harmonic
                    sin(phase) * 0.82 + sin(phase * 2.0) * 0.18
                } else {
                    // Warm marimba/kalimba bell: fundamental + fast-decaying 2nd & 3rd overtones
                    val overtoneDecay = exp(-9.0 * progress)
                    sin(phase) * 0.72 +
                        sin(phase * 2.0) * (0.22 * overtoneDecay + 0.08) +
                        sin(phase * 3.0) * (0.10 * overtoneDecay)
                }

                mix[idx] += wave * attackEnv * releaseEnv * decayEnv * note.gain
            }
        }

        val pcm = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            val clamped = mix[i].coerceIn(-0.96, 0.96)
            pcm[i] = (clamped * Short.MAX_VALUE).toInt().toShort()
        }
        return pcm
    }

    private fun encodeWav(pcm: ShortArray, sampleRate: Int): ByteArray {
        val dataSize = pcm.size * 2
        val totalSize = 36 + dataSize
        val out = ByteArrayOutputStream(44 + dataSize)

        fun writeStr(s: String) {
            s.forEach { out.write(it.code) }
        }
        fun writeIntLE(v: Int) {
            out.write(v and 0xFF)
            out.write((v shr 8) and 0xFF)
            out.write((v shr 16) and 0xFF)
            out.write((v shr 24) and 0xFF)
        }
        fun writeShortLE(v: Int) {
            out.write(v and 0xFF)
            out.write((v shr 8) and 0xFF)
        }

        writeStr("RIFF")
        writeIntLE(totalSize)
        writeStr("WAVE")
        writeStr("fmt ")
        writeIntLE(16) // PCM chunk size
        writeShortLE(1) // PCM format
        writeShortLE(1) // Mono
        writeIntLE(sampleRate)
        writeIntLE(sampleRate * 2) // Byte rate
        writeShortLE(2) // Block align
        writeShortLE(16) // Bits per sample
        writeStr("data")
        writeIntLE(dataSize)

        for (s in pcm) {
            writeShortLE(s.toInt())
        }
        return out.toByteArray()
    }

    private fun playPcmViaAudioTrack(pcm: ShortArray) {
        try {
            val bufferBytes = pcm.size * 2
            val minBuf = AudioTrack.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            )
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(maxOf(bufferBytes, minBuf))
                .build()

            track.write(pcm, 0, pcm.size)
            track.play()
            val durationMs = (pcm.size * 1000L) / SAMPLE_RATE + 100L
            Thread.sleep(durationMs)
            track.stop()
            track.release()
        } catch (_: Throwable) {
            // Ignore in headless/test environments
        }
    }
}
