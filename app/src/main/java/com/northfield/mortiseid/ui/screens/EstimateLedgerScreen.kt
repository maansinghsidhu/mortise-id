package com.northfield.mortiseid.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.mortiseid.R
import com.northfield.mortiseid.data.local.FurniturePieceEntity
import com.northfield.mortiseid.domain.model.ConditionGrade
import com.northfield.mortiseid.domain.model.FinishGoal
import com.northfield.mortiseid.ui.MortiseUiState

@OptIn(ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
fun EstimateLedgerScreen(
    state: MortiseUiState,
    onAskPriceChange: (Double) -> Unit,
    onAreaChange: (Double) -> Unit,
    onMissingPullsChange: (Int) -> Unit,
    onConditionChange: (ConditionGrade) -> Unit,
    onFinishGoalChange: (FinishGoal) -> Unit,
    onSaveEstimateToLedger: (Double) -> Unit,
    onSelectWalkthrough: (String) -> Unit,
    onOpenNewWalkthrough: () -> Unit,
    onCreateWalkthrough: (String, String) -> Unit,
    onDismissNewWalkthrough: () -> Unit,
    onAttachPhoto: (FurniturePieceEntity, Uri) -> Unit,
    onDeletePiece: (String) -> Unit,
    onExportCsv: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var askText by rememberSaveable { mutableStateOf(state.restorationInputs.askPriceUsd.toInt().toString()) }
    var piecePendingPhotoId by rememberSaveable { mutableStateOf<String?>(null) }
    var piecePendingDeleteId by rememberSaveable { mutableStateOf<String?>(null) }
    var newWtName by rememberSaveable { mutableStateOf("") }
    var newWtLocation by rememberSaveable { mutableStateOf("") }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        val target = piecePendingPhotoId?.let { id -> state.pieces.firstOrNull { it.id == id } }
        if (uri != null && target != null) {
            onAttachPhoto(target, uri)
        }
        piecePendingPhotoId = null
    }

    val activeWalkthroughName = state.walkthroughs.firstOrNull {
        it.id == state.prefs.activeWalkthroughId
    }?.name ?: "Weekend Estate Walkthrough"

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = stringResource(R.string.estimate_title),
            style = MaterialTheme.typography.headlineSmall,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.walkthrough_active_label, activeWalkthroughName),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.weight(1f),
            )
            OutlinedButton(
                onClick = onOpenNewWalkthrough,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_new_walkthrough"),
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null)
                Text(stringResource(R.string.btn_new_walkthrough))
            }
        }

        if (state.walkthroughs.size > 1) {
            WalkthroughFilterRow(
                walkthroughs = state.walkthroughs,
                activeId = state.prefs.activeWalkthroughId,
                onSelectWalkthrough = onSelectWalkthrough,
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            shape = MaterialTheme.shapes.large,
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = askText,
                    onValueChange = { raw ->
                        askText = raw
                        onAskPriceChange(raw.toDoubleOrNull() ?: 0.0)
                    },
                    label = { Text(stringResource(R.string.label_ask_price)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_calc_ask_price"),
                )

                Text(
                    text = stringResource(R.string.label_surface_area, state.restorationInputs.pieceSurfaceSqM),
                    style = MaterialTheme.typography.labelMedium.merge(TextStyle(fontFeatureSettings = "tnum")),
                )
                Slider(
                    value = state.restorationInputs.pieceSurfaceSqM.toFloat(),
                    onValueChange = { onAreaChange(it.toDouble()) },
                    valueRange = 0.6f..6.5f,
                    modifier = Modifier.testTag("slider_surface_area"),
                )

                Text(
                    text = stringResource(R.string.label_missing_pulls, state.restorationInputs.missingPullsCount),
                    style = MaterialTheme.typography.labelMedium.merge(TextStyle(fontFeatureSettings = "tnum")),
                )
                Slider(
                    value = state.restorationInputs.missingPullsCount.toFloat(),
                    onValueChange = { onMissingPullsChange(it.toInt()) },
                    valueRange = 0f..12f,
                    modifier = Modifier.testTag("slider_missing_pulls"),
                )

                Text(stringResource(R.string.label_condition_grade), style = MaterialTheme.typography.titleMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ConditionGrade.entries.forEach { grade ->
                        FilterChip(
                            selected = state.restorationInputs.conditionGrade == grade,
                            onClick = { onConditionChange(grade) },
                            label = { Text(stringResource(grade.labelRes())) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("chip_cond_${grade.name.lowercase()}"),
                        )
                    }
                }

                Text(stringResource(R.string.label_finish_goal), style = MaterialTheme.typography.titleMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FinishGoal.entries.forEach { goal ->
                        FilterChip(
                            selected = state.restorationInputs.finishGoal == goal,
                            onClick = { onFinishGoalChange(goal) },
                            label = { Text(stringResource(goal.labelRes())) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("chip_goal_${goal.name.lowercase()}"),
                        )
                    }
                }

                val est = state.restorationEstimate
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MetricBadge(
                        label = stringResource(R.string.metric_stripper),
                        value = "${est.stripperLiters} L",
                        modifier = Modifier.weight(1f),
                    )
                    MetricBadge(
                        label = stringResource(R.string.metric_shellac),
                        value = "${est.shellacGrams.toInt()} g",
                        modifier = Modifier.weight(1f),
                    )
                    MetricBadge(
                        label = stringResource(R.string.metric_veneer_patch),
                        value = "${est.veneerPatchSqCm} cm²",
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MetricBadge(
                        label = stringResource(R.string.metric_max_bid),
                        value = "$${est.recommendedMaxBidUsd.toInt()}",
                        modifier = Modifier.weight(1f),
                    )
                    MetricBadge(
                        label = stringResource(R.string.metric_est_retail),
                        value = "$${est.estimatedRetailUsd.toInt()}",
                        modifier = Modifier.weight(1f),
                    )
                    MetricBadge(
                        label = stringResource(R.string.metric_net_profit),
                        value = "$${est.projectedNetProfitUsd.toInt()}",
                        modifier = Modifier.weight(1f),
                    )
                }
                Text(
                    text = stringResource(R.string.metric_roi, est.roiPercent),
                    style = MaterialTheme.typography.titleMedium.merge(TextStyle(fontFeatureSettings = "tnum")),
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.testTag("txt_calc_roi"),
                )

                Button(
                    onClick = { onSaveEstimateToLedger(askText.toDoubleOrNull() ?: 240.0) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_add_estimate_ledger"),
                ) {
                    Text(stringResource(R.string.btn_add_estimate_ledger))
                }
            }
        }

        PieceLedgerSection(
            pieces = state.pieces,
            onExportCsv = onExportCsv,
            onPickPhotoForPiece = { piece ->
                piecePendingPhotoId = piece.id
                photoPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                )
            },
            onRequestDeletePiece = { piece -> piecePendingDeleteId = piece.id },
        )
    }

    if (state.showNewWalkthroughDialog) {
        NewWalkthroughDialog(
            name = newWtName,
            location = newWtLocation,
            onNameChange = { newWtName = it },
            onLocationChange = { newWtLocation = it },
            onConfirm = {
                onCreateWalkthrough(newWtName, newWtLocation)
                newWtName = ""
                newWtLocation = ""
            },
            onDismiss = onDismissNewWalkthrough,
        )
    }

    val toDelete = piecePendingDeleteId?.let { id -> state.pieces.firstOrNull { it.id == id } }
    if (toDelete != null) {
        DeletePieceDialog(
            piece = toDelete,
            onConfirm = {
                onDeletePiece(toDelete.id)
                piecePendingDeleteId = null
            },
            onDismiss = { piecePendingDeleteId = null },
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun PieceLedgerSection(
    pieces: List<FurniturePieceEntity>,
    onExportCsv: () -> Unit,
    onPickPhotoForPiece: (FurniturePieceEntity) -> Unit,
    onRequestDeletePiece: (FurniturePieceEntity) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(R.string.ledger_title), style = MaterialTheme.typography.titleLarge)
        if (pieces.isNotEmpty()) {
            OutlinedButton(
                onClick = onExportCsv,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_export_csv"),
            ) {
                Icon(Icons.Outlined.Share, contentDescription = null)
                Text(stringResource(R.string.btn_export_csv))
            }
        }
    }

    if (pieces.isEmpty()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("card_ledger_empty"),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(stringResource(R.string.ledger_empty_title), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.ledger_empty_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    } else {
        pieces.forEach { piece ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("card_piece_${piece.id}"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(piece.title, style = MaterialTheme.typography.titleMedium)
                        val retailInt = piece.estimatedRetailUsd.toInt()
                        val pieceSubtitle =
                            "${piece.eraStartYear}-${piece.eraEndYear} · " +
                                "${piece.confidencePercent}% · $$retailInt"
                        Text(
                            text = pieceSubtitle,
                            style = MaterialTheme.typography.bodyMedium.merge(
                                TextStyle(fontFeatureSettings = "tnum"),
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(
                        onClick = { onPickPhotoForPiece(piece) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Icon(
                            Icons.Outlined.PhotoLibrary,
                            contentDescription = stringResource(R.string.btn_attach_photo),
                        )
                    }
                    IconButton(
                        onClick = { onRequestDeletePiece(piece) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Icon(
                            Icons.Outlined.DeleteOutline,
                            contentDescription = stringResource(R.string.btn_delete_piece),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun NewWalkthroughDialog(
    name: String,
    location: String,
    onNameChange: (String) -> Unit,
    onLocationChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.dialog_walkthrough_title)) },
        text = {
            Column(
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .testTag("dialog_new_walkthrough"),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = onNameChange,
                    label = { Text(stringResource(R.string.input_walkthrough_name_label)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_walkthrough_name"),
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = onLocationChange,
                    label = { Text(stringResource(R.string.input_walkthrough_location_label)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_walkthrough_location"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .heightIn(min = 48.dp)
                    .testTag("btn_confirm_walkthrough"),
            ) {
                Text(stringResource(R.string.btn_confirm))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.btn_cancel))
            }
        },
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun DeletePieceDialog(
    piece: FurniturePieceEntity,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.dialog_delete_title)) },
        text = {
            Column(modifier = Modifier.semantics { testTagsAsResourceId = true }) {
                Text(stringResource(R.string.dialog_delete_body, piece.title))
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.btn_delete_confirm))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.btn_cancel))
            }
        },
    )
}

@Composable
private fun MetricBadge(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.merge(TextStyle(fontFeatureSettings = "tnum")),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WalkthroughFilterRow(
    walkthroughs: List<com.northfield.mortiseid.data.local.EstateWalkthroughEntity>,
    activeId: String,
    onSelectWalkthrough: (String) -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        walkthroughs.forEach { wt ->
            FilterChip(
                selected = wt.id == activeId,
                onClick = { onSelectWalkthrough(wt.id) },
                label = { Text(wt.name) },
                modifier = Modifier.heightIn(min = 48.dp),
            )
        }
    }
}

private fun ConditionGrade.labelRes(): Int = when (this) {
    ConditionGrade.MUSEUM_INTACT -> R.string.cond_museum
    ConditionGrade.LIGHT_ALLIGATORING -> R.string.cond_light
    ConditionGrade.VENEER_LOSS_WOBBLE -> R.string.cond_veneer
    ConditionGrade.HEAVY_STRIP_REPAIR -> R.string.cond_heavy
}

private fun FinishGoal.labelRes(): Int = when (this) {
    FinishGoal.CONSERVE_SHELLAC_WAX -> R.string.goal_conserve
    FinishGoal.FRENCH_POLISH -> R.string.goal_french
    FinishGoal.DANISH_OIL -> R.string.goal_danish
    FinishGoal.FULL_STRIP_LACQUER -> R.string.goal_strip
}
