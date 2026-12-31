package com.mablanco.pricegrab.ui.compare

import com.mablanco.pricegrab.core.model.ComparisonOutcome
import com.mablanco.pricegrab.core.model.DisplayUnit
import com.mablanco.pricegrab.core.model.Offer
import com.mablanco.pricegrab.core.model.QuantityUnit
import com.mablanco.pricegrab.core.calc.PriceComparator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigDecimal
import java.util.Locale

class ResultPresenterTest {

    private val enUs: Locale = Locale.forLanguageTag("en-US")
    private val esEs: Locale = Locale.forLanguageTag("es-ES")

    @Test
    fun `null outcome has no savings to display`() {
        assertNull(ResultPresenter.present(null, DisplayUnit.Kilogram, enUs))
    }

    @Test
    fun `null display unit has no savings to display`() {
        val outcome = ComparisonOutcome.Winner(
            slotIndex = 1,
            secondSlotIndex = 0,
            perUnitDelta = BigDecimal("0.001"),
            percentDelta = BigDecimal("20"),
        )
        assertNull(ResultPresenter.present(outcome, null, enUs))
    }

    @Test
    fun `tie has no savings to display`() {
        assertNull(ResultPresenter.present(ComparisonOutcome.Tie, DisplayUnit.Kilogram, enUs))
    }

    @Test
    fun `mass delta one thousandth displays as 1 per kg`() {
        val outcome = ComparisonOutcome.Winner(
            slotIndex = 1,
            secondSlotIndex = 0,
            perUnitDelta = BigDecimal("0.001"),
            percentDelta = BigDecimal("20"),
        )
        val result = ResultPresenter.present(outcome, DisplayUnit.Kilogram, enUs)
        assertEquals("1", result?.perUnitDelta)
        assertEquals("20", result?.percentDelta)
    }

    @Test
    fun `volume delta four ten-thousandths displays as 0_4 per L`() {
        val outcome = ComparisonOutcome.Winner(
            slotIndex = 1,
            secondSlotIndex = 0,
            perUnitDelta = BigDecimal("0.0004"),
            percentDelta = BigDecimal("20"),
        )
        val result = ResultPresenter.present(outcome, DisplayUnit.Litre, enUs)
        assertEquals("0.4", result?.perUnitDelta)
    }

    @Test
    fun `length delta one hundredth per cm displays as 1 per m`() {
        val outcome = ComparisonOutcome.Winner(
            slotIndex = 1,
            secondSlotIndex = 0,
            perUnitDelta = BigDecimal("0.01"),
            percentDelta = BigDecimal("10.2040816"),
        )
        val result = ResultPresenter.present(outcome, DisplayUnit.Metre, enUs)
        assertEquals("1", result?.perUnitDelta)
        assertEquals("10.2", result?.percentDelta)
    }

    @Test
    fun `count delta displays without mass scaling`() {
        val outcome = ComparisonOutcome.Winner(
            slotIndex = 1,
            secondSlotIndex = 0,
            perUnitDelta = BigDecimal("0.083333"),
            percentDelta = BigDecimal("16.7"),
        )
        val result = ResultPresenter.present(outcome, DisplayUnit.Piece, enUs)
        assertEquals("0.083333", result?.perUnitDelta)
    }

    @Test
    fun `winner with round percent renders without trailing zero`() {
        val outcome = ComparisonOutcome.Winner(
            slotIndex = 1,
            secondSlotIndex = 0,
            perUnitDelta = BigDecimal("0.001"),
            percentDelta = BigDecimal("20"),
        )
        val result = ResultPresenter.present(outcome, DisplayUnit.Kilogram, enUs)
        assertEquals("1", result?.perUnitDelta)
        assertEquals("20", result?.percentDelta)
    }

    @Test
    fun `winner with one-hundred percent (free offer) renders cleanly`() {
        val outcome = ComparisonOutcome.Winner(
            slotIndex = 0,
            secondSlotIndex = 0,
            perUnitDelta = BigDecimal("0.2"),
            percentDelta = BigDecimal("100"),
        )
        val result = ResultPresenter.present(outcome, DisplayUnit.Kilogram, enUs)
        assertEquals("200", result?.perUnitDelta)
        assertEquals("100", result?.percentDelta)
    }

    @Test
    fun `non-round percent rounds half up to one decimal`() {
        val outcome = ComparisonOutcome.Winner(
            slotIndex = 1,
            secondSlotIndex = 0,
            perUnitDelta = BigDecimal("0.5"),
            percentDelta = BigDecimal("16.666666666"),
        )
        val result = ResultPresenter.present(outcome, DisplayUnit.Kilogram, enUs)
        assertEquals("500", result?.perUnitDelta)
        assertEquals("16.7", result?.percentDelta)
    }

    @Test
    fun `tiny percent rounds down to zero (acceptable for v1)`() {
        val outcome = ComparisonOutcome.Winner(
            slotIndex = 0,
            secondSlotIndex = 0,
            perUnitDelta = BigDecimal("1"),
            percentDelta = BigDecimal("0.0000001"),
        )
        val result = ResultPresenter.present(outcome, DisplayUnit.Kilogram, enUs)
        assertEquals("1,000", result?.perUnitDelta)
        assertEquals("0", result?.percentDelta)
    }

    @Test
    fun `es-ES uses comma decimal separator for both numbers`() {
        val outcome = ComparisonOutcome.Winner(
            slotIndex = 1,
            secondSlotIndex = 0,
            perUnitDelta = BigDecimal("0.001"),
            percentDelta = BigDecimal("16.7"),
        )
        val result = ResultPresenter.present(outcome, DisplayUnit.Kilogram, esEs)
        assertEquals("1", result?.perUnitDelta)
        assertEquals("16,7", result?.percentDelta)
    }

    @Test
    fun `large per-unit delta is formatted with grouping when relevant`() {
        val outcome = ComparisonOutcome.Winner(
            slotIndex = 0,
            secondSlotIndex = 0,
            perUnitDelta = BigDecimal("1.2345"),
            percentDelta = BigDecimal("12.5"),
        )
        val result = ResultPresenter.present(outcome, DisplayUnit.Kilogram, enUs)
        assertEquals("1,234.5", result?.perUnitDelta)
        assertEquals("12.5", result?.percentDelta)
    }

    @Test
    fun `pound delta is scaled by the exact pound factor`() {
        val outcome = winnerWithDelta(BigDecimal("0.001"))
        val result = ResultPresenter.present(outcome, DisplayUnit.Pound, enUs)
        assertEquals("0.453592", result?.perUnitDelta)
    }

    @Test
    fun `gallon delta is scaled by the exact gallon factor`() {
        val outcome = winnerWithDelta(BigDecimal("0.0001"))
        val result = ResultPresenter.present(outcome, DisplayUnit.Gallon, enUs)
        assertEquals("0.378541", result?.perUnitDelta)
    }

    @Test
    fun `foot delta is scaled by the exact foot factor`() {
        val outcome = winnerWithDelta(BigDecimal("0.01"))
        val result = ResultPresenter.present(outcome, DisplayUnit.Foot, enUs)
        assertEquals("0.3048", result?.perUnitDelta)
    }

    @Test
    fun `ounces vs pounds renders half a unit per pound`() {
        val result = presentCompared(
            Offer(BigDecimal("3.49"), BigDecimal("16"), QuantityUnit.Ounce),
            Offer(BigDecimal("5.98"), BigDecimal("2"), QuantityUnit.Pound),
            DisplayUnit.Pound,
        )
        assertEquals("0.5", result?.perUnitDelta)
        assertEquals("14.3", result?.percentDelta)
    }

    @Test
    fun `kilogram vs pounds renders in the winner's display unit`() {
        val poundWins = presentCompared(
            Offer(BigDecimal("10"), BigDecimal("1"), QuantityUnit.Kilogram),
            Offer(BigDecimal("8"), BigDecimal("2"), QuantityUnit.Pound),
            DisplayUnit.Pound,
        )
        assertEquals("0.535924", poundWins?.perUnitDelta)
        assertEquals("11.8", poundWins?.percentDelta)

        val kilogramWins = presentCompared(
            Offer(BigDecimal("4"), BigDecimal("1"), QuantityUnit.Kilogram),
            Offer(BigDecimal("8"), BigDecimal("2"), QuantityUnit.Pound),
            DisplayUnit.Kilogram,
        )
        assertEquals("4.81849", kilogramWins?.perUnitDelta)
        assertEquals("54.6", kilogramWins?.percentDelta)
    }

    @Test
    fun `area deltas are scaled by the exact area factors`() {
        val outcome = winnerWithDelta(BigDecimal("0.0001"))
        assertEquals("1", ResultPresenter.present(outcome, DisplayUnit.SquareMetre, enUs)?.perUnitDelta)
        assertEquals("0.092903", ResultPresenter.present(outcome, DisplayUnit.SquareFoot, enUs)?.perUnitDelta)
        assertEquals("0.836127", ResultPresenter.present(outcome, DisplayUnit.SquareYard, enUs)?.perUnitDelta)
    }

    @Test
    fun `bulk volume deltas are scaled by the exact volume factors`() {
        val outcome = winnerWithDelta(BigDecimal("0.000001"))
        assertEquals("1", ResultPresenter.present(outcome, DisplayUnit.CubicMetre, enUs)?.perUnitDelta)
        assertEquals("0.028317", ResultPresenter.present(outcome, DisplayUnit.CubicFoot, enUs)?.perUnitDelta)
        assertEquals("0.764555", ResultPresenter.present(outcome, DisplayUnit.CubicYard, enUs)?.perUnitDelta)
    }

    @Test
    fun `flooring and concrete render in the winner's display unit`() {
        val flooring = presentCompared(
            Offer(BigDecimal("45.90"), BigDecimal("2.2"), QuantityUnit.SquareMetre),
            Offer(BigDecimal("39.99"), BigDecimal("20"), QuantityUnit.SquareFoot),
            DisplayUnit.SquareMetre,
        )
        assertEquals("0.658803", flooring?.perUnitDelta)
        assertEquals("3.1", flooring?.percentDelta)

        val concrete = presentCompared(
            Offer(BigDecimal("150"), BigDecimal("1"), QuantityUnit.CubicYard),
            Offer(BigDecimal("5.98"), BigDecimal("0.6"), QuantityUnit.CubicFoot),
            DisplayUnit.CubicYard,
        )
        assertEquals("119.1", concrete?.perUnitDelta)
        assertEquals("44.3", concrete?.percentDelta)
    }

    private fun winnerWithDelta(perUnitDelta: BigDecimal) = ComparisonOutcome.Winner(
        slotIndex = 1,
        secondSlotIndex = 0,
        perUnitDelta = perUnitDelta,
        percentDelta = BigDecimal("10"),
    )

    private fun presentCompared(a: Offer, b: Offer, displayUnit: DisplayUnit) =
        ResultPresenter.present(PriceComparator.compare(a, b), displayUnit, enUs)
}
