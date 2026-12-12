# Data Model: US Customary Units (Feature 012)

Extends [`specs/009-length-units/data-model.md`](../009-length-units/data-model.md).
Only the deltas are listed.

## `Dimension` (enum, `core/model/Dimension.kt`)

Values unchanged (Mass, Volume, Length, Count). **`displayUnitScale` is
removed**; the display scale moves to `DisplayUnit`. `Dimension` only
decides which offers can be compared.

## `DisplayUnit` (new enum, `core/model/DisplayUnit.kt`)

The unit a savings figure is shown in.

| Value | `perBaseUnit` | Base | Savings string |
|-------|---------------|------|----------------|
| `Kilogram` | 1000 | g | `result_savings_per_kg` |
| `Litre` | 1000 | ml | `result_savings_per_L` |
| `Metre` | 100 | cm | `result_savings_per_m` |
| `Piece` | 1 | piece | `result_savings_per_piece` |
| `Pound` | 453.59237 | g | `result_savings_per_lb` (new) |
| `Gallon` | 3785.411784 | ml | `result_savings_per_gal` (new) |
| `Foot` | 30.48 | cm | `result_savings_per_ft` (new) |

Display delta = `perUnitDelta × displayUnit.perBaseUnit`.

## `QuantityUnit` (enum, `core/model/QuantityUnit.kt`)

Declaration order **is** the selector order (FR-001).

| # | Value | `dimension` | `toBaseMultiplier` | `displayUnit` | Code (en / es / it) | Status |
|---|-------|-------------|--------------------|---------------|---------------------|--------|
| 1 | `Gram` | Mass | 1 | Kilogram | g / gr / g | unchanged |
| 2 | `Kilogram` | Mass | 1000 | Kilogram | kg | unchanged |
| 3 | `Millilitre` | Volume | 1 | Litre | ml | unchanged |
| 4 | `Litre` | Volume | 1000 | Litre | L / l / L | unchanged |
| 5 | `Centimetre` | Length | 1 | Metre | cm | unchanged |
| 6 | `Metre` | Length | 100 | Metre | m | unchanged |
| 7 | **`Ounce`** | Mass | **28.349523125** | **Pound** | oz | **new** |
| 8 | **`Pound`** | Mass | **453.59237** | **Pound** | lb | **new** |
| 9 | **`FluidOunce`** | Volume | **29.5735295625** | **Gallon** | fl oz | **new** |
| 10 | **`Gallon`** | Volume | **3785.411784** | **Gallon** | gal | **new** |
| 11 | **`Inch`** | Length | **2.54** | **Foot** | in / pulg / in | **new** |
| 12 | **`Foot`** | Length | **30.48** | **Foot** | ft / pie / ft | **new** |
| 13 | `Piece` | Count | 1 | Piece | pcs / uds / pz | unchanged |

`QuantityUnit.DEFAULT` stays `Gram` (FR-002).

Invariant: `unit.displayUnit` is in the same measure kind as `unit`, and
the display unit's own factor equals `perBaseUnit` (e.g.
`Pound.toBaseMultiplier == DisplayUnit.Pound.perBaseUnit`).

## Derived values

- `Offer.quantityInBaseUnits` and `Offer.unitPrice`: formulas unchanged.
- Savings display unit = `offers[winner.slotIndex].quantityUnit.displayUnit`
  (replaces `resultDimension`). `null` when there is no winner.

## Validation rules

Unchanged: offers are comparable iff all `quantityUnit.dimension` are
equal. New pairs that are now comparable: any two of {g, kg, oz, lb}, any
two of {ml, L, fl oz, gal}, any two of {cm, m, in, ft}.

## State persistence

- `SavedStateHandle` keys unchanged; values are `QuantityUnit.name`
  (`"Ounce"`, `"Pound"`, `"FluidOunce"`, `"Gallon"`, `"Inch"`, `"Foot"`).
  Unknown names → `Gram`.
- Reset snapshot / undo and offer removal copy units as opaque enum values;
  no change.
