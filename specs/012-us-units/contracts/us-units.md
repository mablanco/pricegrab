# Contract: US Customary Units

Pins behaviour for feature 012. **Extends**
[`specs/009-length-units/contracts/length-units.md`](../../009-length-units/contracts/length-units.md)
and [`specs/004-quantity-units/contracts/quantity-units.md`](../../004-quantity-units/contracts/quantity-units.md);
every rule there applies to the new units unless overridden here.

## Locations

```
android/app/src/main/kotlin/com/mablanco/pricegrab/core/model/Dimension.kt
android/app/src/main/kotlin/com/mablanco/pricegrab/core/model/DisplayUnit.kt   (new)
android/app/src/main/kotlin/com/mablanco/pricegrab/core/model/QuantityUnit.kt
android/app/src/main/kotlin/com/mablanco/pricegrab/ui/compare/ResultPresenter.kt
android/app/src/main/kotlin/com/mablanco/pricegrab/ui/compare/CompareScreen.kt
android/app/src/main/kotlin/com/mablanco/pricegrab/ui/compare/CompareScreenUnits.kt
android/app/src/main/kotlin/com/mablanco/pricegrab/ui/compare/CompareScreenResult.kt
android/app/src/main/res/values{,-es,-it}/strings.xml
```

No Android imports in `core/**` (unchanged rule).

## Model

```kotlin
enum class Dimension { Mass, Volume, Length, Count }

enum class DisplayUnit(val perBaseUnit: BigDecimal) {
    Kilogram(BigDecimal("1000")),
    Litre(BigDecimal("1000")),
    Metre(BigDecimal("100")),
    Piece(BigDecimal.ONE),
    Pound(BigDecimal("453.59237")),
    Gallon(BigDecimal("3785.411784")),
    Foot(BigDecimal("30.48")),
}

enum class QuantityUnit {
    Gram, Kilogram, Millilitre, Litre, Centimetre, Metre,
    Ounce, Pound, FluidOunce, Gallon, Inch, Foot,
    Piece;
    val dimension: Dimension
    val toBaseMultiplier: BigDecimal
    val displayUnit: DisplayUnit
}
```

- `QuantityUnit.entries.map { it.name }` MUST equal
  `[Gram, Kilogram, Millilitre, Litre, Centimetre, Metre, Ounce, Pound,
  FluidOunce, Gallon, Inch, Foot, Piece]`.
- `QuantityUnit.DEFAULT == Gram`.
- `16 oz`, `128 fl oz` and `12 in` normalise to exactly the same base
  quantity as `1 lb`, `1 gal` and `1 ft`.

## Presenter

```kotlin
ResultPresenter.present(
    outcome: ComparisonOutcome?,
    displayUnit: DisplayUnit?,
    locale: Locale,
): SavingsPresentation?
```

`perUnitDelta` is shown as `delta × displayUnit.perBaseUnit`, at most six
decimals, HALF_UP, trailing zeros stripped (unchanged rule). Returns `null`
for no outcome, a tie or a `null` display unit.

The screen passes the **winner's** `quantityUnit.displayUnit`.

## Comparison (no currency symbol set, en-US)

| Offers | Gate | Winner | Savings line | Percent |
|--------|------|--------|--------------|---------|
| A 3.49 / 16 **oz**, B 5.98 / 2 **lb** | Ready | B | Save 0.5 per lb vs Offer A | 14.3% less |
| A 3.99 / 1 **gal**, B 2.29 / 64 **fl oz** | Ready | A | Save 0.59 per gal vs Offer B | 12.9% less |
| A 12 / 8 **ft**, B 14 / 120 **in** | Ready | B | Save 0.1 per ft vs Offer A | 6.7% less |
| A 10 / 1 **kg**, B 8 / 2 **lb** | Ready | B | Save 0.535924 per lb vs Offer A | 11.8% less |
| A 4 / 1 **kg**, B 8 / 2 **lb** | Ready | A | Save 4.81849 per kg vs Offer B | 54.6% less |
| A 3 / 16 **oz**, B 3 / 1 **lb** | Ready | Tie | — | — |
| **oz** vs **fl oz**, **lb** vs **L**, **ft** vs **kg**, **gal** vs **pcs** | IncompatibleUnits | — | — | — |

Check for row 5: B = 8 / 0.90718474 kg = 8.818490… per kg; delta =
4.818490… → "4.81849" (six decimals, trailing zero stripped); percent = 4.81849 / 8.81849 = 54.6%.

## Savings templates

| `DisplayUnit` | Key | en | es | it |
|---------------|-----|----|----|----|
| Kilogram | `result_savings_per_kg` | unchanged | unchanged | unchanged |
| Litre | `result_savings_per_L` | unchanged | unchanged | unchanged |
| Metre | `result_savings_per_m` | unchanged | unchanged | unchanged |
| Piece | `result_savings_per_piece` | unchanged | unchanged | unchanged |
| Pound | `result_savings_per_lb` | Save %1$s per lb vs %2$s | Ahorras %1$s por lb frente a %2$s | Risparmi %1$s per lb rispetto a %2$s |
| Gallon | `result_savings_per_gal` | Save %1$s per gal vs %2$s | Ahorras %1$s por gal frente a %2$s | Risparmi %1$s per gal rispetto a %2$s |
| Foot | `result_savings_per_ft` | Save %1$s per ft vs %2$s | Ahorras %1$s por pie frente a %2$s | Risparmi %1$s per ft rispetto a %2$s |

## Selector copy and semantics

| Unit | Code key | en / es / it code | Name key | en / es / it name |
|------|----------|-------------------|----------|-------------------|
| Ounce | `unit_code_oz` | oz / oz / oz | `unit_name_ounce` | ounces / onzas / once |
| Pound | `unit_code_lb` | lb / lb / lb | `unit_name_pound` | pounds / libras / libbre |
| FluidOunce | `unit_code_fl_oz` | fl oz / fl oz / fl oz | `unit_name_fluid_ounce` | fluid ounces / onzas líquidas / once liquide |
| Gallon | `unit_code_gal` | gal / gal / gal | `unit_name_gallon` | gallons / galones / galloni |
| Inch | `unit_code_in` | in / pulg / in | `unit_name_inch` | inches / pulgadas / pollici |
| Foot | `unit_code_ft` | ft / pie / ft | `unit_name_foot` | feet / pies / piedi |

`error_incompatible_units` is unchanged in all locales.

## Saved state, reset, undo, remove

- A selected US unit survives rotation and process death (stored as enum
  name).
- Reset sets every unit to `Gram`; undo restores the US units.
- Removing an offer keeps the other offers' units.
