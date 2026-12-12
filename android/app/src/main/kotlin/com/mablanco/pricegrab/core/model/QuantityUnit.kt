package com.mablanco.pricegrab.core.model

import java.math.BigDecimal

/**
 * One selectable unit per offer quantity field. Maps to a [Dimension] and
 * a base-unit multiplier for normalizing shopper-entered quantities.
 * Declaration order is the selector order.
 */
enum class QuantityUnit {
    Gram,
    Kilogram,
    Millilitre,
    Litre,
    Centimetre,
    Metre,
    Ounce,
    Pound,
    FluidOunce,
    Gallon,
    Inch,
    Foot,
    Piece,
    ;

    val dimension: Dimension
        get() = when (this) {
            Gram, Kilogram, Ounce, Pound -> Dimension.Mass
            Millilitre, Litre, FluidOunce, Gallon -> Dimension.Volume
            Centimetre, Metre, Inch, Foot -> Dimension.Length
            Piece -> Dimension.Count
        }

    /**
     * Multiply the shopper-entered quantity to express it in base units.
     * US units use the exact international (1959) and US customary
     * definitions, so 16 oz, 128 fl oz and 12 in equal 1 lb, 1 gal and 1 ft.
     */
    val toBaseMultiplier: BigDecimal
        get() = when (this) {
            Gram, Millilitre, Centimetre, Piece -> BigDecimal.ONE
            Metre -> BigDecimal("100")
            Kilogram, Litre -> BigDecimal("1000")
            Ounce -> BigDecimal("28.349523125")
            Pound -> BigDecimal("453.59237")
            FluidOunce -> BigDecimal("29.5735295625")
            Gallon -> BigDecimal("3785.411784")
            Inch -> BigDecimal("2.54")
            Foot -> BigDecimal("30.48")
        }

    val displayUnit: DisplayUnit
        get() = when (this) {
            Gram, Kilogram -> DisplayUnit.Kilogram
            Millilitre, Litre -> DisplayUnit.Litre
            Centimetre, Metre -> DisplayUnit.Metre
            Ounce, Pound -> DisplayUnit.Pound
            FluidOunce, Gallon -> DisplayUnit.Gallon
            Inch, Foot -> DisplayUnit.Foot
            Piece -> DisplayUnit.Piece
        }

    companion object {
        val DEFAULT: QuantityUnit = Gram
    }
}
