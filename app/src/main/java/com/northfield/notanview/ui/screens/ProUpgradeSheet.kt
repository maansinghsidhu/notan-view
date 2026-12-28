package com.northfield.notanview.ui.screens

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.notanview.R
import com.northfield.notanview.data.billing.ProPlan
import com.northfield.notanview.ui.NotanViewModel
import com.northfield.notanview.ui.theme.MonoMetricStyle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun ProUpgradeSheet(
    viewModel: NotanViewModel,
    activity: Activity?,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedPlan by rememberSaveable { mutableStateOf(ProPlan.YEARLY) }

    ModalBottomSheet(
        onDismissRequest = viewModel::closeSheet,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .semantics { testTagsAsResourceId = true }
                .testTag("sheet_pro_upgrade")
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.pro_title),
                    style = MaterialTheme.typography.headlineSmall,
                )
                IconButton(
                    onClick = viewModel::closeSheet,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("btn_close_pro"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.action_close),
                    )
                }
            }

            Text(
                text = stringResource(R.string.pro_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (state.billing.hasProAccess) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("banner_pro_active"),
                ) {
                    Text(
                        text = stringResource(R.string.pro_active_banner),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            } else if (state.billing.isPendingPurchase) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(R.string.pro_pending_banner),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            val features = listOf(
                stringResource(R.string.pro_feature_ai),
                stringResource(R.string.pro_feature_pdf),
                stringResource(R.string.pro_feature_steps),
                stringResource(R.string.pro_feature_sync),
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                features.forEach { feat ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(text = feat, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            val plans = listOf(
                Triple(
                    ProPlan.YEARLY,
                    stringResource(R.string.pro_plan_yearly),
                    state.billing.formattedPrices[ProPlan.YEARLY] ?: stringResource(R.string.pro_price_yearly),
                ),
                Triple(
                    ProPlan.MONTHLY,
                    stringResource(R.string.pro_plan_monthly),
                    state.billing.formattedPrices[ProPlan.MONTHLY] ?: stringResource(R.string.pro_price_monthly),
                ),
                Triple(
                    ProPlan.LIFETIME,
                    stringResource(R.string.pro_plan_lifetime),
                    state.billing.formattedPrices[ProPlan.LIFETIME] ?: stringResource(R.string.pro_price_lifetime),
                ),
            )

            plans.forEach { (plan, title, price) ->
                val isSelected = selectedPlan == plan
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainer
                        },
                    ),
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clickable { selectedPlan = plan }
                        .testTag("card_plan_${plan.name}"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = title, style = MaterialTheme.typography.titleSmall)
                            if (plan == ProPlan.YEARLY) {
                                Text(
                                    text = stringResource(R.string.pro_best_value),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                            }
                        }
                        Text(
                            text = price,
                            style = MonoMetricStyle,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            val selectedPrice = plans.first { it.first == selectedPlan }.third
            Button(
                onClick = {
                    if (activity != null) {
                        viewModel.purchasePlan(activity, selectedPlan)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("btn_pro_subscribe"),
            ) {
                Text(text = stringResource(R.string.pro_subscribe_cta, selectedPrice))
            }

            OutlinedButton(
                onClick = viewModel::restorePurchases,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_pro_restore"),
            ) {
                Text(text = stringResource(R.string.pro_restore_btn))
            }

            state.billing.statusMessage?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.pro_preview_toggle),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = state.preferences.debugProPreview,
                    onCheckedChange = viewModel::setDebugProPreview,
                    modifier = Modifier.testTag("switch_debug_pro_preview"),
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
