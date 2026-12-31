package com.mablanco.pricegrab.core.model

import java.math.BigDecimal

/**
 * The unit a savings figure is shown in: per kg, per lb, per L, … Each
 * [QuantityUnit] names its own, so the result follows the winning offer's
 * unit system.
 */
enum class DisplayUnit(
    /** How many base units (g, ml, cm, cm² or pieces) make one display unit. */
    val perBaseUnit: BigDecimal,
) {
    Kilogram(BigDecimal("1000")),
    Litre(BigDecimal("1000")),
    Metre(BigDecimal("100")),
    Piece(BigDecimal.ONE),
    Pound(BigDecimal("453.59237")),
    Gallon(BigDecimal("3785.411784")),
    Foot(BigDecimal("30.48")),
    SquareMetre(BigDecimal("10000")),
    SquareFoot(BigDecimal("929.0304")),
    SquareYard(BigDecimal("8361.2736")),
    CubicMetre(BigDecimal("1000000")),
    CubicFoot(BigDecimal("28316.846592")),
    CubicYard(BigDecimal("764554.857984")),
}
