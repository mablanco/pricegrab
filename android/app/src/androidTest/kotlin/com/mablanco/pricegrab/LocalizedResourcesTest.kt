package com.mablanco.pricegrab

import android.content.res.Configuration
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Checks the translations in the installed APK, after `localeFilters` has
 * stripped resources. v0.1.15 shipped without Italian because the strings sat
 * in `values-it-rIT`, which the `it` filter drops.
 */
@RunWith(AndroidJUnit4::class)
class LocalizedResourcesTest {

    @Test
    fun spanishStringsAreShipped() {
        assertEquals("Añadir oferta", addOfferIn(Locale.forLanguageTag("es-ES")))
    }

    @Test
    fun italianStringsAreShipped() {
        assertEquals("Aggiungi offerta", addOfferIn(Locale.forLanguageTag("it-IT")))
    }

    @Test
    fun englishIsTheFallback() {
        assertEquals("Add offer", addOfferIn(Locale.forLanguageTag("de-DE")))
    }

    @Test
    fun usUnitCodesAreLocalized() {
        assertEquals("pie", stringIn(Locale.forLanguageTag("es-ES"), R.string.unit_code_ft))
        assertEquals("ft", stringIn(Locale.forLanguageTag("it-IT"), R.string.unit_code_ft))
        assertEquals("onzas líquidas", stringIn(Locale.forLanguageTag("es-ES"), R.string.unit_name_fluid_ounce))
        assertEquals("once liquide", stringIn(Locale.forLanguageTag("it-IT"), R.string.unit_name_fluid_ounce))
    }

    @Test
    fun areaAndBulkVolumeStringsAreLocalized() {
        assertEquals("pie²", stringIn(Locale.forLanguageTag("es-ES"), R.string.unit_code_sq_ft))
        assertEquals("Superficie", stringIn(Locale.forLanguageTag("es-ES"), R.string.unit_group_area))
        assertEquals("ft³", stringIn(Locale.forLanguageTag("it-IT"), R.string.unit_code_cu_ft))
    }

    private fun addOfferIn(locale: Locale): String = stringIn(locale, R.string.add_offer)

    private fun stringIn(locale: Locale, resId: Int): String {
        val target = InstrumentationRegistry.getInstrumentation().targetContext
        val config = Configuration(target.resources.configuration).apply { setLocale(locale) }
        return target.createConfigurationContext(config).getString(resId)
    }
}
