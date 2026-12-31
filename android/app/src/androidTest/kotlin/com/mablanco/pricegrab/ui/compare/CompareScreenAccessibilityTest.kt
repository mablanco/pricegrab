package com.mablanco.pricegrab.ui.compare

import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mablanco.pricegrab.MainActivity
import androidx.compose.ui.unit.dp
import com.mablanco.pricegrab.R
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Verifies FR-010 / Principle III (accessibility):
 * - every input has a localized content description so TalkBack can announce it;
 * - the result pane is marked as a polite live region so screen readers pick up
 *   updates when the user finishes typing.
 */
@RunWith(AndroidJUnit4::class)
class CompareScreenAccessibilityTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun inputFieldsExposeContentDescriptions() {
        val ctx = composeRule.activity
        val offerAName = ctx.offerName(0)
        val offerBName = ctx.offerName(1)

        composeRule.onNodeWithTag("offerA_price")
            .assert(hasContentDescriptionContaining(ctx.getString(R.string.cd_price_field, offerAName)))
        composeRule.onNodeWithTag("offerA_quantity")
            .assert(hasContentDescriptionContaining(ctx.getString(R.string.cd_quantity_field, offerAName)))
        composeRule.onNodeWithTag("offerA_quantity")
            .assert(hasContentDescriptionContaining(ctx.getString(R.string.unit_name_gram)))
        composeRule.onNodeWithTag("offerB_price")
            .assert(hasContentDescriptionContaining(ctx.getString(R.string.cd_price_field, offerBName)))
        composeRule.onNodeWithTag("offerB_quantity")
            .assert(hasContentDescriptionContaining(ctx.getString(R.string.cd_quantity_field, offerBName)))
    }

    @Test
    fun resultPaneIsAPoliteLiveRegion() {
        composeRule.onNodeWithTag("result").assertIsDisplayed()
        composeRule.onNodeWithTag("result").assert(
            SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite),
        )
    }

    @Test
    fun resultPaneAnnouncesHeadlineAndSavings() {
        composeRule.onNodeWithTag("offerA_price").performTextInput("2.50")
        composeRule.onNodeWithTag("offerA_quantity").performTextInput("500")
        composeRule.onNodeWithTag("offerB_price").performTextInput("4.00")
        composeRule.onNodeWithTag("offerB_quantity").performTextInput("1")
        composeRule.onNodeWithTag("${TEST_TAG_OFFER_B}_unit").performClick()
        val ctx = composeRule.activity
        composeRule.onNodeWithContentDescription(ctx.getString(R.string.unit_name_kilogram)).performClick()
        composeRule.waitForIdle()

        val headline = ctx.winnerHeadline(1)
        val savings = ctx.getString(
            R.string.result_savings_per_kg,
            ctx.expectedMoney("1"),
            ctx.offerName(0),
        )
        val percent = ctx.getString(R.string.result_savings_percent, "20")

        composeRule.onNodeWithTag("result").assert(hasContentDescriptionContaining(headline))
        composeRule.onNodeWithTag("result").assert(hasContentDescriptionContaining(savings))
        composeRule.onNodeWithTag("result").assert(hasContentDescriptionContaining(percent))
    }

    /**
     * US002 (T009): the Reset action surfaced in the top app bar must
     * carry a non-empty content description, the `Role.Button` semantic
     * role (so TalkBack reads "button" after the description), and the
     * disabled state exposed via `SemanticsProperties.Disabled` when the
     * form is empty.
     */
    @Test
    fun resetActionExposesContentDescriptionAndButtonRole() {
        val ctx = composeRule.activity
        val description = ctx.getString(R.string.reset_action_description)

        composeRule.onNodeWithTag(TEST_TAG_RESET).assertIsDisplayed()
        composeRule.onNodeWithTag(TEST_TAG_RESET)
            .assert(hasContentDescriptionContaining(description))
        composeRule.onNodeWithTag(TEST_TAG_RESET)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
    }

    @Test
    fun removeControlsNameTheirOfferAndAreFullSizeTargets() {
        composeRule.onNodeWithTag(TEST_TAG_ADD_OFFER).performClick()
        val ctx = composeRule.activity

        for (index in 0 until 3) {
            val description = ctx.getString(R.string.cd_remove_offer, ctx.offerName(index))
            composeRule.onNodeWithTag("${offerTestTag(index)}_remove")
                .assert(hasContentDescriptionContaining(description))
                .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
                .assertWidthIsAtLeast(48.dp)
                .assertHeightIsAtLeast(48.dp)
        }
    }

    @Test
    fun resetActionIsDisabledOnColdLaunch() {
        composeRule.onNodeWithTag(TEST_TAG_RESET).assertIsNotEnabled()
        composeRule.onNodeWithTag(TEST_TAG_RESET)
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Disabled))
    }

    /**
     * US003 / FR-002: the top app bar exposes the brand identity via a
     * brandmark glyph immediately followed by the plain-text "PriceGrab"
     * title. The glyph is purely decorative, so:
     *   - the merged semantic tree announces "PriceGrab" exactly once
     *     (TalkBack must not double-read the icon and the text);
     *   - the brandmark node carries no contentDescription of its own.
     */
    @Test
    fun topAppBarBrandingExposesTitleOnceAndBrandmarkIsDecorative() {
        val ctx = composeRule.activity
        val brand = ctx.getString(R.string.app_name)

        composeRule.onAllNodesWithText(brand).assertCountEquals(1)

        composeRule.onNodeWithTag(TEST_TAG_BRANDMARK).assertIsDisplayed()
        composeRule.onNodeWithTag(TEST_TAG_BRANDMARK).assert(
            SemanticsMatcher.keyNotDefined(SemanticsProperties.ContentDescription),
        )
    }

    /**
     * Feature 003 / US2 — the hero result card's headline carries the
     * `heading` semantics flag so TalkBack announces it as a heading
     * (not just as plain text). The savings body line stays a regular
     * `Text` (no heading flag) so the heading hierarchy on screen is:
     *   - top-app-bar title "PriceGrab" (Material 3 default heading)
     *   - in-content "Compare two offers" (plain titleLarge)
     *   - hero result headline (`heading()` semantic flag)
     */
    @Test
    fun heroResultHeadlineCarriesHeadingSemantics() {
        composeRule.onNodeWithTag("offerA_price").performTextInput("2.50")
        composeRule.onNodeWithTag("offerA_quantity").performTextInput("500")
        composeRule.onNodeWithTag("offerB_price").performTextInput("4.00")
        composeRule.onNodeWithTag("offerB_quantity").performTextInput("1000")

        composeRule.onNodeWithTag(TEST_TAG_HERO_RESULT).assertIsDisplayed()
        composeRule.onNodeWithTag(TEST_TAG_RESULT_TEXT).assert(
            SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading),
        )
        // The savings body line stays announceable via the live region's
        // contentDescription, but it should NOT itself be a heading — that
        // would force TalkBack into a two-level heading hierarchy inside
        // the same card and over-announce the result.
        composeRule.onNodeWithTag(TEST_TAG_RESULT_SAVINGS).assert(
            SemanticsMatcher.keyNotDefined(SemanticsProperties.Heading),
        )
        composeRule.onNodeWithTag(TEST_TAG_RESULT_SAVINGS_PERCENT).assertIsDisplayed()
        composeRule.onNodeWithTag(TEST_TAG_RESULT_SAVINGS_PERCENT).assert(
            SemanticsMatcher.keyNotDefined(SemanticsProperties.Heading),
        )
    }

    @Test
    fun lengthResultAnnouncesPerMetreSavingsAndUnitName() {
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
        composeRule.onNodeWithTag("offerA_quantity")
            .assert(hasContentDescriptionContaining(ctx.getString(R.string.unit_name_metre)))
        composeRule.onNodeWithTag("offerB_quantity")
            .assert(hasContentDescriptionContaining(ctx.getString(R.string.unit_name_centimetre)))
        composeRule.onNodeWithTag("result").assert(hasContentDescriptionContaining(savings))
    }

    @Test
    fun usUnitOptionsAnnounceFullNamesAndResultReadsPerPound() {
        val ctx = composeRule.activity
        composeRule.onNodeWithTag("${TEST_TAG_OFFER_A}_unit").performClick()
        listOf(R.string.unit_name_fluid_ounce, R.string.unit_name_foot).forEach { nameRes ->
            composeRule.onNodeWithContentDescription(ctx.getString(nameRes))
                .performScrollTo()
                .assertIsDisplayed()
        }
        composeRule.onNodeWithContentDescription(ctx.getString(R.string.unit_name_ounce))
            .performScrollTo()
            .performClick()

        composeRule.onNodeWithTag("offerA_price").performTextInput("3.49")
        composeRule.onNodeWithTag("offerA_quantity").performTextInput("16")
        composeRule.onNodeWithTag("offerB_price").performTextInput("5.98")
        composeRule.onNodeWithTag("offerB_quantity").performTextInput("2")
        composeRule.selectUnit("${TEST_TAG_OFFER_B}_unit", R.string.unit_name_pound)

        val savings = ctx.getString(
            R.string.result_savings_per_lb,
            ctx.expectedMoney("0.5"),
            ctx.offerName(0),
        )
        composeRule.onNodeWithTag("result").assert(hasContentDescriptionContaining(savings))
    }

    @Test
    fun unitGroupHeadersAreHeadingsAndAreaUnitsAnnounceFullNames() {
        val ctx = composeRule.activity
        composeRule.onNodeWithTag("${TEST_TAG_OFFER_A}_unit").performClick()
        listOf("unit_group_mass", "unit_group_volume", "unit_group_length", "unit_group_area", "unit_group_count")
            .forEach { tag ->
                composeRule.onNodeWithTag(tag)
                    .performScrollTo()
                    .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
                    .assert(SemanticsMatcher.keyNotDefined(SemanticsActions.OnClick))
            }
        listOf(R.string.unit_name_square_foot, R.string.unit_name_cubic_yard).forEach { nameRes ->
            composeRule.onNodeWithContentDescription(ctx.getString(nameRes))
                .performScrollTo()
                .assertIsDisplayed()
        }
    }
}
