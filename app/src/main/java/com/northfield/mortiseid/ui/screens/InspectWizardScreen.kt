package com.northfield.mortiseid.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.mortiseid.R
import com.northfield.mortiseid.domain.model.ComparatorMode
import com.northfield.mortiseid.domain.model.DovetailType
import com.northfield.mortiseid.domain.model.HardwareScrewType
import com.northfield.mortiseid.domain.model.PullCasterMotif
import com.northfield.mortiseid.domain.model.SawMarkType
import com.northfield.mortiseid.domain.model.VeneerType
import com.northfield.mortiseid.domain.model.WoodSpeciesId
import com.northfield.mortiseid.domain.model.toComparatorMode
import com.northfield.mortiseid.ui.MortiseUiState
import com.northfield.mortiseid.ui.components.EraTimelineFlipCard
import com.northfield.mortiseid.ui.components.JoineryComparatorCanvas

@OptIn(ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
fun InspectWizardScreen(
    state: MortiseUiState,
    onSelectStep: (Int) -> Unit,
    onSelectDovetail: (DovetailType) -> Unit,
    onSelectSawMark: (SawMarkType) -> Unit,
    onSelectVeneer: (VeneerType) -> Unit,
    onSelectScrew: (HardwareScrewType) -> Unit,
    onSelectPullMotif: (PullCasterMotif) -> Unit,
    onSelectSpecies: (WoodSpeciesId) -> Unit,
    onCaliperChange: (Float) -> Unit,
    onKerfChange: (Float) -> Unit,
    onToggleFlip: () -> Unit,
    onSavePiece: (String, Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showSaveDialog by rememberSaveable { mutableStateOf(false) }
    var pieceTitle by rememberSaveable { mutableStateOf("") }
    var askPriceText by rememberSaveable { mutableStateOf("240") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            WizardStepChip(
                selected = state.wizardStep == 0,
                label = stringResource(R.string.wizard_step_joinery),
                tag = "step_1_joinery",
                onClick = { onSelectStep(0) },
            )
            WizardStepChip(
                selected = state.wizardStep == 1,
                label = stringResource(R.string.wizard_step_saw),
                tag = "step_2_saw",
                onClick = { onSelectStep(1) },
            )
            WizardStepChip(
                selected = state.wizardStep == 2,
                label = stringResource(R.string.wizard_step_hardware),
                tag = "step_3_hardware",
                onClick = { onSelectStep(2) },
            )
        }

        JoineryComparatorCanvas(
            mode = state.evidence.dovetail.toComparatorMode(),
            caliperRatio = state.evidence.caliperRatio,
            kerfMm = state.evidence.kerfMm,
            onModeSelected = { compMode ->
                val target = when (compMode) {
                    ComparatorMode.HAND_CUT -> DovetailType.HAND_CUT_IRREGULAR
                    ComparatorMode.KNAPP_SCALLOP -> DovetailType.KNAPP_SCALLOP
                    ComparatorMode.MACHINE_ROUTER -> DovetailType.MACHINE_HALF_BLIND
                }
                onSelectDovetail(target)
            },
            onCaliperChange = onCaliperChange,
            onKerfChange = onKerfChange,
        )

        when (state.wizardStep) {
            0 -> StepJoineryOptions(
                selectedDovetail = state.evidence.dovetail,
                selectedSpecies = state.evidence.species,
                onSelectDovetail = onSelectDovetail,
                onSelectSpecies = onSelectSpecies,
            )
            1 -> StepSawAndVeneerOptions(
                selectedSaw = state.evidence.sawMark,
                selectedVeneer = state.evidence.veneer,
                onSelectSaw = onSelectSawMark,
                onSelectVeneer = onSelectVeneer,
            )
            else -> StepHardwareOptions(
                selectedScrew = state.evidence.hardwareScrew,
                selectedPull = state.evidence.pullMotif,
                onSelectScrew = onSelectScrew,
                onSelectPull = onSelectPullMotif,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (state.wizardStep > 0) {
                OutlinedButton(
                    onClick = { onSelectStep(state.wizardStep - 1) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_wizard_prev"),
                ) {
                    Text(stringResource(R.string.wizard_prev))
                }
            }
            if (state.wizardStep < 2) {
                Button(
                    onClick = { onSelectStep(state.wizardStep + 1) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_wizard_next"),
                ) {
                    Text(stringResource(R.string.wizard_next))
                }
            }
        }

        EraTimelineFlipCard(
            verdict = state.verdict,
            isFlipped = state.isEraCardFlipped,
            onToggleFlip = onToggleFlip,
        )

        Button(
            onClick = { showSaveDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .testTag("btn_save_piece"),
        ) {
            Text(stringResource(R.string.wizard_save_piece))
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            modifier = Modifier.semantics { testTagsAsResourceId = true },
            title = { Text(stringResource(R.string.dialog_save_piece_title)) },
            text = {
                Column(
                    modifier = Modifier
                        .semantics { testTagsAsResourceId = true }
                        .testTag("dialog_save_piece"),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = pieceTitle,
                        onValueChange = { pieceTitle = it },
                        label = { Text(stringResource(R.string.input_piece_title_label)) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_piece_title"),
                    )
                    OutlinedTextField(
                        value = askPriceText,
                        onValueChange = { askPriceText = it },
                        label = { Text(stringResource(R.string.label_ask_price)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_ask_price"),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val ask = askPriceText.toDoubleOrNull() ?: 240.0
                        onSavePiece(pieceTitle, ask)
                        pieceTitle = ""
                        showSaveDialog = false
                    },
                    modifier = Modifier
                        .semantics { testTagsAsResourceId = true }
                        .heightIn(min = 48.dp)
                        .testTag("btn_confirm_save_piece"),
                ) {
                    Text(stringResource(R.string.btn_confirm))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showSaveDialog = false },
                    modifier = Modifier
                        .semantics { testTagsAsResourceId = true }
                        .heightIn(min = 48.dp),
                ) {
                    Text(stringResource(R.string.btn_cancel))
                }
            },
        )
    }
}

@Composable
private fun WizardStepChip(
    selected: Boolean,
    label: String,
    tag: String,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag(tag),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StepJoineryOptions(
    selectedDovetail: DovetailType,
    selectedSpecies: WoodSpeciesId,
    onSelectDovetail: (DovetailType) -> Unit,
    onSelectSpecies: (WoodSpeciesId) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(stringResource(R.string.section_dovetail_type), style = MaterialTheme.typography.titleMedium)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                DovetailType.entries.forEach { item ->
                    FilterChip(
                        selected = selectedDovetail == item,
                        onClick = { onSelectDovetail(item) },
                        label = { Text(stringResource(item.labelRes())) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("chip_dovetail_${item.name.lowercase()}"),
                    )
                }
            }
            Text(stringResource(R.string.section_wood_species), style = MaterialTheme.typography.titleMedium)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                WoodSpeciesId.entries.forEach { sp ->
                    FilterChip(
                        selected = selectedSpecies == sp,
                        onClick = { onSelectSpecies(sp) },
                        label = { Text(stringResource(sp.labelRes())) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("chip_wizard_species_${sp.name.lowercase()}"),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StepSawAndVeneerOptions(
    selectedSaw: SawMarkType,
    selectedVeneer: VeneerType,
    onSelectSaw: (SawMarkType) -> Unit,
    onSelectVeneer: (VeneerType) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(stringResource(R.string.section_saw_marks), style = MaterialTheme.typography.titleMedium)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SawMarkType.entries.forEach { saw ->
                    FilterChip(
                        selected = selectedSaw == saw,
                        onClick = { onSelectSaw(saw) },
                        label = { Text(stringResource(saw.labelRes())) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("chip_saw_${saw.name.lowercase()}"),
                    )
                }
            }
            Text(stringResource(R.string.section_veneer_type), style = MaterialTheme.typography.titleMedium)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                VeneerType.entries.forEach { v ->
                    FilterChip(
                        selected = selectedVeneer == v,
                        onClick = { onSelectVeneer(v) },
                        label = { Text(stringResource(v.labelRes())) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("chip_veneer_${v.name.lowercase()}"),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StepHardwareOptions(
    selectedScrew: HardwareScrewType,
    selectedPull: PullCasterMotif,
    onSelectScrew: (HardwareScrewType) -> Unit,
    onSelectPull: (PullCasterMotif) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(stringResource(R.string.section_screw_type), style = MaterialTheme.typography.titleMedium)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                HardwareScrewType.entries.forEach { screw ->
                    FilterChip(
                        selected = selectedScrew == screw,
                        onClick = { onSelectScrew(screw) },
                        label = { Text(stringResource(screw.labelRes())) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("chip_screw_${screw.name.lowercase()}"),
                    )
                }
            }
            Text(stringResource(R.string.section_pull_motif), style = MaterialTheme.typography.titleMedium)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                PullCasterMotif.entries.forEach { motif ->
                    FilterChip(
                        selected = selectedPull == motif,
                        onClick = { onSelectPull(motif) },
                        label = { Text(stringResource(motif.labelRes())) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("chip_pull_${motif.name.lowercase()}"),
                    )
                }
            }
        }
    }
}

private fun DovetailType.labelRes(): Int = when (this) {
    DovetailType.HAND_CUT_IRREGULAR -> R.string.dovetail_hand_irregular
    DovetailType.HAND_CUT_FINE -> R.string.dovetail_hand_fine
    DovetailType.KNAPP_SCALLOP -> R.string.dovetail_knapp
    DovetailType.MACHINE_HALF_BLIND -> R.string.dovetail_machine
    DovetailType.DOWEL_OR_RABBET -> R.string.dovetail_dowel
}

private fun SawMarkType.labelRes(): Int = when (this) {
    SawMarkType.PIT_HAND_RECIPROCATING -> R.string.saw_pit
    SawMarkType.EARLY_CIRCULAR_ARC -> R.string.saw_circular
    SawMarkType.BAND_STRAIGHT_FINE -> R.string.saw_band
    SawMarkType.PLANER_OR_PLYWOOD -> R.string.saw_planer
}

private fun VeneerType.labelRes(): Int = when (this) {
    VeneerType.SOLID_NO_VENEER -> R.string.veneer_solid
    VeneerType.SAWN_THICK_VENEER -> R.string.veneer_sawn
    VeneerType.ROTARY_THIN_VENEER -> R.string.veneer_rotary
    VeneerType.LAMINATE_PARTICLE -> R.string.veneer_laminate
}

private fun HardwareScrewType.labelRes(): Int = when (this) {
    HardwareScrewType.HAND_FILED_OFF_CENTER_SLOT -> R.string.screw_hand_filed
    HardwareScrewType.GIMLET_POINT_UNIFORM_SLOT -> R.string.screw_gimlet
    HardwareScrewType.EARLY_PHILLIPS_OR_POZIDRIV -> R.string.screw_phillips
    HardwareScrewType.MODERN_STAPLES_CAM -> R.string.screw_modern
}

private fun PullCasterMotif.labelRes(): Int = when (this) {
    PullCasterMotif.HAND_CAST_BAIL_BRASS -> R.string.pull_bail_brass
    PullCasterMotif.LIGNUM_VITAE_OR_BRASS_CASTER -> R.string.pull_lignum_caster
    PullCasterMotif.PRESSED_BRASS_EASTLAKE -> R.string.pull_eastlake
    PullCasterMotif.SCULPTED_TEAK_OR_BAKELITE -> R.string.pull_danish
    PullCasterMotif.MODERN_BRUSHED_ZINC -> R.string.pull_modern
}

fun WoodSpeciesId.labelRes(): Int = when (this) {
    WoodSpeciesId.WALNUT -> R.string.species_walnut
    WoodSpeciesId.TEAK -> R.string.species_teak
    WoodSpeciesId.TIGER_OAK -> R.string.species_tiger_oak
    WoodSpeciesId.MAHOGANY -> R.string.species_mahogany
    WoodSpeciesId.CHERRY -> R.string.species_cherry
}
