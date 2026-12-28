package com.northfield.mortiseid.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.northfield.mortiseid.R
import com.northfield.mortiseid.ui.MortiseUiState

@Composable
fun StudioScreen(
    state: MortiseUiState,
    selectedPhotoUri: Uri?,
    onPickPhoto: (Uri?) -> Unit,
    onRunAiInspect: (Uri?, String) -> Unit,
    onGenerateHangTag: () -> Unit,
    onShareHangTagPdf: () -> Unit,
    onOpenPaywall: () -> Unit,
    onGoogleSignIn: (Activity) -> Unit,
    onSyncCloud: () -> Unit,
    onSignOut: () -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onProPreviewChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var aiNote by rememberSaveable { mutableStateOf("") }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        onPickPhoto(uri)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = stringResource(R.string.studio_title),
            style = MaterialTheme.typography.headlineSmall,
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (state.isProActive) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                },
            ),
            shape = MaterialTheme.shapes.large,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (state.isProActive) {
                        stringResource(R.string.tier_pro_badge)
                    } else {
                        stringResource(R.string.tier_free_badge)
                    },
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = onOpenPaywall,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_open_paywall"),
                ) {
                    Text(stringResource(R.string.btn_upgrade_pro))
                }
            }
        }

        // Pro Feature 1: Gemini 2.5 Flash Macro Inspector
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            shape = MaterialTheme.shapes.large,
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(stringResource(R.string.ai_section_title), style = MaterialTheme.typography.titleLarge)
                Text(
                    text = stringResource(R.string.ai_section_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                OutlinedTextField(
                    value = aiNote,
                    onValueChange = { aiNote = it },
                    label = { Text(stringResource(R.string.ai_hint_label)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_ai_hint"),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_pick_macro_photo"),
                    ) {
                        Text(stringResource(R.string.btn_pick_macro_photo))
                    }
                    Button(
                        onClick = { onRunAiInspect(selectedPhotoUri, aiNote) },
                        enabled = !state.isAiRunning,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_run_ai_inspect"),
                    ) {
                        if (state.isAiRunning) {
                            CircularProgressIndicator()
                        } else {
                            Text(stringResource(R.string.btn_run_ai_inspect))
                        }
                    }
                }

                if (!state.isProActive) {
                    Text(
                        text = stringResource(R.string.ai_pro_lock_hint),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                val aiResult = state.latestAiResult
                if (aiResult != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("card_ai_result"),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(aiResult.suspectedEra, style = MaterialTheme.typography.titleMedium)
                            Text(aiResult.woodSpeciesGuess, style = MaterialTheme.typography.labelLarge)
                            Text(aiResult.joineryObservation, style = MaterialTheme.typography.bodyMedium)
                            Text(aiResult.workshopOrigin, style = MaterialTheme.typography.bodyMedium)
                            Text(aiResult.hardwareVerdict, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = aiResult.confidenceNotes,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        // Pro Feature 2: Printable Gallery Hang-Tag & Provenance PDF
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            shape = MaterialTheme.shapes.large,
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(stringResource(R.string.hang_tag_title), style = MaterialTheme.typography.titleLarge)
                Button(
                    onClick = onGenerateHangTag,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_generate_hang_tag"),
                ) {
                    Text(stringResource(R.string.btn_generate_hang_tag))
                }
                val tagSummary = state.latestHangTagSummary
                if (tagSummary != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("card_hang_tag_preview"),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = tagSummary,
                                style = MaterialTheme.typography.bodyMedium.merge(
                                    TextStyle(fontFeatureSettings = "tnum"),
                                ),
                            )
                            OutlinedButton(
                                onClick = onShareHangTagPdf,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_share_hang_tag_pdf"),
                            ) {
                                Icon(Icons.Outlined.Share, contentDescription = null)
                                Text(stringResource(R.string.hang_tag_title))
                            }
                        }
                    }
                }
            }
        }

        // Pro Feature 3: Booth Analytics
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(stringResource(R.string.booth_analytics_title), style = MaterialTheme.typography.titleMedium)
                Text(
                    text = stringResource(R.string.booth_pieces_count, state.pieces.size),
                    style = MaterialTheme.typography.bodyMedium.merge(TextStyle(fontFeatureSettings = "tnum")),
                )
                val totalProfit = state.pieces.sumOf { it.projectedNetProfitUsd }
                Text(
                    text = stringResource(R.string.booth_total_profit, totalProfit),
                    style = MaterialTheme.typography.titleMedium.merge(TextStyle(fontFeatureSettings = "tnum")),
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        }

        // Pro Feature 4: Optional Cloud Estate Sync
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(stringResource(R.string.sync_section_title), style = MaterialTheme.typography.titleMedium)
                state.cloudState.lastSyncSummary?.let { summary ->
                    Text(summary, style = MaterialTheme.typography.bodyMedium)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (state.cloudState.userUid == null) {
                        OutlinedButton(
                            onClick = { (context as? Activity)?.let(onGoogleSignIn) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("btn_google_signin"),
                        ) {
                            Text(stringResource(R.string.btn_google_signin))
                        }
                    } else {
                        OutlinedButton(
                            onClick = onSignOut,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                        ) {
                            Text(stringResource(R.string.btn_sign_out))
                        }
                    }
                    Button(
                        onClick = onSyncCloud,
                        enabled = !state.cloudState.isSyncing,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_cloud_sync"),
                    ) {
                        Text(stringResource(R.string.btn_cloud_sync))
                    }
                }
            }
        }

        // Settings & QA Controls
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        stringResource(R.string.setting_dynamic_color),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Switch(
                        checked = state.prefs.dynamicColorEnabled,
                        onCheckedChange = onDynamicColorChange,
                        modifier = Modifier.testTag("switch_dynamic_color"),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        stringResource(R.string.setting_pro_preview),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Switch(
                        checked = state.prefs.proPreviewEnabled,
                        onCheckedChange = onProPreviewChange,
                        modifier = Modifier.testTag("switch_pro_preview"),
                    )
                }
                OutlinedButton(
                    onClick = {
                        runCatching {
                            val url =
                                "https://maansinghsidhu.github.io/northfield-software-ltd/" +
                                    "privacy-policy.html#mortise-id"
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Text(stringResource(R.string.setting_privacy_policy))
                }
            }
        }
    }
}
