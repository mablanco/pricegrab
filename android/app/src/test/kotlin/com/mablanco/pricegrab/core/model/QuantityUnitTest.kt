package com.mablanco.pricegrab.core.model

import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class QuantityUnitTest {

    @Test
    fun gramMapsToMassWithBaseMultiplierOne() {
        assertEquals(Dimension.Mass, QuantityUnit.Gram.dimension)
        assertEquals(0, BigDecimal.ONE.compareTo(QuantityUnit.Gram.toBaseMultiplier))
    }

    @Test
    fun kilogramMapsToMassWithBaseMultiplierOneThousand() {
        assertEquals(Dimension.Mass, QuantityUnit.Kilogram.dimension)
        assertEquals(0, BigDecimal("1000").compareTo(QuantityUnit.Kilogram.toBaseMultiplier))
    }

    @Test
    fun millilitreMapsToVolumeWithBaseMultiplierOne() {
        assertEquals(Dimension.Volume, QuantityUnit.Millilitre.dimension)
        assertEquals(0, BigDecimal.ONE.compareTo(QuantityUnit.Millilitre.toBaseMultiplier))
    }

    @Test
    fun litreMapsToVolumeWithBaseMultiplierOneThousand() {
        assertEquals(Dimension.Volume, QuantityUnit.Litre.dimension)
        assertEquals(0, BigDecimal("1000").compareTo(QuantityUnit.Litre.toBaseMultiplier))
    }

    @Test
    fun centimetreMapsToLengthWithBaseMultiplierOne() {
        assertEquals(Dimension.Length, QuantityUnit.Centimetre.dimension)
        assertEquals(0, BigDecimal.ONE.compareTo(QuantityUnit.Centimetre.toBaseMultiplier))
    }

    @Test
    fun metreMapsToLengthWithBaseMultiplierOneHundred() {
        assertEquals(Dimension.Length, QuantityUnit.Metre.dimension)
        assertEquals(0, BigDecimal("100").compareTo(QuantityUnit.Metre.toBaseMultiplier))
    }

    @Test
    fun ounceAndPoundMapToMassWithExactMultipliers() {
        assertEquals(Dimension.Mass, QuantityUnit.Ounce.dimension)
        assertEquals(Dimension.Mass, QuantityUnit.Pound.dimension)
        assertEquals(0, BigDecimal("28.349523125").compareTo(QuantityUnit.Ounce.toBaseMultiplier))
        assertEquals(0, BigDecimal("453.59237").compareTo(QuantityUnit.Pound.toBaseMultiplier))
    }

    @Test
    fun fluidOunceAndGallonMapToVolumeWithExactMultipliers() {
        assertEquals(Dimension.Volume, QuantityUnit.FluidOunce.dimension)
        assertEquals(Dimension.Volume, QuantityUnit.Gallon.dimension)
        assertEquals(0, BigDecimal("29.5735295625").compareTo(QuantityUnit.FluidOunce.toBaseMultiplier))
        assertEquals(0, BigDecimal("3785.411784").compareTo(QuantityUnit.Gallon.toBaseMultiplier))
    }

    @Test
    fun inchAndFootMapToLengthWithExactMultipliers() {
        assertEquals(Dimension.Length, QuantityUnit.Inch.dimension)
        assertEquals(Dimension.Length, QuantityUnit.Foot.dimension)
        assertEquals(0, BigDecimal("2.54").compareTo(QuantityUnit.Inch.toBaseMultiplier))
        assertEquals(0, BigDecimal("30.48").compareTo(QuantityUnit.Foot.toBaseMultiplier))
    }

    @Test
    fun usSubunitsAddUpExactly() {
        assertSameBase(QuantityUnit.Ounce, "16", QuantityUnit.Pound)
        assertSameBase(QuantityUnit.FluidOunce, "128", QuantityUnit.Gallon)
        assertSameBase(QuantityUnit.Inch, "12", QuantityUnit.Foot)
    }

    @Test
    fun savingsAreDisplayedInTheUnitSystemOfTheUnit() {
        val expected = mapOf(
            QuantityUnit.Gram to DisplayUnit.Kilogram,
            QuantityUnit.Kilogram to DisplayUnit.Kilogram,
            QuantityUnit.Millilitre to DisplayUnit.Litre,
            QuantityUnit.Litre to DisplayUnit.Litre,
            QuantityUnit.Centimetre to DisplayUnit.Metre,
            QuantityUnit.Metre to DisplayUnit.Metre,
            QuantityUnit.Ounce to DisplayUnit.Pound,
            QuantityUnit.Pound to DisplayUnit.Pound,
            QuantityUnit.FluidOunce to DisplayUnit.Gallon,
            QuantityUnit.Gallon to DisplayUnit.Gallon,
            QuantityUnit.Inch to DisplayUnit.Foot,
            QuantityUnit.Foot to DisplayUnit.Foot,
            QuantityUnit.Piece to DisplayUnit.Piece,
        )
        assertEquals(expected, QuantityUnit.entries.associateWith { it.displayUnit })
    }

    @Test
    fun displayUnitFactorsMatchTheirUnits() {
        val matching = mapOf(
            DisplayUnit.Kilogram to QuantityUnit.Kilogram,
            DisplayUnit.Litre to QuantityUnit.Litre,
            DisplayUnit.Metre to QuantityUnit.Metre,
            DisplayUnit.Piece to QuantityUnit.Piece,
            DisplayUnit.Pound to QuantityUnit.Pound,
            DisplayUnit.Gallon to QuantityUnit.Gallon,
            DisplayUnit.Foot to QuantityUnit.Foot,
        )
        assertEquals(DisplayUnit.entries.toSet(), matching.keys)
        matching.forEach { (display, unit) ->
            assertEquals(display.name, 0, unit.toBaseMultiplier.compareTo(display.perBaseUnit))
        }
    }

    @Test
    fun pieceMapsToCountWithBaseMultiplierOne() {
        assertEquals(Dimension.Count, QuantityUnit.Piece.dimension)
        assertEquals(0, BigDecimal.ONE.compareTo(QuantityUnit.Piece.toBaseMultiplier))
    }

    @Test
    fun selectorListsMetricThenUsUnitsThenPieces() {
        assertEquals(
            listOf(
                "Gram", "Kilogram", "Millilitre", "Litre", "Centimetre", "Metre",
                "Ounce", "Pound", "FluidOunce", "Gallon", "Inch", "Foot",
                "Piece",
            ),
            QuantityUnit.entries.map { it.name },
        )
    }

    @Test
    fun defaultUnitIsGram() {
        assertEquals(QuantityUnit.Gram, QuantityUnit.DEFAULT)
    }

    private fun assertSameBase(small: QuantityUnit, count: String, large: QuantityUnit) {
        val smallTotal = BigDecimal(count).multiply(small.toBaseMultiplier)
        assertEquals("$count $small vs 1 $large", 0, smallTotal.compareTo(large.toBaseMultiplier))
    }
}
