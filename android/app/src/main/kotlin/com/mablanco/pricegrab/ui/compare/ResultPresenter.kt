package com.mablanco.pricegrab.ui.compare

import com.mablanco.pricegrab.core.format.LocaleNumberFormatter
import com.mablanco.pricegrab.core.model.ComparisonOutcome
import com.mablanco.pricegrab.core.model.DisplayUnit
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale

/**
 * Pure presentation layer that turns a [ComparisonOutcome] into the
 * locale-formatted savings strings the result row needs:
 *
 * - `perUnitDelta` — the absolute savings in the winner's [DisplayUnit]
 *   (per kg, per lb, per L, …), e.g. `"1"` for a base delta of 0.001 €/g
 *   shown per kg. Up to six decimal places, trailing zeros stripped.
 * - `percentDelta` — the relative savings rounded to at most one decimal
 *   place, e.g. `"20"`, `"16.7"`, or `"100"`. The literal `%` sign is added
 *   by the screen from a `<string>` template, so this presenter does no
 *   percent-symbol formatting and can be unit-tested without an Android
 *   resource bundle.
 *
 * Returns `null` when there are no savings to show — either the result is
 * a tie, no outcome has been computed yet, or [displayUnit] is unknown.
 */
object ResultPresenter {

    fun present(
        outcome: ComparisonOutcome?,
        displayUnit: DisplayUnit?,
        locale: Locale,
    ): SavingsPresentation? {
        if (displayUnit == null) return null
        return when (outcome) {
            null, ComparisonOutcome.Tie -> null
            is ComparisonOutcome.Winner -> format(
                outcome.perUnitDelta,
                outcome.percentDelta,
                displayUnit,
                locale,
            )
        }
    }

    private fun format(
        perUnitDelta: BigDecimal,
        percentDelta: BigDecimal,
        displayUnit: DisplayUnit,
        locale: Locale,
    ): SavingsPresentation {
        val displayDelta = perUnitDelta.multiply(displayUnit.perBaseUnit)
        return SavingsPresentation(
            perUnitDelta = LocaleNumberFormatter.format(
                value = displayDelta,
                locale = locale,
                minFractionDigits = 0,
                maxFractionDigits = MAX_DELTA_FRACTION_DIGITS,
                roundingMode = RoundingMode.HALF_UP,
            ),
            percentDelta = LocaleNumberFormatter.format(
                value = percentDelta,
                locale = locale,
                minFractionDigits = 0,
                maxFractionDigits = MAX_PERCENT_FRACTION_DIGITS,
                roundingMode = RoundingMode.HALF_UP,
            ),
        )
    }

    private const val MAX_DELTA_FRACTION_DIGITS = 6
    private const val MAX_PERCENT_FRACTION_DIGITS = 1
}

/**
 * Locale-formatted savings ready to drop into a `<string>` template.
 */
data class SavingsPresentation(
    val perUnitDelta: String,
    val percentDelta: String,
)
