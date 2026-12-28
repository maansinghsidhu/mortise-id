package com.northfield.mortiseid.domain.engine

import com.northfield.mortiseid.domain.model.DovetailType
import com.northfield.mortiseid.domain.model.EraDatingVerdict
import com.northfield.mortiseid.domain.model.HardwareScrewType
import com.northfield.mortiseid.domain.model.InspectionEvidence
import com.northfield.mortiseid.domain.model.SawMarkType
import com.northfield.mortiseid.domain.model.VeneerType
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

object FurnitureDatingEngine {
    private data class WeightedInterval(
        val minYear: Int,
        val maxYear: Int,
        val weight: Double,
        val label: String,
    )

    fun evaluate(evidence: InspectionEvidence): EraDatingVerdict {
        val signals = buildSignals(evidence)
        val totalWeight = signals.sumOf { it.weight }
        val weightedStart = signals.sumOf { it.minYear * it.weight } / totalWeight
        val weightedEnd = signals.sumOf { it.maxYear * it.weight } / totalWeight

        val tightStart = max(1750, weightedStart.roundToInt())
        val tightEnd = min(1985, max(tightStart + 12, weightedEnd.roundToInt()))
        val midYear = ((tightStart + tightEnd) / 2.0).roundToInt()

        val redFlags = detectRedFlags(evidence)
        val spreadPenalty = signals.maxOf { it.minYear } - signals.minOf { it.maxYear }
        val alignmentScore = if (spreadPenalty <= 0) {
            94
        } else {
            (90 - (spreadPenalty / 3)).coerceIn(42, 90)
        }
        val confidence = (alignmentScore - redFlags.size * 12).coerceIn(35, 98)

        val eraLabel = classifyEraLabel(midYear, evidence.dovetail)
        val multiplier = computeValueMultiplier(midYear, evidence, redFlags.isEmpty())
        val primaryTells = collectPrimaryTells(evidence)

        return EraDatingVerdict(
            eraStartYear = tightStart,
            eraEndYear = tightEnd,
            midYear = midYear,
            eraLabel = eraLabel,
            confidencePercent = confidence,
            valueMultiplier = multiplier,
            primaryTells = primaryTells,
            redFlags = redFlags,
            dealerNotes = buildDealerNotes(evidence, tightStart, tightEnd, redFlags),
        )
    }

    private fun buildSignals(evidence: InspectionEvidence): List<WeightedInterval> {
        val kerfBonus =
            if (evidence.kerfMm <= 0.85f) {
                -6
            } else if (evidence.kerfMm >= 1.6f) {
                8
            } else {
                0
            }
        val dovetailStart = (evidence.dovetail.eraMin + kerfBonus).coerceIn(1750, 1980)
        val dovetailEnd = (evidence.dovetail.eraMax + kerfBonus).coerceIn(dovetailStart + 10, 1985)

        return listOf(
            WeightedInterval(dovetailStart, dovetailEnd, 0.34, "Joinery"),
            WeightedInterval(evidence.sawMark.eraMin, evidence.sawMark.eraMax, 0.22, "Saw"),
            WeightedInterval(evidence.hardwareScrew.eraMin, evidence.hardwareScrew.eraMax, 0.22, "Hardware"),
            WeightedInterval(evidence.pullMotif.eraMin, evidence.pullMotif.eraMax, 0.14, "Motif"),
            WeightedInterval(evidence.veneer.eraMin, evidence.veneer.eraMax, 0.08, "Veneer"),
        )
    }

    private fun detectRedFlags(evidence: InspectionEvidence): List<String> {
        val flags = mutableListOf<String>()
        val isHandJoint = evidence.dovetail == DovetailType.HAND_CUT_IRREGULAR ||
            evidence.dovetail == DovetailType.HAND_CUT_FINE
        val hasModernScrew =
            evidence.hardwareScrew == HardwareScrewType.EARLY_PHILLIPS_OR_POZIDRIV ||
                evidence.hardwareScrew == HardwareScrewType.MODERN_STAPLES_CAM
        if (isHandJoint && hasModernScrew) {
            flags += "Hand-cut joinery paired with post-1936 fasteners indicates " +
                "later hardware replacement or reproduction."
        }
        if (evidence.dovetail == DovetailType.KNAPP_SCALLOP &&
            evidence.sawMark == SawMarkType.PIT_HAND_RECIPROCATING
        ) {
            flags += "Knapp scallop-dowel joinery (pat. 1867) rarely coexists with " +
                "pre-1855 pit-saw marks; inspect secondary boards."
        }
        if (evidence.veneer == VeneerType.LAMINATE_PARTICLE &&
            (isHandJoint || evidence.dovetail == DovetailType.KNAPP_SCALLOP)
        ) {
            flags += "Modern substrate conflicts with 19th-century drawer joinery; " +
                "verify drawer box authenticity."
        }
        if (evidence.sawMark == SawMarkType.PIT_HAND_RECIPROCATING &&
            evidence.veneer == VeneerType.ROTARY_THIN_VENEER
        ) {
            flags += "Reciprocating pit-saw kerfs conflict with post-1890 rotary veneer thickness."
        }
        if (evidence.dovetail == DovetailType.HAND_CUT_IRREGULAR && evidence.caliperRatio < 5.5f) {
            flags += "Steep caliper pitch (< 1:5.5) is atypical of pre-1845 hand-cut softwood drawers."
        }
        return flags
    }

    private fun classifyEraLabel(
        midYear: Int,
        dovetail: DovetailType,
    ): String = when {
        dovetail == DovetailType.KNAPP_SCALLOP -> "Victorian Factory & Eastlake (Knapp Era)"
        midYear < 1800 -> "Georgian / Early Federal Handcrafted"
        midYear < 1845 -> "Late Federal / Empire Bench-Made"
        midYear < 1875 -> "Early Victorian Transitional"
        midYear < 1915 -> "Late Victorian / Golden Oak Era"
        midYear < 1945 -> "Interwar Colonial Revival & Deco"
        else -> "Mid-Century Modern & Studio Craft"
    }

    private fun computeValueMultiplier(
        midYear: Int,
        evidence: InspectionEvidence,
        coherent: Boolean,
    ): Double {
        val base = when {
            midYear < 1825 -> 2.4
            midYear < 1865 -> 1.95
            midYear < 1905 -> 1.6
            midYear < 1940 -> 1.3
            else -> 1.55
        }
        val speciesBonus = when (evidence.species.name) {
            "WALNUT", "MAHOGANY", "TEAK" -> 0.2
            else -> 0.1
        }
        val coherenceAdjustment = if (coherent) 0.0 else -0.35
        return ((base + speciesBonus + coherenceAdjustment) * 100.0).roundToInt() / 100.0
    }

    private fun collectPrimaryTells(evidence: InspectionEvidence): List<String> {
        val pitchText = "1:${((evidence.caliperRatio * 10f).roundToInt() / 10f)}"
        val kerfText = "${((evidence.kerfMm * 10f).roundToInt() / 10f)} mm"
        val dovetailName = evidence.dovetail.name.replace('_', ' ').lowercase()
        val sawName = evidence.sawMark.name.replace('_', ' ').lowercase()
        val screwName = evidence.hardwareScrew.name.replace('_', ' ').lowercase()
        val veneerName = evidence.veneer.name.replace('_', ' ').lowercase()
        val pullName = evidence.pullMotif.name.replace('_', ' ').lowercase()
        return listOf(
            "Dovetail geometry: $dovetailName ($pitchText pitch, $kerfText kerf)",
            "Saw witness marks: $sawName",
            "Fastener profile: $screwName",
            "Substrate & pulls: $veneerName / $pullName",
        )
    }

    private fun buildDealerNotes(
        evidence: InspectionEvidence,
        startYear: Int,
        endYear: Int,
        redFlags: List<String>,
    ): String {
        val span = abs(endYear - startYear)
        val header = "Structural convergence places construction between $startYear and $endYear ($span-yr window)."
        return if (redFlags.isEmpty()) {
            "$header All five physical tells align cleanly with ${evidence.species.name.lowercase()} workshop practice."
        } else {
            "$header Note ${redFlags.size} provenance mismatch(es) requiring close-up inspection before pricing."
        }
    }
}
