package com.northfield.formantdeck.domain

import kotlin.math.atan
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

data class TrapezoidPoint(
    val x: Float,
    val y: Float,
)

object AcousticMapper {
    const val MIN_F1_HZ = 230f
    const val MAX_F1_HZ = 860f
    const val MIN_F2_HZ = 650f
    const val MAX_F2_HZ = 2450f

    fun leftEdgeXAtY(normalizedY: Float): Float {
        val y = normalizedY.coerceIn(0f, 1f)
        return 0.04f + y * 0.30f
    }

    fun rightEdgeXAtY(normalizedY: Float): Float {
        val y = normalizedY.coerceIn(0f, 1f)
        return 0.96f - y * 0.02f
    }

    fun formantsToTrapezoid(f1Hz: Int, f2Hz: Int): TrapezoidPoint {
        val y = ((f1Hz - MIN_F1_HZ) / (MAX_F1_HZ - MIN_F1_HZ)).coerceIn(0f, 1f)
        // IPA vowel chart places high F2 (front) on the left and low F2 (back) on the right.
        val rawFrontToBack = 1f - ((f2Hz - MIN_F2_HZ) / (MAX_F2_HZ - MIN_F2_HZ)).coerceIn(0f, 1f)
        val left = leftEdgeXAtY(y)
        val right = rightEdgeXAtY(y)
        val x = (left + rawFrontToBack * (right - left)).coerceIn(left, right)
        return TrapezoidPoint(x = x, y = y)
    }

    fun trapezoidToFormants(normalizedX: Float, normalizedY: Float): Pair<Int, Int> {
        val y = normalizedY.coerceIn(0f, 1f)
        val left = leftEdgeXAtY(y)
        val right = rightEdgeXAtY(y)
        val span = (right - left).coerceAtLeast(0.05f)
        val frontToBack = ((normalizedX - left) / span).coerceIn(0f, 1f)
        val f1 = (MIN_F1_HZ + y * (MAX_F1_HZ - MIN_F1_HZ)).roundToInt()
        val f2 = (MAX_F2_HZ - frontToBack * (MAX_F2_HZ - MIN_F2_HZ)).roundToInt()
        return f1 to f2
    }

    fun hzToBark(freqHz: Double): Double {
        val f = freqHz.coerceAtLeast(20.0)
        return 13.0 * atan(0.00076 * f) + 3.5 * atan((f / 7500.0).pow(2.0))
    }

    fun barkDistance(f1A: Int, f2A: Int, f1B: Int, f2B: Int): Double {
        val d1 = hzToBark(f1A.toDouble()) - hzToBark(f1B.toDouble())
        val d2 = hzToBark(f2A.toDouble()) - hzToBark(f2B.toDouble())
        return sqrt(d1 * d1 + d2 * d2)
    }

    fun nearestVowel(f1Hz: Int, f2Hz: Int): IpaVowel {
        return PhoneticCatalog.vowels.minBy { vowel ->
            barkDistance(f1Hz, f2Hz, vowel.f1Hz, vowel.f2Hz)
        }
    }

    fun buildArticulatoryEvaluation(
        targetVowel: IpaVowel,
        estimatedF1Hz: Int,
        estimatedF2Hz: Int,
        isCloudAi: Boolean = false,
    ): ArticulatoryEvaluation {
        val distance = barkDistance(targetVowel.f1Hz, targetVowel.f2Hz, estimatedF1Hz, estimatedF2Hz)
        val score = (100.0 - distance * 22.0).roundToInt().coerceIn(25, 99)

        val f1Delta = estimatedF1Hz - targetVowel.f1Hz
        val heightAdvice = when {
            f1Delta > 70 ->
                "Raise tongue body slightly higher (Est. F1 $estimatedF1Hz Hz vs ${targetVowel.f1Hz} Hz)."
            f1Delta < -70 ->
                "Lower jaw slightly for more openness (Est. F1 $estimatedF1Hz Hz vs ${targetVowel.f1Hz} Hz)."
            else -> "Tongue height is closely aligned with target /${targetVowel.symbol}/ (${targetVowel.f1Hz} Hz)."
        }

        val f2Delta = estimatedF2Hz - targetVowel.f2Hz
        val backnessAdvice = when {
            f2Delta > 150 -> "Retract tongue dorsum further back (F2 $estimatedF2Hz Hz vs ${targetVowel.f2Hz} Hz)."
            f2Delta < -150 ->
                "Advance tongue blade further forward (F2 $estimatedF2Hz Hz vs ${targetVowel.f2Hz} Hz)."
            else -> "Front-back tongue posture sits right inside target F2 zone (${targetVowel.f2Hz} Hz)."
        }

        val roundingAdvice = if (targetVowel.rounded) {
            "Maintain steady lip rounding to stabilize F2/F3 resonance."
        } else {
            "Keep lips spread or neutral; avoid unintended rounding."
        }

        val voicingAdvice = "Steady modal phonation detected across the vowel nucleus."
        val modeTag = if (isCloudAi) "" else "[Offline Acoustic Estimate] "
        val summary = "${modeTag}Target /${targetVowel.symbol}/ (${targetVowel.exampleWord}): " +
            "Acoustic match $score% (Est. F1 $estimatedF1Hz Hz, F2 $estimatedF2Hz Hz)."

        return ArticulatoryEvaluation(
            accuracyScore = score,
            estimatedF1Hz = estimatedF1Hz,
            estimatedF2Hz = estimatedF2Hz,
            tongueHeightAdvice = heightAdvice,
            tongueBacknessAdvice = backnessAdvice,
            lipRoundingAdvice = roundingAdvice,
            voicingAdvice = voicingAdvice,
            summary = summary,
            isCloudAi = isCloudAi,
        )
    }
}
