package com.northfield.formantdeck.domain

data class PairMasteryStats(
    val pairId: String,
    val attempts: Int = 0,
    val correct: Int = 0,
    val streak: Int = 0,
    val lastReviewedAtMs: Long = 0L,
) {
    val accuracyPercent: Int
        get() = if (attempts == 0) 0 else ((correct * 100f) / attempts).toInt().coerceIn(0, 100)
}

data class EarDrillQuestion(
    val pair: MinimalPair,
    val targetIsA: Boolean,
) {
    val targetWord: String get() = if (targetIsA) pair.wordA else pair.wordB
    val targetIpa: String get() = if (targetIsA) pair.ipaA else pair.ipaB
    val targetPhoneme: String get() = if (targetIsA) pair.phonemeA else pair.phonemeB
}

object MinimalPairScheduler {
    fun nextQuestion(
        pairs: List<MinimalPair>,
        statsByPairId: Map<String, PairMasteryStats>,
        excludePairId: String? = null,
        stepIndex: Int = 0,
    ): EarDrillQuestion {
        require(pairs.isNotEmpty()) { "Minimal pairs catalog cannot be empty" }
        val candidates = if (pairs.size > 1 && excludePairId != null) {
            pairs.filterNot { it.id == excludePairId }
        } else {
            pairs
        }

        // Deterministic priority: unpracticed or lowest-accuracy pairs first, stable tie-breaker by index.
        val chosen = candidates.minBy { pair ->
            val stat = statsByPairId[pair.id]
            val accuracyPenalty = stat?.accuracyPercent ?: -1
            val streakWeight = (stat?.streak ?: 0) * 15
            accuracyPenalty + streakWeight
        }
        val targetIsA = (stepIndex % 2) == 0
        return EarDrillQuestion(pair = chosen, targetIsA = targetIsA)
    }

    fun recordOutcome(
        existing: PairMasteryStats?,
        pairId: String,
        isCorrect: Boolean,
        nowMs: Long,
    ): PairMasteryStats {
        val prev = existing ?: PairMasteryStats(pairId = pairId)
        return prev.copy(
            attempts = prev.attempts + 1,
            correct = prev.correct + if (isCorrect) 1 else 0,
            streak = if (isCorrect) prev.streak + 1 else 0,
            lastReviewedAtMs = nowMs,
        )
    }
}
