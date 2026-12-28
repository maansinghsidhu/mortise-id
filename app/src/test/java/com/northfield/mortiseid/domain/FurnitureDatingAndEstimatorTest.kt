package com.northfield.mortiseid.domain

import com.northfield.mortiseid.domain.engine.FurnitureDatingEngine
import com.northfield.mortiseid.domain.engine.RestorationEstimator
import com.northfield.mortiseid.domain.engine.WoodTaxonomyCatalog
import com.northfield.mortiseid.domain.export.CsvSanitizer
import com.northfield.mortiseid.domain.export.LedgerExportRow
import com.northfield.mortiseid.domain.model.ConditionGrade
import com.northfield.mortiseid.domain.model.DovetailType
import com.northfield.mortiseid.domain.model.FinishGoal
import com.northfield.mortiseid.domain.model.HardwareScrewType
import com.northfield.mortiseid.domain.model.InspectionEvidence
import com.northfield.mortiseid.domain.model.PullCasterMotif
import com.northfield.mortiseid.domain.model.RestorationInputs
import com.northfield.mortiseid.domain.model.SawMarkType
import com.northfield.mortiseid.domain.model.VeneerType
import com.northfield.mortiseid.domain.model.WoodSpeciesId
import com.northfield.mortiseid.domain.pdf.HangTagGenerator
import com.northfield.mortiseid.domain.pdf.HangTagSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FurnitureDatingAndEstimatorTest {
    @Test
    fun `early hand-cut federal walnut evidence dates pre-1850 with no red flags`() {
        val evidence = InspectionEvidence(
            dovetail = DovetailType.HAND_CUT_IRREGULAR,
            sawMark = SawMarkType.PIT_HAND_RECIPROCATING,
            veneer = VeneerType.SOLID_NO_VENEER,
            hardwareScrew = HardwareScrewType.HAND_FILED_OFF_CENTER_SLOT,
            pullMotif = PullCasterMotif.HAND_CAST_BAIL_BRASS,
            species = WoodSpeciesId.WALNUT,
            caliperRatio = 7.2f,
            kerfMm = 0.75f,
        )
        val verdict = FurnitureDatingEngine.evaluate(evidence)
        assertTrue(verdict.eraEndYear <= 1865)
        assertTrue(verdict.redFlags.isEmpty())
        assertTrue(verdict.confidencePercent >= 75)
        assertTrue(verdict.valueMultiplier >= 1.9)
    }

    @Test
    fun `hand-cut joinery with phillips screws triggers provenance contradiction flag`() {
        val evidence = InspectionEvidence(
            dovetail = DovetailType.HAND_CUT_IRREGULAR,
            sawMark = SawMarkType.PLANER_OR_PLYWOOD,
            veneer = VeneerType.LAMINATE_PARTICLE,
            hardwareScrew = HardwareScrewType.EARLY_PHILLIPS_OR_POZIDRIV,
            pullMotif = PullCasterMotif.MODERN_BRUSHED_ZINC,
            species = WoodSpeciesId.CHERRY,
            caliperRatio = 4.8f,
            kerfMm = 1.6f,
        )
        val verdict = FurnitureDatingEngine.evaluate(evidence)
        assertTrue(verdict.redFlags.size >= 2)
        assertTrue(verdict.confidencePercent < 70)
    }

    @Test
    fun `restoration estimator computes bounded positive consumables and dealer margin`() {
        val verdict = FurnitureDatingEngine.evaluate(
            InspectionEvidence(dovetail = DovetailType.KNAPP_SCALLOP),
        )
        val inputs = RestorationInputs(
            askPriceUsd = 180.0,
            pieceSurfaceSqM = 2.5,
            conditionGrade = ConditionGrade.VENEER_LOSS_WOBBLE,
            finishGoal = FinishGoal.FRENCH_POLISH,
            missingPullsCount = 3,
            hourlyBenchRateUsd = 40.0,
        )
        val est = RestorationEstimator.calculate(inputs, verdict)
        assertTrue(est.stripperLiters > 0.0)
        assertTrue(est.shellacGrams > 0.0)
        assertTrue(est.veneerPatchSqCm > 0)
        assertEquals(54.0, est.hardwareCostUsd, 0.01)
        assertTrue(est.estimatedRetailUsd > est.totalRestoCostUsd)
    }

    @Test
    fun `wood taxonomy catalog exposes all five core antique species`() {
        assertEquals(5, WoodTaxonomyCatalog.allSpecies.size)
        val oak = WoodTaxonomyCatalog.byId(WoodSpeciesId.TIGER_OAK)
        assertTrue(oak.rayPattern.contains("medullary", ignoreCase = true))
    }

    @Test
    fun `csv sanitizer neutralizes formula injection cells and enforces import bounds`() {
        assertEquals("'=SUM(A1:A5)", CsvSanitizer.sanitizeCell("=SUM(A1:A5)"))
        assertEquals("' +cmd|'/c calc'", CsvSanitizer.sanitizeCell(" +cmd|'/c calc'"))
        assertEquals("Walnut Chest", CsvSanitizer.sanitizeCell("Walnut Chest"))

        val csv = CsvSanitizer.exportLedgerCsv(
            listOf(
                LedgerExportRow(
                    id = "1",
                    title = "@Malicious",
                    walkthroughName = "Barn Sale",
                    species = "WALNUT",
                    eraWindow = "1867-1900",
                    confidencePercent = 88,
                    askPriceUsd = 150.0,
                    estimatedRetailUsd = 680.0,
                    projectedNetProfitUsd = 310.0,
                    notes = "Clean, original brass",
                ),
            ),
        )
        assertTrue(csv.contains("'@Malicious"))
        assertTrue(csv.contains("\"Clean, original brass\""))

        val oversized = "x".repeat(2 * 1024 * 1024 + 10)
        assertFalse(CsvSanitizer.parseBoundedBackupJson(oversized).isSuccess)
    }

    @Test
    fun `hang tag formatter includes era window and checklist`() {
        val text = HangTagGenerator.formatTextSummary(
            HangTagSpec(
                title = "Knapp Walnut Dresser",
                walkthroughName = "Ohio Barn Estate",
                eraLabel = "Victorian Factory & Eastlake (Knapp Era)",
                eraWindow = "1867-1900",
                confidencePercent = 91,
                woodSpecies = "American Black Walnut",
                retailPriceUsd = 950.0,
                proofChecklist = listOf("Knapp Scallop Pin", "Gimlet Slot Screws"),
                redFlags = emptyList(),
            ),
        )
        assertTrue(text.contains("1867-1900"))
        assertTrue(text.contains("$950"))
        assertTrue(text.contains("Knapp Scallop Pin"))
    }
}
