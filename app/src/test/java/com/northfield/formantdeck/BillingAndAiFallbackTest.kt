package com.northfield.formantdeck

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.northfield.formantdeck.billing.BillingPlanType
import com.northfield.formantdeck.cloud.PhonemeAiCoach
import com.northfield.formantdeck.data.DrillProgressEntity
import com.northfield.formantdeck.data.FormantDatabase
import com.northfield.formantdeck.data.PdfReportGenerator
import com.northfield.formantdeck.data.PreferencesRepository
import com.northfield.formantdeck.data.ShadowingTakeEntity
import com.northfield.formantdeck.data.ThemeMode
import com.northfield.formantdeck.domain.DrillCsvRow
import com.northfield.formantdeck.domain.FormantSynthesizer
import com.northfield.formantdeck.domain.PhoneticCatalog
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BillingAndAiFallbackTest {

    @Test
    fun billingProductIdsMatchPlaySpecification() {
        assertEquals("formantdeck_pro_monthly", BillingPlanType.MONTHLY.productId)
        assertEquals("formantdeck_pro_yearly", BillingPlanType.YEARLY.productId)
        assertEquals("formantdeck_pro_lifetime", BillingPlanType.LIFETIME.productId)
        assertTrue(BillingPlanType.YEARLY.isBestValue)
    }

    @Test
    fun phonemeAiCoachFallsBackDeterministicallyWithoutFirebaseConfig() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val coach = PhonemeAiCoach(context)
        val target = PhoneticCatalog.vowels.first { it.symbol == "iː" }
        val pcm = FormantSynthesizer.synthesizeVowelPcm(target.f1Hz, target.f2Hz, target.f3Hz, durationMs = 350)

        val evaluation = coach.evaluateShadowingTake(target, pcm)
        assertFalse(evaluation.isCloudAi)
        assertTrue(evaluation.accuracyScore in 25..99)
        assertTrue(evaluation.summary.contains("Offline Acoustic Estimate"))
    }

    @Test
    fun preferencesRepositoryPersistsSafelyOnIoDispatcher() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = PreferencesRepository(context)
        repo.setThemeMode(ThemeMode.DARK)
        repo.setDebugProPreviewEnabled(true)

        val snap = repo.getSnapshot()
        assertEquals(ThemeMode.DARK, snap.themeMode)
        assertTrue(snap.debugProPreviewEnabled)
    }

    @Test
    fun roomDatabaseAndPdfReportGeneratorWorkOffline() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, FormantDatabase::class.java)
            .allowMainThreadQueries()
            .setTransactionExecutor { it.run() }
            .setQueryExecutor { it.run() }
            .build()
        try {
            val dao = db.formantDao()
            dao.upsertDrillProgress(DrillProgressEntity("mp_en_sheep_ship", 3, 2, 1, 1000L))
            dao.upsertShadowingTake(
                ShadowingTakeEntity(
                    id = "take_1",
                    deckTitle = "Core",
                    targetIpa = "/iː/",
                    targetWord = "sheep",
                    loopStartFraction = 0.1f,
                    loopEndFraction = 0.9f,
                    playbackSpeed = 1.0f,
                    referenceEnvelopeCsv = "0.2,0.8",
                    userEnvelopeCsv = "0.3,0.7",
                    estimatedF1Hz = 285,
                    estimatedF2Hz = 2280,
                    aiEvaluationSummary = "OK",
                    createdAtMs = 2000L,
                ),
            )
            assertEquals(1, dao.getAllDrillProgress().size)
            assertEquals(1, dao.getAllShadowingTakes().size)
            dao.deleteShadowingTake("take_1")
            assertEquals(0, dao.getAllShadowingTakes().size)

            val pdf = PdfReportGenerator.generateProgressSheet(
                context = context,
                rows = listOf(
                    DrillCsvRow("mp_en_sheep_ship", "English", "Tense vs Lax", "/ʃiːp/", "/ʃɪp/", 3, 2, 67, 1),
                ),
                takesCount = 1,
            )
            assertTrue(pdf.exists() && pdf.length() > 100L)
        } finally {
            db.close()
        }
    }
}
