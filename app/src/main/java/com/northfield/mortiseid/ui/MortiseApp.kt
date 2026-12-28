package com.northfield.mortiseid.ui

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Carpenter
import androidx.compose.material.icons.outlined.Forest
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.northfield.mortiseid.R
import com.northfield.mortiseid.ui.screens.EstimateLedgerScreen
import com.northfield.mortiseid.ui.screens.InspectWizardScreen
import com.northfield.mortiseid.ui.screens.PaywallSheet
import com.northfield.mortiseid.ui.screens.SpeciesDeckScreen
import com.northfield.mortiseid.ui.screens.StudioScreen
import com.northfield.mortiseid.ui.theme.MortiseTheme

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun MortiseApp(
    viewModel: MortiseViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val sharedPhotoUri by viewModel.sharedPhotoUri.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.onResumeLifecycle()
    }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    MortiseTheme(dynamicColor = state.prefs.dynamicColorEnabled) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .semantics { testTagsAsResourceId = true },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                MortiseTopBar(
                    isProActive = state.isProActive,
                    onProClick = { viewModel.setShowPaywall(true) },
                )
            },
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        selected = state.activeTab == MortiseTab.INSPECT,
                        onClick = { viewModel.selectTab(MortiseTab.INSPECT) },
                        icon = { Icon(Icons.Outlined.Carpenter, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_inspect)) },
                        modifier = Modifier.testTag("nav_inspect"),
                    )
                    NavigationBarItem(
                        selected = state.activeTab == MortiseTab.SPECIES,
                        onClick = { viewModel.selectTab(MortiseTab.SPECIES) },
                        icon = { Icon(Icons.Outlined.Forest, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_species)) },
                        modifier = Modifier.testTag("nav_species"),
                    )
                    NavigationBarItem(
                        selected = state.activeTab == MortiseTab.ESTIMATE,
                        onClick = { viewModel.selectTab(MortiseTab.ESTIMATE) },
                        icon = { Icon(Icons.Outlined.Calculate, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_estimate)) },
                        modifier = Modifier.testTag("nav_estimate"),
                    )
                    NavigationBarItem(
                        selected = state.activeTab == MortiseTab.STUDIO,
                        onClick = { viewModel.selectTab(MortiseTab.STUDIO) },
                        icon = { Icon(Icons.Outlined.AutoAwesome, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_studio)) },
                        modifier = Modifier.testTag("nav_studio"),
                    )
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                when (state.activeTab) {
                    MortiseTab.INSPECT -> InspectWizardScreen(
                        state = state,
                        onSelectStep = viewModel::setWizardStep,
                        onSelectDovetail = viewModel::updateDovetail,
                        onSelectSawMark = viewModel::updateSawMark,
                        onSelectVeneer = viewModel::updateVeneer,
                        onSelectScrew = viewModel::updateHardwareScrew,
                        onSelectPullMotif = viewModel::updatePullMotif,
                        onSelectSpecies = viewModel::updateSpecies,
                        onCaliperChange = viewModel::updateCaliperRatio,
                        onKerfChange = viewModel::updateKerfMm,
                        onToggleFlip = viewModel::toggleEraCardFlip,
                        onSavePiece = { title, ask -> viewModel.savePieceToLedger(title, ask) },
                    )
                    MortiseTab.SPECIES -> SpeciesDeckScreen(
                        state = state,
                        onSelectSpecies = viewModel::selectDeckSpecies,
                        onPatinaYearsChange = viewModel::setPatinaYears,
                        onApplyToInspector = viewModel::applyDeckSpeciesToInspector,
                    )
                    MortiseTab.ESTIMATE -> EstimateLedgerScreen(
                        state = state,
                        onAskPriceChange = { ask ->
                            viewModel.updateRestorationInputs { it.copy(askPriceUsd = ask) }
                        },
                        onAreaChange = { area ->
                            viewModel.updateRestorationInputs { it.copy(pieceSurfaceSqM = area) }
                        },
                        onMissingPullsChange = { pulls ->
                            viewModel.updateRestorationInputs { it.copy(missingPullsCount = pulls) }
                        },
                        onConditionChange = viewModel::setConditionGrade,
                        onFinishGoalChange = viewModel::setFinishGoal,
                        onSaveEstimateToLedger = { ask ->
                            viewModel.savePieceToLedger(title = "", askPriceUsd = ask)
                        },
                        onSelectWalkthrough = viewModel::selectActiveWalkthrough,
                        onOpenNewWalkthrough = { viewModel.setShowNewWalkthroughDialog(true) },
                        onCreateWalkthrough = viewModel::createWalkthrough,
                        onDismissNewWalkthrough = { viewModel.setShowNewWalkthroughDialog(false) },
                        onAttachPhoto = viewModel::attachPhotoToPiece,
                        onDeletePiece = viewModel::deletePiece,
                        onExportCsv = { viewModel.exportLedgerCsv(context) },
                    )
                    MortiseTab.STUDIO -> StudioScreen(
                        state = state,
                        selectedPhotoUri = sharedPhotoUri,
                        onPickPhoto = { uri: Uri? -> viewModel.setMacroPhotoUri(uri) },
                        onRunAiInspect = viewModel::runAiMacroInspection,
                        onGenerateHangTag = { viewModel.generateAndShareHangTag(context, openShareSheet = false) },
                        onShareHangTagPdf = { viewModel.generateAndShareHangTag(context, openShareSheet = true) },
                        onOpenPaywall = { viewModel.setShowPaywall(true) },
                        onGoogleSignIn = viewModel::signInWithGoogle,
                        onSyncCloud = viewModel::syncToCloud,
                        onSignOut = viewModel::signOutCloud,
                        onDynamicColorChange = viewModel::setDynamicColor,
                        onProPreviewChange = viewModel::setProPreview,
                    )
                }
            }
        }

        if (state.showPaywall) {
            PaywallSheet(
                state = state,
                onDismiss = { viewModel.setShowPaywall(false) },
                onPurchasePlan = viewModel::launchBillingPurchase,
                onRestorePurchases = viewModel::restorePurchases,
                onEnableProPreview = {
                    viewModel.setProPreview(true)
                    viewModel.setShowPaywall(false)
                },
            )
        }
    }
}

@Composable
private fun MortiseTopBar(
    isProActive: Boolean,
    onProClick: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = stringResource(R.string.app_subtitle),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Surface(
                onClick = onProClick,
                color = if (isProActive) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                },
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.testTag("badge_top_tier"),
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (isProActive) {
                            stringResource(R.string.tier_pro_badge)
                        } else {
                            stringResource(R.string.tier_free_badge)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isProActive) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        },
                    )
                }
            }
        }
    }
}
