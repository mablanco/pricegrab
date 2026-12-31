package com.mablanco.pricegrab.core.model

import java.math.BigDecimal

/**
 * One selectable unit per offer quantity field. Maps to a [Dimension] and
 * a base-unit multiplier for normalizing shopper-entered quantities.
 * Declaration order is the selector order: grouped by [Dimension], in
 * [Dimension] order.
 */
enum class QuantityUnit {
    Gram,
    Kilogram,
    Ounce,
    Pound,
    Millilitre,
    Litre,
    FluidOunce,
    Gallon,
    CubicMetre,
    CubicFoot,
    CubicYard,
    Centimetre,
    Metre,
    Inch,
    Foot,
    SquareMetre,
    SquareFoot,
    SquareYard,
    Piece,
    ;

    val dimension: Dimension
        get() = when (this) {
            Gram, Kilogram, Ounce, Pound -> Dimension.Mass
            Millilitre, Litre, FluidOunce, Gallon, CubicMetre, CubicFoot, CubicYard -> Dimension.Volume
            Centimetre, Metre, Inch, Foot -> Dimension.Length
            SquareMetre, SquareFoot, SquareYard -> Dimension.Area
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
            SquareMetre -> BigDecimal("10000")
            SquareFoot -> BigDecimal("929.0304")
            SquareYard -> BigDecimal("8361.2736")
            CubicMetre -> BigDecimal("1000000")
            CubicFoot -> BigDecimal("28316.846592")
            CubicYard -> BigDecimal("764554.857984")
        }

    val displayUnit: DisplayUnit
        get() = when (this) {
            Gram, Kilogram -> DisplayUnit.Kilogram
            Millilitre, Litre -> DisplayUnit.Litre
            Centimetre, Metre -> DisplayUnit.Metre
            Ounce, Pound -> DisplayUnit.Pound
            FluidOunce, Gallon -> DisplayUnit.Gallon
            Inch, Foot -> DisplayUnit.Foot
            SquareMetre -> DisplayUnit.SquareMetre
            SquareFoot -> DisplayUnit.SquareFoot
            SquareYard -> DisplayUnit.SquareYard
            CubicMetre -> DisplayUnit.CubicMetre
            CubicFoot -> DisplayUnit.CubicFoot
            CubicYard -> DisplayUnit.CubicYard
            Piece -> DisplayUnit.Piece
        }

    companion object {
        val DEFAULT: QuantityUnit = Gram
    }
}
