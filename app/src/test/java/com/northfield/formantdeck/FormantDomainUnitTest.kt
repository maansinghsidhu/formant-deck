package com.northfield.formantdeck

import com.northfield.formantdeck.domain.AcousticMapper
import com.northfield.formantdeck.domain.DrillCsvRow
import com.northfield.formantdeck.domain.ExportCodec
import com.northfield.formantdeck.domain.FormantSynthesizer
import com.northfield.formantdeck.domain.MinimalPairScheduler
import com.northfield.formantdeck.domain.PairMasteryStats
import com.northfield.formantdeck.domain.PhoneticCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FormantDomainUnitTest {

    @Test
    fun trapezoidCoordinateRoundTripStaysAccurate() {
        val vowel = PhoneticCatalog.vowels.first { it.symbol == "iː" }
        val point = AcousticMapper.formantsToTrapezoid(vowel.f1Hz, vowel.f2Hz)
        val (reconstructedF1, reconstructedF2) = AcousticMapper.trapezoidToFormants(point.x, point.y)
        assertTrue(kotlin.math.abs(reconstructedF1 - vowel.f1Hz) <= 10)
        assertTrue(kotlin.math.abs(reconstructedF2 - vowel.f2Hz) <= 15)
    }

    @Test
    fun barkDistanceRanksCloseFrontCloserThanOpenBack() {
        val iLong = PhoneticCatalog.vowels.first { it.symbol == "iː" }
        val iShort = PhoneticCatalog.vowels.first { it.symbol == "ɪ" }
        val aBack = PhoneticCatalog.vowels.first { it.symbol == "ɑː" }

        val distClose = AcousticMapper.barkDistance(iLong.f1Hz, iLong.f2Hz, iShort.f1Hz, iShort.f2Hz)
        val distFar = AcousticMapper.barkDistance(iLong.f1Hz, iLong.f2Hz, aBack.f1Hz, aBack.f2Hz)
        assertTrue(distClose < distFar)
    }

    @Test
    fun synthesizerGeneratesCleanPcmAndDistinguishesFormants() {
        val highFront = FormantSynthesizer.synthesizeVowelPcm(f1Hz = 275, f2Hz = 2320, f3Hz = 3010, durationMs = 400)
        val openBack = FormantSynthesizer.synthesizeVowelPcm(f1Hz = 750, f2Hz = 1090, f3Hz = 2440, durationMs = 400)

        assertTrue(highFront.isNotEmpty())
        assertTrue(highFront.any { it != 0.toShort() })

        val (f1High, f2High) = FormantSynthesizer.estimateFormantsFromPcm(highFront)
        val (f1Low, f2Low) = FormantSynthesizer.estimateFormantsFromPcm(openBack)

        assertTrue("Expected /i:/ F1 ($f1High) < /a:/ F1 ($f1Low)", f1High < f1Low)
        assertTrue("Expected /i:/ F2 ($f2High) > /a:/ F2 ($f2Low)", f2High > f2Low)
    }

    @Test
    fun amplitudeEnvelopeAndWavHeaderAreValid() {
        val pcm = FormantSynthesizer.synthesizeVowelPcm(f1Hz = 400, f2Hz = 1980, f3Hz = 2580, durationMs = 300)
        val env = FormantSynthesizer.computeAmplitudeEnvelope(pcm, bucketCount = 32)
        assertEquals(32, env.size)
        assertTrue(env.all { it in 0.06f..1f })

        val wav = FormantSynthesizer.encodeWav(pcm)
        assertEquals("RIFF", String(wav.copyOfRange(0, 4), Charsets.US_ASCII))
        assertEquals("WAVE", String(wav.copyOfRange(8, 12), Charsets.US_ASCII))
        assertEquals(44 + pcm.size * 2, wav.size)
    }

    @Test
    fun schedulerPrioritizesLowMasteryAndTracksStreak() {
        val pairs = PhoneticCatalog.minimalPairs.take(3)
        val stats = mapOf(
            pairs[0].id to PairMasteryStats(pairs[0].id, attempts = 5, correct = 5, streak = 5),
            pairs[1].id to PairMasteryStats(pairs[1].id, attempts = 4, correct = 1, streak = 0),
        )
        val next = MinimalPairScheduler.nextQuestion(pairs, stats, excludePairId = null, stepIndex = 0)
        // Unpracticed pair[2] has penalty -1, lower than pair[1] (25) and pair[0] (175)
        assertEquals(pairs[2].id, next.pair.id)

        val updated = MinimalPairScheduler.recordOutcome(
            existing = stats[pairs[1].id],
            pairId = pairs[1].id,
            isCorrect = true,
            nowMs = 100L,
        )
        assertEquals(5, updated.attempts)
        assertEquals(2, updated.correct)
        assertEquals(1, updated.streak)
        assertNotEquals(pairs[0].id, next.pair.id)
    }

    @Test
    fun csvSanitizationEscapesAllFormulaPrefixes() {
        listOf("=CMD()", "+1+1", "-2+3", "@SUM(A1)", "\tEVIL", "\rCMD", " =LEADING").forEach { raw ->
            val sanitized = ExportCodec.sanitizeCsvCell(raw)
            assertTrue("Expected quote-apostrophe prefix for $raw -> $sanitized", sanitized.startsWith("\"'"))
        }

        val csv = ExportCodec.exportDrillCsv(
            listOf(
                DrillCsvRow(
                    pairId = "=bad",
                    languageFamily = "English",
                    contrast = "Test",
                    ipaA = "/iː/",
                    ipaB = "/ɪ/",
                    attempts = 2,
                    correct = 1,
                    accuracyPercent = 50,
                    streak = 1,
                ),
            ),
        )
        assertFalse(csv.contains(",=bad"))
        assertTrue(csv.contains("\"'=bad\""))
    }

    @Test
    fun ankiImportRejectsOversizedPayloadAndRoundTripsValidBundle() {
        val valid = ExportCodec.exportAnkiJson(PhoneticCatalog.minimalPairs.take(2), exportedAtMs = 1234L)
        val imported = ExportCodec.importAnkiJson(valid)
        assertTrue(imported.isSuccess)
        assertEquals(2, imported.getOrThrow().size)

        val huge = "x".repeat(ExportCodec.MAX_IMPORT_BYTES + 16)
        val rejected = ExportCodec.importAnkiJson(huge)
        assertTrue(rejected.isFailure)
    }
}
