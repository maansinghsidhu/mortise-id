package com.northfield.mortiseid.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class DovetailType(
    val eraMin: Int,
    val eraMax: Int,
    val pitchRange: String,
) {
    HAND_CUT_IRREGULAR(1750, 1845, "1:6 - 1:8"),
    HAND_CUT_FINE(1820, 1875, "1:7 - 1:9"),
    KNAPP_SCALLOP(1867, 1900, "Scallop Pin"),
    MACHINE_HALF_BLIND(1895, 1975, "1:5 Uniform"),
    DOWEL_OR_RABBET(1950, 1985, "Dowel / Box"),
}

@Serializable
enum class SawMarkType(
    val eraMin: Int,
    val eraMax: Int,
) {
    PIT_HAND_RECIPROCATING(1750, 1855),
    EARLY_CIRCULAR_ARC(1835, 1915),
    BAND_STRAIGHT_FINE(1880, 1970),
    PLANER_OR_PLYWOOD(1940, 1985),
}

@Serializable
enum class VeneerType(
    val eraMin: Int,
    val eraMax: Int,
) {
    SOLID_NO_VENEER(1750, 1980),
    SAWN_THICK_VENEER(1780, 1885),
    ROTARY_THIN_VENEER(1890, 1975),
    LAMINATE_PARTICLE(1955, 1985),
}

@Serializable
enum class HardwareScrewType(
    val eraMin: Int,
    val eraMax: Int,
) {
    HAND_FILED_OFF_CENTER_SLOT(1750, 1848),
    GIMLET_POINT_UNIFORM_SLOT(1846, 1935),
    EARLY_PHILLIPS_OR_POZIDRIV(1936, 1980),
    MODERN_STAPLES_CAM(1960, 1985),
}

@Serializable
enum class PullCasterMotif(
    val eraMin: Int,
    val eraMax: Int,
) {
    HAND_CAST_BAIL_BRASS(1750, 1835),
    LIGNUM_VITAE_OR_BRASS_CASTER(1815, 1885),
    PRESSED_BRASS_EASTLAKE(1870, 1915),
    SCULPTED_TEAK_OR_BAKELITE(1930, 1972),
    MODERN_BRUSHED_ZINC(1965, 1985),
}

@Serializable
enum class WoodSpeciesId {
    WALNUT,
    TEAK,
    TIGER_OAK,
    MAHOGANY,
    CHERRY,
}

enum class ComparatorMode {
    HAND_CUT,
    KNAPP_SCALLOP,
    MACHINE_ROUTER,
}

fun DovetailType.toComparatorMode(): ComparatorMode = when (this) {
    DovetailType.HAND_CUT_IRREGULAR, DovetailType.HAND_CUT_FINE -> ComparatorMode.HAND_CUT
    DovetailType.KNAPP_SCALLOP -> ComparatorMode.KNAPP_SCALLOP
    DovetailType.MACHINE_HALF_BLIND, DovetailType.DOWEL_OR_RABBET -> ComparatorMode.MACHINE_ROUTER
}

@Serializable
data class InspectionEvidence(
    val dovetail: DovetailType = DovetailType.KNAPP_SCALLOP,
    val sawMark: SawMarkType = SawMarkType.EARLY_CIRCULAR_ARC,
    val veneer: VeneerType = VeneerType.SAWN_THICK_VENEER,
    val hardwareScrew: HardwareScrewType = HardwareScrewType.GIMLET_POINT_UNIFORM_SLOT,
    val pullMotif: PullCasterMotif = PullCasterMotif.PRESSED_BRASS_EASTLAKE,
    val species: WoodSpeciesId = WoodSpeciesId.WALNUT,
    val caliperRatio: Float = 6.5f,
    val kerfMm: Float = 1.1f,
)

@Serializable
data class EraDatingVerdict(
    val eraStartYear: Int,
    val eraEndYear: Int,
    val midYear: Int,
    val eraLabel: String,
    val confidencePercent: Int,
    val valueMultiplier: Double,
    val primaryTells: List<String>,
    val redFlags: List<String>,
    val dealerNotes: String,
)

@Serializable
enum class ConditionGrade(
    val laborMultiplier: Double,
    val finishMultiplier: Double,
) {
    MUSEUM_INTACT(0.4, 0.35),
    LIGHT_ALLIGATORING(0.85, 0.8),
    VENEER_LOSS_WOBBLE(1.35, 1.25),
    HEAVY_STRIP_REPAIR(1.9, 1.75),
}

@Serializable
enum class FinishGoal(
    val stripperFactor: Double,
    val shellacFactor: Double,
) {
    CONSERVE_SHELLAC_WAX(0.15, 0.7),
    FRENCH_POLISH(0.55, 1.25),
    DANISH_OIL(0.65, 0.2),
    FULL_STRIP_LACQUER(1.2, 0.45),
}

@Serializable
data class RestorationInputs(
    val askPriceUsd: Double = 240.0,
    val pieceSurfaceSqM: Double = 2.4,
    val conditionGrade: ConditionGrade = ConditionGrade.LIGHT_ALLIGATORING,
    val finishGoal: FinishGoal = FinishGoal.CONSERVE_SHELLAC_WAX,
    val missingPullsCount: Int = 2,
    val hourlyBenchRateUsd: Double = 35.0,
)

@Serializable
data class RestorationEstimate(
    val stripperLiters: Double,
    val shellacGrams: Double,
    val veneerPatchSqCm: Int,
    val hardwareCostUsd: Double,
    val materialCostUsd: Double,
    val laborHours: Double,
    val laborCostUsd: Double,
    val totalRestoCostUsd: Double,
    val estimatedRetailUsd: Double,
    val recommendedMaxBidUsd: Double,
    val projectedNetProfitUsd: Double,
    val roiPercent: Int,
)

data class WoodSpeciesProfile(
    val id: WoodSpeciesId,
    val commonName: String,
    val botanicalName: String,
    val poreSignature: String,
    val rayPattern: String,
    val patinaOxidation: String,
    val uvAmmoniaTell: String,
    val peakEraSpan: String,
    val fakeWatchouts: String,
    val primaryColorHex: Long,
    val grainColorHex: Long,
)
