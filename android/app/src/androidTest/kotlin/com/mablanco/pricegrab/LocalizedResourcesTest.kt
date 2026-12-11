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

    private fun addOfferIn(locale: Locale): String {
        val target = InstrumentationRegistry.getInstrumentation().targetContext
        val config = Configuration(target.resources.configuration).apply { setLocale(locale) }
        return target.createConfigurationContext(config).getString(R.string.add_offer)
    }
}
