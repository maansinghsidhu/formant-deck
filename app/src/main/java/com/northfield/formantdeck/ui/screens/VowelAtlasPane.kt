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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.formantdeck.R
import com.northfield.formantdeck.domain.IpaConsonant
import com.northfield.formantdeck.domain.IpaVowel
import com.northfield.formantdeck.domain.PhoneticCatalog
import com.northfield.formantdeck.ui.AtlasChartMode
import com.northfield.formantdeck.ui.FormantDeckUiState
import com.northfield.formantdeck.ui.components.VowelTrapezoidCanvas
import com.northfield.formantdeck.ui.theme.tabular

@Composable
fun VowelAtlasPane(
    state: FormantDeckUiState,
    onSetChartMode: (AtlasChartMode) -> Unit,
    onSelectVowel: (IpaVowel) -> Unit,
    onProbeFormants: (f1Hz: Int, f2Hz: Int, playAudio: Boolean) -> Unit,
    onSelectConsonant: (IpaConsonant) -> Unit,
    onJumpToShadowing: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = state.atlasChartMode == AtlasChartMode.VOWELS,
                onClick = { onSetChartMode(AtlasChartMode.VOWELS) },
                label = { Text(stringResource(R.string.atlas_vowels_tab)) },
                modifier = Modifier.testTag("chip_vowels"),
            )
            FilterChip(
                selected = state.atlasChartMode == AtlasChartMode.CONSONANTS,
                onClick = { onSetChartMode(AtlasChartMode.CONSONANTS) },
                label = { Text(stringResource(R.string.atlas_consonants_tab)) },
                modifier = Modifier.testTag("chip_consonants"),
            )
        }

        if (state.atlasChartMode == AtlasChartMode.VOWELS) {
            VowelTrapezoidCanvas(
                vowels = PhoneticCatalog.vowels,
                selectedVowel = state.selectedVowel,
                probeF1Hz = state.probeF1Hz,
                probeF2Hz = state.probeF2Hz,
                isProbeCustom = state.isProbeCustom,
                pulseTick = state.pulseTick,
                onSelectVowel = onSelectVowel,
                onProbeFormants = onProbeFormants,
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(PhoneticCatalog.vowels, key = { it.id }) { vowel ->
                    val selected = !state.isProbeCustom && vowel.id == state.selectedVowel.id
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectVowel(vowel) },
                        label = {
                            Text(
                                text = "/${vowel.symbol}/",
                                style = MaterialTheme.typography.titleSmall,
                            )
                        },
                        modifier = Modifier.testTag("vowel_chip_${vowel.id}"),
                    )
                }
            }

            VowelInspectorCard(
                vowel = state.selectedVowel,
                probeF1Hz = state.probeF1Hz,
                probeF2Hz = state.probeF2Hz,
                isProbeCustom = state.isProbeCustom,
                onPlay = {
                    if (state.isProbeCustom) {
                        onProbeFormants(state.probeF1Hz, state.probeF2Hz, true)
                    } else {
                        onSelectVowel(state.selectedVowel)
                    }
                },
                onShadow = onJumpToShadowing,
            )
        } else {
            ConsonantChartGrid(
                consonants = PhoneticCatalog.consonants,
                selected = state.selectedConsonant,
                onSelect = onSelectConsonant,
            )
            ConsonantInspectorCard(
                consonant = state.selectedConsonant,
                onPlay = { onSelectConsonant(state.selectedConsonant) },
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun VowelInspectorCard(
    vowel: IpaVowel,
    probeF1Hz: Int,
    probeF2Hz: Int,
    isProbeCustom: Boolean,
    onPlay: () -> Unit,
    onShadow: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("vowel_inspector_card"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isProbeCustom) {
                            stringResource(R.string.custom_formant_probe, vowel.symbol)
                        } else {
                            "/${vowel.symbol}/  •  ${vowel.exampleWord}"
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.testTag("selected_vowel_title"),
                    )
                    Text(
                        text = "${vowel.name} (${vowel.languageTag})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = vowel.exampleIpa,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FormantBadge("F1", "$probeF1Hz Hz", Modifier.weight(1f))
                FormantBadge("F2", "$probeF2Hz Hz", Modifier.weight(1f))
                FormantBadge("F3", "${vowel.f3Hz} Hz", Modifier.weight(1f))
            }

            Text(
                text = vowel.articulatoryCue,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onPlay,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_play_phoneme"),
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.action_play_tone))
                }
                OutlinedButton(
                    onClick = onShadow,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_jump_shadow"),
                ) {
                    Icon(Icons.Rounded.GraphicEq, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.action_shadow_this))
                }
            }
        }
    }
}

@Composable
private fun FormantBadge(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.tabular(),
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ConsonantChartGrid(
    consonants: List<IpaConsonant>,
    selected: IpaConsonant,
    onSelect: (IpaConsonant) -> Unit,
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        consonants.forEach { cons ->
            val isSelected = cons.id == selected.id
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(cons) },
                label = {
                    Text(
                        text = "/${cons.symbol}/ ${cons.exampleWord}",
                        style = MaterialTheme.typography.titleSmall,
                    )
                },
                modifier = Modifier.testTag("consonant_chip_${cons.id}"),
            )
        }
    }
}

@Composable
private fun ConsonantInspectorCard(
    consonant: IpaConsonant,
    onPlay: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "/${consonant.symbol}/  •  ${consonant.exampleWord} (${consonant.exampleIpa})",
                style = MaterialTheme.typography.headlineSmall,
            )
            val voicingLabel = stringResource(
                if (consonant.voiced) R.string.consonant_voiced else R.string.consonant_voiceless,
            )
            Text(
                text = "${consonant.place} ${consonant.manner} • $voicingLabel",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(
                    R.string.consonant_center_bw,
                    consonant.centerFreqHz,
                    consonant.bandwidthHz,
                ),
                style = MaterialTheme.typography.labelMedium.tabular(),
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = consonant.articulatoryCue,
                style = MaterialTheme.typography.bodyMedium,
            )
            Button(
                onClick = onPlay,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_play_consonant"),
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.action_play_consonant))
            }
        }
    }
}
