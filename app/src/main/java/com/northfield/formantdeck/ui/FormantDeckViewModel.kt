package com.northfield.formantdeck.ui

import android.app.Activity
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.northfield.formantdeck.audio.ShadowingAudioController
import com.northfield.formantdeck.billing.AppTier
import com.northfield.formantdeck.billing.BillingPlanType
import com.northfield.formantdeck.billing.EntitlementRepository
import com.northfield.formantdeck.billing.EntitlementState
import com.northfield.formantdeck.cloud.CloudSyncManager
import com.northfield.formantdeck.cloud.CloudSyncState
import com.northfield.formantdeck.cloud.PhonemeAiCoach
import com.northfield.formantdeck.data.CustomMinimalPairEntity
import com.northfield.formantdeck.data.DrillProgressEntity
import com.northfield.formantdeck.data.FormantDao
import com.northfield.formantdeck.data.PdfReportGenerator
import com.northfield.formantdeck.data.PreferencesRepository
import com.northfield.formantdeck.data.ShadowingTakeEntity
import com.northfield.formantdeck.data.ThemeMode
import com.northfield.formantdeck.data.UserPreferences
import com.northfield.formantdeck.domain.AcousticMapper
import com.northfield.formantdeck.domain.ArticulatoryEvaluation
import com.northfield.formantdeck.domain.DrillCsvRow
import com.northfield.formantdeck.domain.EarDrillQuestion
import com.northfield.formantdeck.domain.ExportCodec
import com.northfield.formantdeck.domain.FormantSynthesizer
import com.northfield.formantdeck.domain.IpaConsonant
import com.northfield.formantdeck.domain.IpaVowel
import com.northfield.formantdeck.domain.MinimalPair
import com.northfield.formantdeck.domain.MinimalPairScheduler
import com.northfield.formantdeck.domain.PairMasteryStats
import com.northfield.formantdeck.domain.PhoneticCatalog
import java.io.File
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class DeckMode {
    ATLAS,
    EAR_DRILL,
    SHADOWING,
}

enum class AtlasChartMode {
    VOWELS,
    CONSONANTS,
}

data class FormantDeckUiState(
    val deckMode: DeckMode = DeckMode.ATLAS,
    val atlasChartMode: AtlasChartMode = AtlasChartMode.VOWELS,
    val preferences: UserPreferences = UserPreferences(),
    val entitlement: EntitlementState = EntitlementState(),
    val cloudSync: CloudSyncState = CloudSyncState(),
    val selectedVowel: IpaVowel = PhoneticCatalog.vowels.first(),
    val selectedConsonant: IpaConsonant = PhoneticCatalog.consonants.first(),
    val probeF1Hz: Int = PhoneticCatalog.vowels.first().f1Hz,
    val probeF2Hz: Int = PhoneticCatalog.vowels.first().f2Hz,
    val isProbeCustom: Boolean = false,
    val pulseTick: Int = 0,
    val languageFilter: String = "All",
    val allPairs: List<MinimalPair> = PhoneticCatalog.minimalPairs,
    val drillStats: Map<String, PairMasteryStats> = emptyMap(),
    val currentQuestion: EarDrillQuestion = MinimalPairScheduler.nextQuestion(
        PhoneticCatalog.minimalPairs,
        emptyMap(),
    ),
    val selectedChoiceIsA: Boolean? = null,
    val lastAnswerCorrect: Boolean? = null,
    val sessionAnswered: Int = 0,
    val sessionCorrect: Int = 0,
    val shadowTargetVowel: IpaVowel = PhoneticCatalog.vowels.first(),
    val loopStartFraction: Float = 0.15f,
    val loopEndFraction: Float = 0.85f,
    val referenceEnvelope: List<Float> = FormantSynthesizer.computeAmplitudeEnvelope(
        FormantSynthesizer.synthesizeVowelPcm(
            PhoneticCatalog.vowels.first().f1Hz,
            PhoneticCatalog.vowels.first().f2Hz,
            PhoneticCatalog.vowels.first().f3Hz,
        ),
    ),
    val userEnvelope: List<Float>? = null,
    val isPlayingAudio: Boolean = false,
    val isRecordingAudio: Boolean = false,
    val playbackProgress: Float = 0f,
    val isEvaluatingAi: Boolean = false,
    val lastEvaluation: ArticulatoryEvaluation? = null,
    val savedTakes: List<ShadowingTakeEntity> = emptyList(),
    val showPaywallSheet: Boolean = false,
    val showSettingsSheet: Boolean = false,
    val showAddPairDialog: Boolean = false,
    val snackbarMessage: String? = null,
)

class FormantDeckViewModel(
    private val dao: FormantDao,
    private val preferencesRepository: PreferencesRepository,
    private val entitlementRepository: EntitlementRepository,
    private val audioController: ShadowingAudioController,
    private val phonemeAiCoach: PhonemeAiCoach,
    private val cloudSyncManager: CloudSyncManager,
    initialMode: DeckMode = DeckMode.ATLAS,
) : ViewModel() {

    private val deckMode = MutableStateFlow(initialMode)
    private val atlasChartMode = MutableStateFlow(AtlasChartMode.VOWELS)
    private val selectedVowel = MutableStateFlow(PhoneticCatalog.vowels.first())
    private val selectedConsonant = MutableStateFlow(PhoneticCatalog.consonants.first())
    private val probeF1 = MutableStateFlow(PhoneticCatalog.vowels.first().f1Hz)
    private val probeF2 = MutableStateFlow(PhoneticCatalog.vowels.first().f2Hz)
    private val isProbeCustom = MutableStateFlow(false)
    private val pulseTick = MutableStateFlow(0)

    private val languageFilter = MutableStateFlow("All")
    private val stepIndex = MutableStateFlow(0)
    private val currentQuestion = MutableStateFlow(
        MinimalPairScheduler.nextQuestion(PhoneticCatalog.minimalPairs, emptyMap()),
    )
    private val selectedChoiceIsA = MutableStateFlow<Boolean?>(null)
    private val lastAnswerCorrect = MutableStateFlow<Boolean?>(null)
    private val sessionAnswered = MutableStateFlow(0)
    private val sessionCorrect = MutableStateFlow(0)

    private val shadowTargetVowel = MutableStateFlow(PhoneticCatalog.vowels.first())
    private val loopStartFraction = MutableStateFlow(0.15f)
    private val loopEndFraction = MutableStateFlow(0.85f)
    private val referencePcm = MutableStateFlow(
        synthesizeVowel(PhoneticCatalog.vowels.first()),
    )
    private val userPcm = MutableStateFlow<ShortArray?>(null)
    private val isEvaluatingAi = MutableStateFlow(false)
    private val lastEvaluation = MutableStateFlow<ArticulatoryEvaluation?>(null)

    private val showPaywallSheet = MutableStateFlow(false)
    private val showSettingsSheet = MutableStateFlow(false)
    private val showAddPairDialog = MutableStateFlow(false)
    private val snackbarMessage = MutableStateFlow<String?>(null)

    private val drillStatsFlow = combine(
        dao.observeDrillProgress(),
        dao.observeCustomMinimalPairs(),
    ) { progress, custom ->
        val statsMap = progress.associate {
            it.pairId to PairMasteryStats(
                pairId = it.pairId,
                attempts = it.attempts,
                correct = it.correct,
                streak = it.streak,
                lastReviewedAtMs = it.lastReviewedAtMs,
            )
        }
        val mergedPairs = PhoneticCatalog.minimalPairs + custom.map { entity ->
            MinimalPair(
                id = entity.id,
                languageFamily = entity.languageFamily,
                contrastLabel = entity.contrastLabel,
                phonemeA = entity.phonemeA,
                phonemeB = entity.phonemeB,
                wordA = entity.wordA,
                ipaA = entity.ipaA,
                wordB = entity.wordB,
                ipaB = entity.ipaB,
                contrastNote = entity.contrastNote,
                isVowelPair = entity.isVowelPair,
                f1A = entity.f1A,
                f2A = entity.f2A,
                f3A = entity.f3A,
                f1B = entity.f1B,
                f2B = entity.f2B,
                f3B = entity.f3B,
            )
        }
        statsMap to mergedPairs
    }

    private val coreAtlasFlow = combine(
        deckMode,
        atlasChartMode,
        selectedVowel,
        selectedConsonant,
        combine(probeF1, probeF2, isProbeCustom, pulseTick) { f1, f2, custom, tick ->
            listOf(f1, f2, if (custom) 1 else 0, tick)
        },
    ) { mode, chartMode, vowel, cons, probe ->
        AtlasBundle(mode, chartMode, vowel, cons, probe[0], probe[1], probe[2] == 1, probe[3])
    }

    private val drillUiFlow = combine(
        languageFilter,
        currentQuestion,
        selectedChoiceIsA,
        lastAnswerCorrect,
        combine(sessionAnswered, sessionCorrect) { a, c -> a to c },
    ) { filter, q, choice, correct, (ans, cor) ->
        DrillBundle(filter, q, choice, correct, ans, cor)
    }

    private val shadowUiFlow = combine(
        shadowTargetVowel,
        combine(loopStartFraction, loopEndFraction) { a, b -> a to b },
        combine(referencePcm, userPcm) { ref, usr -> ref to usr },
        combine(
            audioController.isPlaying,
            audioController.isRecording,
            audioController.playbackProgress,
        ) { p, r, prog ->
            Triple(p, r, prog)
        },
        combine(isEvaluatingAi, lastEvaluation, dao.observeShadowingTakes()) { eval, res, takes ->
            Triple(eval, res, takes)
        },
    ) { target, (start, end), (ref, usr), (playing, recording, progress), (eval, res, takes) ->
        ShadowBundle(
            target = target,
            loopStart = start,
            loopEnd = end,
            refEnvelope = FormantSynthesizer.computeAmplitudeEnvelope(ref),
            userEnvelope = usr?.let { FormantSynthesizer.computeAmplitudeEnvelope(it) },
            isPlaying = playing,
            isRecording = recording,
            progress = progress,
            isEvaluatingAi = eval,
            evaluation = res,
            takes = takes,
        )
    }

    private val modalFlow = combine(
        showPaywallSheet,
        showSettingsSheet,
        showAddPairDialog,
        snackbarMessage,
    ) { paywall, settings, addPair, msg ->
        ModalBundle(paywall, settings, addPair, msg)
    }

    val uiState: StateFlow<FormantDeckUiState> = combine(
        combine(
            preferencesRepository.preferencesFlow,
            entitlementRepository.state,
            cloudSyncManager.state,
            drillStatsFlow,
        ) { prefs, ent, sync, (stats, pairs) ->
            InfraBundle(prefs, ent, sync, stats, pairs)
        },
        coreAtlasFlow,
        drillUiFlow,
        shadowUiFlow,
        modalFlow,
    ) { infra, atlas, drill, shadow, modal ->
        FormantDeckUiState(
            deckMode = atlas.deckMode,
            atlasChartMode = atlas.atlasChartMode,
            preferences = infra.prefs,
            entitlement = infra.entitlement,
            cloudSync = infra.cloudSync,
            selectedVowel = atlas.selectedVowel,
            selectedConsonant = atlas.selectedConsonant,
            probeF1Hz = atlas.probeF1Hz,
            probeF2Hz = atlas.probeF2Hz,
            isProbeCustom = atlas.isProbeCustom,
            pulseTick = atlas.pulseTick,
            languageFilter = drill.languageFilter,
            allPairs = infra.allPairs,
            drillStats = infra.drillStats,
            currentQuestion = drill.question,
            selectedChoiceIsA = drill.selectedChoiceIsA,
            lastAnswerCorrect = drill.lastAnswerCorrect,
            sessionAnswered = drill.sessionAnswered,
            sessionCorrect = drill.sessionCorrect,
            shadowTargetVowel = shadow.target,
            loopStartFraction = shadow.loopStart,
            loopEndFraction = shadow.loopEnd,
            referenceEnvelope = shadow.refEnvelope,
            userEnvelope = shadow.userEnvelope,
            isPlayingAudio = shadow.isPlaying,
            isRecordingAudio = shadow.isRecording,
            playbackProgress = shadow.progress,
            isEvaluatingAi = shadow.isEvaluatingAi,
            lastEvaluation = shadow.evaluation,
            savedTakes = shadow.takes,
            showPaywallSheet = modal.showPaywall,
            showSettingsSheet = modal.showSettings,
            showAddPairDialog = modal.showAddPair,
            snackbarMessage = modal.snackbar ?: infra.entitlement.statusMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = FormantDeckUiState(),
    )

    fun setDeckMode(mode: DeckMode) {
        audioController.stopPlayback()
        deckMode.value = mode
    }

    fun setAtlasChartMode(mode: AtlasChartMode) {
        atlasChartMode.value = mode
    }

    fun selectVowelAndPlay(vowel: IpaVowel) {
        selectedVowel.value = vowel
        probeF1.value = vowel.f1Hz
        probeF2.value = vowel.f2Hz
        isProbeCustom.value = false
        pulseTick.value = pulseTick.value + 1
        viewModelScope.launch {
            preferencesRepository.setSelectedVowelId(vowel.id)
        }
        val pcm = synthesizeVowel(vowel)
        audioController.playOnce(pcm, uiState.value.preferences.playbackSpeed)
    }

    fun probeTrapezoid(f1Hz: Int, f2Hz: Int, playAudio: Boolean) {
        val nearest = AcousticMapper.nearestVowel(f1Hz, f2Hz)
        selectedVowel.value = nearest
        probeF1.value = f1Hz
        probeF2.value = f2Hz
        isProbeCustom.value = true
        if (playAudio) {
            pulseTick.value = pulseTick.value + 1
            val pcm = FormantSynthesizer.synthesizeVowelPcm(
                f1Hz = f1Hz,
                f2Hz = f2Hz,
                f3Hz = nearest.f3Hz,
                durationMs = 460,
            )
            audioController.playOnce(pcm, uiState.value.preferences.playbackSpeed)
        }
    }

    fun selectConsonantAndPlay(consonant: IpaConsonant) {
        selectedConsonant.value = consonant
        pulseTick.value = pulseTick.value + 1
        val pcm = FormantSynthesizer.synthesizeConsonantPcm(
            centerFreqHz = consonant.centerFreqHz,
            bandwidthHz = consonant.bandwidthHz,
            voiced = consonant.voiced,
        )
        audioController.playOnce(pcm, uiState.value.preferences.playbackSpeed)
    }

    fun jumpToShadowingWithSelectedVowel() {
        val target = selectedVowel.value
        shadowTargetVowel.value = target
        referencePcm.value = synthesizeVowel(target)
        userPcm.value = null
        lastEvaluation.value = null
        deckMode.value = DeckMode.SHADOWING
    }

    fun selectShadowTargetVowel(vowel: IpaVowel) {
        audioController.stopPlayback()
        shadowTargetVowel.value = vowel
        referencePcm.value = synthesizeVowel(vowel)
        userPcm.value = null
        lastEvaluation.value = null
    }

    fun updateLoopBounds(start: Float, end: Float) {
        val clampedStart = start.coerceIn(0f, 0.85f)
        val clampedEnd = end.coerceIn((clampedStart + 0.12f).coerceAtMost(1f), 1f)
        loopStartFraction.value = clampedStart
        loopEndFraction.value = clampedEnd
    }

    fun setPlaybackSpeed(speed: Float) {
        viewModelScope.launch {
            preferencesRepository.setPlaybackSpeed(speed.coerceIn(0.6f, 1.2f))
        }
    }

    fun toggleAbLoopPlayback() {
        if (audioController.isPlaying.value) {
            audioController.stopPlayback()
            return
        }
        val activePcm = userPcm.value ?: referencePcm.value
        audioController.startAbLoopPlayback(
            samples = activePcm,
            loopStartFraction = loopStartFraction.value,
            loopEndFraction = loopEndFraction.value,
            speed = uiState.value.preferences.playbackSpeed,
        )
    }

    fun playReferenceOnce() {
        audioController.playOnce(referencePcm.value, uiState.value.preferences.playbackSpeed)
    }

    fun recordShadowingTake() {
        val target = shadowTargetVowel.value
        audioController.stopPlayback()
        audioController.startRecordingOrFallback(
            fallbackF1Hz = target.f1Hz,
            fallbackF2Hz = target.f2Hz,
            fallbackF3Hz = target.f3Hz,
        ) { pcm, usedMic ->
            userPcm.value = pcm
            val (estF1, estF2) = FormantSynthesizer.estimateFormantsFromPcm(pcm)
            val evaluation = AcousticMapper.buildArticulatoryEvaluation(
                targetVowel = target,
                estimatedF1Hz = estF1,
                estimatedF2Hz = estF2,
                isCloudAi = false,
            )
            lastEvaluation.value = evaluation
            viewModelScope.launch {
                val take = ShadowingTakeEntity(
                    id = UUID.randomUUID().toString(),
                    deckTitle = uiState.value.preferences.activeDeckTitle,
                    targetIpa = "/${target.symbol}/",
                    targetWord = target.exampleWord,
                    loopStartFraction = loopStartFraction.value,
                    loopEndFraction = loopEndFraction.value,
                    playbackSpeed = uiState.value.preferences.playbackSpeed,
                    referenceEnvelopeCsv = FormantSynthesizer.computeAmplitudeEnvelope(referencePcm.value)
                        .joinToString(","),
                    userEnvelopeCsv = FormantSynthesizer.computeAmplitudeEnvelope(pcm)
                        .joinToString(","),
                    estimatedF1Hz = estF1,
                    estimatedF2Hz = estF2,
                    aiEvaluationSummary = evaluation.summary,
                    createdAtMs = System.currentTimeMillis(),
                )
                dao.upsertShadowingTake(take)
                snackbarMessage.value = if (usedMic) {
                    "Microphone take captured & saved (${evaluation.accuracyScore}% match)."
                } else {
                    "Acoustic practice take synthesized & analyzed (${evaluation.accuracyScore}% match)."
                }
            }
        }
    }

    fun evaluateWithGeminiAiCoach() {
        if (uiState.value.entitlement.tier != AppTier.PRO) {
            showPaywallSheet.value = true
            return
        }
        val recorded = userPcm.value ?: referencePcm.value
        val target = shadowTargetVowel.value
        viewModelScope.launch {
            isEvaluatingAi.value = true
            val result = phonemeAiCoach.evaluateShadowingTake(target, recorded)
            lastEvaluation.value = result
            isEvaluatingAi.value = false
            snackbarMessage.value = if (result.isCloudAi) {
                "Gemini 2.5 Flash evaluation complete (${result.accuracyScore}%)."
            } else {
                "Offline acoustic analysis ready (${result.accuracyScore}%)."
            }
        }
    }

    fun deleteShadowingTake(takeId: String) {
        viewModelScope.launch {
            dao.deleteShadowingTake(takeId)
            snackbarMessage.value = "Shadowing take deleted."
        }
    }

    fun setLanguageFilter(family: String) {
        languageFilter.value = family
        advanceDrillQuestion(excludeCurrent = false)
    }

    fun playCurrentDrillTarget() {
        val q = currentQuestion.value
        val pcm = FormantSynthesizer.synthesizeMinimalPairSide(q.pair, playA = q.targetIsA)
        audioController.playOnce(pcm, uiState.value.preferences.playbackSpeed)
    }

    fun playDrillSide(playA: Boolean) {
        val q = currentQuestion.value
        val pcm = FormantSynthesizer.synthesizeMinimalPairSide(q.pair, playA = playA)
        audioController.playOnce(pcm, uiState.value.preferences.playbackSpeed)
    }

    fun submitDrillChoice(choseA: Boolean) {
        if (selectedChoiceIsA.value != null) return
        val q = currentQuestion.value
        val isCorrect = choseA == q.targetIsA
        selectedChoiceIsA.value = choseA
        lastAnswerCorrect.value = isCorrect
        sessionAnswered.value = sessionAnswered.value + 1
        if (isCorrect) sessionCorrect.value = sessionCorrect.value + 1

        viewModelScope.launch {
            val prev = uiState.value.drillStats[q.pair.id]
            val updated = MinimalPairScheduler.recordOutcome(
                existing = prev,
                pairId = q.pair.id,
                isCorrect = isCorrect,
                nowMs = System.currentTimeMillis(),
            )
            dao.upsertDrillProgress(
                DrillProgressEntity(
                    pairId = updated.pairId,
                    attempts = updated.attempts,
                    correct = updated.correct,
                    streak = updated.streak,
                    lastReviewedAtMs = updated.lastReviewedAtMs,
                ),
            )
        }
    }

    fun advanceDrillQuestion(excludeCurrent: Boolean = true) {
        val filter = languageFilter.value
        val pool = uiState.value.allPairs.filter { filter == "All" || it.languageFamily == filter }
            .ifEmpty { uiState.value.allPairs }
        val nextStep = stepIndex.value + 1
        stepIndex.value = nextStep
        currentQuestion.value = MinimalPairScheduler.nextQuestion(
            pairs = pool,
            statsByPairId = uiState.value.drillStats,
            excludePairId = if (excludeCurrent) currentQuestion.value.pair.id else null,
            stepIndex = nextStep,
        )
        selectedChoiceIsA.value = null
        lastAnswerCorrect.value = null
    }

    fun addCustomMinimalPair(
        languageFamily: String,
        contrastLabel: String,
        wordA: String,
        ipaA: String,
        wordB: String,
        ipaB: String,
    ) {
        val cleanA = wordA.trim()
        val cleanB = wordB.trim()
        if (cleanA.isBlank() || cleanB.isBlank()) {
            snackbarMessage.value = "Please enter both words for the minimal pair."
            return
        }
        viewModelScope.launch {
            val entity = CustomMinimalPairEntity(
                id = "custom_${UUID.randomUUID().toString().take(8)}",
                languageFamily = languageFamily.trim().ifBlank { "Custom" }.take(40),
                contrastLabel = contrastLabel.trim().ifBlank { "Custom Contrast" }.take(80),
                phonemeA = ipaA.trim().ifBlank { "a" }.take(12),
                phonemeB = ipaB.trim().ifBlank { "ɑ" }.take(12),
                wordA = cleanA.take(64),
                ipaA = ipaA.trim().ifBlank { "/$cleanA/" }.take(32),
                wordB = cleanB.take(64),
                ipaB = ipaB.trim().ifBlank { "/$cleanB/" }.take(32),
                contrastNote = "User-created minimal pair contrast.",
                isVowelPair = true,
                f1A = 390,
                f2A = 2050,
                f3A = 2650,
                f1B = 640,
                f2B = 1320,
                f3B = 2480,
            )
            dao.upsertCustomMinimalPairs(listOf(entity))
            showAddPairDialog.value = false
            snackbarMessage.value = "Added custom pair: $cleanA vs $cleanB"
        }
    }

    fun buildDrillCsv(): String {
        val state = uiState.value
        val rows = state.allPairs.map { pair ->
            val stat = state.drillStats[pair.id]
            DrillCsvRow(
                pairId = pair.id,
                languageFamily = pair.languageFamily,
                contrast = pair.contrastLabel,
                ipaA = pair.ipaA,
                ipaB = pair.ipaB,
                attempts = stat?.attempts ?: 0,
                correct = stat?.correct ?: 0,
                accuracyPercent = stat?.accuracyPercent ?: 0,
                streak = stat?.streak ?: 0,
            )
        }
        return ExportCodec.exportDrillCsv(rows)
    }

    suspend fun writeCsvExportFile(context: Context): File = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "formantdeck-drills.csv")
        file.writeText(buildDrillCsv(), Charsets.UTF_8)
        file
    }

    suspend fun writeAnkiExportFile(context: Context): File? = withContext(Dispatchers.IO) {
        if (uiState.value.entitlement.tier != AppTier.PRO) {
            showPaywallSheet.value = true
            return@withContext null
        }
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "formantdeck-anki-deck.json")
        val content = ExportCodec.exportAnkiJson(
            pairs = uiState.value.allPairs,
            exportedAtMs = System.currentTimeMillis(),
        )
        file.writeText(content, Charsets.UTF_8)
        file
    }

    suspend fun writePdfExportFile(context: Context): File? = withContext(Dispatchers.IO) {
        if (uiState.value.entitlement.tier != AppTier.PRO) {
            showPaywallSheet.value = true
            return@withContext null
        }
        val state = uiState.value
        val rows = state.allPairs.map { pair ->
            val stat = state.drillStats[pair.id]
            DrillCsvRow(
                pairId = pair.id,
                languageFamily = pair.languageFamily,
                contrast = pair.contrastLabel,
                ipaA = pair.ipaA,
                ipaB = pair.ipaB,
                attempts = stat?.attempts ?: 0,
                correct = stat?.correct ?: 0,
                accuracyPercent = stat?.accuracyPercent ?: 0,
                streak = stat?.streak ?: 0,
            )
        }
        PdfReportGenerator.generateProgressSheet(context, rows, state.savedTakes.size)
    }

    fun importAnkiJson(rawJson: String) {
        val parsed = ExportCodec.importAnkiJson(rawJson)
        parsed.onSuccess { pairs ->
            viewModelScope.launch {
                val entities = pairs.map { pair ->
                    CustomMinimalPairEntity(
                        id = pair.id.ifBlank { "imp_${UUID.randomUUID().toString().take(8)}" },
                        languageFamily = pair.languageFamily,
                        contrastLabel = pair.contrastLabel,
                        phonemeA = pair.phonemeA,
                        phonemeB = pair.phonemeB,
                        wordA = pair.wordA,
                        ipaA = pair.ipaA,
                        wordB = pair.wordB,
                        ipaB = pair.ipaB,
                        contrastNote = pair.contrastNote,
                        isVowelPair = pair.isVowelPair,
                        f1A = pair.f1A,
                        f2A = pair.f2A,
                        f3A = pair.f3A,
                        f1B = pair.f1B,
                        f2B = pair.f2B,
                        f3B = pair.f3B,
                    )
                }
                dao.upsertCustomMinimalPairs(entities)
                snackbarMessage.value = "Imported ${entities.size} minimal pairs."
            }
        }.onFailure { err ->
            snackbarMessage.value = "Import rejected: ${err.message}"
        }
    }

    fun openPaywall(open: Boolean) {
        showPaywallSheet.value = open
    }

    fun openSettings(open: Boolean) {
        showSettingsSheet.value = open
    }

    fun openAddPairDialog(open: Boolean) {
        showAddPairDialog.value = open
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setDynamicColorEnabled(enabled) }
    }

    fun setDebugProPreview(enabled: Boolean) {
        entitlementRepository.setDebugProPreview(enabled)
    }

    fun launchPurchase(activity: Activity, plan: BillingPlanType) {
        entitlementRepository.launchPurchase(activity, plan)
    }

    fun restorePurchases() {
        entitlementRepository.restorePurchases()
    }

    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch { cloudSyncManager.signInWithGoogle(activity) }
    }

    fun signOut() {
        cloudSyncManager.signOut()
    }

    fun syncNow() {
        if (uiState.value.entitlement.tier != AppTier.PRO) {
            showPaywallSheet.value = true
            return
        }
        viewModelScope.launch { cloudSyncManager.syncNow() }
    }

    fun clearSnackbar() {
        snackbarMessage.value = null
        entitlementRepository.clearStatusMessage()
    }

    override fun onCleared() {
        super.onCleared()
        audioController.release()
    }

    private fun synthesizeVowel(vowel: IpaVowel): ShortArray {
        return FormantSynthesizer.synthesizeVowelPcm(
            f1Hz = vowel.f1Hz,
            f2Hz = vowel.f2Hz,
            f3Hz = vowel.f3Hz,
            durationMs = 540,
        )
    }

    private data class AtlasBundle(
        val deckMode: DeckMode,
        val atlasChartMode: AtlasChartMode,
        val selectedVowel: IpaVowel,
        val selectedConsonant: IpaConsonant,
        val probeF1Hz: Int,
        val probeF2Hz: Int,
        val isProbeCustom: Boolean,
        val pulseTick: Int,
    )

    private data class DrillBundle(
        val languageFilter: String,
        val question: EarDrillQuestion,
        val selectedChoiceIsA: Boolean?,
        val lastAnswerCorrect: Boolean?,
        val sessionAnswered: Int,
        val sessionCorrect: Int,
    )

    private data class ShadowBundle(
        val target: IpaVowel,
        val loopStart: Float,
        val loopEnd: Float,
        val refEnvelope: List<Float>,
        val userEnvelope: List<Float>?,
        val isPlaying: Boolean,
        val isRecording: Boolean,
        val progress: Float,
        val isEvaluatingAi: Boolean,
        val evaluation: ArticulatoryEvaluation?,
        val takes: List<ShadowingTakeEntity>,
    )

    private data class ModalBundle(
        val showPaywall: Boolean,
        val showSettings: Boolean,
        val showAddPair: Boolean,
        val snackbar: String?,
    )

    private data class InfraBundle(
        val prefs: UserPreferences,
        val entitlement: EntitlementState,
        val cloudSync: CloudSyncState,
        val drillStats: Map<String, PairMasteryStats>,
        val allPairs: List<MinimalPair>,
    )
}

class FormantDeckViewModelFactory(
    private val dao: FormantDao,
    private val preferencesRepository: PreferencesRepository,
    private val entitlementRepository: EntitlementRepository,
    private val audioController: ShadowingAudioController,
    private val phonemeAiCoach: PhonemeAiCoach,
    private val cloudSyncManager: CloudSyncManager,
    private val initialMode: DeckMode = DeckMode.ATLAS,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return FormantDeckViewModel(
            dao = dao,
            preferencesRepository = preferencesRepository,
            entitlementRepository = entitlementRepository,
            audioController = audioController,
            phonemeAiCoach = phonemeAiCoach,
            cloudSyncManager = cloudSyncManager,
            initialMode = initialMode,
        ) as T
    }
}
