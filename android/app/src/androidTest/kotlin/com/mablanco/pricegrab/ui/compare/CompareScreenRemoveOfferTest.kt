package com.mablanco.pricegrab.ui.compare

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mablanco.pricegrab.MainActivity
import com.mablanco.pricegrab.R
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Feature 011 US2: remove any offer, with Undo when it had values. */
@RunWith(AndroidJUnit4::class)
class CompareScreenRemoveOfferTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun removingFilledOfferCRenamesTheRestAndOffersUndo() {
        fillOffers("1", "2", "3", "4", "5")

        composeRule.onNodeWithTag("offerC_remove").performScrollTo().performClick()

        composeRule.onNodeWithTag("offerE_price").assertDoesNotExist()
        composeRule.onNodeWithTag("offerC_price").assertTextContains("4")
        composeRule.onNodeWithTag("offerD_price").assertTextContains("5")
        val ctx = composeRule.activity
        composeRule.onNodeWithText(ctx.getString(R.string.offer_removed, ctx.offerName(2)))
            .assertIsDisplayed()

        composeRule.onNodeWithText(ctx.getString(R.string.undo_action)).performClick()

        composeRule.onNodeWithTag("offerC_price").assertTextContains("3")
        composeRule.onNodeWithTag("offerE_price").assertTextContains("5")
    }

    @Test
    fun removingEmptyOfferShowsNoSnackbar() {
        fillOffers("1", "2")
        composeRule.onNodeWithTag(TEST_TAG_ADD_OFFER).performClick()

        composeRule.onNodeWithTag("offerC_remove").performClick()

        val ctx = composeRule.activity
        composeRule.onNodeWithText(ctx.getString(R.string.offer_removed, ctx.offerName(2)))
            .assertDoesNotExist()
        composeRule.onNodeWithText(ctx.getString(R.string.undo_action)).assertDoesNotExist()
    }

    @Test
    fun focusMovesToTheOfferThatTookTheRemovedPlace() {
        fillOffers("1", "2", "3", "4")

        composeRule.onNodeWithTag("offerB_remove").performScrollTo().performClick()

        composeRule.onNodeWithTag("offerB_price").assertIsFocused().assertTextContains("3")
    }

    @Test
    fun removingTheLastOfferFocusesTheNewLastOne() {
        fillOffers("1", "2", "3")

        composeRule.onNodeWithTag("offerC_remove").performScrollTo().performClick()

        composeRule.onNodeWithTag("offerB_price").assertIsFocused()
    }

    private fun fillOffers(vararg prices: String) {
        prices.forEachIndexed { index, price ->
            if (index >= 2) composeRule.onNodeWithTag(TEST_TAG_ADD_OFFER).performScrollTo().performClick()
            composeRule.onNodeWithTag("${offerTestTag(index)}_price").performScrollTo().performTextInput(price)
            composeRule.onNodeWithTag("${offerTestTag(index)}_quantity").performTextInput("1")
        }
    }
}
