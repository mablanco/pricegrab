package com.mablanco.pricegrab.core.model

import java.math.BigDecimal

/**
 * The unit a savings figure is shown in: per kg, per lb, per L, … Each
 * [QuantityUnit] names its own, so the result follows the winning offer's
 * unit system.
 */
enum class DisplayUnit(
    /** How many base units (g, ml, cm or pieces) make one display unit. */
    val perBaseUnit: BigDecimal,
) {
    Kilogram(BigDecimal("1000")),
    Litre(BigDecimal("1000")),
    Metre(BigDecimal("100")),
    Piece(BigDecimal.ONE),
    Pound(BigDecimal("453.59237")),
    Gallon(BigDecimal("3785.411784")),
    Foot(BigDecimal("30.48")),
}
