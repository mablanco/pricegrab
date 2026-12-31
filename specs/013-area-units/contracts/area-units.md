# Contract: Area and Bulk Volume Units

Pins behaviour for feature 013. **Extends**
[`specs/012-us-units/contracts/us-units.md`](../../012-us-units/contracts/us-units.md);
every rule there applies unless overridden here.

## Locations

```
android/app/src/main/kotlin/com/mablanco/pricegrab/core/model/Dimension.kt
android/app/src/main/kotlin/com/mablanco/pricegrab/core/model/DisplayUnit.kt
android/app/src/main/kotlin/com/mablanco/pricegrab/core/model/QuantityUnit.kt
android/app/src/main/kotlin/com/mablanco/pricegrab/ui/compare/CompareScreenUnits.kt
android/app/src/main/kotlin/com/mablanco/pricegrab/ui/compare/CompareScreenResult.kt
android/app/src/main/res/values{,-es,-it}/strings.xml   (+ values-ru if present)
```

## Model

- `Dimension.entries` = `[Mass, Volume, Length, Area, Count]`.
- `QuantityUnit.entries.map { it.name }` MUST equal
  `[Gram, Kilogram, Ounce, Pound, Millilitre, Litre, FluidOunce, Gallon,
  CubicMetre, CubicFoot, CubicYard, Centimetre, Metre, Inch, Foot,
  SquareMetre, SquareFoot, SquareYard, Piece]`.
- Units of one kind are contiguous and the kinds appear in `Dimension`
  order.
- `9 sq ft == 1 sq yd`, `27 cu ft == 1 cu yd`, `1 m³ == 1000 L` in base
  units, exactly.

## Comparison (no currency symbol set, en-US)

| Offers | Gate | Winner | Savings line | Percent |
|--------|------|--------|--------------|---------|
| A 45.90 / 2.2 **m²**, B 39.99 / 20 **sq ft** | Ready | A | Save 0.658803 per m² vs Offer B | 3.1% less |
| A 29.99 / 1 **sq yd**, B 35 / 1 **m²** | Ready | B | Save 0.867741 per m² vs Offer A | 2.4% less |
| A 9 / 9 **sq ft**, B 9 / 1 **sq yd** | Ready | Tie | — | — |
| A 4.99 / 50 **L**, B 79 / 1 **m³** | Ready | B | Save 20.8 per m³ vs Offer A | 20.8% less |
| A 150 / 1 **cu yd**, B 5.98 / 0.6 **cu ft** | Ready | A | Save 119.1 per cu yd vs Offer B | 44.3% less |
| A 54 / 27 **cu ft**, B 54 / 1 **cu yd** | Ready | Tie | — | — |
| **m²** vs **m**, **sq ft** vs **kg**, **sq yd** vs **L**, **m²** vs **pcs** | IncompatibleUnits | — | — | — |

## Savings templates

| `DisplayUnit` | Key | en | es | it |
|---------------|-----|----|----|----|
| SquareMetre | `result_savings_per_m2` | Save %1$s per m² vs %2$s | Ahorras %1$s por m² frente a %2$s | Risparmi %1$s per m² rispetto a %2$s |
| SquareFoot | `result_savings_per_sq_ft` | Save %1$s per sq ft vs %2$s | Ahorras %1$s por pie² frente a %2$s | Risparmi %1$s per ft² rispetto a %2$s |
| SquareYard | `result_savings_per_sq_yd` | Save %1$s per sq yd vs %2$s | Ahorras %1$s por yd² frente a %2$s | Risparmi %1$s per yd² rispetto a %2$s |
| CubicMetre | `result_savings_per_m3` | Save %1$s per m³ vs %2$s | Ahorras %1$s por m³ frente a %2$s | Risparmi %1$s per m³ rispetto a %2$s |
| CubicFoot | `result_savings_per_cu_ft` | Save %1$s per cu ft vs %2$s | Ahorras %1$s por pie³ frente a %2$s | Risparmi %1$s per ft³ rispetto a %2$s |
| CubicYard | `result_savings_per_cu_yd` | Save %1$s per cu yd vs %2$s | Ahorras %1$s por yd³ frente a %2$s | Risparmi %1$s per yd³ rispetto a %2$s |

## Selector copy and semantics

| Unit | Code key | en / es / it | Name key | en / es / it |
|------|----------|--------------|----------|--------------|
| SquareMetre | `unit_code_m2` | m² / m² / m² | `unit_name_square_metre` | square metres / metros cuadrados / metri quadrati |
| SquareFoot | `unit_code_sq_ft` | sq ft / pie² / ft² | `unit_name_square_foot` | square feet / pies cuadrados / piedi quadrati |
| SquareYard | `unit_code_sq_yd` | sq yd / yd² / yd² | `unit_name_square_yard` | square yards / yardas cuadradas / iarde quadrate |
| CubicMetre | `unit_code_m3` | m³ / m³ / m³ | `unit_name_cubic_metre` | cubic metres / metros cúbicos / metri cubi |
| CubicFoot | `unit_code_cu_ft` | cu ft / pie³ / ft³ | `unit_name_cubic_foot` | cubic feet / pies cúbicos / piedi cubi |
| CubicYard | `unit_code_cu_yd` | cu yd / yd³ / yd³ | `unit_name_cubic_yard` | cubic yards / yardas cúbicas / iarde cubiche |

## Group headers

| Kind | Key | en | es | it |
|------|-----|----|----|----|
| Mass | `unit_group_mass` | Weight | Peso | Peso |
| Volume | `unit_group_volume` | Volume | Volumen | Volume |
| Length | `unit_group_length` | Length | Longitud | Lunghezza |
| Area | `unit_group_area` | Area | Superficie | Superficie |
| Count | `unit_group_count` | Count | Unidades | Pezzi |

Headers: not clickable, `heading()` semantics, test tag
`unit_group_<kind>` (lowercase kind name).

## Incompatible-units message

| Locale | `error_incompatible_units` |
|--------|----------------------------|
| en | Both offers must use the same kind of measure (weight, volume, length, area, or count). |
| es | Ambas ofertas deben usar el mismo tipo de medida (peso, volumen, longitud, superficie o unidades). |
| it | Le offerte devono usare lo stesso tipo di misura (peso, volume, lunghezza, superficie o unità). |
