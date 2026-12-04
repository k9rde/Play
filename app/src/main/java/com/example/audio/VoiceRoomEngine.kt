package com.example.audio

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.util.Base64
import androidx.core.content.ContextCompat
import com.example.model.OnlineVoiceClip
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Low-latency real-time room voice engine using Android AudioRecord + AudioTrack
 * and pure-Kotlin IMA-ADPCM 4:1 compression so live voice clips stream reliably
 * across Firestore rooms without requiring paid TURN servers.
 */
class VoiceRoomEngine(
    private val context: Context,
    private val myUid: String,
    private val onClipReady: (audioB64: String, sampleRate: Int, durationMs: Int) -> Unit,
) {
    companion object {
        const val SAMPLE_RATE = 16_000
        private const val MAX_CLIP_MS = 10_000L
        private const val STREAM_CHUNK_MS = 1_650L
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val playbackQueue = Channel<OnlineVoiceClip>(capacity = 24)
    private val seenLock = Any()
    private val seenClipIds = LinkedHashSet<String>()
    private val sessionStartMs = System.currentTimeMillis() - 1_500L

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording

    private val _isLiveMicOpen = MutableStateFlow(false)
    val isLiveMicOpen: StateFlow<Boolean> = _isLiveMicOpen

    private val _micAmplitude = MutableStateFlow(0f)
    val micAmplitude: StateFlow<Float> = _micAmplitude

    private val _speakerMuted = MutableStateFlow(false)
    val speakerMuted: StateFlow<Boolean> = _speakerMuted

    private val _activeSpeakerUid = MutableStateFlow<String?>(null)
    val activeSpeakerUid: StateFlow<String?> = _activeSpeakerUid

    private val _activeSpeakerName = MutableStateFlow<String?>(null)
    val activeSpeakerName: StateFlow<String?> = _activeSpeakerName

    private var recordJob: Job? = null
    private var playbackJob: Job? = null

    init {
        startPlaybackWorker()
    }

    fun hasMicPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

    fun toggleSpeakerMuted() {
        _speakerMuted.value = !_speakerMuted.value
        if (_speakerMuted.value) {
            _activeSpeakerUid.value = null
            _activeSpeakerName.value = null
        }
    }

    fun startPushToTalk() {
        if (!hasMicPermission() || _isRecording.value) return
        _isLiveMicOpen.value = false
        launchRecorder(handsFree = false)
    }

    fun stopPushToTalk() {
        if (!_isLiveMicOpen.value && _isRecording.value) {
            _isRecording.value = false
        }
    }

    fun toggleLiveMic() {
        if (!hasMicPermission()) return
        if (_isLiveMicOpen.value) {
            _isLiveMicOpen.value = false
            _isRecording.value = false
        } else {
            _isLiveMicOpen.value = true
            if (!_isRecording.value) {
                launchRecorder(handsFree = true)
            }
        }
    }

    fun stopAllCapture() {
        _isLiveMicOpen.value = false
        _isRecording.value = false
        _micAmplitude.value = 0f
        recordJob?.cancel()
        recordJob = null
    }

    fun enqueueIncomingClips(clips: List<OnlineVoiceClip>) {
        if (_speakerMuted.value) return
        synchronized(seenLock) {
            for (clip in clips) {
                if (clip.clipId.isBlank()) continue
                if (!seenClipIds.add(clip.clipId)) continue
                if (seenClipIds.size > 120) {
                    val first = seenClipIds.firstOrNull()
                    if (first != null) seenClipIds.remove(first)
                }
                if (clip.senderUid == myUid) continue
                if (clip.createdAtMs in 1L until sessionStartMs) continue
                playbackQueue.trySend(clip)
            }
        }
    }

    private fun launchRecorder(handsFree: Boolean) {
        recordJob?.cancel()
        recordJob = scope.launch {
            val minBuf = AudioRecord.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            ).coerceAtLeast(3200)

            val recorder = try {
                @Suppress("MissingPermission")
                AudioRecord(
                    MediaRecorder.AudioSource.VOICE_COMMUNICATION,
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    minBuf * 2,
                )
            } catch (_: SecurityException) {
                null
            } catch (_: Exception) {
                null
            }

            if (recorder == null || recorder.state != AudioRecord.STATE_INITIALIZED) {
                recorder?.release()
                _isRecording.value = false
                _isLiveMicOpen.value = false
                return@launch
            }

            _isRecording.value = true
            val frameBuf = ShortArray(640) // 40ms frames
            val chunkSamples = ArrayList<Short>(SAMPLE_RATE * 3)
            var chunkStartMs = System.currentTimeMillis()
            var peakRms = 0f

            try {
                recorder.startRecording()
                while (isActive && _isRecording.value) {
                    val read = recorder.read(frameBuf, 0, frameBuf.size)
                    if (read > 0) {
                        var sumSq = 0.0
                        for (i in 0 until read) {
                            val s = frameBuf[i]
                            chunkSamples.add(s)
                            sumSq += (s.toDouble() * s.toDouble())
                        }
                        val rms = sqrt(sumSq / read).toFloat() / 8000f
                        peakRms = maxOf(peakRms, rms)
                        _micAmplitude.value = rms.coerceIn(0f, 1f)
                    }

                    val elapsed = System.currentTimeMillis() - chunkStartMs
                    if (handsFree && elapsed >= STREAM_CHUNK_MS) {
                        if (chunkSamples.size >= 2400 && peakRms > 0.03f) {
                            emitChunk(chunkSamples, elapsed)
                        }
                        chunkSamples.clear()
                        chunkStartMs = System.currentTimeMillis()
                        peakRms = 0f
                    } else if (!handsFree && elapsed >= MAX_CLIP_MS) {
                        break
                    }
                }

                val elapsed = (System.currentTimeMillis() - chunkStartMs).coerceAtLeast(200L)
                if (chunkSamples.size >= 2400 && (!handsFree || peakRms > 0.03f)) {
                    emitChunk(chunkSamples, elapsed)
                }
            } finally {
                _isRecording.value = false
                _micAmplitude.value = 0f
                runCatching {
                    recorder.stop()
                    recorder.release()
                }
            }
        }
    }

    private fun emitChunk(samples: List<Short>, elapsedMs: Long) {
        val pcm = ShortArray(samples.size) { samples[it] }
        val adpcm = ImaAdpcmCodec.encode(pcm)
        val b64 = Base64.encodeToString(adpcm, Base64.NO_WRAP)
        val durationMs = ((pcm.size * 1000L) / SAMPLE_RATE).toInt().coerceIn(200, 14_500)
        if (b64.length in 16..158_000) {
            onClipReady(b64, SAMPLE_RATE, durationMs.coerceAtLeast(elapsedMs.toInt().coerceAtMost(14_500)))
        }
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    private fun startPlaybackWorker() {
        playbackJob?.cancel()
        playbackJob = scope.launch {
            for (clip in playbackQueue) {
                if (_speakerMuted.value) continue
                val bytes = runCatching { Base64.decode(clip.audioB64, Base64.DEFAULT) }.getOrNull() ?: continue
                val pcm = runCatching { ImaAdpcmCodec.decode(bytes) }.getOrNull() ?: continue
                if (pcm.isEmpty()) continue

                _activeSpeakerUid.value = clip.senderUid
                _activeSpeakerName.value = clip.senderName

                val rate = if (clip.sampleRate in listOf(8000, 16000)) clip.sampleRate else SAMPLE_RATE
                val minBufBytes = AudioTrack.getMinBufferSize(
                    rate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                ).coerceAtLeast(pcm.size * 2)

                val track = runCatching {
                    AudioTrack.Builder()
                        .setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                .build()
                        )
                        .setAudioFormat(
                            AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(rate)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build()
                        )
                        .setTransferMode(AudioTrack.MODE_STATIC)
                        .setBufferSizeInBytes(maxOf(minBufBytes, pcm.size * 2))
                        .build()
                }.getOrNull()

                if (track != null) {
                    try {
                        track.write(pcm, 0, pcm.size)
                        track.play()
                        val waitMs = ((pcm.size * 1000L) / rate).coerceIn(150L, 12_000L)
                        kotlinx.coroutines.delay(waitMs)
                    } catch (ce: kotlinx.coroutines.CancellationException) {
                        throw ce
                    } catch (_: Exception) {
                        // Ignore audio hardware transient failure
                    } finally {
                        runCatching { track.stop() }
                        runCatching { track.release() }
                    }
                }

                if (playbackQueue.isEmpty || _speakerMuted.value) {
                    _activeSpeakerUid.value = null
                    _activeSpeakerName.value = null
                }
            }
        }
    }

    fun release() {
        stopAllCapture()
        playbackQueue.close()
        playbackJob?.cancel()
        scope.cancel()
    }
}

private object ImaAdpcmCodec {
    private val INDEX_TABLE = intArrayOf(
        -1, -1, -1, -1, 2, 4, 6, 8,
        -1, -1, -1, -1, 2, 4, 6, 8,
    )

    private val STEP_TABLE = intArrayOf(
        7, 8, 9, 10, 11, 12, 13, 14, 16, 17,
        19, 21, 23, 25, 28, 31, 34, 37, 41, 45,
        50, 55, 60, 66, 73, 80, 88, 97, 107, 118,
        130, 143, 157, 173, 190, 209, 230, 253, 279, 307,
        337, 371, 408, 449, 494, 544, 598, 658, 724, 796,
        876, 963, 1060, 1166, 1282, 1411, 1552, 1707, 1878, 2066,
        2272, 2499, 2749, 3024, 3327, 3660, 4026, 4428, 4871, 5358,
        5894, 6484, 7132, 7845, 8630, 9493, 10442, 11487, 12635, 13899,
        15289, 16818, 18500, 20350, 22385, 24623, 27086, 29794, 32767,
    )

    fun encode(pcm: ShortArray): ByteArray {
        if (pcm.isEmpty()) return ByteArray(0)
        var predictor = pcm[0].toInt()
        var stepIndex = 0
        val out = ByteArray(4 + (pcm.size + 1) / 2)
        out[0] = (predictor and 0xFF).toByte()
        out[1] = ((predictor shr 8) and 0xFF).toByte()
        out[2] = 0
        out[3] = 0

        var outIdx = 4
        var highNibble = false
        var packedByte = 0

        for (i in 1 until pcm.size) {
            val sample = pcm[i].toInt()
            var diff = sample - predictor
            var step = STEP_TABLE[stepIndex]
            var delta = 0
            if (diff < 0) {
                delta = 8
                diff = -diff
            }
            var tempStep = step
            if (diff >= tempStep) {
                delta = delta or 4
                diff -= tempStep
            }
            tempStep = tempStep shr 1
            if (diff >= tempStep) {
                delta = delta or 2
                diff -= tempStep
            }
            tempStep = tempStep shr 1
            if (diff >= tempStep) {
                delta = delta or 1
            }

            var diffq = step shr 3
            if ((delta and 4) != 0) diffq += step
            if ((delta and 2) != 0) diffq += step shr 1
            if ((delta and 1) != 0) diffq += step shr 2
            predictor = if ((delta and 8) != 0) predictor - diffq else predictor + diffq
            predictor = predictor.coerceIn(-32768, 32767)

            stepIndex = (stepIndex + INDEX_TABLE[delta]).coerceIn(0, STEP_TABLE.lastIndex)

            if (!highNibble) {
                packedByte = delta and 0x0F
                highNibble = true
            } else {
                packedByte = packedByte or ((delta and 0x0F) shl 4)
                out[outIdx++] = packedByte.toByte()
                highNibble = false
            }
        }
        if (highNibble && outIdx < out.size) {
            out[outIdx] = packedByte.toByte()
        }
        return out
    }

    fun decode(adpcm: ByteArray): ShortArray {
        if (adpcm.size < 4) return ShortArray(0)
        var predictor = ((adpcm[1].toInt() shl 8) or (adpcm[0].toInt() and 0xFF)).toShort().toInt()
        var stepIndex = (adpcm[2].toInt() and 0xFF).coerceIn(0, STEP_TABLE.lastIndex)
        val totalSamples = 1 + (adpcm.size - 4) * 2
        val pcm = ShortArray(totalSamples)
        pcm[0] = predictor.toShort()

        var sampleIdx = 1
        for (i in 4 until adpcm.size) {
            val byteVal = adpcm[i].toInt() and 0xFF
            for (shift in intArrayOf(0, 4)) {
                if (sampleIdx >= pcm.size) break
                val delta = (byteVal ushr shift) and 0x0F
                val step = STEP_TABLE[stepIndex]
                var diffq = step shr 3
                if ((delta and 4) != 0) diffq += step
                if ((delta and 2) != 0) diffq += step shr 1
                if ((delta and 1) != 0) diffq += step shr 2
                predictor = if ((delta and 8) != 0) predictor - diffq else predictor + diffq
                predictor = predictor.coerceIn(-32768, 32767)
                stepIndex = (stepIndex + INDEX_TABLE[delta]).coerceIn(0, STEP_TABLE.lastIndex)
                pcm[sampleIdx++] = predictor.toShort()
            }
        }
        return pcm
    }
}
