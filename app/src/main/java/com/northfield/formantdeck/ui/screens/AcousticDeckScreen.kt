package com.northfield.formantdeck.ui.screens

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.formantdeck.R
import com.northfield.formantdeck.billing.AppTier
import com.northfield.formantdeck.billing.BillingPlanType
import com.northfield.formantdeck.data.ThemeMode
import com.northfield.formantdeck.domain.IpaConsonant
import com.northfield.formantdeck.domain.IpaVowel
import com.northfield.formantdeck.ui.AtlasChartMode
import com.northfield.formantdeck.ui.DeckMode
import com.northfield.formantdeck.ui.FormantDeckUiState

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun AcousticDeckScreen(
    state: FormantDeckUiState,
    onSetDeckMode: (DeckMode) -> Unit,
    onSetAtlasChartMode: (AtlasChartMode) -> Unit,
    onSelectVowel: (IpaVowel) -> Unit,
    onProbeFormants: (Int, Int, Boolean) -> Unit,
    onSelectConsonant: (IpaConsonant) -> Unit,
    onJumpToShadowing: () -> Unit,
    onSetLanguageFilter: (String) -> Unit,
    onPlayDrillTarget: () -> Unit,
    onPlayDrillSide: (Boolean) -> Unit,
    onSubmitDrillChoice: (Boolean) -> Unit,
    onNextDrillQuestion: () -> Unit,
    onOpenAddPair: (Boolean) -> Unit,
    onAddCustomPair: (String, String, String, String, String, String) -> Unit,
    onSelectShadowTarget: (IpaVowel) -> Unit,
    onUpdateLoopBounds: (Float, Float) -> Unit,
    onSetPlaybackSpeed: (Float) -> Unit,
    onToggleAbLoop: () -> Unit,
    onPlayReferenceShadow: () -> Unit,
    onRecordTake: () -> Unit,
    onEvaluateAi: () -> Unit,
    onDeleteTake: (String) -> Unit,
    onExportCsv: () -> Unit,
    onExportAnki: () -> Unit,
    onExportPdf: () -> Unit,
    onOpenPaywall: (Boolean) -> Unit,
    onOpenSettings: (Boolean) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onToggleDebugProPreview: (Boolean) -> Unit,
    onLaunchPurchase: (Activity, BillingPlanType) -> Unit,
    onRestorePurchases: () -> Unit,
    onSignInGoogle: (Activity) -> Unit,
    onSignOut: () -> Unit,
    onSyncNow: () -> Unit,
    onImportAnkiJson: (String) -> Unit,
    onClearSnackbar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            onClearSnackbar()
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .semantics { testTagsAsResourceId = true }
            .windowInsetsPadding(WindowInsets.safeDrawing),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                EditorialStudioHeader(
                    isPro = state.entitlement.tier == AppTier.PRO,
                    onClickPro = { onOpenPaywall(true) },
                    onClickSettings = { onOpenSettings(true) },
                )
                AcousticModeDeckSwitcher(
                    activeMode = state.deckMode,
                    onSelectMode = onSetDeckMode,
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (state.deckMode) {
                DeckMode.ATLAS -> VowelAtlasPane(
                    state = state,
                    onSetChartMode = onSetAtlasChartMode,
                    onSelectVowel = onSelectVowel,
                    onProbeFormants = onProbeFormants,
                    onSelectConsonant = onSelectConsonant,
                    onJumpToShadowing = onJumpToShadowing,
                )
                DeckMode.EAR_DRILL -> EarDrillPane(
                    state = state,
                    onSetFilter = onSetLanguageFilter,
                    onPlayTarget = onPlayDrillTarget,
                    onPlaySide = onPlayDrillSide,
                    onSubmitChoice = onSubmitDrillChoice,
                    onNextQuestion = onNextDrillQuestion,
                    onExportCsv = onExportCsv,
                    onOpenAddPair = { onOpenAddPair(true) },
                    onOpenPaywall = { onOpenPaywall(true) },
                )
                DeckMode.SHADOWING -> ShadowingDeckPane(
                    state = state,
                    onSelectTargetVowel = onSelectShadowTarget,
                    onUpdateLoopBounds = onUpdateLoopBounds,
                    onSetSpeed = onSetPlaybackSpeed,
                    onToggleAbLoop = onToggleAbLoop,
                    onPlayReference = onPlayReferenceShadow,
                    onRecordTake = onRecordTake,
                    onEvaluateAi = onEvaluateAi,
                    onDeleteTake = onDeleteTake,
                    onExportCsv = onExportCsv,
                    onExportAnki = onExportAnki,
                    onExportPdf = onExportPdf,
                )
            }
        }
    }

    if (state.showPaywallSheet) {
        PaywallAndSyncSheet(
            state = state,
            onDismiss = { onOpenPaywall(false) },
            onLaunchPurchase = onLaunchPurchase,
            onRestorePurchases = onRestorePurchases,
            onToggleDebugPreview = onToggleDebugProPreview,
            onSignInGoogle = onSignInGoogle,
            onSignOut = onSignOut,
            onSyncNow = onSyncNow,
        )
    }

    if (state.showSettingsSheet) {
        SettingsSheet(
            state = state,
            onDismiss = { onOpenSettings(false) },
            onSetThemeMode = onSetThemeMode,
            onSetDynamicColor = onSetDynamicColor,
            onOpenPaywall = { onOpenPaywall(true) },
            onImportAnkiJson = onImportAnkiJson,
        )
    }

    if (state.showAddPairDialog) {
        AddCustomPairDialog(
            onDismiss = { onOpenAddPair(false) },
            onConfirm = onAddCustomPair,
        )
    }
}

@Composable
private fun EditorialStudioHeader(
    isPro: Boolean,
    onClickPro: () -> Unit,
    onClickSettings: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.brand_name),
                style = MaterialTheme.typography.headlineSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.brand_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Surface(
                onClick = onClickPro,
                shape = RoundedCornerShape(20.dp),
                color = if (isPro) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                },
                border = BorderStroke(
                    1.dp,
                    if (isPro) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                ),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("pro_status_pill"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = null,
                        tint = if (isPro) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        },
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = stringResource(
                            if (isPro) R.string.pro_pill_active else R.string.pro_pill_upgrade,
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isPro) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        },
                    )
                }
            }

            IconButton(
                onClick = onClickSettings,
                modifier = Modifier.testTag("btn_settings"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = stringResource(R.string.settings_title),
                )
            }
        }
    }
}

@Composable
private fun AcousticModeDeckSwitcher(
    activeMode: DeckMode,
    onSelectMode: (DeckMode) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            DeckModeChip(
                label = stringResource(R.string.deck_mode_atlas),
                icon = Icons.Rounded.Tune,
                selected = activeMode == DeckMode.ATLAS,
                onClick = { onSelectMode(DeckMode.ATLAS) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("tab_atlas"),
            )
            DeckModeChip(
                label = stringResource(R.string.deck_mode_ear_drill),
                icon = Icons.Rounded.Hearing,
                selected = activeMode == DeckMode.EAR_DRILL,
                onClick = { onSelectMode(DeckMode.EAR_DRILL) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("tab_ear_drill"),
            )
            DeckModeChip(
                label = stringResource(R.string.deck_mode_shadowing),
                icon = Icons.Rounded.GraphicEq,
                selected = activeMode == DeckMode.SHADOWING,
                onClick = { onSelectMode(DeckMode.SHADOWING) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("tab_shadowing"),
            )
        }
    }
}

@Composable
private fun DeckModeChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
