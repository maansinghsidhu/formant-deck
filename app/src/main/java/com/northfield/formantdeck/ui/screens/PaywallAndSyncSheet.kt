package com.northfield.formantdeck.ui.screens

import android.app.Activity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.formantdeck.BuildConfig
import com.northfield.formantdeck.R
import com.northfield.formantdeck.billing.AppTier
import com.northfield.formantdeck.billing.BillingPlanType
import com.northfield.formantdeck.billing.StoreProductOffer
import com.northfield.formantdeck.ui.FormantDeckUiState
import com.northfield.formantdeck.ui.theme.tabular

@OptIn(ExperimentalComposeUiApi::class, ExperimentalMaterial3Api::class)
@Composable
fun PaywallAndSyncSheet(
    state: FormantDeckUiState,
    onDismiss: () -> Unit,
    onLaunchPurchase: (Activity, BillingPlanType) -> Unit,
    onRestorePurchases: () -> Unit,
    onToggleDebugPreview: (Boolean) -> Unit,
    onSignInGoogle: (Activity) -> Unit,
    onSignOut: () -> Unit,
    onSyncNow: () -> Unit,
) {
    val activity = LocalActivity.current
    val isPro = state.entitlement.tier == AppTier.PRO

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (isPro) {
                    stringResource(R.string.pro_active_title)
                } else {
                    stringResource(R.string.pro_upgrade_title)
                },
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = stringResource(R.string.pro_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (state.entitlement.isPendingPurchase) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(R.string.pro_pending_notice),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            state.entitlement.offers.forEach { offer ->
                BillingOfferCard(
                    offer = offer,
                    enabled = activity != null && !isPro,
                    onSelect = {
                        if (activity != null) {
                            onLaunchPurchase(activity, offer.plan)
                        }
                    },
                )
            }

            OutlinedButton(
                onClick = onRestorePurchases,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_restore_purchases"),
            ) {
                Text(stringResource(R.string.action_restore_purchases))
            }

            HorizontalDivider()

            CloudSyncSection(
                state = state,
                onSignInGoogle = {
                    if (activity != null) onSignInGoogle(activity)
                },
                onSignOut = onSignOut,
                onSyncNow = onSyncNow,
            )

            if (BuildConfig.DEBUG) {
                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.debug_pro_preview_title),
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = stringResource(R.string.debug_pro_preview_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = state.entitlement.isDebugPreviewActive,
                        onCheckedChange = onToggleDebugPreview,
                        modifier = Modifier.testTag("switch_debug_pro_preview"),
                    )
                }
            }

            TextButton(
                onClick = onDismiss,
                modifier = Modifier.align(Alignment.End),
            ) {
                Text(stringResource(R.string.action_close))
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun BillingOfferCard(
    offer: StoreProductOffer,
    enabled: Boolean,
    onSelect: () -> Unit,
) {
    val isBest = offer.plan.isBestValue
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isBest) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainer
            },
        ),
        border = BorderStroke(
            width = if (isBest) 1.5.dp else 1.dp,
            color = if (isBest) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = offer.plan.fallbackTitle,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    if (isBest) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primary,
                        ) {
                            Text(
                                text = stringResource(R.string.badge_best_value),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Text(
                    text = offer.formattedPrice,
                    style = MaterialTheme.typography.bodyMedium.tabular(),
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Button(
                onClick = onSelect,
                enabled = enabled,
                modifier = Modifier.testTag("btn_buy_${offer.plan.productId}"),
            ) {
                Text(stringResource(R.string.action_subscribe))
            }
        }
    }
}

@Composable
private fun CloudSyncSection(
    state: FormantDeckUiState,
    onSignInGoogle: () -> Unit,
    onSignOut: () -> Unit,
    onSyncNow: () -> Unit,
) {
    val sync = state.cloudSync
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.cloud_sync_title),
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = sync.signedInEmail?.let { stringResource(R.string.cloud_signed_in_as, it) }
                ?: sync.statusMessage
                ?: stringResource(R.string.cloud_sync_optional_desc),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (sync.signedInUid == null) {
                OutlinedButton(
                    onClick = onSignInGoogle,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_google_signin"),
                ) {
                    Text(stringResource(R.string.action_google_signin))
                }
            } else {
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(stringResource(R.string.action_sign_out))
                }
            }
            Button(
                onClick = onSyncNow,
                enabled = !sync.isSyncing,
                modifier = Modifier
                    .weight(1f)
                    .testTag("btn_sync_now"),
            ) {
                Text(stringResource(R.string.action_sync_now))
            }
        }
    }
}
