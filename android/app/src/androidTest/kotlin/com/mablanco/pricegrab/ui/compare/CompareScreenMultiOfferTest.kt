package com.mablanco.pricegrab.ui.compare

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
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

/**
 * Features 005 / 011: add and remove offers (up to six) and rank them.
 */
@RunWith(AndroidJUnit4::class)
class CompareScreenMultiOfferTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun coldLaunchShowsTwoOffersPlusAddWithoutRemove() {
        composeRule.onNodeWithTag("${TEST_TAG_OFFER_A}_price").assertIsDisplayed()
        composeRule.onNodeWithTag("${TEST_TAG_OFFER_B}_price").assertIsDisplayed()
        composeRule.onNodeWithTag("${TEST_TAG_OFFER_C}_price").assertDoesNotExist()
        composeRule.onNodeWithTag(TEST_TAG_ADD_OFFER).assertIsDisplayed().assertIsEnabled()
        composeRule.onNodeWithTag("${TEST_TAG_OFFER_A}_remove").assertDoesNotExist()
        composeRule.onNodeWithTag("${TEST_TAG_OFFER_B}_remove").assertDoesNotExist()
    }

    @Test
    fun addUpToSixOffersThenAddDisappears() {
        repeat(4) { composeRule.onNodeWithTag(TEST_TAG_ADD_OFFER).performScrollTo().performClick() }

        for (index in 0 until MAX_OFFERS) {
            composeRule.onNodeWithTag("${offerTestTag(index)}_price").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithText(composeRule.activity.offerName(index)).performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag("${offerTestTag(index)}_remove").assertIsDisplayed()
        }
        composeRule.onNodeWithTag(TEST_TAG_ADD_OFFER).assertDoesNotExist()
    }

    @Test
    fun cheapestOfSixWinsAgainstSecondCheapest() {
        repeat(4) { composeRule.onNodeWithTag(TEST_TAG_ADD_OFFER).performScrollTo().performClick() }
        listOf("6", "5", "4", "3", "2", "1").forEachIndexed { index, price ->
            composeRule.onNodeWithTag("${offerTestTag(index)}_price").performScrollTo().performTextInput(price)
            composeRule.onNodeWithTag("${offerTestTag(index)}_quantity").performTextInput("1")
        }

        val ctx = composeRule.activity
        composeRule.onNodeWithText(ctx.winnerHeadline(5)).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText(ctx.getString(R.string.result_savings_percent, "50"))
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun removingOfferCReturnsToTwoOffers() {
        composeRule.onNodeWithTag(TEST_TAG_ADD_OFFER).performClick()
        composeRule.onNodeWithTag("${TEST_TAG_OFFER_C}_remove").performClick()

        composeRule.onNodeWithTag("${TEST_TAG_OFFER_C}_price").assertDoesNotExist()
        composeRule.onNodeWithTag(TEST_TAG_ADD_OFFER).assertIsDisplayed()
        composeRule.onNodeWithTag("${TEST_TAG_OFFER_A}_remove").assertDoesNotExist()
    }

    @Test
    fun threeOffersShowsCheapestWinnerAndPerKgSavingsVsSecond() {
        // A=0.005, B=0.004, C=0.006 → B wins vs A by 0.001 (€1/kg), 20%
        composeRule.onNodeWithTag("offerA_price").performTextInput("2.50")
        composeRule.onNodeWithTag("offerA_quantity").performTextInput("500")
        composeRule.onNodeWithTag("offerB_price").performTextInput("4.00")
        composeRule.onNodeWithTag("offerB_quantity").performTextInput("1000")
        composeRule.onNodeWithTag(TEST_TAG_ADD_OFFER).performClick()
        composeRule.onNodeWithTag("offerC_price").performScrollTo().performTextInput("3.00")
        composeRule.onNodeWithTag("offerC_quantity").performTextInput("500")

        val ctx = composeRule.activity
        val headline = ctx.winnerHeadline(1)
        val savings = ctx.getString(
            R.string.result_savings_per_kg,
            ctx.expectedMoney("1"),
            ctx.offerName(0),
        )
        val percent = ctx.getString(R.string.result_savings_percent, "20")

        composeRule.onNodeWithText(headline).assertIsDisplayed()
        composeRule.onNodeWithText(savings).assertIsDisplayed()
        composeRule.onNodeWithText(percent).assertIsDisplayed()
        composeRule.onNodeWithTag(TEST_TAG_RESULT_SAVINGS_PERCENT).assertIsDisplayed()
    }

    @Test
    fun blankOfferCStillComparesAAndB() {
        composeRule.onNodeWithTag("offerA_price").performTextInput("2.50")
        composeRule.onNodeWithTag("offerA_quantity").performTextInput("500")
        composeRule.onNodeWithTag("offerB_price").performTextInput("4.00")
        composeRule.onNodeWithTag("offerB_quantity").performTextInput("1000")
        composeRule.onNodeWithTag(TEST_TAG_ADD_OFFER).performClick()

        val headline = composeRule.activity.winnerHeadline(1)
        composeRule.onNodeWithText(headline).assertIsDisplayed()
    }
}
