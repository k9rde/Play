package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class UiSoundType {
    TAP,
    PRIMARY,
    TOGGLE,
    BACK,
}

fun interface UiSoundPlayer {
    fun play(type: UiSoundType, force: Boolean)

    fun play(type: UiSoundType = UiSoundType.TAP) = play(type, false)
}

val LocalUiSound = staticCompositionLocalOf<UiSoundPlayer> {
    UiSoundPlayer { _, _ -> }
}

/**
 * Ultra-low-latency synthesized UI click/pop feedback engine backed by SoundPool.
 * Generates soft Liquid-Glass-inspired PCM sounds in app cache with zero main-thread I/O.
 */
class UiSoundEngine(context: Context) : UiSoundPlayer {
    @Volatile
    var isEnabled: Boolean = true

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val readyIds = Collections.synchronizedSet(HashSet<Int>())
    private val soundIds = ConcurrentHashMap<UiSoundType, Int>()

    private val soundPool: SoundPool? = runCatching {
        SoundPool.Builder()
            .setMaxStreams(6)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .build()
            .apply {
                setOnLoadCompleteListener { _, sampleId, status ->
                    if (status == 0) readyIds.add(sampleId)
                }
            }
    }.getOrNull()

    init {
        val cacheDir = context.cacheDir
        scope.launch {
            val pool = soundPool ?: return@launch
            UiSoundType.entries.forEach { type ->
                runCatching {
                    val wavFile = File(cacheDir, "ui_glass_${type.name.lowercase()}.wav")
                    val pcm = synthesizeSound(type)
                    writeWavFile(wavFile, pcm, SAMPLE_RATE)
                    val id = pool.load(wavFile.absolutePath, 1)
                    if (id > 0) soundIds[type] = id
                }
            }
        }
    }

    override fun play(type: UiSoundType, force: Boolean) {
        if (!force && !isEnabled) return
        val pool = soundPool ?: return
        val id = soundIds[type] ?: return
        if (id !in readyIds) return
        val vol = when (type) {
            UiSoundType.PRIMARY -> 0.52f
            UiSoundType.TOGGLE -> 0.44f
            UiSoundType.TAP -> 0.46f
            UiSoundType.BACK -> 0.40f
        }
        pool.play(id, vol, vol, 1, 0, 1.0f)
    }

    fun release() {
        scope.cancel()
        runCatching { soundPool?.release() }
        soundIds.clear()
        readyIds.clear()
    }

    private fun synthesizeSound(type: UiSoundType): ShortArray {
        val durationMs = when (type) {
            UiSoundType.TAP -> 24
            UiSoundType.PRIMARY -> 42
            UiSoundType.TOGGLE -> 30
            UiSoundType.BACK -> 28
        }
        val count = (SAMPLE_RATE * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        var phase2 = 0.0

        for (i in 0 until count) {
            val t = i.toDouble() / count.toDouble()
            val envelope = sin(PI * t.coerceIn(0.0, 1.0)) * exp(-t * 4.8)

            val (freq1, freq2, mix2) = when (type) {
                UiSoundType.TAP -> Triple(1080.0 - 420.0 * t, 2100.0, 0.22)
                UiSoundType.PRIMARY -> Triple(740.0 + 380.0 * t, 1480.0 + 220.0 * t, 0.35)
                UiSoundType.TOGGLE -> Triple(560.0 + 460.0 * t, 1120.0, 0.28)
                UiSoundType.BACK -> Triple(760.0 - 340.0 * t, 1140.0 - 300.0 * t, 0.20)
            }

            phase += 2.0 * PI * freq1 / SAMPLE_RATE
            phase2 += 2.0 * PI * freq2 / SAMPLE_RATE
            val sample = (sin(phase) + mix2 * sin(phase2)) * envelope * 0.72
            out[i] = (sample * 32767.0).toInt().coerceIn(-32768, 32767).toShort()
        }
        return out
    }

    private fun writeWavFile(file: File, pcm: ShortArray, sampleRate: Int) {
        val dataBytes = pcm.size * 2
        val header = ByteArray(44)
        val totalLen = 36 + dataBytes

        // RIFF header
        header[0] = 'R'.code.toByte(); header[1] = 'I'.code.toByte(); header[2] = 'F'.code.toByte(); header[3] = 'F'.code.toByte()
        writeIntLE(header, 4, totalLen)
        header[8] = 'W'.code.toByte(); header[9] = 'A'.code.toByte(); header[10] = 'V'.code.toByte(); header[11] = 'E'.code.toByte()
        // fmt chunk
        header[12] = 'f'.code.toByte(); header[13] = 'm'.code.toByte(); header[14] = 't'.code.toByte(); header[15] = ' '.code.toByte()
        writeIntLE(header, 16, 16) // PCM chunk size
        writeShortLE(header, 20, 1) // PCM format
        writeShortLE(header, 22, 1) // Mono
        writeIntLE(header, 24, sampleRate)
        writeIntLE(header, 28, sampleRate * 2)
        writeShortLE(header, 32, 2) // Block align
        writeShortLE(header, 34, 16) // Bits per sample
        // data chunk
        header[36] = 'd'.code.toByte(); header[37] = 'a'.code.toByte(); header[38] = 't'.code.toByte(); header[39] = 'a'.code.toByte()
        writeIntLE(header, 40, dataBytes)

        val body = ByteArray(dataBytes)
        for (i in pcm.indices) {
            val s = pcm[i].toInt()
            body[i * 2] = (s and 0xFF).toByte()
            body[i * 2 + 1] = ((s shr 8) and 0xFF).toByte()
        }

        FileOutputStream(file).use { fos ->
            fos.write(header)
            fos.write(body)
        }
    }

    private fun writeIntLE(dst: ByteArray, offset: Int, value: Int) {
        dst[offset] = (value and 0xFF).toByte()
        dst[offset + 1] = ((value shr 8) and 0xFF).toByte()
        dst[offset + 2] = ((value shr 16) and 0xFF).toByte()
        dst[offset + 3] = ((value shr 24) and 0xFF).toByte()
    }

    private fun writeShortLE(dst: ByteArray, offset: Int, value: Int) {
        dst[offset] = (value and 0xFF).toByte()
        dst[offset + 1] = ((value shr 8) and 0xFF).toByte()
    }

    companion object {
        private const val SAMPLE_RATE = 22_050
    }
}
