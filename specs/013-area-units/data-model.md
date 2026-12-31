# Data Model: Area and Bulk Volume Units (Feature 013)

Extends [`specs/012-us-units/data-model.md`](../012-us-units/data-model.md).
Only the deltas are listed.

## `Dimension` (enum, `core/model/Dimension.kt`)

Declaration order is the menu header order.

| Value | Header key | Status |
|-------|------------|--------|
| `Mass` | `unit_group_mass` | unchanged |
| `Volume` | `unit_group_volume` | unchanged |
| `Length` | `unit_group_length` | unchanged |
| **`Area`** | `unit_group_area` | **new** |
| `Count` | `unit_group_count` | unchanged |

## `DisplayUnit` (enum, `core/model/DisplayUnit.kt`)

New values (existing seven unchanged):

| Value | `perBaseUnit` | Base | Savings string |
|-------|---------------|------|----------------|
| `SquareMetre` | 10000 | cm² | `result_savings_per_m2` |
| `SquareFoot` | 929.0304 | cm² | `result_savings_per_sq_ft` |
| `SquareYard` | 8361.2736 | cm² | `result_savings_per_sq_yd` |
| `CubicMetre` | 1000000 | ml | `result_savings_per_m3` |
| `CubicFoot` | 28316.846592 | ml | `result_savings_per_cu_ft` |
| `CubicYard` | 764554.857984 | ml | `result_savings_per_cu_yd` |

## `QuantityUnit` (enum, `core/model/QuantityUnit.kt`)

Declaration order **is** the menu order (FR-002); units of one kind are
contiguous.

| # | Value | `dimension` | `toBaseMultiplier` | `displayUnit` | Status |
|---|-------|-------------|--------------------|---------------|--------|
| 1 | `Gram` | Mass | 1 | Kilogram | moved |
| 2 | `Kilogram` | Mass | 1000 | Kilogram | moved |
| 3 | `Ounce` | Mass | 28.349523125 | Pound | moved |
| 4 | `Pound` | Mass | 453.59237 | Pound | moved |
| 5 | `Millilitre` | Volume | 1 | Litre | moved |
| 6 | `Litre` | Volume | 1000 | Litre | moved |
| 7 | `FluidOunce` | Volume | 29.5735295625 | Gallon | moved |
| 8 | `Gallon` | Volume | 3785.411784 | Gallon | moved |
| 9 | **`CubicMetre`** | Volume | **1000000** | **CubicMetre** | **new** |
| 10 | **`CubicFoot`** | Volume | **28316.846592** | **CubicFoot** | **new** |
| 11 | **`CubicYard`** | Volume | **764554.857984** | **CubicYard** | **new** |
| 12 | `Centimetre` | Length | 1 | Metre | moved |
| 13 | `Metre` | Length | 100 | Metre | moved |
| 14 | `Inch` | Length | 2.54 | Foot | moved |
| 15 | `Foot` | Length | 30.48 | Foot | moved |
| 16 | **`SquareMetre`** | **Area** | **10000** | **SquareMetre** | **new** |
| 17 | **`SquareFoot`** | **Area** | **929.0304** | **SquareFoot** | **new** |
| 18 | **`SquareYard`** | **Area** | **8361.2736** | **SquareYard** | **new** |
| 19 | `Piece` | Count | 1 | Piece | unchanged |

`QuantityUnit.DEFAULT` stays `Gram`.

## Validation rules

Unchanged rule: offers are comparable iff all `quantityUnit.dimension` are
equal. Area units compare only among themselves; m³, cu ft and cu yd compare
with every volume unit.

## State persistence

`SavedStateHandle` keys unchanged; values are enum names (`"SquareFoot"`,
`"CubicYard"`, …). Reordering the enum does not affect restore.
