package com.northfield.mortiseid.domain.engine

import com.northfield.mortiseid.domain.model.ConditionGrade
import com.northfield.mortiseid.domain.model.EraDatingVerdict
import com.northfield.mortiseid.domain.model.RestorationEstimate
import com.northfield.mortiseid.domain.model.RestorationInputs
import kotlin.math.max
import kotlin.math.roundToInt

object RestorationEstimator {
    private const val STRIPPER_USD_PER_LITER = 22.5
    private const val SHELLAC_USD_PER_100G = 14.0
    private const val VENEER_USD_PER_100SQCM = 9.5
    private const val PULL_UNIT_USD = 18.0
    private const val BASE_RETAIL_SQM_USD = 260.0

    fun calculate(
        inputs: RestorationInputs,
        verdict: EraDatingVerdict,
    ): RestorationEstimate {
        val area = inputs.pieceSurfaceSqM.coerceIn(0.2, 20.0)
        val ask = inputs.askPriceUsd.coerceAtLeast(0.0)
        val pulls = inputs.missingPullsCount.coerceIn(0, 24)
        val rate = inputs.hourlyBenchRateUsd.coerceIn(0.0, 250.0)

        val stripperLiters = round2(
            area * 0.42 * inputs.conditionGrade.finishMultiplier * inputs.finishGoal.stripperFactor,
        )
        val shellacGrams = round2(
            area * 58.0 * inputs.conditionGrade.finishMultiplier * inputs.finishGoal.shellacFactor,
        )
        val veneerPatchSqCm = when (inputs.conditionGrade) {
            ConditionGrade.MUSEUM_INTACT -> 0
            ConditionGrade.LIGHT_ALLIGATORING -> (area * 12).roundToInt()
            ConditionGrade.VENEER_LOSS_WOBBLE -> (area * 95).roundToInt()
            ConditionGrade.HEAVY_STRIP_REPAIR -> (area * 165).roundToInt()
        }

        val hardwareCost = round2(pulls * PULL_UNIT_USD)
        val consumablesCost = round2(
            stripperLiters * STRIPPER_USD_PER_LITER +
                (shellacGrams / 100.0) * SHELLAC_USD_PER_100G +
                (veneerPatchSqCm / 100.0) * VENEER_USD_PER_100SQCM,
        )
        val materialCost = round2(consumablesCost + hardwareCost)

        val laborHours = round1(
            (1.5 + area * 2.1 * inputs.conditionGrade.laborMultiplier + pulls * 0.25),
        )
        val laborCost = round2(laborHours * rate)
        val totalRestoCost = round2(materialCost + laborCost)

        val estimatedRetail = round2(
            max(120.0, area * BASE_RETAIL_SQM_USD * verdict.valueMultiplier),
        )
        val recommendedMaxBid = round2(
            max(0.0, (estimatedRetail * 0.62) - totalRestoCost),
        )
        val netProfit = round2(estimatedRetail - ask - totalRestoCost)
        val totalBasis = ask + totalRestoCost
        val roiPercent = if (totalBasis <= 1.0) {
            0
        } else {
            ((netProfit / totalBasis) * 100.0).roundToInt()
        }

        return RestorationEstimate(
            stripperLiters = stripperLiters,
            shellacGrams = shellacGrams,
            veneerPatchSqCm = veneerPatchSqCm,
            hardwareCostUsd = hardwareCost,
            materialCostUsd = materialCost,
            laborHours = laborHours,
            laborCostUsd = laborCost,
            totalRestoCostUsd = totalRestoCost,
            estimatedRetailUsd = estimatedRetail,
            recommendedMaxBidUsd = recommendedMaxBid,
            projectedNetProfitUsd = netProfit,
            roiPercent = roiPercent,
        )
    }

    private fun round1(value: Double): Double = (value * 10.0).roundToInt() / 10.0

    private fun round2(value: Double): Double = (value * 100.0).roundToInt() / 100.0
}
