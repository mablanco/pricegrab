package com.mablanco.pricegrab.core.model

/**
 * The physical kind of measure for a [QuantityUnit]. Two offers are
 * comparable only when both units map to the same dimension.
 */
enum class Dimension {
    Mass,
    Volume,
    Length,
    Area,
    Count,
}
