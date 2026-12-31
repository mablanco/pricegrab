package com.mablanco.pricegrab.ui.compare

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mablanco.pricegrab.MainActivity
import com.mablanco.pricegrab.R
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CompareScreenUnitsTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun coldLaunchShowsGramUnitOnBothOffers() {
        val ctx = composeRule.activity
        val gramCode = ctx.getString(R.string.unit_code_g)

        composeRule.onNodeWithTag("${TEST_TAG_OFFER_A}_unit").assertIsDisplayed()
        composeRule.onNodeWithTag("${TEST_TAG_OFFER_B}_unit").assertIsDisplayed()
    }

    @Test
    fun canonicalMassScenarioShowsPerKgSavings() {
        composeRule.onNodeWithTag("offerA_price").performTextInput("2.50")
        composeRule.onNodeWithTag("offerA_quantity").performTextInput("500")
        composeRule.onNodeWithTag("offerB_price").performTextInput("4.00")
        composeRule.onNodeWithTag("offerB_quantity").performTextInput("1")
        composeRule.selectUnit("${TEST_TAG_OFFER_B}_unit", R.string.unit_name_kilogram)

        val ctx = composeRule.activity
        val winner = ctx.winnerHeadline(1)
        val savings = ctx.getString(
            R.string.result_savings_per_kg,
            ctx.expectedMoney("1"),
            ctx.offerName(0),
        )

        composeRule.onNodeWithText(winner).assertIsDisplayed()
        composeRule.onNodeWithText(savings).assertIsDisplayed()
    }

    @Test
    fun volumeScenarioShowsPerLSavings() {
        composeRule.onNodeWithTag("offerA_price").performTextInput("1.20")
        composeRule.onNodeWithTag("offerA_quantity").performTextInput("500")
        composeRule.selectUnit("${TEST_TAG_OFFER_A}_unit", R.string.unit_name_millilitre)
        composeRule.onNodeWithTag("offerB_price").performTextInput("2.00")
        composeRule.onNodeWithTag("offerB_quantity").performTextInput("1")
        composeRule.selectUnit("${TEST_TAG_OFFER_B}_unit", R.string.unit_name_litre)

        val ctx = composeRule.activity
        val savings = ctx.getString(
            R.string.result_savings_per_L,
            ctx.expectedMoney("0.4"),
            ctx.offerName(0),
        )
        composeRule.onNodeWithText(savings).assertIsDisplayed()
    }

    @Test
    fun countScenarioShowsPerPieceSavings() {
        composeRule.onNodeWithTag("offerA_price").performTextInput("3.00")
        composeRule.onNodeWithTag("offerA_quantity").performTextInput("6")
        composeRule.selectUnit("${TEST_TAG_OFFER_A}_unit", R.string.unit_name_piece)
        composeRule.onNodeWithTag("offerB_price").performTextInput("5.00")
        composeRule.onNodeWithTag("offerB_quantity").performTextInput("12")
        composeRule.selectUnit("${TEST_TAG_OFFER_B}_unit", R.string.unit_name_piece)

        val ctx = composeRule.activity
        val savings = ctx.getString(
            R.string.result_savings_per_piece,
            ctx.expectedMoney("0.083333"),
            ctx.offerName(0),
        )
        composeRule.onNodeWithText(savings).assertIsDisplayed()
    }

    @Test
    fun changingUnitRecomputesResultLive() {
        composeRule.onNodeWithTag("offerA_price").performTextInput("2.50")
        composeRule.onNodeWithTag("offerA_quantity").performTextInput("500")
        composeRule.onNodeWithTag("offerB_price").performTextInput("4.00")
        composeRule.onNodeWithTag("offerB_quantity").performTextInput("1")

        val winner = composeRule.activity.winnerHeadline(1)
        composeRule.onNodeWithText(winner).assertDoesNotExist()

        composeRule.selectUnit("${TEST_TAG_OFFER_B}_unit", R.string.unit_name_kilogram)
        composeRule.onNodeWithText(winner).assertIsDisplayed()
    }

    @Test
    fun lengthScenarioShowsPerMetreSavings() {
        // Issue #56: 5 m @ 49 vs 250 cm @ 22 → B wins (8.80/m vs 9.80/m).
        composeRule.onNodeWithTag("offerA_price").performTextInput("49")
        composeRule.onNodeWithTag("offerA_quantity").performTextInput("5")
        composeRule.selectUnit("${TEST_TAG_OFFER_A}_unit", R.string.unit_name_metre)
        composeRule.onNodeWithTag("offerB_price").performTextInput("22")
        composeRule.onNodeWithTag("offerB_quantity").performTextInput("250")
        composeRule.selectUnit("${TEST_TAG_OFFER_B}_unit", R.string.unit_name_centimetre)

        val ctx = composeRule.activity
        val savings = ctx.getString(
            R.string.result_savings_per_m,
            ctx.expectedMoney("1"),
            ctx.offerName(0),
        )
        val percent = ctx.getString(R.string.result_savings_percent, "10.2")

        composeRule.onNodeWithText(ctx.winnerHeadline(1)).assertIsDisplayed()
        composeRule.onNodeWithText(savings).assertIsDisplayed()
        composeRule.onNodeWithText(percent).assertIsDisplayed()
    }

    @Test
    fun ouncesVsPoundsShowsPerPoundSavings() {
        enterOffer(0, "3.49", "16", R.string.unit_name_ounce)
        enterOffer(1, "5.98", "2", R.string.unit_name_pound)

        val ctx = composeRule.activity
        composeRule.onNodeWithText(ctx.winnerHeadline(1)).assertIsDisplayed()
        composeRule.onNodeWithText(ctx.savingsLine(R.string.result_savings_per_lb, "0.5", 0))
            .assertIsDisplayed()
        composeRule.onNodeWithText(ctx.getString(R.string.result_savings_percent, "14.3"))
            .assertIsDisplayed()
    }

    @Test
    fun gallonVsFluidOuncesShowsPerGallonSavings() {
        enterOffer(0, "3.99", "1", R.string.unit_name_gallon)
        enterOffer(1, "2.29", "64", R.string.unit_name_fluid_ounce)

        val ctx = composeRule.activity
        composeRule.onNodeWithText(ctx.savingsLine(R.string.result_savings_per_gal, "0.59", 1))
            .assertIsDisplayed()
    }

    @Test
    fun feetVsInchesShowsPerFootSavings() {
        enterOffer(0, "12", "8", R.string.unit_name_foot)
        enterOffer(1, "14", "120", R.string.unit_name_inch)

        val ctx = composeRule.activity
        composeRule.onNodeWithText(ctx.savingsLine(R.string.result_savings_per_ft, "0.1", 0))
            .assertIsDisplayed()
    }

    @Test
    fun kilogramVsPoundsSavingsFollowTheWinner() {
        enterOffer(0, "10", "1", R.string.unit_name_kilogram)
        enterOffer(1, "8", "2", R.string.unit_name_pound)

        val ctx = composeRule.activity
        composeRule.onNodeWithText(ctx.savingsLine(R.string.result_savings_per_lb, "0.535924", 0))
            .assertIsDisplayed()

        composeRule.onNodeWithTag("offerA_price").performTextReplacement("4")
        composeRule.onNodeWithText(ctx.savingsLine(R.string.result_savings_per_kg, "4.81849", 1))
            .assertIsDisplayed()
    }

    @Test
    fun flooringSquareMetresVsSquareFeetShowsPerSquareMetreSavings() {
        enterOffer(0, "45.90", "2.2", R.string.unit_name_square_metre)
        enterOffer(1, "39.99", "20", R.string.unit_name_square_foot)

        val ctx = composeRule.activity
        composeRule.onNodeWithText(ctx.winnerHeadline(0)).assertIsDisplayed()
        composeRule.onNodeWithText(ctx.savingsLine(R.string.result_savings_per_m2, "0.658803", 1))
            .assertIsDisplayed()
        composeRule.onNodeWithText(ctx.getString(R.string.result_savings_percent, "3.1"))
            .assertIsDisplayed()
    }

    @Test
    fun concreteCubicYardVsCubicFeetShowsPerCubicYardSavings() {
        enterOffer(0, "150", "1", R.string.unit_name_cubic_yard)
        enterOffer(1, "5.98", "0.6", R.string.unit_name_cubic_foot)

        val ctx = composeRule.activity
        composeRule.onNodeWithText(ctx.winnerHeadline(0)).assertIsDisplayed()
        composeRule.onNodeWithText(ctx.savingsLine(R.string.result_savings_per_cu_yd, "119.1", 1))
            .assertIsDisplayed()
        composeRule.onNodeWithText(ctx.getString(R.string.result_savings_percent, "44.3"))
            .assertIsDisplayed()
    }

    @Test
    fun unitMenuGroupsUnitsByKindUnderHeaders() {
        composeRule.onNodeWithTag("${TEST_TAG_OFFER_A}_unit").performClick()
        val ctx = composeRule.activity
        val rows = listOf(
            "unit_group_mass",
            R.string.unit_name_gram,
            R.string.unit_name_kilogram,
            R.string.unit_name_ounce,
            R.string.unit_name_pound,
            "unit_group_volume",
            R.string.unit_name_millilitre,
            R.string.unit_name_litre,
            R.string.unit_name_fluid_ounce,
            R.string.unit_name_gallon,
            R.string.unit_name_cubic_metre,
            R.string.unit_name_cubic_foot,
            R.string.unit_name_cubic_yard,
            "unit_group_length",
            R.string.unit_name_centimetre,
            R.string.unit_name_metre,
            R.string.unit_name_inch,
            R.string.unit_name_foot,
            "unit_group_area",
            R.string.unit_name_square_metre,
            R.string.unit_name_square_foot,
            R.string.unit_name_square_yard,
            "unit_group_count",
            R.string.unit_name_piece,
        )
        val tops = rows.map { row ->
            val node = when (row) {
                is String -> composeRule.onNodeWithTag(row)
                else -> composeRule.onNodeWithContentDescription(ctx.getString(row as Int))
            }
            // boundsInRoot is clipped to the menu viewport; later rows sit below it.
            node.fetchSemanticsNode().positionInRoot.y
        }

        assertEquals(tops.sorted(), tops)
    }

    @Test
    fun tappingAGroupHeaderKeepsTheMenuOpenAndTheUnitUnchanged() {
        val ctx = composeRule.activity
        composeRule.onNodeWithTag("${TEST_TAG_OFFER_A}_unit").performClick()
        composeRule.onNodeWithTag("unit_group_area").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithContentDescription(ctx.getString(R.string.unit_name_square_metre))
            .assertIsDisplayed()
        composeRule.onNodeWithTag("${TEST_TAG_OFFER_A}_unit")
            .assert(hasText(ctx.getString(R.string.unit_code_g)))
    }

    private fun enterOffer(index: Int, price: String, quantity: String, @StringRes unitNameRes: Int) {
        val tag = offerTestTag(index)
        composeRule.onNodeWithTag("${tag}_price").performTextInput(price)
        composeRule.onNodeWithTag("${tag}_quantity").performTextInput(quantity)
        composeRule.selectUnit("${tag}_unit", unitNameRes)
    }

    private fun Context.savingsLine(@StringRes templateRes: Int, amount: String, versusIndex: Int): String =
        getString(templateRes, expectedMoney(amount), offerName(versusIndex))
}
