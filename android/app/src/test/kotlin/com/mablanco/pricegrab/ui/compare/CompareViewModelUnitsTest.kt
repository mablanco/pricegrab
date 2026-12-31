package com.mablanco.pricegrab.ui.compare

import androidx.lifecycle.SavedStateHandle
import com.mablanco.pricegrab.core.model.ComparisonOutcome
import com.mablanco.pricegrab.core.model.QuantityUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CompareViewModelUnitsTest {

    @get:Rule
    val localeRule = EnUsLocaleRule()

    @Test
    fun incompatibleUnitsWhenMassVsVolume() {
        val viewModel = CompareViewModel(SavedStateHandle())
        viewModel.onPriceChange(0, "2.50")
        viewModel.onQuantityChange(0, "500")
        viewModel.onPriceChange(1, "1.20")
        viewModel.onQuantityChange(1, "500")
        viewModel.onUnitChange(1, QuantityUnit.Millilitre)

        val state = viewModel.state.value
        assertTrue(state.incompatibleUnits)
        assertNull(state.outcome)
    }

    @Test
    fun readyWhenKilogramVsGram() {
        val viewModel = CompareViewModel(SavedStateHandle())
        viewModel.onPriceChange(0, "2.50")
        viewModel.onQuantityChange(0, "500")
        viewModel.onPriceChange(1, "4.00")
        viewModel.onQuantityChange(1, "1")
        viewModel.onUnitChange(1, QuantityUnit.Kilogram)

        val state = viewModel.state.value
        assertFalse(state.incompatibleUnits)
        assertNotNull(state.outcome)
        assertTrue(state.outcome is ComparisonOutcome.Winner)
        assertEquals(1, (state.outcome as ComparisonOutcome.Winner).slotIndex)
    }

    @Test
    fun incompleteWhenFieldsBlank() {
        val viewModel = CompareViewModel(SavedStateHandle())
        viewModel.onUnitChange(1, QuantityUnit.Kilogram)

        val state = viewModel.state.value
        assertFalse(state.incompatibleUnits)
        assertNull(state.outcome)
    }

    @Test
    fun blankThirdOfferIsIgnoredWhenAAndBParse() {
        val viewModel = CompareViewModel(SavedStateHandle())
        viewModel.onPriceChange(0, "2.50")
        viewModel.onQuantityChange(0, "500")
        viewModel.onPriceChange(1, "4.00")
        viewModel.onQuantityChange(1, "1000")
        viewModel.addOffer()

        val state = viewModel.state.value
        assertEquals(3, state.offers.size)
        assertEquals("", state.offers[2].priceRaw)
        assertFalse(state.incompatibleUnits)
        assertTrue(state.outcome is ComparisonOutcome.Winner)
        assertEquals(1, (state.outcome as ComparisonOutcome.Winner).slotIndex)
    }

    @Test
    fun thirdOfferWithConflictingDimensionIsIncompatible() {
        val viewModel = CompareViewModel(SavedStateHandle())
        viewModel.onPriceChange(0, "2.50")
        viewModel.onQuantityChange(0, "500")
        viewModel.onPriceChange(1, "4.00")
        viewModel.onQuantityChange(1, "1000")
        viewModel.addOffer()
        viewModel.onPriceChange(2, "1.00")
        viewModel.onQuantityChange(2, "500")
        viewModel.onUnitChange(2, QuantityUnit.Millilitre)

        val state = viewModel.state.value
        assertTrue(state.incompatibleUnits)
        assertNull(state.outcome)
    }

    @Test
    fun threeOffersRanksCheapestVsSecond() {
        val viewModel = CompareViewModel(SavedStateHandle())
        viewModel.onPriceChange(0, "2.50")
        viewModel.onQuantityChange(0, "500") // 0.005
        viewModel.onPriceChange(1, "4.00")
        viewModel.onQuantityChange(1, "1000") // 0.004
        viewModel.addOffer()
        viewModel.onPriceChange(2, "3.00")
        viewModel.onQuantityChange(2, "500") // 0.006

        val state = viewModel.state.value
        val winner = state.outcome as ComparisonOutcome.Winner
        assertEquals(1, winner.slotIndex)
        assertEquals(0, java.math.BigDecimal("0.001").compareTo(winner.perUnitDelta))
        assertEquals(0, java.math.BigDecimal("20").compareTo(winner.percentDelta))
    }

    // ---- Feature 009: length units -------------------------------------------

    @Test
    fun readyWhenMetreVsCentimetre() {
        val viewModel = CompareViewModel(SavedStateHandle()).withLengthExample()

        val state = viewModel.state.value
        assertFalse(state.incompatibleUnits)
        val winner = state.outcome as ComparisonOutcome.Winner
        assertEquals(1, winner.slotIndex)
        assertEquals(0, java.math.BigDecimal("0.01").compareTo(winner.perUnitDelta))
    }

    @Test
    fun incompatibleUnitsWhenLengthVsAnyOtherDimension() {
        listOf(QuantityUnit.Gram, QuantityUnit.Kilogram, QuantityUnit.Litre, QuantityUnit.Piece)
            .forEach { other ->
                val viewModel = CompareViewModel(SavedStateHandle()).withLengthExample()
                viewModel.onUnitChange(1, other)

                val state = viewModel.state.value
                assertTrue("Metre vs $other", state.incompatibleUnits)
                assertNull("Metre vs $other", state.outcome)
            }
    }

    @Test
    fun resetReturnsLengthUnitsToGramAndUndoRestoresThem() {
        val viewModel = CompareViewModel(SavedStateHandle()).withLengthExample()

        viewModel.resetComparison()
        assertEquals(QuantityUnit.Gram, viewModel.state.value.offers[0].quantityUnit)
        assertEquals(QuantityUnit.Gram, viewModel.state.value.offers[1].quantityUnit)

        viewModel.undo()
        assertEquals(QuantityUnit.Metre, viewModel.state.value.offers[0].quantityUnit)
        assertEquals(QuantityUnit.Centimetre, viewModel.state.value.offers[1].quantityUnit)
    }

    @Test
    fun savedLengthUnitIsRestoredAfterProcessDeath() {
        val handle = SavedStateHandle()
        CompareViewModel(handle).withLengthExample()

        val restored = CompareViewModel(handle).state.value
        assertEquals(QuantityUnit.Metre, restored.offers[0].quantityUnit)
        assertEquals(QuantityUnit.Centimetre, restored.offers[1].quantityUnit)
        assertTrue(restored.outcome is ComparisonOutcome.Winner)
    }

    // ---- Feature 012: US customary units --------------------------------------

    @Test
    fun readyWhenOuncesVsPounds() {
        val viewModel = CompareViewModel(SavedStateHandle())
            .withOffers("3.49" to "16" to QuantityUnit.Ounce, "5.98" to "2" to QuantityUnit.Pound)

        val state = viewModel.state.value
        assertFalse(state.incompatibleUnits)
        assertEquals(1, (state.outcome as ComparisonOutcome.Winner).slotIndex)
    }

    @Test
    fun readyWhenKilogramVsPounds() {
        val viewModel = CompareViewModel(SavedStateHandle())
            .withOffers("10" to "1" to QuantityUnit.Kilogram, "8" to "2" to QuantityUnit.Pound)

        val state = viewModel.state.value
        assertFalse(state.incompatibleUnits)
        assertEquals(1, (state.outcome as ComparisonOutcome.Winner).slotIndex)
    }

    @Test
    fun incompatibleUnitsWhenUsUnitsMixMeasureKinds() {
        listOf(
            QuantityUnit.Ounce to QuantityUnit.FluidOunce,
            QuantityUnit.Pound to QuantityUnit.Litre,
            QuantityUnit.Foot to QuantityUnit.Kilogram,
            QuantityUnit.Gallon to QuantityUnit.Piece,
        ).forEach { (a, b) ->
            val viewModel = CompareViewModel(SavedStateHandle())
                .withOffers("1" to "1" to a, "2" to "1" to b)

            val state = viewModel.state.value
            assertTrue("$a vs $b", state.incompatibleUnits)
            assertNull("$a vs $b", state.outcome)
        }
    }

    @Test
    fun resetReturnsUsUnitsToGramAndUndoRestoresThem() {
        val viewModel = CompareViewModel(SavedStateHandle())
            .withOffers("3.99" to "1" to QuantityUnit.Gallon, "2.29" to "64" to QuantityUnit.FluidOunce)

        viewModel.resetComparison()
        assertEquals(QuantityUnit.Gram, viewModel.state.value.offers[0].quantityUnit)
        assertEquals(QuantityUnit.Gram, viewModel.state.value.offers[1].quantityUnit)

        viewModel.undo()
        assertEquals(QuantityUnit.Gallon, viewModel.state.value.offers[0].quantityUnit)
        assertEquals(QuantityUnit.FluidOunce, viewModel.state.value.offers[1].quantityUnit)
    }

    @Test
    fun savedUsUnitIsRestoredAfterProcessDeath() {
        val handle = SavedStateHandle()
        CompareViewModel(handle)
            .withOffers("3.99" to "1" to QuantityUnit.Gallon, "2.29" to "64" to QuantityUnit.FluidOunce)

        val restored = CompareViewModel(handle).state.value
        assertEquals(QuantityUnit.Gallon, restored.offers[0].quantityUnit)
        assertEquals(QuantityUnit.FluidOunce, restored.offers[1].quantityUnit)
        assertTrue(restored.outcome is ComparisonOutcome.Winner)
    }

    // ---- Feature 013: area and bulk volume units ------------------------------

    @Test
    fun readyWhenSquareMetresVsSquareFeet() {
        val viewModel = CompareViewModel(SavedStateHandle())
            .withOffers("45.90" to "2.2" to QuantityUnit.SquareMetre, "39.99" to "20" to QuantityUnit.SquareFoot)

        val state = viewModel.state.value
        assertFalse(state.incompatibleUnits)
        assertEquals(0, (state.outcome as ComparisonOutcome.Winner).slotIndex)
    }

    @Test
    fun readyWhenLitresVsCubicMetre() {
        val viewModel = CompareViewModel(SavedStateHandle())
            .withOffers("4.99" to "50" to QuantityUnit.Litre, "79" to "1" to QuantityUnit.CubicMetre)

        val state = viewModel.state.value
        assertFalse(state.incompatibleUnits)
        assertEquals(1, (state.outcome as ComparisonOutcome.Winner).slotIndex)
    }

    @Test
    fun incompatibleUnitsWhenAreaMixesWithAnyOtherKind() {
        listOf(
            QuantityUnit.SquareMetre to QuantityUnit.Metre,
            QuantityUnit.SquareFoot to QuantityUnit.Kilogram,
            QuantityUnit.SquareYard to QuantityUnit.Litre,
            QuantityUnit.SquareMetre to QuantityUnit.Piece,
            QuantityUnit.SquareFoot to QuantityUnit.CubicFoot,
        ).forEach { (a, b) ->
            val viewModel = CompareViewModel(SavedStateHandle())
                .withOffers("1" to "1" to a, "2" to "1" to b)

            val state = viewModel.state.value
            assertTrue("$a vs $b", state.incompatibleUnits)
            assertNull("$a vs $b", state.outcome)
        }
    }

    @Test
    fun resetReturnsAreaUnitsToGramAndUndoRestoresThem() {
        val viewModel = CompareViewModel(SavedStateHandle())
            .withOffers("9" to "9" to QuantityUnit.SquareFoot, "29.99" to "1" to QuantityUnit.SquareYard)

        viewModel.resetComparison()
        assertEquals(QuantityUnit.Gram, viewModel.state.value.offers[0].quantityUnit)

        viewModel.undo()
        assertEquals(QuantityUnit.SquareFoot, viewModel.state.value.offers[0].quantityUnit)
        assertEquals(QuantityUnit.SquareYard, viewModel.state.value.offers[1].quantityUnit)
    }

    @Test
    fun savedAreaUnitIsRestoredAfterProcessDeath() {
        val handle = SavedStateHandle()
        CompareViewModel(handle)
            .withOffers("9" to "9" to QuantityUnit.SquareFoot, "29.99" to "1" to QuantityUnit.SquareYard)

        val restored = CompareViewModel(handle).state.value
        assertEquals(QuantityUnit.SquareFoot, restored.offers[0].quantityUnit)
        assertEquals(QuantityUnit.SquareYard, restored.offers[1].quantityUnit)
        assertTrue(restored.outcome is ComparisonOutcome.Winner)
    }

    private fun CompareViewModel.withOffers(
        vararg offers: Pair<Pair<String, String>, QuantityUnit>,
    ): CompareViewModel = apply {
        offers.forEachIndexed { index, (priceAndQuantity, unit) ->
            onPriceChange(index, priceAndQuantity.first)
            onQuantityChange(index, priceAndQuantity.second)
            onUnitChange(index, unit)
        }
    }

    /** Issue #56: 5 m @ 49 vs 250 cm @ 22 → B wins (8.80/m vs 9.80/m). */
    private fun CompareViewModel.withLengthExample(): CompareViewModel = apply {
        onPriceChange(0, "49")
        onQuantityChange(0, "5")
        onUnitChange(0, QuantityUnit.Metre)
        onPriceChange(1, "22")
        onQuantityChange(1, "250")
        onUnitChange(1, QuantityUnit.Centimetre)
    }
}
