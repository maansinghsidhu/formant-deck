package com.northfield.formantdeck

import android.app.Activity
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.northfield.formantdeck.audio.ShadowingAudioController
import com.northfield.formantdeck.billing.AppTier
import com.northfield.formantdeck.billing.BillingPlanType
import com.northfield.formantdeck.billing.EntitlementRepository
import com.northfield.formantdeck.billing.EntitlementState
import com.northfield.formantdeck.cloud.CloudSyncManager
import com.northfield.formantdeck.cloud.PhonemeAiCoach
import com.northfield.formantdeck.data.FormantDatabase
import com.northfield.formantdeck.data.PreferencesRepository
import com.northfield.formantdeck.ui.FormantDeckViewModel
import com.northfield.formantdeck.ui.screens.AcousticDeckScreen
import com.northfield.formantdeck.ui.theme.FormantDeckTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private class FakeEntitlementRepository : EntitlementRepository {
    private val _state = MutableStateFlow(EntitlementState())
    override val state: StateFlow<EntitlementState> = _state.asStateFlow()

    override fun refreshPurchases() = Unit

    override fun launchPurchase(activity: Activity, plan: BillingPlanType) = Unit

    override fun restorePurchases() = Unit

    override fun setDebugProPreview(enabled: Boolean) {
        _state.value = _state.value.copy(
            tier = if (enabled) AppTier.PRO else AppTier.FREE,
            isDebugPreviewActive = enabled,
        )
    }

    override fun clearStatusMessage() = Unit
}

@RunWith(RobolectricTestRunner::class)
class AcousticDeckUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var db: FormantDatabase
    private lateinit var viewModel: FormantDeckViewModel

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, FormantDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
        val prefs = PreferencesRepository(context)
        val audio = ShadowingAudioController(context, scope)
        val coach = PhonemeAiCoach(context)
        val sync = CloudSyncManager(context, db.formantDao())

        viewModel = FormantDeckViewModel(
            dao = db.formantDao(),
            preferencesRepository = prefs,
            entitlementRepository = FakeEntitlementRepository(),
            audioController = audio,
            phonemeAiCoach = coach,
            cloudSyncManager = sync,
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun coldStartDisplaysTrapezoidAndNavigatesAllDecks() {
        composeRule.setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            FormantDeckTheme {
                AcousticDeckScreen(
                    state = state,
                    onSetDeckMode = viewModel::setDeckMode,
                    onSetAtlasChartMode = viewModel::setAtlasChartMode,
                    onSelectVowel = viewModel::selectVowelAndPlay,
                    onProbeFormants = viewModel::probeTrapezoid,
                    onSelectConsonant = viewModel::selectConsonantAndPlay,
                    onJumpToShadowing = viewModel::jumpToShadowingWithSelectedVowel,
                    onSetLanguageFilter = viewModel::setLanguageFilter,
                    onPlayDrillTarget = viewModel::playCurrentDrillTarget,
                    onPlayDrillSide = viewModel::playDrillSide,
                    onSubmitDrillChoice = viewModel::submitDrillChoice,
                    onNextDrillQuestion = { viewModel.advanceDrillQuestion(true) },
                    onOpenAddPair = viewModel::openAddPairDialog,
                    onAddCustomPair = viewModel::addCustomMinimalPair,
                    onSelectShadowTarget = viewModel::selectShadowTargetVowel,
                    onUpdateLoopBounds = viewModel::updateLoopBounds,
                    onSetPlaybackSpeed = viewModel::setPlaybackSpeed,
                    onToggleAbLoop = viewModel::toggleAbLoopPlayback,
                    onPlayReferenceShadow = viewModel::playReferenceOnce,
                    onRecordTake = viewModel::recordShadowingTake,
                    onEvaluateAi = viewModel::evaluateWithGeminiAiCoach,
                    onDeleteTake = viewModel::deleteShadowingTake,
                    onExportCsv = {},
                    onExportAnki = {},
                    onExportPdf = {},
                    onOpenPaywall = viewModel::openPaywall,
                    onOpenSettings = viewModel::openSettings,
                    onSetThemeMode = viewModel::setThemeMode,
                    onSetDynamicColor = viewModel::setDynamicColor,
                    onToggleDebugProPreview = viewModel::setDebugProPreview,
                    onLaunchPurchase = viewModel::launchPurchase,
                    onRestorePurchases = viewModel::restorePurchases,
                    onSignInGoogle = viewModel::signInWithGoogle,
                    onSignOut = viewModel::signOut,
                    onSyncNow = viewModel::syncNow,
                    onImportAnkiJson = viewModel::importAnkiJson,
                    onClearSnackbar = viewModel::clearSnackbar,
                )
            }
        }

        composeRule.onNodeWithTag("vowel_trapezoid_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("selected_vowel_title").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("tab_ear_drill").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("btn_choice_a").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("drill_feedback_banner").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("btn_next_drill").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tab_shadowing").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("shadowing_waveform_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_ai_evaluate").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("switch_debug_pro_preview").performScrollTo().assertIsDisplayed()
    }
}
