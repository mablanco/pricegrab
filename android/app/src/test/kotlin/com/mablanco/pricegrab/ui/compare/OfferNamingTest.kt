package com.mablanco.pricegrab.ui.compare

import org.junit.Assert.assertEquals
import org.junit.Test

class OfferNamingTest {

    @Test
    fun lettersAndTagsFollowThePosition() {
        assertEquals(listOf("A", "B", "C", "D", "E", "F"), (0 until MAX_OFFERS).map(::offerLetter))
        assertEquals("offerA", offerTestTag(0))
        assertEquals("offerF", offerTestTag(5))
    }

    @Test(expected = IllegalArgumentException::class)
    fun indexPastTheLimitIsRejected() {
        offerLetter(MAX_OFFERS)
    }

    @Test(expected = IllegalArgumentException::class)
    fun negativeIndexIsRejected() {
        offerLetter(-1)
    }
}
