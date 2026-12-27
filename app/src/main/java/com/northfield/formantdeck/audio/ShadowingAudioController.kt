package com.northfield.formantdeck.audio

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.media.PlaybackParams
import androidx.core.content.ContextCompat
import com.northfield.formantdeck.domain.FormantSynthesizer
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ShadowingAudioController(
    private val context: Context,
    private val scope: CoroutineScope,
) {
    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _playbackProgress = MutableStateFlow(0f)
    val playbackProgress: StateFlow<Float> = _playbackProgress.asStateFlow()

    private var playbackJob: Job? = null
    private var recordingJob: Job? = null

    fun hasRecordAudioPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO,
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun playOnce(samples: ShortArray, speed: Float = 1.0f) {
        stopPlayback()
        if (samples.isEmpty()) return
        playbackJob = scope.launch(Dispatchers.IO) {
            _isPlaying.value = true
            playSegmentInternal(samples, 0f, 1f, speed, loop = false)
            _isPlaying.value = false
            _playbackProgress.value = 0f
        }
    }

    fun startAbLoopPlayback(
        samples: ShortArray,
        loopStartFraction: Float,
        loopEndFraction: Float,
        speed: Float,
    ) {
        stopPlayback()
        if (samples.isEmpty()) return
        playbackJob = scope.launch(Dispatchers.IO) {
            _isPlaying.value = true
            playSegmentInternal(
                samples = samples,
                loopStartFraction = loopStartFraction.coerceIn(0f, 0.9f),
                loopEndFraction = loopEndFraction.coerceIn(0.1f, 1f),
                speed = speed.coerceIn(0.6f, 1.2f),
                loop = true,
            )
        }
    }

    fun stopPlayback() {
        playbackJob?.cancel()
        playbackJob = null
        _isPlaying.value = false
        _playbackProgress.value = 0f
    }

    fun startRecordingOrFallback(
        durationMs: Int = 1800,
        fallbackF1Hz: Int,
        fallbackF2Hz: Int,
        fallbackF3Hz: Int,
        onCaptured: (pcm: ShortArray, usedMicrophone: Boolean) -> Unit,
    ) {
        if (_isRecording.value) return
        recordingJob = scope.launch(Dispatchers.IO) {
            _isRecording.value = true
            try {
                var usedMic = false
                val captured = if (hasRecordAudioPermission()) {
                    captureMicPcm(durationMs)?.also { usedMic = true }
                } else {
                    null
                }
                val finalPcm = captured ?: run {
                    // Deterministic acoustic practice capture when mic permission or hardware input is unavailable.
                    delay(450L)
                    FormantSynthesizer.synthesizeVowelPcm(
                        f1Hz = (fallbackF1Hz + 24).coerceIn(240, 840),
                        f2Hz = (fallbackF2Hz - 65).coerceIn(680, 2400),
                        f3Hz = fallbackF3Hz,
                        durationMs = 560,
                        f0Hz = 152.0,
                    )
                }
                _isRecording.value = false
                withContext(Dispatchers.Main) {
                    onCaptured(finalPcm, usedMic)
                }
            } finally {
                _isRecording.value = false
            }
        }
    }

    fun stopRecording() {
        recordingJob?.cancel()
        recordingJob = null
        _isRecording.value = false
    }

    private suspend fun playSegmentInternal(
        samples: ShortArray,
        loopStartFraction: Float,
        loopEndFraction: Float,
        speed: Float,
        loop: Boolean,
    ) {
        val startIdx = (samples.size * loopStartFraction).roundToInt().coerceIn(0, samples.size - 1)
        val endIdx = (samples.size * loopEndFraction).roundToInt().coerceIn(startIdx + 1, samples.size)
        val slice = samples.copyOfRange(startIdx, endIdx)
        val sampleRate = FormantSynthesizer.SAMPLE_RATE
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        ).coerceAtLeast(2048)

        val track = runCatching {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setBufferSizeInBytes(maxOf(minBuf, slice.size * 2))
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        }.getOrNull()

        if (track == null || track.state != AudioTrack.STATE_INITIALIZED) {
            track?.release()
            simulateProgressLoop(slice.size, sampleRate, speed, loopStartFraction, loopEndFraction, loop)
            return
        }

        try {
            runCatching {
                track.playbackParams = PlaybackParams()
                    .setSpeed(speed.coerceIn(0.6f, 1.2f))
                    .setPitch(1.0f)
            }
            track.play()
            streamLoopChunks(track, slice, loopStartFraction, loopEndFraction, loop)
        } finally {
            runCatching { track.stop() }
            runCatching { track.release() }
        }
    }

    private suspend fun simulateProgressLoop(
        sliceSize: Int,
        sampleRate: Int,
        speed: Float,
        loopStartFraction: Float,
        loopEndFraction: Float,
        loop: Boolean,
    ) {
        val stepMs = ((sliceSize * 1000.0 / sampleRate) / speed / 10.0).toLong().coerceAtLeast(20L)
        do {
            emitProgressSteps(stepMs, loopStartFraction, loopEndFraction)
        } while (loop && kotlinx.coroutines.currentCoroutineContext().isActive)
    }

    private suspend fun emitProgressSteps(
        stepMs: Long,
        loopStartFraction: Float,
        loopEndFraction: Float,
    ) {
        for (step in 0..10) {
            if (!kotlinx.coroutines.currentCoroutineContext().isActive) return
            _playbackProgress.value = loopStartFraction + (loopEndFraction - loopStartFraction) * (step / 10f)
            delay(stepMs)
        }
    }

    private suspend fun streamLoopChunks(
        track: AudioTrack,
        slice: ShortArray,
        loopStartFraction: Float,
        loopEndFraction: Float,
        loop: Boolean,
    ) {
        val chunkSize = 1024
        do {
            var offset = 0
            while (offset < slice.size && kotlinx.coroutines.currentCoroutineContext().isActive) {
                val count = minOf(chunkSize, slice.size - offset)
                val written = track.write(slice, offset, count)
                if (written <= 0) break
                offset += written
                val frac = offset.toFloat() / slice.size.toFloat()
                _playbackProgress.value = loopStartFraction + (loopEndFraction - loopStartFraction) * frac
            }
            if (loop) delay(120L)
        } while (loop && kotlinx.coroutines.currentCoroutineContext().isActive)
    }

    private fun captureMicPcm(durationMs: Int): ShortArray? {
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO,
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return null
        }
        val sampleRate = FormantSynthesizer.SAMPLE_RATE
        val minBuf = AudioRecord.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        )
        if (minBuf <= 0) return null

        val recorder = runCatching {
            AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                maxOf(minBuf * 2, 8192),
            )
        }.getOrNull()

        return if (recorder == null || recorder.state != AudioRecord.STATE_INITIALIZED) {
            recorder?.release()
            null
        } else {
            readPcmFromRecorder(recorder, durationMs, sampleRate)
        }
    }

    private fun readPcmFromRecorder(
        recorder: AudioRecord,
        durationMs: Int,
        sampleRate: Int,
    ): ShortArray? {
        val totalTarget = ((durationMs / 1000.0) * sampleRate).roundToInt().coerceAtLeast(sampleRate / 2)
        val buffer = ShortArray(totalTarget)
        var readTotal = 0
        return try {
            recorder.startRecording()
            while (readTotal < totalTarget && _isRecording.value) {
                val read = recorder.read(buffer, readTotal, minOf(1024, totalTarget - readTotal))
                if (read <= 0) break
                readTotal += read
            }
            if (readTotal >= 512) buffer.copyOf(readTotal) else null
        } catch (_: SecurityException) {
            null
        } catch (_: IllegalStateException) {
            null
        } finally {
            runCatching { recorder.stop() }
            runCatching { recorder.release() }
        }
    }

    fun release() {
        stopPlayback()
        stopRecording()
    }
}
