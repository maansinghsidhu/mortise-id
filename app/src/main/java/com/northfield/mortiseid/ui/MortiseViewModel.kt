package com.northfield.mortiseid.ui

import android.app.Activity
import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.northfield.mortiseid.MainActivity
import com.northfield.mortiseid.R
import com.northfield.mortiseid.data.ai.AiMacroInspectionResult
import com.northfield.mortiseid.data.ai.JoineryAiRepository
import com.northfield.mortiseid.data.billing.BillingRepository
import com.northfield.mortiseid.data.billing.BillingState
import com.northfield.mortiseid.data.billing.ProPlanOption
import com.northfield.mortiseid.data.local.AiInspectionLogEntity
import com.northfield.mortiseid.data.local.EstateWalkthroughEntity
import com.northfield.mortiseid.data.local.FurniturePieceEntity
import com.northfield.mortiseid.data.local.MortiseDatabase
import com.northfield.mortiseid.data.preferences.UserPreferences
import com.northfield.mortiseid.data.preferences.UserPreferencesRepository
import com.northfield.mortiseid.data.sync.CloudAccountState
import com.northfield.mortiseid.data.sync.CloudSyncRepository
import com.northfield.mortiseid.domain.engine.FurnitureDatingEngine
import com.northfield.mortiseid.domain.engine.RestorationEstimator
import com.northfield.mortiseid.domain.engine.WoodTaxonomyCatalog
import com.northfield.mortiseid.domain.export.CsvSanitizer
import com.northfield.mortiseid.domain.export.LedgerExportRow
import com.northfield.mortiseid.domain.model.ConditionGrade
import com.northfield.mortiseid.domain.model.DovetailType
import com.northfield.mortiseid.domain.model.EraDatingVerdict
import com.northfield.mortiseid.domain.model.FinishGoal
import com.northfield.mortiseid.domain.model.HardwareScrewType
import com.northfield.mortiseid.domain.model.InspectionEvidence
import com.northfield.mortiseid.domain.model.PullCasterMotif
import com.northfield.mortiseid.domain.model.RestorationEstimate
import com.northfield.mortiseid.domain.model.RestorationInputs
import com.northfield.mortiseid.domain.model.SawMarkType
import com.northfield.mortiseid.domain.model.VeneerType
import com.northfield.mortiseid.domain.model.WoodSpeciesId
import com.northfield.mortiseid.domain.pdf.HangTagGenerator
import com.northfield.mortiseid.domain.pdf.HangTagSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID

enum class MortiseTab {
    INSPECT,
    SPECIES,
    ESTIMATE,
    STUDIO,
}

data class MortiseUiState(
    val activeTab: MortiseTab = MortiseTab.INSPECT,
    val wizardStep: Int = 0,
    val evidence: InspectionEvidence = InspectionEvidence(),
    val verdict: EraDatingVerdict = FurnitureDatingEngine.evaluate(InspectionEvidence()),
    val isEraCardFlipped: Boolean = false,
    val selectedDeckSpecies: WoodSpeciesId = WoodSpeciesId.WALNUT,
    val simulatedPatinaYears: Int = 65,
    val restorationInputs: RestorationInputs = RestorationInputs(),
    val restorationEstimate: RestorationEstimate = RestorationEstimator.calculate(
        RestorationInputs(),
        FurnitureDatingEngine.evaluate(InspectionEvidence()),
    ),
    val walkthroughs: List<EstateWalkthroughEntity> = emptyList(),
    val pieces: List<FurniturePieceEntity> = emptyList(),
    val aiLogs: List<AiInspectionLogEntity> = emptyList(),
    val prefs: UserPreferences = UserPreferences(),
    val billingState: BillingState = BillingState(),
    val cloudState: CloudAccountState = CloudAccountState(),
    val latestAiResult: AiMacroInspectionResult? = null,
    val isAiRunning: Boolean = false,
    val latestHangTagSummary: String? = null,
    val showPaywall: Boolean = false,
    val showNewWalkthroughDialog: Boolean = false,
    val snackbarMessage: String? = null,
) {
    val isProActive: Boolean
        get() = billingState.hasPlayProEntitlement || prefs.proPreviewEnabled
}

class MortiseViewModel @JvmOverloads constructor(
    application: Application,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
) : AndroidViewModel(application) {
    private val database = MortiseDatabase.getInstance(application)
    private val prefsRepo = UserPreferencesRepository(application)
    private val billingRepo = BillingRepository(application)
    private val aiRepo = JoineryAiRepository(application)
    private val cloudRepo = CloudSyncRepository(application)

    private val activeTabFlow = MutableStateFlow(
        MortiseTab.entries.getOrElse(savedStateHandle.get<Int>(KEY_TAB) ?: 0) { MortiseTab.INSPECT },
    )
    private val wizardStepFlow = MutableStateFlow(savedStateHandle.get<Int>(KEY_STEP) ?: 0)
    private val evidenceFlow = MutableStateFlow(
        savedStateHandle.get<String>(KEY_EVIDENCE)?.let { raw ->
            runCatching { Json.decodeFromString<InspectionEvidence>(raw) }.getOrNull()
        } ?: InspectionEvidence(),
    )
    private val flippedFlow = MutableStateFlow(savedStateHandle.get<Boolean>(KEY_FLIPPED) ?: false)
    private val deckSpeciesFlow = MutableStateFlow(
        WoodSpeciesId.entries.getOrElse(savedStateHandle.get<Int>(KEY_DECK_SPECIES) ?: 0) {
            WoodSpeciesId.WALNUT
        },
    )
    private val patinaYearsFlow = MutableStateFlow(savedStateHandle.get<Int>(KEY_PATINA_YEARS) ?: 65)
    private val restoInputsFlow = MutableStateFlow(
        savedStateHandle.get<String>(KEY_RESTO)?.let { raw ->
            runCatching { Json.decodeFromString<RestorationInputs>(raw) }.getOrNull()
        } ?: RestorationInputs(),
    )
    private val aiResultFlow = MutableStateFlow<AiMacroInspectionResult?>(null)
    private val aiRunningFlow = MutableStateFlow(false)
    private val hangTagFlow = MutableStateFlow<String?>(null)
    private val paywallFlow = MutableStateFlow(savedStateHandle.get<Boolean>(KEY_PAYWALL) ?: false)
    private val newWalkthroughDialogFlow = MutableStateFlow(
        savedStateHandle.get<Boolean>(KEY_WT_DIALOG) ?: false,
    )
    private val snackbarFlow = MutableStateFlow<String?>(null)

    private val wizardGroupFlow = combine(
        activeTabFlow,
        wizardStepFlow,
        evidenceFlow,
        flippedFlow,
    ) { tab, step, evidence, flipped ->
        WizardSlice(tab, step, evidence, flipped)
    }

    private val deckRestoGroupFlow = combine(
        deckSpeciesFlow,
        patinaYearsFlow,
        restoInputsFlow,
        aiResultFlow,
        aiRunningFlow,
    ) { species, patina, resto, aiRes, aiRunning ->
        DeckRestoSlice(species, patina, resto, aiRes, aiRunning)
    }

    private val modalGroupFlow = combine(
        hangTagFlow,
        paywallFlow,
        newWalkthroughDialogFlow,
        snackbarFlow,
    ) { hangTag, paywall, walkthroughDialog, snackbar ->
        ModalSlice(hangTag, paywall, walkthroughDialog, snackbar)
    }

    private val dataGroupFlow = combine(
        database.walkthroughDao().observeAll(),
        database.pieceDao().observeAll(),
        database.aiLogDao().observeRecent(),
        prefsRepo.preferencesFlow,
    ) { walkthroughs, pieces, aiLogs, prefs ->
        DataSlice(walkthroughs, pieces, aiLogs, prefs)
    }

    val uiState: StateFlow<MortiseUiState> = combine(
        wizardGroupFlow,
        deckRestoGroupFlow,
        modalGroupFlow,
        dataGroupFlow,
        billingRepo.state,
        cloudRepo.state,
    ) { args ->
        val wiz = args[0] as WizardSlice
        val deck = args[1] as DeckRestoSlice
        val modal = args[2] as ModalSlice
        val data = args[3] as DataSlice
        val billing = args[4] as BillingState
        val cloud = args[5] as CloudAccountState
        val verdict = FurnitureDatingEngine.evaluate(wiz.evidence)
        val estimate = RestorationEstimator.calculate(deck.resto, verdict)
        MortiseUiState(
            activeTab = wiz.tab,
            wizardStep = wiz.step,
            evidence = wiz.evidence,
            verdict = verdict,
            isEraCardFlipped = wiz.flipped,
            selectedDeckSpecies = deck.species,
            simulatedPatinaYears = deck.patinaYears,
            restorationInputs = deck.resto,
            restorationEstimate = estimate,
            walkthroughs = data.walkthroughs,
            pieces = data.pieces,
            aiLogs = data.aiLogs,
            prefs = data.prefs,
            billingState = billing,
            cloudState = cloud,
            latestAiResult = deck.aiResult,
            isAiRunning = deck.aiRunning,
            latestHangTagSummary = modal.hangTag,
            showPaywall = modal.showPaywall,
            showNewWalkthroughDialog = modal.showWalkthroughDialog,
            snackbarMessage = modal.snackbar,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MortiseUiState(),
    )

    private val _sharedPhotoUri = MutableStateFlow(
        savedStateHandle.get<String>(KEY_PHOTO_URI)?.let { Uri.parse(it) },
    )
    val sharedPhotoUri: StateFlow<Uri?> = _sharedPhotoUri.asStateFlow()

    init {
        billingRepo.connectAndRefresh()
        viewModelScope.launch(Dispatchers.IO) {
            ensureDefaultWalkthrough()
        }
    }

    private suspend fun ensureDefaultWalkthrough() {
        val existing = database.walkthroughDao().getAllOnce()
        if (existing.isEmpty()) {
            database.walkthroughDao().upsert(
                EstateWalkthroughEntity(
                    id = UserPreferences.DEFAULT_WALKTHROUGH_ID,
                    name = "Weekend Estate Walkthrough",
                    locationLabel = "Main Barn & Showroom",
                    createdAtEpochMs = System.currentTimeMillis(),
                ),
            )
        }
    }

    fun onResumeLifecycle() {
        billingRepo.onResumeRefresh()
        cloudRepo.refreshAuthSnapshot()
    }

    fun selectTab(tab: MortiseTab) {
        activeTabFlow.value = tab
        savedStateHandle[KEY_TAB] = tab.ordinal
    }

    fun setWizardStep(step: Int) {
        val bounded = step.coerceIn(0, 2)
        wizardStepFlow.value = bounded
        savedStateHandle[KEY_STEP] = bounded
    }

    fun updateDovetail(dovetail: DovetailType) {
        val next = evidenceFlow.value.copy(dovetail = dovetail)
        evidenceFlow.value = next
        savedStateHandle[KEY_EVIDENCE] = Json.encodeToString(next)
    }

    fun updateSawMark(sawMark: SawMarkType) {
        val next = evidenceFlow.value.copy(sawMark = sawMark)
        evidenceFlow.value = next
        savedStateHandle[KEY_EVIDENCE] = Json.encodeToString(next)
    }

    fun updateVeneer(veneer: VeneerType) {
        val next = evidenceFlow.value.copy(veneer = veneer)
        evidenceFlow.value = next
        savedStateHandle[KEY_EVIDENCE] = Json.encodeToString(next)
    }

    fun updateHardwareScrew(screw: HardwareScrewType) {
        val next = evidenceFlow.value.copy(hardwareScrew = screw)
        evidenceFlow.value = next
        savedStateHandle[KEY_EVIDENCE] = Json.encodeToString(next)
    }

    fun updatePullMotif(motif: PullCasterMotif) {
        val next = evidenceFlow.value.copy(pullMotif = motif)
        evidenceFlow.value = next
        savedStateHandle[KEY_EVIDENCE] = Json.encodeToString(next)
    }

    fun updateSpecies(species: WoodSpeciesId) {
        val next = evidenceFlow.value.copy(species = species)
        evidenceFlow.value = next
        savedStateHandle[KEY_EVIDENCE] = Json.encodeToString(next)
        selectDeckSpecies(species)
    }

    fun updateCaliperRatio(ratio: Float) {
        val next = evidenceFlow.value.copy(caliperRatio = ratio.coerceIn(4.0f, 9.0f))
        evidenceFlow.value = next
        savedStateHandle[KEY_EVIDENCE] = Json.encodeToString(next)
    }

    fun updateKerfMm(kerf: Float) {
        val next = evidenceFlow.value.copy(kerfMm = kerf.coerceIn(0.4f, 2.4f))
        evidenceFlow.value = next
        savedStateHandle[KEY_EVIDENCE] = Json.encodeToString(next)
    }

    fun toggleEraCardFlip() {
        val next = !flippedFlow.value
        flippedFlow.value = next
        savedStateHandle[KEY_FLIPPED] = next
    }

    fun selectDeckSpecies(species: WoodSpeciesId) {
        deckSpeciesFlow.value = species
        savedStateHandle[KEY_DECK_SPECIES] = species.ordinal
    }

    fun setPatinaYears(years: Int) {
        val bounded = years.coerceIn(0, 150)
        patinaYearsFlow.value = bounded
        savedStateHandle[KEY_PATINA_YEARS] = bounded
    }

    fun applyDeckSpeciesToInspector() {
        val chosen = deckSpeciesFlow.value
        val next = evidenceFlow.value.copy(species = chosen)
        evidenceFlow.value = next
        savedStateHandle[KEY_EVIDENCE] = Json.encodeToString(next)
        selectTab(MortiseTab.INSPECT)
    }

    fun updateRestorationInputs(transform: (RestorationInputs) -> RestorationInputs) {
        val next = transform(restoInputsFlow.value)
        restoInputsFlow.value = next
        savedStateHandle[KEY_RESTO] = Json.encodeToString(next)
    }

    fun setConditionGrade(grade: ConditionGrade) = updateRestorationInputs { it.copy(conditionGrade = grade) }

    fun setFinishGoal(goal: FinishGoal) = updateRestorationInputs { it.copy(finishGoal = goal) }

    fun savePieceToLedger(
        title: String,
        askPriceUsd: Double,
        notes: String = "",
        photoUri: String? = null,
    ) {
        val cleanTitle = title.trim().ifBlank {
            "${WoodTaxonomyCatalog.byId(evidenceFlow.value.species).commonName} Piece"
        }
        val ev = evidenceFlow.value
        val verdict = FurnitureDatingEngine.evaluate(ev)
        val updatedInputs = restoInputsFlow.value.copy(askPriceUsd = askPriceUsd.coerceAtLeast(0.0))
        restoInputsFlow.value = updatedInputs
        val est = RestorationEstimator.calculate(updatedInputs, verdict)

        viewModelScope.launch(Dispatchers.IO) {
            ensureDefaultWalkthrough()
            val prefs = prefsRepo.getSnapshot()
            val wtId = prefs.activeWalkthroughId
            val entity = FurniturePieceEntity(
                id = UUID.randomUUID().toString(),
                walkthroughId = wtId,
                title = cleanTitle,
                speciesId = ev.species.name,
                dovetailId = ev.dovetail.name,
                sawMarkId = ev.sawMark.name,
                veneerId = ev.veneer.name,
                screwId = ev.hardwareScrew.name,
                pullMotifId = ev.pullMotif.name,
                caliperRatio = ev.caliperRatio,
                kerfMm = ev.kerfMm,
                eraStartYear = verdict.eraStartYear,
                eraEndYear = verdict.eraEndYear,
                eraLabel = verdict.eraLabel,
                confidencePercent = verdict.confidencePercent,
                askPriceUsd = updatedInputs.askPriceUsd,
                estimatedRetailUsd = est.estimatedRetailUsd,
                projectedNetProfitUsd = est.projectedNetProfitUsd,
                photoUri = photoUri ?: _sharedPhotoUri.value?.toString(),
                notes = notes.trim(),
                createdAtEpochMs = System.currentTimeMillis(),
            )
            database.pieceDao().upsert(entity)
            publishDynamicShortcut(entity)
            snackbarFlow.value = getApplication<Application>().getString(R.string.msg_piece_saved)
        }
    }

    fun attachPhotoToPiece(
        piece: FurniturePieceEntity,
        uri: Uri,
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            database.pieceDao().upsert(piece.copy(photoUri = uri.toString()))
        }
    }

    fun deletePiece(pieceId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            database.pieceDao().deleteById(pieceId)
        }
    }

    fun createWalkthrough(
        name: String,
        location: String,
    ) {
        val cleanName = name.trim().ifBlank { "Estate Walkthrough" }
        val id = UUID.randomUUID().toString()
        viewModelScope.launch(Dispatchers.IO) {
            database.walkthroughDao().upsert(
                EstateWalkthroughEntity(
                    id = id,
                    name = cleanName,
                    locationLabel = location.trim().ifBlank { "Field Site" },
                    createdAtEpochMs = System.currentTimeMillis(),
                ),
            )
            prefsRepo.setActiveWalkthrough(id)
            newWalkthroughDialogFlow.value = false
            snackbarFlow.value = getApplication<Application>().getString(R.string.msg_walkthrough_created)
        }
    }

    fun selectActiveWalkthrough(id: String) {
        viewModelScope.launch {
            prefsRepo.setActiveWalkthrough(id)
        }
    }

    fun setShowNewWalkthroughDialog(show: Boolean) {
        newWalkthroughDialogFlow.value = show
        savedStateHandle[KEY_WT_DIALOG] = show
    }

    fun setShowPaywall(show: Boolean) {
        paywallFlow.value = show
        savedStateHandle[KEY_PAYWALL] = show
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDynamicColor(enabled) }
    }

    fun setProPreview(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setProPreview(enabled) }
    }

    fun launchBillingPurchase(
        activity: Activity,
        plan: ProPlanOption,
    ) {
        billingRepo.launchPurchase(activity, plan)
    }

    fun restorePurchases() {
        billingRepo.restorePurchases()
    }

    fun runAiMacroInspection(
        photoUri: Uri?,
        note: String,
    ) {
        val current = uiState.value
        if (!current.isProActive) {
            paywallFlow.value = true
            return
        }
        viewModelScope.launch {
            aiRunningFlow.value = true
            val result = aiRepo.inspectMacroPhoto(current.evidence, photoUri ?: _sharedPhotoUri.value, note)
            aiResultFlow.value = result
            aiRunningFlow.value = false
            withContext(Dispatchers.IO) {
                database.aiLogDao().upsert(
                    AiInspectionLogEntity(
                        id = UUID.randomUUID().toString(),
                        pieceTitle = "${WoodTaxonomyCatalog.byId(current.evidence.species).commonName} Study",
                        suspectedEra = result.suspectedEra,
                        woodSpeciesGuess = result.woodSpeciesGuess,
                        workshopOrigin = result.workshopOrigin,
                        confidenceNotes = result.confidenceNotes,
                        isLiveModel = result.isLiveGemini,
                        createdAtEpochMs = System.currentTimeMillis(),
                    ),
                )
            }
        }
    }

    fun generateAndShareHangTag(
        context: android.content.Context,
        openShareSheet: Boolean = false,
    ) {
        val state = uiState.value
        if (!state.isProActive) {
            paywallFlow.value = true
            return
        }
        val latestPiece = state.pieces.firstOrNull()
        val speciesName = WoodTaxonomyCatalog.byId(state.evidence.species).commonName
        val walkthroughName = state.walkthroughs.firstOrNull {
            it.id == state.prefs.activeWalkthroughId
        }?.name ?: "Weekend Estate Walkthrough"

        val spec = HangTagSpec(
            title = latestPiece?.title ?: "$speciesName Case Piece",
            walkthroughName = walkthroughName,
            eraLabel = state.verdict.eraLabel,
            eraWindow = "${state.verdict.eraStartYear}-${state.verdict.eraEndYear}",
            confidencePercent = state.verdict.confidencePercent,
            woodSpecies = speciesName,
            retailPriceUsd = latestPiece?.estimatedRetailUsd ?: state.restorationEstimate.estimatedRetailUsd,
            proofChecklist = state.verdict.primaryTells,
            redFlags = state.verdict.redFlags,
        )

        val summary = HangTagGenerator.formatTextSummary(spec)
        hangTagFlow.value = summary

        viewModelScope.launch(Dispatchers.IO) {
            val pdfBytes = HangTagGenerator.generatePdfBytes(spec)
            val exportDir = File(context.cacheDir, "hangtags").apply { mkdirs() }
            val outFile = File(exportDir, "mortiseid-hang-tag.pdf")
            outFile.writeBytes(pdfBytes)
            snackbarFlow.value = context.getString(R.string.msg_tag_generated)
            if (openShareSheet) {
                withContext(Dispatchers.Main) {
                    runCatching {
                        val uri = FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.fileprovider",
                            outFile,
                        )
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "application/pdf"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            putExtra(Intent.EXTRA_TEXT, summary)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(
                            Intent.createChooser(intent, context.getString(R.string.hang_tag_title)),
                        )
                    }
                }
            }
        }
    }

    fun exportLedgerCsv(context: android.content.Context) {
        val state = uiState.value
        val wtMap = state.walkthroughs.associateBy { it.id }
        val rows = state.pieces.map { piece ->
            LedgerExportRow(
                id = piece.id,
                title = piece.title,
                walkthroughName = wtMap[piece.walkthroughId]?.name ?: "Estate Walkthrough",
                species = piece.speciesId,
                eraWindow = "${piece.eraStartYear}-${piece.eraEndYear}",
                confidencePercent = piece.confidencePercent,
                askPriceUsd = piece.askPriceUsd,
                estimatedRetailUsd = piece.estimatedRetailUsd,
                projectedNetProfitUsd = piece.projectedNetProfitUsd,
                notes = piece.notes,
            )
        }
        val csv = CsvSanitizer.exportLedgerCsv(rows)
        viewModelScope.launch(Dispatchers.IO) {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val outFile = File(exportDir, "mortiseid-ledger.csv")
            outFile.writeText(csv)
            withContext(Dispatchers.Main) {
                runCatching {
                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        outFile,
                    )
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/csv"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        putExtra(Intent.EXTRA_TEXT, csv)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(intent, context.getString(R.string.btn_export_csv)))
                }
            }
        }
    }

    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch {
            val result = cloudRepo.signInWithGoogle(activity)
            result.onFailure { err ->
                snackbarFlow.value = err.message
            }
        }
    }

    fun signOutCloud() {
        cloudRepo.signOut()
    }

    fun syncToCloud() {
        val state = uiState.value
        if (!state.isProActive) {
            paywallFlow.value = true
            return
        }
        viewModelScope.launch {
            val res = cloudRepo.syncRecordsToCloud(
                walkthroughs = state.walkthroughs,
                pieces = state.pieces,
                aiLogs = state.aiLogs,
                hourlyRateUsd = state.prefs.defaultHourlyRateUsd,
            )
            snackbarFlow.value = res.getOrElse { it.message }
        }
    }

    fun handleIncomingAction(
        action: String?,
        sharedPhoto: Uri?,
        sharedNote: String?,
    ) {
        when (action) {
            ACTION_DATE_JOINT -> {
                selectTab(MortiseTab.INSPECT)
                setWizardStep(0)
            }
            ACTION_NEW_WALKTHROUGH -> {
                selectTab(MortiseTab.ESTIMATE)
                newWalkthroughDialogFlow.value = true
            }
            Intent.ACTION_SEND -> {
                if (sharedPhoto != null) {
                    _sharedPhotoUri.value = sharedPhoto
                }
                if (!sharedNote.isNullOrBlank()) {
                    snackbarFlow.value = sharedNote.take(80)
                }
                selectTab(MortiseTab.STUDIO)
            }
        }
    }

    fun consumeSnackbar() {
        snackbarFlow.value = null
    }

    fun setMacroPhotoUri(uri: Uri?) {
        _sharedPhotoUri.value = uri
        savedStateHandle[KEY_PHOTO_URI] = uri?.toString()
    }

    private fun publishDynamicShortcut(piece: FurniturePieceEntity) {
        val ctx = getApplication<Application>()
        runCatching {
            val shortcut = ShortcutInfoCompat.Builder(ctx, "recent_${piece.id.take(12)}")
                .setShortLabel(piece.title.take(16))
                .setLongLabel("${piece.title} (${piece.eraStartYear}-${piece.eraEndYear})")
                .setIcon(IconCompat.createWithResource(ctx, R.mipmap.ic_launcher))
                .setIntent(
                    Intent(ctx, MainActivity::class.java).apply {
                        action = ACTION_DATE_JOINT
                    },
                )
                .build()
            ShortcutManagerCompat.pushDynamicShortcut(ctx, shortcut)
        }
    }

    override fun onCleared() {
        billingRepo.endConnection()
        super.onCleared()
    }

    private data class WizardSlice(
        val tab: MortiseTab,
        val step: Int,
        val evidence: InspectionEvidence,
        val flipped: Boolean,
    )

    private data class DeckRestoSlice(
        val species: WoodSpeciesId,
        val patinaYears: Int,
        val resto: RestorationInputs,
        val aiResult: AiMacroInspectionResult?,
        val aiRunning: Boolean,
    )

    private data class ModalSlice(
        val hangTag: String?,
        val showPaywall: Boolean,
        val showWalkthroughDialog: Boolean,
        val snackbar: String?,
    )

    private data class DataSlice(
        val walkthroughs: List<EstateWalkthroughEntity>,
        val pieces: List<FurniturePieceEntity>,
        val aiLogs: List<AiInspectionLogEntity>,
        val prefs: UserPreferences,
    )

    companion object {
        const val ACTION_DATE_JOINT = "com.northfield.mortiseid.ACTION_DATE_JOINT"
        const val ACTION_NEW_WALKTHROUGH = "com.northfield.mortiseid.ACTION_NEW_WALKTHROUGH"
        private const val KEY_TAB = "mortise_tab"
        private const val KEY_STEP = "mortise_wizard_step"
        private const val KEY_EVIDENCE = "mortise_evidence"
        private const val KEY_FLIPPED = "mortise_flipped"
        private const val KEY_DECK_SPECIES = "mortise_deck_species"
        private const val KEY_PATINA_YEARS = "mortise_patina_years"
        private const val KEY_RESTO = "mortise_resto_inputs"
        private const val KEY_PAYWALL = "mortise_paywall"
        private const val KEY_WT_DIALOG = "mortise_wt_dialog"
        private const val KEY_PHOTO_URI = "mortise_photo_uri"
    }
}
