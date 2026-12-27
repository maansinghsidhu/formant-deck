package com.northfield.formantdeck.domain

import java.io.ByteArrayOutputStream
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

object FormantSynthesizer {
    const val SAMPLE_RATE = 22050
    private const val TWO_PI = 2.0 * PI

    /**
     * Synthesizes a smooth, anti-aliased 3-formant vowel PCM buffer using a glottal pulse train
     * passed through parallel second-order resonators tuned to F1, F2, and F3.
     */
    fun synthesizeVowelPcm(
        f1Hz: Int,
        f2Hz: Int,
        f3Hz: Int,
        durationMs: Int = 520,
        f0Hz: Double = 148.0,
        sampleRate: Int = SAMPLE_RATE,
    ): ShortArray {
        val totalSamples = ((durationMs / 1000.0) * sampleRate).roundToInt().coerceAtLeast(1)
        val out = ShortArray(totalSamples)
        val r1 = Resonator(f1Hz.toDouble(), 55.0, sampleRate)
        val r2 = Resonator(f2Hz.toDouble(), 85.0, sampleRate)
        val r3 = Resonator(f3Hz.coerceAtLeast(1500).toDouble(), 130.0, sampleRate)

        val attackSamples = (0.045 * sampleRate).roundToInt().coerceAtLeast(1)
        val releaseSamples = (0.075 * sampleRate).roundToInt().coerceAtLeast(1)

        var phase = 0.0
        val raw = DoubleArray(totalSamples)
        var maxAbs = 1e-6

        for (i in 0 until totalSamples) {
            val progress = i.toDouble() / totalSamples
            // Slight natural downward intonation contour for didactic realism
            val instF0 = f0Hz * (1.03 - 0.08 * progress)
            phase += instF0 / sampleRate
            if (phase >= 1.0) phase -= 1.0

            // Rich glottal-like harmonic impulse covering F1, F2, and F3 bands
            var source = 0.0
            for (h in 1..40) {
                if (instF0 * h < sampleRate * 0.45) {
                    source += sin(TWO_PI * phase * h) / sqrt(h.toDouble())
                }
            }

            val y = 0.56 * r1.process(source) + 0.30 * r2.process(source) + 0.14 * r3.process(source)
            val env = when {
                i < attackSamples -> 0.5 * (1.0 - cos(PI * i / attackSamples))
                i > totalSamples - releaseSamples -> {
                    val rem = (totalSamples - 1 - i).coerceAtLeast(0)
                    0.5 * (1.0 - cos(PI * rem / releaseSamples))
                }
                else -> 1.0
            }
            val v = y * env
            raw[i] = v
            val a = abs(v)
            if (a > maxAbs) maxAbs = a
        }

        val scale = (Short.MAX_VALUE * 0.78) / maxAbs
        for (i in 0 until totalSamples) {
            out[i] = (raw[i] * scale).roundToInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    /**
     * Synthesizes a band-limited consonant fricative/plosive cue with optional glottal voicing.
     */
    fun synthesizeConsonantPcm(
        centerFreqHz: Int,
        bandwidthHz: Int,
        voiced: Boolean,
        durationMs: Int = 420,
        sampleRate: Int = SAMPLE_RATE,
    ): ShortArray {
        val totalSamples = ((durationMs / 1000.0) * sampleRate).roundToInt().coerceAtLeast(1)
        val out = ShortArray(totalSamples)
        val rng = Random(centerFreqHz * 31 + bandwidthHz)
        val filter = Resonator(
            freqHz = centerFreqHz.toDouble().coerceAtMost(sampleRate * 0.44),
            bandwidthHz = bandwidthHz.toDouble(),
            sampleRate = sampleRate,
        )
        val attackSamples = (0.025 * sampleRate).roundToInt().coerceAtLeast(1)
        val releaseSamples = (0.06 * sampleRate).roundToInt().coerceAtLeast(1)

        var phase = 0.0
        val raw = DoubleArray(totalSamples)
        var maxAbs = 1e-6

        for (i in 0 until totalSamples) {
            val noise = rng.nextDouble(-1.0, 1.0)
            var filtered = filter.process(noise)
            if (voiced) {
                phase += 140.0 / sampleRate
                if (phase >= 1.0) phase -= 1.0
                filtered = filtered * 0.68 + sin(TWO_PI * phase) * 0.32
            }
            val env = when {
                i < attackSamples -> 0.5 * (1.0 - cos(PI * i / attackSamples))
                i > totalSamples - releaseSamples -> {
                    val rem = (totalSamples - 1 - i).coerceAtLeast(0)
                    0.5 * (1.0 - cos(PI * rem / releaseSamples))
                }
                else -> 1.0
            }
            val v = filtered * env
            raw[i] = v
            val a = abs(v)
            if (a > maxAbs) maxAbs = a
        }

        val scale = (Short.MAX_VALUE * 0.72) / maxAbs
        for (i in 0 until totalSamples) {
            out[i] = (raw[i] * scale).roundToInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    fun synthesizeMinimalPairSide(pair: MinimalPair, playA: Boolean): ShortArray {
        val f1 = if (playA) pair.f1A else pair.f1B
        val f2 = if (playA) pair.f2A else pair.f2B
        val f3 = if (playA) pair.f3A else pair.f3B
        val voiced = if (playA) pair.voicedA else pair.voicedB
        return if (pair.isVowelPair) {
            synthesizeVowelPcm(f1Hz = f1, f2Hz = f2, f3Hz = f3, durationMs = 540)
        } else {
            val burst = synthesizeConsonantPcm(
                centerFreqHz = f1,
                bandwidthHz = f2.coerceAtLeast(250),
                voiced = voiced,
                durationMs = 260,
            )
            val tail = synthesizeVowelPcm(f1Hz = 420, f2Hz = 1850, f3Hz = 2550, durationMs = 280)
            burst + tail
        }
    }

    fun computeAmplitudeEnvelope(samples: ShortArray, bucketCount: Int = 48): List<Float> {
        if (samples.isEmpty() || bucketCount <= 0) return List(bucketCount.coerceAtLeast(1)) { 0.1f }
        val step = (samples.size.toDouble() / bucketCount).coerceAtLeast(1.0)
        val raw = MutableList(bucketCount) { 0f }
        var peak = 1f
        for (b in 0 until bucketCount) {
            val start = (b * step).toInt().coerceIn(0, samples.size - 1)
            val end = (((b + 1) * step).toInt()).coerceIn(start + 1, samples.size)
            var localMax = 0f
            for (idx in start until end) {
                val a = abs(samples[idx].toInt()).toFloat()
                if (a > localMax) localMax = a
            }
            raw[b] = localMax
            if (localMax > peak) peak = localMax
        }
        return raw.map { (it / peak).coerceIn(0.06f, 1f) }
    }

    /**
     * Lightweight deterministic Goertzel spectral peak scanner for offline F1/F2 estimation
     * from PCM samples.
     */
    fun estimateFormantsFromPcm(
        samples: ShortArray,
        sampleRate: Int = SAMPLE_RATE,
    ): Pair<Int, Int> {
        if (samples.size < 256) return 500 to 1500
        val sliceSize = minOf(samples.size, 2048)
        val offset = (samples.size - sliceSize) / 2
        val window = DoubleArray(sliceSize) { i ->
            val hann = 0.5 * (1.0 - cos(TWO_PI * i / (sliceSize - 1)))
            samples[offset + i].toDouble() * hann
        }

        var bestF1 = 500
        var bestF1Power = -1.0
        var freq = 240
        while (freq <= 840) {
            val p = goertzelPower(window, freq.toDouble(), sampleRate)
            if (p > bestF1Power) {
                bestF1Power = p
                bestF1 = freq
            }
            freq += 20
        }

        // Apply first-difference pre-emphasis (+6 dB/oct) so F1 skirt does not mask F2 peak.
        val preEmph = DoubleArray(sliceSize) { i ->
            if (i == 0) window[0] else window[i] - 0.94 * window[i - 1]
        }

        var bestF2 = 1500
        var bestF2Power = -1.0
        var f2Freq = 700
        while (f2Freq <= 2400) {
            val p = goertzelPower(preEmph, f2Freq.toDouble(), sampleRate)
            if (p > bestF2Power) {
                bestF2Power = p
                bestF2 = f2Freq
            }
            f2Freq += 35
        }
        return bestF1 to bestF2
    }

    private fun goertzelPower(samples: DoubleArray, targetHz: Double, sampleRate: Int): Double {
        val omega = TWO_PI * targetHz / sampleRate
        val coeff = 2.0 * cos(omega)
        var sPrev = 0.0
        var sPrev2 = 0.0
        for (sample in samples) {
            val s = sample + coeff * sPrev - sPrev2
            sPrev2 = sPrev
            sPrev = s
        }
        return sPrev2 * sPrev2 + sPrev * sPrev - coeff * sPrev * sPrev2
    }

    fun encodeWav(samples: ShortArray, sampleRate: Int = SAMPLE_RATE): ByteArray {
        val dataSize = samples.size * 2
        val byteStream = ByteArrayOutputStream(44 + dataSize)
        fun writeIntLE(v: Int) {
            byteStream.write(v and 0xff)
            byteStream.write((v shr 8) and 0xff)
            byteStream.write((v shr 16) and 0xff)
            byteStream.write((v shr 24) and 0xff)
        }
        fun writeShortLE(v: Int) {
            byteStream.write(v and 0xff)
            byteStream.write((v shr 8) and 0xff)
        }
        byteStream.write("RIFF".toByteArray(Charsets.US_ASCII))
        writeIntLE(36 + dataSize)
        byteStream.write("WAVE".toByteArray(Charsets.US_ASCII))
        byteStream.write("fmt ".toByteArray(Charsets.US_ASCII))
        writeIntLE(16)
        writeShortLE(1) // PCM
        writeShortLE(1) // Mono
        writeIntLE(sampleRate)
        writeIntLE(sampleRate * 2)
        writeShortLE(2)
        writeShortLE(16)
        byteStream.write("data".toByteArray(Charsets.US_ASCII))
        writeIntLE(dataSize)
        for (s in samples) {
            writeShortLE(s.toInt())
        }
        return byteStream.toByteArray()
    }

    private class Resonator(
        freqHz: Double,
        bandwidthHz: Double,
        sampleRate: Int,
    ) {
        private val c = exp(-2.0 * PI * bandwidthHz / sampleRate)
        private val b = -2.0 * exp(-PI * bandwidthHz / sampleRate) * cos(TWO_PI * freqHz / sampleRate)
        private val a = 1.0 + b + c
        private var y1 = 0.0
        private var y2 = 0.0

        fun process(x: Double): Double {
            val y = a * x - b * y1 - c * y2
            y2 = y1
            y1 = y
            return y
        }
    }
}
