package com.mablanco.pricegrab.ui.compare

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.mablanco.pricegrab.R
import com.mablanco.pricegrab.core.model.ComparisonOutcome
import com.mablanco.pricegrab.core.format.MoneyAffixes
import com.mablanco.pricegrab.core.format.MoneyFormatter
import com.mablanco.pricegrab.core.model.DisplayUnit
import com.mablanco.pricegrab.ui.theme.spacing
import java.util.Locale

@Composable
internal fun ResultRegion(
    outcome: ComparisonOutcome?,
    incompatibleUnits: Boolean,
    displayUnit: DisplayUnit?,
) {
    val locale = LocalLocale.current.platformLocale
    val copy = resultRegionCopy(outcome, incompatibleUnits, displayUnit, locale)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(TEST_TAG_RESULT)
            .semantics {
                liveRegion = LiveRegionMode.Polite
                contentDescription = copy.a11ySummary
            },
    ) {
        ResultRegionBody(
            outcome = outcome,
            incompatibleUnits = incompatibleUnits,
            copy = copy,
        )
    }
}

private data class ResultRegionCopy(
    val placeholder: String,
    val incompatibleMessage: String,
    val headline: String?,
    val savingsLine: String?,
    val percentLine: String?,
    val a11ySummary: String,
)

@Composable
private fun resultRegionCopy(
    outcome: ComparisonOutcome?,
    incompatibleUnits: Boolean,
    displayUnit: DisplayUnit?,
    locale: Locale,
): ResultRegionCopy {
    val placeholder = stringResource(R.string.result_placeholder)
    val incompatibleMessage = stringResource(R.string.error_incompatible_units)
    val headline = outcome?.let { outcomeHeadline(it) }
    val currency = MoneyFormatter.affixes(LocalCurrencySymbol.current, locale)
    val savings = ResultPresenter.present(outcome, displayUnit, locale)
    val savingsLine = absoluteSavingsLine(outcome, savings, displayUnit, currency)
    // Absolute and percent must appear together for a displayable winner
    // (contracts/result-savings-display.md); never leave a half-rich hero.
    val percentLine = percentSavingsLine(savingsLine, savings)
    return ResultRegionCopy(
        placeholder = placeholder,
        incompatibleMessage = incompatibleMessage,
        headline = headline,
        savingsLine = savingsLine,
        percentLine = percentLine,
        a11ySummary = buildResultA11ySummary(
            incompatibleUnits = incompatibleUnits,
            incompatibleMessage = incompatibleMessage,
            headline = headline,
            placeholder = placeholder,
            savingsLine = savingsLine,
            percentLine = percentLine,
        ),
    )
}

@Composable
private fun absoluteSavingsLine(
    outcome: ComparisonOutcome?,
    savings: SavingsPresentation?,
    displayUnit: DisplayUnit?,
    currency: MoneyAffixes,
): String? {
    if (savings == null || outcome !is ComparisonOutcome.Winner) return null
    return formatSavingsLine(
        perUnitDelta = MoneyFormatter.wrap(savings.perUnitDelta, currency),
        displayUnit = displayUnit,
        versusOfferTitle = offerTitle(outcome.secondSlotIndex),
    )
}

@Composable
private fun percentSavingsLine(
    savingsLine: String?,
    savings: SavingsPresentation?,
): String? {
    if (savingsLine == null || savings == null) return null
    return stringResource(R.string.result_savings_percent, savings.percentDelta)
}

private fun buildResultA11ySummary(
    incompatibleUnits: Boolean,
    incompatibleMessage: String,
    headline: String?,
    placeholder: String,
    savingsLine: String?,
    percentLine: String?,
): String = when {
    incompatibleUnits -> incompatibleMessage
    headline == null -> placeholder
    savingsLine != null && percentLine != null ->
        "$headline. $savingsLine. $percentLine"
    savingsLine != null -> "$headline. $savingsLine"
    else -> headline
}

@Composable
private fun ResultRegionBody(
    outcome: ComparisonOutcome?,
    incompatibleUnits: Boolean,
    copy: ResultRegionCopy,
) {
    when {
        incompatibleUnits -> {
            Text(
                text = copy.incompatibleMessage,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.testTag(TEST_TAG_INCOMPATIBLE_UNITS),
            )
        }
        outcome == null -> {
            Text(
                text = copy.placeholder,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        else -> {
            HeroResultCard(
                outcome = outcome,
                headline = copy.headline ?: "",
                savingsLine = copy.savingsLine,
                percentLine = copy.percentLine,
            )
        }
    }
}

@Composable
private fun outcomeHeadline(outcome: ComparisonOutcome): String = when (outcome) {
    ComparisonOutcome.Tie -> stringResource(R.string.result_tied)
    is ComparisonOutcome.Winner -> stringResource(
        R.string.result_winner,
        offerTitle(outcome.slotIndex),
    )
}

@Composable
private fun formatSavingsLine(
    perUnitDelta: String,
    displayUnit: DisplayUnit?,
    versusOfferTitle: String,
): String? {
    if (displayUnit == null) return null
    @StringRes val templateRes = when (displayUnit) {
        DisplayUnit.Kilogram -> R.string.result_savings_per_kg
        DisplayUnit.Litre -> R.string.result_savings_per_L
        DisplayUnit.Metre -> R.string.result_savings_per_m
        DisplayUnit.Piece -> R.string.result_savings_per_piece
        DisplayUnit.Pound -> R.string.result_savings_per_lb
        DisplayUnit.Gallon -> R.string.result_savings_per_gal
        DisplayUnit.Foot -> R.string.result_savings_per_ft
        DisplayUnit.SquareMetre -> R.string.result_savings_per_m2
        DisplayUnit.SquareFoot -> R.string.result_savings_per_sq_ft
        DisplayUnit.SquareYard -> R.string.result_savings_per_sq_yd
        DisplayUnit.CubicMetre -> R.string.result_savings_per_m3
        DisplayUnit.CubicFoot -> R.string.result_savings_per_cu_ft
        DisplayUnit.CubicYard -> R.string.result_savings_per_cu_yd
    }
    return stringResource(templateRes, perUnitDelta, versusOfferTitle)
}

@Composable
private fun HeroResultCard(
    outcome: ComparisonOutcome,
    headline: String,
    savingsLine: String?,
    percentLine: String?,
) {
    val spacing = MaterialTheme.spacing
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = spacing.s)
            .testTag(TEST_TAG_HERO_RESULT),
        elevation = CardDefaults.elevatedCardElevation(),
    ) {
        Row(
            modifier = Modifier.padding(spacing.l),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.m),
        ) {
            HeroResultIcon(outcome)
            Column(verticalArrangement = Arrangement.spacedBy(spacing.s)) {
                Text(
                    text = headline,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .testTag(TEST_TAG_RESULT_TEXT)
                        .semantics { heading() },
                )
                if (savingsLine != null) {
                    Text(
                        text = savingsLine,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag(TEST_TAG_RESULT_SAVINGS),
                    )
                }
                if (percentLine != null) {
                    Text(
                        text = percentLine,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag(TEST_TAG_RESULT_SAVINGS_PERCENT),
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroResultIcon(outcome: ComparisonOutcome) {
    val tint = MaterialTheme.colorScheme.primary
    when (outcome) {
        is ComparisonOutcome.Winner -> Icon(
            imageVector = Icons.Filled.Check,
            contentDescription = null,
            tint = tint,
        )
        ComparisonOutcome.Tie -> Icon(
            painter = painterResource(R.drawable.ic_tie_glyph),
            contentDescription = null,
            tint = tint,
        )
    }
}

internal fun offerLetter(index: Int): String {
    require(index in 0 until MAX_OFFERS) { "Offer index out of range: $index" }
    return ('A' + index).toString()
}

@Composable
internal fun offerTitle(index: Int): String = stringResource(R.string.offer_title, offerLetter(index))

internal fun offerTestTag(index: Int): String = "offer${offerLetter(index)}"

/** Savings are shown in the winning offer's unit system (per lb when a pound offer wins). */
internal fun resultDisplayUnit(state: CompareUiState): DisplayUnit? =
    (state.outcome as? ComparisonOutcome.Winner)
        ?.let { state.offers.getOrNull(it.slotIndex)?.quantityUnit?.displayUnit }
