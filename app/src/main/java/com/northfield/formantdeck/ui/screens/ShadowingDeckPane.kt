package com.northfield.formantdeck.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.formantdeck.R
import com.northfield.formantdeck.data.ShadowingTakeEntity
import com.northfield.formantdeck.domain.ArticulatoryEvaluation
import com.northfield.formantdeck.domain.IpaVowel
import com.northfield.formantdeck.domain.PhoneticCatalog
import com.northfield.formantdeck.ui.FormantDeckUiState
import com.northfield.formantdeck.ui.components.ShadowingWaveformCanvas
import com.northfield.formantdeck.ui.theme.tabular
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ShadowingDeckPane(
    state: FormantDeckUiState,
    onSelectTargetVowel: (IpaVowel) -> Unit,
    onUpdateLoopBounds: (Float, Float) -> Unit,
    onSetSpeed: (Float) -> Unit,
    onToggleAbLoop: () -> Unit,
    onPlayReference: () -> Unit,
    onRecordTake: () -> Unit,
    onEvaluateAi: () -> Unit,
    onDeleteTake: (String) -> Unit,
    onExportCsv: () -> Unit,
    onExportAnki: () -> Unit,
    onExportPdf: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            items(PhoneticCatalog.vowels.take(8), key = { it.id }) { vowel ->
                FilterChip(
                    selected = vowel.id == state.shadowTargetVowel.id,
                    onClick = { onSelectTargetVowel(vowel) },
                    label = { Text("/${vowel.symbol}/ ${vowel.exampleWord}") },
                    modifier = Modifier.testTag("shadow_vowel_${vowel.id}"),
                )
            }
        }

        ShadowingWaveformCanvas(
            referenceEnvelope = state.referenceEnvelope,
            userEnvelope = state.userEnvelope,
            loopStartFraction = state.loopStartFraction,
            loopEndFraction = state.loopEndFraction,
            playbackProgress = state.playbackProgress,
            onUpdateLoopBounds = onUpdateLoopBounds,
        )

        LoopControlsCard(
            state = state,
            onSetSpeed = onSetSpeed,
            onUpdateLoopBounds = onUpdateLoopBounds,
            onToggleAbLoop = onToggleAbLoop,
            onPlayReference = onPlayReference,
            onRecordTake = onRecordTake,
            onEvaluateAi = onEvaluateAi,
        )

        state.lastEvaluation?.let { eval ->
            AiEvaluationCard(eval = eval)
        }

        ExportActionsCard(
            onExportCsv = onExportCsv,
            onExportAnki = onExportAnki,
            onExportPdf = onExportPdf,
        )

        if (state.savedTakes.isNotEmpty()) {
            Text(
                text = stringResource(R.string.saved_takes_title),
                style = MaterialTheme.typography.titleMedium,
            )
            state.savedTakes.take(5).forEach { take ->
                SavedTakeRow(take = take, onDelete = { onDeleteTake(take.id) })
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LoopControlsCard(
    state: FormantDeckUiState,
    onSetSpeed: (Float) -> Unit,
    onUpdateLoopBounds: (Float, Float) -> Unit,
    onToggleAbLoop: () -> Unit,
    onPlayReference: () -> Unit,
    onRecordTake: () -> Unit,
    onEvaluateAi: () -> Unit,
) {
    val speed = state.preferences.playbackSpeed
    val speedOptions = listOf(0.6f, 0.8f, 1.0f, 1.2f)
    val startPct = (state.loopStartFraction * 100).roundToInt()
    val endPct = (state.loopEndFraction * 100).roundToInt()

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.ab_loop_range, "$startPct%", "$endPct%"),
                    style = MaterialTheme.typography.labelLarge.tabular(),
                )
                Text(
                    text = stringResource(
                        R.string.playback_speed_fmt,
                        String.format(Locale.US, "%.1f", speed),
                    ),
                    style = MaterialTheme.typography.labelLarge.tabular(),
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                speedOptions.forEach { opt ->
                    FilterChip(
                        selected = kotlin.math.abs(speed - opt) < 0.05f,
                        onClick = { onSetSpeed(opt) },
                        label = {
                            Text(
                                text = "$opt×",
                                style = MaterialTheme.typography.labelMedium.tabular(),
                            )
                        },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    )
                }
            }

            val loopStartDesc = stringResource(R.string.a11y_loop_start)
            val loopEndDesc = stringResource(R.string.a11y_loop_end)
            Slider(
                value = state.loopStartFraction,
                onValueChange = { onUpdateLoopBounds(it, state.loopEndFraction) },
                valueRange = 0f..0.75f,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = loopStartDesc },
            )
            Slider(
                value = state.loopEndFraction,
                onValueChange = { onUpdateLoopBounds(state.loopStartFraction, it) },
                valueRange = 0.25f..1f,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = loopEndDesc },
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onToggleAbLoop,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_play_ab_loop"),
                ) {
                    Icon(
                        if (state.isPlayingAudio) Icons.Rounded.Stop else Icons.Rounded.Loop,
                        contentDescription = null,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (state.isPlayingAudio) {
                            stringResource(R.string.action_stop_loop)
                        } else {
                            stringResource(R.string.action_play_ab_loop)
                        },
                    )
                }
                OutlinedButton(
                    onClick = onRecordTake,
                    enabled = !state.isRecordingAudio,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_record_take"),
                ) {
                    Icon(Icons.Rounded.Mic, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (state.isRecordingAudio) {
                            stringResource(R.string.action_recording)
                        } else {
                            stringResource(R.string.action_record_take)
                        },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onPlayReference,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_play_ref_shadow"),
                ) {
                    Text(stringResource(R.string.action_play_ref))
                }
                Button(
                    onClick = onEvaluateAi,
                    enabled = !state.isEvaluatingAi,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_ai_evaluate"),
                ) {
                    if (state.isEvaluatingAi) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            modifier = Modifier.height(16.dp).width(16.dp),
                        )
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.action_ai_coach))
                }
            }
        }
    }
}

@Composable
private fun AiEvaluationCard(eval: ArticulatoryEvaluation) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_evaluation_card"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(
                        if (eval.isCloudAi) R.string.coach_gemini_title else R.string.coach_offline_title,
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "${eval.accuracyScore}%",
                    style = MaterialTheme.typography.titleMedium.tabular(),
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(text = eval.summary, style = MaterialTheme.typography.bodySmall)
            Text(text = "• ${eval.tongueHeightAdvice}", style = MaterialTheme.typography.bodySmall)
            Text(text = "• ${eval.tongueBacknessAdvice}", style = MaterialTheme.typography.bodySmall)
            Text(text = "• ${eval.lipRoundingAdvice}", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExportActionsCard(
    onExportCsv: () -> Unit,
    onExportAnki: () -> Unit,
    onExportPdf: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.export_studio_title),
                style = MaterialTheme.typography.titleSmall,
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val buttonPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                OutlinedButton(
                    onClick = onExportCsv,
                    contentPadding = buttonPadding,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("btn_shadow_export_csv"),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("CSV")
                }
                OutlinedButton(
                    onClick = onExportAnki,
                    contentPadding = buttonPadding,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("btn_shadow_export_anki"),
                ) {
                    Text("Anki")
                }
                OutlinedButton(
                    onClick = onExportPdf,
                    contentPadding = buttonPadding,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("btn_shadow_export_pdf"),
                ) {
                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("PDF")
                }
            }
        }
    }
}

@Composable
private fun SavedTakeRow(
    take: ShadowingTakeEntity,
    onDelete: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${take.targetIpa} • ${take.targetWord}",
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = stringResource(
                        R.string.taken_formants_est,
                        take.estimatedF1Hz,
                        take.estimatedF2Hz,
                    ),
                    style = MaterialTheme.typography.bodySmall.tabular(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = stringResource(R.string.action_delete_take),
                )
            }
        }
    }
}
