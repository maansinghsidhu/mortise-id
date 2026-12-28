package com.northfield.mortiseid.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.northfield.mortiseid.R
import com.northfield.mortiseid.domain.engine.WoodTaxonomyCatalog
import com.northfield.mortiseid.domain.model.WoodSpeciesId
import com.northfield.mortiseid.ui.MortiseUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpeciesDeckScreen(
    state: MortiseUiState,
    onSelectSpecies: (WoodSpeciesId) -> Unit,
    onPatinaYearsChange: (Int) -> Unit,
    onApplyToInspector: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val profile = WoodTaxonomyCatalog.byId(state.selectedDeckSpecies)
    val agingFactor = (state.simulatedPatinaYears / 150f).coerceIn(0f, 1f)
    val baseColor = Color(profile.primaryColorHex)
    val grainColor = Color(profile.grainColorHex)
    val agedColor = lerp(baseColor, grainColor, agingFactor * 0.55f)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = stringResource(R.string.species_deck_title),
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = stringResource(R.string.species_deck_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            WoodSpeciesId.entries.forEach { sp ->
                FilterChip(
                    selected = state.selectedDeckSpecies == sp,
                    onClick = { onSelectSpecies(sp) },
                    label = { Text(stringResource(sp.labelRes())) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("chip_deck_${sp.name.lowercase()}"),
                )
            }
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
                Text(
                    text = "${profile.commonName} (${profile.botanicalName})",
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = profile.peakEraSpan,
                    style = MaterialTheme.typography.labelLarge.merge(
                        TextStyle(fontFeatureSettings = "tnum"),
                    ),
                    color = MaterialTheme.colorScheme.primary,
                )

                // Simulated hardwood grain + medullary ray swatch
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .testTag("canvas_wood_patina"),
                ) {
                    drawRect(color = agedColor)
                    for (i in 1..14) {
                        val y = (size.height / 15f) * i
                        val wobble = if (i % 2 == 0) 6f else -6f
                        drawLine(
                            color = grainColor.copy(alpha = 0.55f),
                            start = Offset(0f, y),
                            end = Offset(size.width, y + wobble),
                            strokeWidth = if (profile.id == WoodSpeciesId.TIGER_OAK && i % 3 == 0) 5f else 2.2f,
                        )
                    }
                    if (profile.id == WoodSpeciesId.TIGER_OAK) {
                        for (x in 1..8) {
                            val px = (size.width / 9f) * x
                            drawLine(
                                color = Color(0xFFD6B27E).copy(alpha = 0.42f),
                                start = Offset(px, 12f),
                                end = Offset(px + 28f, size.height - 12f),
                                strokeWidth = 9f,
                            )
                        }
                    }
                }

                Text(
                    text = stringResource(R.string.species_aging_slider, state.simulatedPatinaYears),
                    style = MaterialTheme.typography.labelMedium.merge(
                        TextStyle(fontFeatureSettings = "tnum"),
                    ),
                )
                Slider(
                    value = state.simulatedPatinaYears.toFloat(),
                    onValueChange = { onPatinaYearsChange(it.toInt()) },
                    valueRange = 0f..150f,
                    modifier = Modifier.testTag("slider_patina_years"),
                )
            }
        }

        SpeciesFactCard(
            title = stringResource(R.string.species_pores_label),
            body = profile.poreSignature,
        )
        SpeciesFactCard(
            title = stringResource(R.string.species_rays_label),
            body = profile.rayPattern,
        )
        SpeciesFactCard(
            title = stringResource(R.string.species_patina_label),
            body = "${profile.patinaOxidation} ${profile.uvAmmoniaTell}",
        )
        SpeciesFactCard(
            title = stringResource(R.string.species_watchout_label),
            body = profile.fakeWatchouts,
        )

        Button(
            onClick = onApplyToInspector,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .testTag("btn_apply_species"),
        ) {
            Text(stringResource(R.string.species_apply_btn))
        }
    }
}

@Composable
private fun SpeciesFactCard(
    title: String,
    body: String,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(text = body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
