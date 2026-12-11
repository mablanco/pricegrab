package com.mablanco.pricegrab.ui.settings

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.core.view.WindowCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mablanco.pricegrab.MainActivity
import com.mablanco.pricegrab.data.appearance.AppearancePreferencesRepository
import com.mablanco.pricegrab.ui.compare.TEST_TAG_SETTINGS_OPEN
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The status and navigation bar icons follow the in-app theme, not the
 * system dark mode: with the app forced to Dark on a light system, dark icons
 * would vanish against the dark top bar.
 */
@RunWith(AndroidJUnit4::class)
class SystemBarIconsTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun clearAppearancePreferences() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        runBlocking {
            AppearancePreferencesRepository(context).clear()
        }
        composeRule.waitForIdle()
    }

    @Test
    fun barIconsFollowTheInAppTheme() {
        composeRule.onNodeWithTag(TEST_TAG_SETTINGS_OPEN).performClick()

        composeRule.onNodeWithTag(TEST_TAG_THEME_DARK).performClick()
        composeRule.waitForIdle()
        assertLightBarIcons(false)

        composeRule.onNodeWithTag(TEST_TAG_THEME_LIGHT).performClick()
        composeRule.waitForIdle()
        assertLightBarIcons(true)
    }

    private fun assertLightBarIcons(expected: Boolean) {
        composeRule.runOnUiThread {
            val window = composeRule.activity.window
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            assertEquals(expected, controller.isAppearanceLightStatusBars)
            assertEquals(expected, controller.isAppearanceLightNavigationBars)
        }
    }
}
