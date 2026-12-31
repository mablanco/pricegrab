package com.mablanco.pricegrab.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.math.BigDecimal

class OfferTest {

    @Test
    fun `zero price is allowed and yields zero unit price`() {
        val offer = Offer(price = BigDecimal.ZERO, quantity = BigDecimal("5"))
        assertEquals(0, BigDecimal.ZERO.compareTo(offer.unitPrice))
    }

    @Test
    fun `unit price is price divided by quantity at decimal64 precision`() {
        val offer = Offer(price = BigDecimal("2.50"), quantity = BigDecimal("500"))
        assertEquals(0, BigDecimal("0.005").compareTo(offer.unitPrice))
    }

    @Test
    fun `kilogram normalizes quantity to grams before unit price`() {
        val offer = Offer(
            price = BigDecimal("4.00"),
            quantity = BigDecimal("1"),
            quantityUnit = QuantityUnit.Kilogram,
        )
        assertEquals(0, BigDecimal("1000").compareTo(offer.quantityInBaseUnits))
        assertEquals(0, BigDecimal("0.004").compareTo(offer.unitPrice))
    }

    @Test
    fun `metre and centimetre normalize to the same base quantity`() {
        val inCentimetres = Offer(
            price = BigDecimal("22"),
            quantity = BigDecimal("250"),
            quantityUnit = QuantityUnit.Centimetre,
        )
        val inMetres = Offer(
            price = BigDecimal("22"),
            quantity = BigDecimal("2.5"),
            quantityUnit = QuantityUnit.Metre,
        )
        assertEquals(0, BigDecimal("250").compareTo(inMetres.quantityInBaseUnits))
        assertEquals(0, inCentimetres.quantityInBaseUnits.compareTo(inMetres.quantityInBaseUnits))
        assertEquals(0, BigDecimal("0.088").compareTo(inMetres.unitPrice))
        assertEquals(0, inCentimetres.unitPrice.compareTo(inMetres.unitPrice))
    }

    @Test
    fun `fractional quantity is supported`() {
        val offer = Offer(price = BigDecimal("1.00"), quantity = BigDecimal("0.5"))
        assertEquals(0, BigDecimal("2.00").compareTo(offer.unitPrice))
    }

    @Test
    fun `negative price is rejected`() {
        val ex = assertThrows(IllegalArgumentException::class.java) {
            Offer(price = BigDecimal("-0.01"), quantity = BigDecimal("1"))
        }
        assertEquals(true, ex.message!!.contains("price"))
    }

    @Test
    fun `zero quantity is rejected`() {
        val ex = assertThrows(IllegalArgumentException::class.java) {
            Offer(price = BigDecimal("1"), quantity = BigDecimal.ZERO)
        }
        assertEquals(true, ex.message!!.contains("quantity"))
    }

    @Test
    fun `negative quantity is rejected`() {
        assertThrows(IllegalArgumentException::class.java) {
            Offer(price = BigDecimal("1"), quantity = BigDecimal("-1"))
        }
    }

    @Test
    fun `pounds and ounces normalize to the same base quantity`() {
        val inPounds = Offer(BigDecimal("5.98"), BigDecimal("2"), QuantityUnit.Pound)
        val inOunces = Offer(BigDecimal("5.98"), BigDecimal("32"), QuantityUnit.Ounce)
        assertEquals(0, inPounds.quantityInBaseUnits.compareTo(inOunces.quantityInBaseUnits))
        assertEquals(0, inPounds.unitPrice.compareTo(inOunces.unitPrice))
    }

    @Test
    fun `gallon and fluid ounces normalize to the same base quantity`() {
        val inGallons = Offer(BigDecimal("3.99"), BigDecimal("1"), QuantityUnit.Gallon)
        val inFluidOunces = Offer(BigDecimal("3.99"), BigDecimal("128"), QuantityUnit.FluidOunce)
        assertEquals(0, inGallons.unitPrice.compareTo(inFluidOunces.unitPrice))
    }

    @Test
    fun `foot and inches normalize to the same base quantity`() {
        val inFeet = Offer(BigDecimal("12"), BigDecimal("8"), QuantityUnit.Foot)
        val inInches = Offer(BigDecimal("12"), BigDecimal("96"), QuantityUnit.Inch)
        assertEquals(0, inFeet.unitPrice.compareTo(inInches.unitPrice))
    }

    @Test
    fun `square feet and square metres normalize to the same base quantity`() {
        // 20 sq ft = 1.8580608 m²
        val inSquareFeet = Offer(BigDecimal("39.99"), BigDecimal("20"), QuantityUnit.SquareFoot)
        val inSquareMetres = Offer(BigDecimal("39.99"), BigDecimal("1.8580608"), QuantityUnit.SquareMetre)
        assertEquals(0, inSquareFeet.quantityInBaseUnits.compareTo(inSquareMetres.quantityInBaseUnits))
        assertEquals(0, inSquareFeet.unitPrice.compareTo(inSquareMetres.unitPrice))
    }

    @Test
    fun `cubic metre and a thousand litres normalize to the same base quantity`() {
        val inCubicMetres = Offer(BigDecimal("79"), BigDecimal("1"), QuantityUnit.CubicMetre)
        val inLitres = Offer(BigDecimal("79"), BigDecimal("1000"), QuantityUnit.Litre)
        assertEquals(0, inCubicMetres.unitPrice.compareTo(inLitres.unitPrice))
    }
}
