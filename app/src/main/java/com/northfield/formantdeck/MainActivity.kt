package com.northfield.formantdeck

import android.Manifest
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.formantdeck.ui.DeckMode
import com.northfield.formantdeck.ui.FormantDeckViewModel
import com.northfield.formantdeck.ui.FormantDeckViewModelFactory
import com.northfield.formantdeck.ui.screens.AcousticDeckScreen
import com.northfield.formantdeck.ui.theme.FormantDeckTheme
import kotlinx.coroutines.launch
import java.io.File

class MainActivity : ComponentActivity() {
    private val app by lazy { application as FormantDeckApplication }

    private val viewModel: FormantDeckViewModel by viewModels {
        FormantDeckViewModelFactory(
            dao = app.database.formantDao(),
            preferencesRepository = app.preferencesRepository,
            entitlementRepository = app.entitlementRepository,
            audioController = app.audioController,
            phonemeAiCoach = app.phonemeAiCoach,
            cloudSyncManager = app.cloudSyncManager,
            initialMode = resolveInitialMode(intent),
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            FormantDeckHost()
        }
    }

    @Composable
    private fun FormantDeckHost() {
        val state by viewModel.uiState.collectAsStateWithLifecycle()
        val scope = rememberCoroutineScope()
        val micLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission(),
        ) { _ ->
            // Proceed smoothly whether mic permission was granted or fallback acoustic take is used.
            viewModel.recordShadowingTake()
        }

        FormantDeckTheme(
            themeMode = state.preferences.themeMode,
            dynamicColorEnabled = state.preferences.dynamicColorEnabled,
        ) {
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
                onRecordTake = {
                    if (app.audioController.hasRecordAudioPermission()) {
                        viewModel.recordShadowingTake()
                    } else {
                        micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                onEvaluateAi = viewModel::evaluateWithGeminiAiCoach,
                onDeleteTake = viewModel::deleteShadowingTake,
                onExportCsv = {
                    scope.launch {
                        val file = viewModel.writeCsvExportFile(this@MainActivity)
                        shareFile(file, "text/csv", "Share Drill CSV")
                    }
                },
                onExportAnki = {
                    scope.launch {
                        val file = viewModel.writeAnkiExportFile(this@MainActivity)
                        if (file != null) shareFile(file, "application/json", "Share Anki Bundle")
                    }
                },
                onExportPdf = {
                    scope.launch {
                        val file = viewModel.writePdfExportFile(this@MainActivity)
                        if (file != null) shareFile(file, "application/pdf", "Share Progress Sheet")
                    }
                },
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

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.action == ACTION_OPEN_SHADOWING) {
            viewModel.setDeckMode(DeckMode.SHADOWING)
        } else if (intent.action == ACTION_OPEN_ATLAS) {
            viewModel.setDeckMode(DeckMode.ATLAS)
        }
    }

    override fun onResume() {
        super.onResume()
        app.entitlementRepository.refreshPurchases()
        app.cloudSyncManager.refreshAuthSnapshot()
    }

    private fun resolveInitialMode(intent: Intent?): DeckMode {
        return when (intent?.action) {
            ACTION_OPEN_SHADOWING -> DeckMode.SHADOWING
            else -> DeckMode.ATLAS
        }
    }

    private fun shareFile(file: File, mimeType: String, chooserTitle: String) {
        runCatching {
            val uri = FileProvider.getUriForFile(
                this,
                "${packageName}.fileprovider",
                file,
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(intent, chooserTitle))
        }
    }

    companion object {
        const val ACTION_OPEN_ATLAS = "com.northfield.formantdeck.OPEN_ATLAS"
        const val ACTION_OPEN_SHADOWING = "com.northfield.formantdeck.OPEN_SHADOWING"
    }
}
