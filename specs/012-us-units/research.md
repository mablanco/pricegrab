# Research: US Customary Units (Feature 012)

## 1. What the 004 / 009 model already covers

**Decision**: Add six `QuantityUnit` values to the existing measure kinds;
keep `PriceComparator`, `ComparisonGate`, `OfferParser` and the ViewModel
unchanged.

**Findings**:

- `Offer.quantityInBaseUnits = quantity × toBaseMultiplier` and
  `unitPrice = price / quantityInBaseUnits` (DECIMAL64) do not care whether
  the multiplier is an integer.
- The gate compares `quantityUnit.dimension`, so oz/lb join Mass,
  fl oz/gal join Volume and in/ft join Length with no gate change, and
  kg vs lb is comparable.
- The selector is built from `QuantityUnit.entries`; saved state stores
  `QuantityUnit.name` with a `Gram` fallback, so new names round-trip.

**What does not fit**: the savings display unit. Today it is one per
measure kind (`Dimension.displayUnitScale`: kg, L, m, piece) and the
savings template is chosen from the `Dimension`. With US units the display
unit depends on the winner's unit system (spec FR-005), which a
`Dimension` cannot express.

## 2. Modelling the display unit

**Decision**: New enum `DisplayUnit(perBaseUnit)` in `core/model`:
`Kilogram(1000)`, `Litre(1000)`, `Metre(100)`, `Piece(1)`,
`Pound(453.59237)`, `Gallon(3785.411784)`, `Foot(30.48)`.
`QuantityUnit.displayUnit` maps each unit to one of them. The UI passes the
**winner's** `displayUnit` to `ResultPresenter` and picks the savings
template from it. `Dimension.displayUnitScale` is removed.

**Rationale**:

- The rule "savings follow the winner's unit system" becomes data on each
  unit; no `if (isUs)` branches in the UI.
- An exhaustive `when` over `DisplayUnit` picks the template, so a future
  unit that adds a display unit fails to compile until it gets a string.
- `Dimension` goes back to being only "what can be compared with what".

**Alternatives considered**:

- `QuantityUnit.unitSystem` + `Dimension.displayUnitFor(system)` — two
  lookups and a 2-D table for the same result; rejected.
- Reusing `QuantityUnit` as the display unit (`Kilogram`, `Pound`, …) —
  `Piece` and the per-kg strings work, but the template `when` would need
  an `else` branch for the six units that are never display units; rejected
  for losing exhaustiveness.
- Keeping metric display always (convert lb to kg) — rejected by Marco: US
  shoppers think per lb.

## 3. Base units and exact factors

**Decision**: Keep the base units g, ml, cm. New multipliers:

| Unit | Base | Multiplier | Source |
|------|------|------------|--------|
| Ounce | g | 28.349523125 | international avoirdupois ounce (1959) |
| Pound | g | 453.59237 | international pound (1959) |
| FluidOunce | ml | 29.5735295625 | US customary fluid ounce |
| Gallon | ml | 3785.411784 | US liquid gallon (231 in³) |
| Inch | cm | 2.54 | international inch (1959) |
| Foot | cm | 30.48 | 12 in |

All are exact decimals, so `BigDecimal("…")` holds them with no rounding,
and 16 oz = 1 lb, 128 fl oz = 1 gal, 12 in = 1 ft hold exactly (spec edge
case: 16 oz vs 1 lb at the same price is a tie).

**Rationale**: Changing the base unit (e.g. to the ounce) would change every
metric result's intermediate values and the existing tests for no gain.
Non-integer multipliers are fine: `unitPrice` is already a DECIMAL64
division.

## 4. Rounding across systems

**Findings**: In a kg vs lb comparison the delta is computed per gram, then
multiplied by 453.59237 for display. DECIMAL64 keeps 16 significant
digits; the presenter rounds to at most six decimals (HALF_UP), so
16 oz @ 3.49 vs 2 lb @ 5.98 renders "0.5", not "0.4999999999".
Mixed-system deltas can show six decimals (10/kg vs 4/lb → "0.535924");
this is the existing presenter rule and is accepted in the spec edge
cases.

## 5. Selector order and size

**Decision**: g, kg, ml, L, cm, m, oz, lb, fl oz, gal, in, ft, pcs.

**Rationale**: Metric first (the default users today), US units grouped by
measure kind in the same order (mass, volume, length), pcs last as the
generic fallback (009 research §3). Saved state uses names, so reordering is
safe.

**Findings**: 13 items × 48 dp = 624 dp. `ExposedDropdownMenu` limits its
height to the window and scrolls, so the list stays usable on small
screens; the instrumented order test must scroll to reach `pcs`.

## 6. Widest code: `fl oz`

**Risk**: `UNIT_SELECTOR_WIDTH` (100 dp) was sized for three letters
(`uds`). `fl oz` is five characters with a space.

**Decision**: Keep `fl oz` (the label on US packaging) and check it in the
compact-row and 200% tests first. If it clips, widen the selector only as
far as the test shows is needed and recheck the 006 adaptive layout
breakpoints. A shorter code (`floz`) is the fallback only if widening
breaks the compact row.

## 7. Codes and names per locale

| Unit | en code | es code | it code | en name | es name | it name |
|------|---------|---------|---------|---------|---------|---------|
| Ounce | oz | oz | oz | ounces | onzas | once |
| Pound | lb | lb | lb | pounds | libras | libbre |
| FluidOunce | fl oz | fl oz | fl oz | fluid ounces | onzas líquidas | once liquide |
| Gallon | gal | gal | gal | gallons | galones | galloni |
| Inch | in | pulg | in | inches | pulgadas | pollici |
| Foot | ft | pie | ft | feet | pies | piedi |

Savings templates:

| Key | en | es | it |
|-----|----|----|----|
| `result_savings_per_lb` | Save %1$s per lb vs %2$s | Ahorras %1$s por lb frente a %2$s | Risparmi %1$s per lb rispetto a %2$s |
| `result_savings_per_gal` | Save %1$s per gal vs %2$s | Ahorras %1$s por gal frente a %2$s | Risparmi %1$s per gal rispetto a %2$s |
| `result_savings_per_ft` | Save %1$s per ft vs %2$s | Ahorras %1$s por pie frente a %2$s | Risparmi %1$s per ft rispetto a %2$s |

**Rationale**: `oz`, `lb`, `fl oz` and `gal` are the usual abbreviations
in Spanish too. "in" reads as an English word in Spanish, so `pulg` and
`pie` are used, the usual Spanish abbreviations for inch and foot. Italian
technical usage keeps `in` and `ft`. `error_incompatible_units` is
unchanged: the measure kinds are the same four.

## 8. Accessibility

**Decision**: Same as 009 research §5: options expose the full unit name as
content description; the result live region reads the visible savings line
("per lb"). No a11y-only variants.

## 9. Release and versioning

**Decision**: Release prep targets **0.1.17** / versionCode 18. Stay on
0.1.x unless Marco decides otherwise. The store listing descriptions (en,
es, it) mention the US units in the same release-prep PR.
