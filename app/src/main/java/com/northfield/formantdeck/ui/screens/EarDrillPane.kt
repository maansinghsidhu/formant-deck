package com.northfield.formantdeck.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.formantdeck.R
import com.northfield.formantdeck.billing.AppTier
import com.northfield.formantdeck.ui.FormantDeckUiState
import com.northfield.formantdeck.ui.theme.tabular

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EarDrillPane(
    state: FormantDeckUiState,
    onSetFilter: (String) -> Unit,
    onPlayTarget: () -> Unit,
    onPlaySide: (Boolean) -> Unit,
    onSubmitChoice: (Boolean) -> Unit,
    onNextQuestion: () -> Unit,
    onExportCsv: () -> Unit,
    onOpenAddPair: () -> Unit,
    onOpenPaywall: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val families = listOf("All", "English", "Romance", "Slavic")
    val q = state.currentQuestion
    val pair = q.pair
    val sessionAcc = if (state.sessionAnswered == 0) {
        0
    } else {
        (state.sessionCorrect * 100) / state.sessionAnswered
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            families.forEach { family ->
                FilterChip(
                    selected = state.languageFilter == family,
                    onClick = { onSetFilter(family) },
                    label = { Text(family) },
                    modifier = Modifier.testTag("filter_$family"),
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${pair.languageFamily} • ${pair.contrastLabel}",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${state.sessionCorrect}/${state.sessionAnswered} ($sessionAcc%)",
                    style = MaterialTheme.typography.labelLarge.tabular(),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("drill_session_score"),
                )
            }
        }

        DrillChallengeCard(
            state = state,
            onPlayTarget = onPlayTarget,
            onPlaySide = onPlaySide,
            onSubmitChoice = onSubmitChoice,
            onNextQuestion = onNextQuestion,
        )

        ConfusionMatrixSummaryCard(
            state = state,
            onOpenPaywall = onOpenPaywall,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = onExportCsv,
                modifier = Modifier
                    .weight(1f)
                    .testTag("btn_export_csv"),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.action_export_csv))
            }
            OutlinedButton(
                onClick = onOpenAddPair,
                modifier = Modifier
                    .weight(1f)
                    .testTag("btn_add_pair"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.action_add_pair))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun DrillChallengeCard(
    state: FormantDeckUiState,
    onPlayTarget: () -> Unit,
    onPlaySide: (Boolean) -> Unit,
    onSubmitChoice: (Boolean) -> Unit,
    onNextQuestion: () -> Unit,
) {
    val q = state.currentQuestion
    val pair = q.pair
    val answered = state.selectedChoiceIsA != null

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.drill_prompt_title),
                style = MaterialTheme.typography.titleMedium,
            )

            Button(
                onClick = onPlayTarget,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_play_drill"),
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.action_play_target))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                DrillOptionButton(
                    word = pair.wordA,
                    ipa = pair.ipaA,
                    isChosen = state.selectedChoiceIsA == true,
                    isCorrectOption = answered && q.targetIsA,
                    answered = answered,
                    onClick = { onSubmitChoice(true) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_choice_a"),
                )
                DrillOptionButton(
                    word = pair.wordB,
                    ipa = pair.ipaB,
                    isChosen = state.selectedChoiceIsA == false,
                    isCorrectOption = answered && !q.targetIsA,
                    answered = answered,
                    onClick = { onSubmitChoice(false) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_choice_b"),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                TextButton(
                    onClick = { onPlaySide(true) },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(stringResource(R.string.action_hear_ipa, pair.ipaA))
                }
                TextButton(
                    onClick = { onPlaySide(false) },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(stringResource(R.string.action_hear_ipa, pair.ipaB))
                }
            }

            if (answered) {
                val correct = state.lastAnswerCorrect == true
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (correct) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("drill_feedback_banner"),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = stringResource(
                                if (correct) R.string.drill_feedback_correct else R.string.drill_feedback_target,
                                q.targetWord,
                                q.targetIpa,
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = pair.contrastNote,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }

                Button(
                    onClick = onNextQuestion,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("btn_next_drill"),
                ) {
                    Text(stringResource(R.string.action_next_pair))
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Rounded.ArrowForward, contentDescription = null)
                }
            }
        }
    }
}

@Composable
private fun DrillOptionButton(
    word: String,
    ipa: String,
    isChosen: Boolean,
    isCorrectOption: Boolean,
    answered: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor = when {
        answered && isCorrectOption -> MaterialTheme.colorScheme.secondary
        answered && isChosen && !isCorrectOption -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.surfaceContainerLow
    }
    val contentColor = when {
        answered && isCorrectOption -> MaterialTheme.colorScheme.onSecondary
        answered && isChosen -> MaterialTheme.colorScheme.onError
        else -> MaterialTheme.colorScheme.onSurface
    }
    OutlinedButton(
        onClick = onClick,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 6.dp),
        ) {
            Text(text = word, style = MaterialTheme.typography.titleMedium)
            Text(text = ipa, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun ConfusionMatrixSummaryCard(
    state: FormantDeckUiState,
    onOpenPaywall: () -> Unit,
) {
    val isPro = state.entitlement.tier == AppTier.PRO
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.confusion_matrix_title),
                    style = MaterialTheme.typography.titleSmall,
                )
                if (!isPro) {
                    TextButton(onClick = onOpenPaywall) {
                        Text(stringResource(R.string.pro_unlock_cta))
                    }
                }
            }
            if (isPro) {
                val tracked = state.allPairs.take(4)
                tracked.forEach { pair ->
                    val stat = state.drillStats[pair.id]
                    val pct = stat?.accuracyPercent ?: 0
                    val att = stat?.attempts ?: 0
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "${pair.phonemeA} ↔ ${pair.phonemeB} (${pair.wordA}/${pair.wordB})",
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Text(
                            text = "$pct% ($att)",
                            style = MaterialTheme.typography.labelMedium.tabular(),
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
            } else {
                Text(
                    text = stringResource(R.string.confusion_matrix_locked_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun AddCustomPairDialog(
    onDismiss: () -> Unit,
    onConfirm: (
        languageFamily: String,
        contrastLabel: String,
        wordA: String,
        ipaA: String,
        wordB: String,
        ipaB: String,
    ) -> Unit,
) {
    var family by rememberSaveable { mutableStateOf("Custom") }
    var contrast by rememberSaveable { mutableStateOf("Vowel Contrast") }
    var wordA by rememberSaveable { mutableStateOf("") }
    var ipaA by rememberSaveable { mutableStateOf("") }
    var wordB by rememberSaveable { mutableStateOf("") }
    var ipaB by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.action_add_pair)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = family,
                    onValueChange = { family = it },
                    label = { Text(stringResource(R.string.label_language_family)) },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = contrast,
                    onValueChange = { contrast = it },
                    label = { Text(stringResource(R.string.label_contrast)) },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = wordA,
                    onValueChange = { wordA = it },
                    label = { Text(stringResource(R.string.label_word_a)) },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = ipaA,
                    onValueChange = { ipaA = it },
                    label = { Text(stringResource(R.string.label_ipa_a)) },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = wordB,
                    onValueChange = { wordB = it },
                    label = { Text(stringResource(R.string.label_word_b)) },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = ipaB,
                    onValueChange = { ipaB = it },
                    label = { Text(stringResource(R.string.label_ipa_b)) },
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(family, contrast, wordA, ipaA, wordB, ipaB) },
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}
