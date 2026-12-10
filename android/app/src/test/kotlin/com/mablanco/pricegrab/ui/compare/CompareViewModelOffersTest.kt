package com.mablanco.pricegrab.ui.compare

import androidx.lifecycle.SavedStateHandle
import com.mablanco.pricegrab.core.model.ComparisonOutcome
import com.mablanco.pricegrab.core.model.QuantityUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

/** Feature 011: up to six offers and removal of any offer. */
class CompareViewModelOffersTest {

    @get:Rule
    val localeRule = EnUsLocaleRule()

    @Test
    fun addOfferStopsAtSix() {
        val viewModel = CompareViewModel(SavedStateHandle())

        repeat(10) { viewModel.addOffer() }

        assertEquals(MAX_OFFERS, viewModel.state.value.offers.size)
        assertEquals(6, MAX_OFFERS)
    }

    @Test
    fun cheapestOfSixWinsAgainstSecondCheapest() {
        val viewModel = CompareViewModel(SavedStateHandle()).withPrices("6", "5", "4", "3", "2", "1")

        val winner = viewModel.state.value.outcome as ComparisonOutcome.Winner

        assertEquals(5, winner.slotIndex)
        assertEquals(4, winner.secondSlotIndex)
    }

    @Test
    fun removingMiddleOfferShiftsTheRestAndRecomputes() {
        val viewModel = CompareViewModel(SavedStateHandle()).withPrices("1", "2", "3", "4", "5")

        viewModel.removeOffer(0)

        val state = viewModel.state.value
        assertEquals(listOf("2", "3", "4", "5"), state.offers.map { it.priceRaw })
        val winner = state.outcome as ComparisonOutcome.Winner
        assertEquals(0, winner.slotIndex)
        assertEquals(1, winner.secondSlotIndex)
    }

    @Test
    fun removingFilledOfferOffersUndoOfTheFullSet() {
        val viewModel = CompareViewModel(SavedStateHandle()).withPrices("1", "2", "3", "4", "5")

        viewModel.removeOffer(2)

        val undo = requireNotNull(viewModel.state.value.undoState)
        assertEquals(UndoReason.RemovedOffer(2), undo.reason)
        assertEquals(listOf("1", "2", "3", "4", "5"), undo.snapshot.slots.map { it.priceRaw })

        viewModel.undo()

        val state = viewModel.state.value
        assertEquals(listOf("1", "2", "3", "4", "5"), state.offers.map { it.priceRaw })
        assertNull(state.undoState)
    }

    @Test
    fun removingEmptyOfferHasNoUndoEvenWithAUnitChosen() {
        val viewModel = CompareViewModel(SavedStateHandle()).withPrices("1", "2")
        viewModel.addOffer()
        viewModel.onUnitChange(2, QuantityUnit.Kilogram)

        viewModel.removeOffer(2)

        assertEquals(2, viewModel.state.value.offers.size)
        assertNull(viewModel.state.value.undoState)
    }

    @Test
    fun removingAnEmptyOfferDropsAPendingUndo() {
        val viewModel = CompareViewModel(SavedStateHandle()).withPrices("1", "2", "3")
        viewModel.addOffer()
        viewModel.removeOffer(0)

        viewModel.removeOffer(2)

        assertNull(viewModel.state.value.undoState)
        assertEquals(listOf("2", "3"), viewModel.state.value.offers.map { it.priceRaw })
    }

    @Test
    fun typingAfterRemovalDropsTheUndo() {
        val viewModel = CompareViewModel(SavedStateHandle()).withPrices("1", "2", "3")
        viewModel.removeOffer(1)

        viewModel.onPriceChange(0, "9")

        assertNull(viewModel.state.value.undoState)
    }

    @Test
    fun resetAfterRemovalReplacesTheUndo() {
        val viewModel = CompareViewModel(SavedStateHandle()).withPrices("1", "2", "3")
        viewModel.removeOffer(1)

        viewModel.resetComparison()

        val undo = requireNotNull(viewModel.state.value.undoState)
        assertEquals(UndoReason.Reset, undo.reason)
        assertEquals(listOf("1", "3"), undo.snapshot.slots.map { it.priceRaw })
    }

    @Test
    fun removeIsANoOpAtTwoOffersOrOutOfRange() {
        val viewModel = CompareViewModel(SavedStateHandle()).withPrices("1", "2")

        viewModel.removeOffer(0)
        assertEquals(2, viewModel.state.value.offers.size)

        viewModel.addOffer()
        viewModel.removeOffer(3)
        viewModel.removeOffer(-1)
        assertEquals(3, viewModel.state.value.offers.size)
        assertNull(viewModel.state.value.undoState)
    }

    @Test
    fun resetAndUndoRestoreSixOffers() {
        val viewModel = CompareViewModel(SavedStateHandle()).withPrices("1", "2", "3", "4", "5", "6")

        viewModel.resetComparison()
        assertEquals(2, viewModel.state.value.offers.size)

        viewModel.undo()
        assertEquals(listOf("1", "2", "3", "4", "5", "6"), viewModel.state.value.offers.map { it.priceRaw })
    }

    @Test
    fun removalUndoSurvivesProcessDeath() {
        val handle = SavedStateHandle()
        CompareViewModel(handle).withPrices("1", "2", "3", "4").removeOffer(3)

        val restored = CompareViewModel(handle)

        assertEquals(listOf("1", "2", "3"), restored.state.value.offers.map { it.priceRaw })
        assertEquals(UndoReason.RemovedOffer(3), restored.state.value.undoState?.reason)
        restored.undo()
        assertEquals(listOf("1", "2", "3", "4"), restored.state.value.offers.map { it.priceRaw })
    }

    private fun CompareViewModel.withPrices(vararg prices: String): CompareViewModel = apply {
        prices.forEachIndexed { i, price ->
            if (i >= state.value.offers.size) addOffer()
            onPriceChange(i, price)
            onQuantityChange(i, "1")
        }
    }
}
