package com.northfield.mortiseid.ui.screens

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.northfield.mortiseid.R
import com.northfield.mortiseid.data.billing.ProPlanOption
import com.northfield.mortiseid.ui.MortiseUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class, ExperimentalLayoutApi::class)
@Composable
fun PaywallSheet(
    state: MortiseUiState,
    onDismiss: () -> Unit,
    onPurchasePlan: (Activity, ProPlanOption) -> Unit,
    onRestorePurchases: () -> Unit,
    onEnableProPreview: () -> Unit,
) {
    val context = LocalContext.current
    var selectedPlan by rememberSaveable { mutableStateOf(ProPlanOption.YEARLY) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .semantics { testTagsAsResourceId = true }
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .testTag("sheet_paywall"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.paywall_title), style = MaterialTheme.typography.headlineSmall)
            Text(
                text = stringResource(R.string.paywall_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            PaywallBullet(stringResource(R.string.paywall_feature_ai))
            PaywallBullet(stringResource(R.string.paywall_feature_pdf))
            PaywallBullet(stringResource(R.string.paywall_feature_sync))
            PaywallBullet(stringResource(R.string.paywall_feature_roi))

            ProPlanOption.entries.forEach { plan ->
                val isSelected = selectedPlan == plan
                val priceLabel = state.billingState.formattedPrices[plan.productId] ?: plan.fallbackPrice
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedPlan = plan }
                        .testTag("plan_${plan.name.lowercase()}"),
                    border = if (isSelected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(plan.titleRes()),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            if (plan.isBestValue) {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondary,
                                    shape = RoundedCornerShape(8.dp),
                                ) {
                                    Text(
                                        text = stringResource(R.string.badge_best_value),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }
                        Text(
                            text = priceLabel,
                            style = MaterialTheme.typography.titleMedium.merge(
                                TextStyle(fontFeatureSettings = "tnum"),
                            ),
                        )
                    }
                }
            }

            state.billingState.statusMessage?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Button(
                onClick = { (context as? Activity)?.let { onPurchasePlan(it, selectedPlan) } },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("btn_purchase_plan"),
            ) {
                Text(stringResource(R.string.btn_subscribe_now))
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                TextButton(
                    onClick = onRestorePurchases,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_restore_purchases"),
                ) {
                    Text(stringResource(R.string.btn_restore_purchases))
                }
                OutlinedButton(
                    onClick = onEnableProPreview,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_enable_pro_preview"),
                ) {
                    Text(stringResource(R.string.btn_try_pro_preview))
                }
            }
        }
    }
}

@Composable
private fun PaywallBullet(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = Icons.Outlined.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
        )
        Text(text = text, style = MaterialTheme.typography.bodyMedium)
    }
}

private fun ProPlanOption.titleRes(): Int = when (this) {
    ProPlanOption.MONTHLY -> R.string.plan_monthly_title
    ProPlanOption.YEARLY -> R.string.plan_yearly_title
    ProPlanOption.LIFETIME -> R.string.plan_lifetime_title
}
