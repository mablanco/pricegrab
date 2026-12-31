# Research: Area and Bulk Volume Units (Feature 013)

## 1. What features 004, 009 and 012 already cover

**Decision**: Add `Dimension.Area`, six `QuantityUnit` values and six
`DisplayUnit` values; keep `PriceComparator`, `ComparisonGate`,
`OfferParser` and the ViewModel unchanged.

**Findings**:

- `Offer.unitPrice` and the gate are generic over units and kinds (012
  research §1). A new kind is rejected against the others automatically.
- `DisplayUnit` (012) already lets each unit name its savings unit, so
  "m³ shows per m³ even though it is volume" is one mapping per unit.
- The selector renders `QuantityUnit.entries` in declaration order and sizes
  itself to the widest code (#94).

**What is new**: the grouped menu (§4) and `Dimension.Area`.

## 2. Base units and exact factors

**Decision**:

| Unit | Kind | Base | Multiplier | Display unit |
|------|------|------|------------|--------------|
| SquareMetre | Area | cm² | 10000 | SquareMetre (10000) |
| SquareFoot | Area | cm² | 929.0304 | SquareFoot (929.0304) |
| SquareYard | Area | cm² | 8361.2736 | SquareYard (8361.2736) |
| CubicMetre | Volume | ml | 1000000 | CubicMetre (1000000) |
| CubicFoot | Volume | ml | 28316.846592 | CubicFoot (28316.846592) |
| CubicYard | Volume | ml | 764554.857984 | CubicYard (764554.857984) |

All follow from 1 in = 2.54 cm exactly, so they are exact decimals:
9 sq ft = 1 sq yd and 27 cu ft = 1 cu yd hold exactly.

**Rationale**: cm² for area mirrors cm for length: every multiplier ≥ 1 and
exact. ml stays the volume base, so m³ compares with L, fl oz and gal.

**Alternatives considered**: m² as the area base (fractional sq ft factor;
consistency loses); a separate bulk-volume kind (rejected by Marco: 1 m³ is
1000 L).

## 3. Display units

**Decision**: Each new unit is its own display unit. The winner decides
(012 FR-005): a litre offer beating an m³ offer shows per L; an m³ offer
winning shows per m³.

**Rationale**: Bulk materials are priced per m³ or per cu yd; per-litre or
per-gallon figures would be tiny and unlike any label. Carpet is priced per
sq yd and flooring per sq ft, so the two US area units also keep their own.

## 4. Grouped menu

**Decision**:

- Declare `QuantityUnit` in grouped order: g, kg, oz, lb | ml, L, fl oz, gal,
  m³, cu ft, cu yd | cm, m, in, ft | m², sq ft, sq yd | pcs.
- Declare `Dimension` in header order: Mass, Volume, Length, Area, Count.
- The menu iterates `QuantityUnit.entries.groupBy { it.dimension }` and
  emits a header before each group. A test pins that entries of one kind are
  contiguous, so the grouping cannot silently split.
- A header is a non-clickable `Text` styled as a label, with
  `semantics { heading() }`, and a test tag for tests.

**Rationale**: Material 3 has no built-in dropdown section header; a plain
labelled row with heading semantics is the usual pattern and keeps TalkBack
navigation by headings. Saved state stores names, so reordering is safe
(009 research §3).

**Alternatives considered**: dividers without labels (less clear); a
two-step picker (kind, then unit) — rejected as more taps for the common
g/kg case.

**Header strings**:

| Key | en | es | it |
|-----|----|----|----|
| `unit_group_mass` | Weight | Peso | Peso |
| `unit_group_volume` | Volume | Volumen | Volume |
| `unit_group_length` | Length | Longitud | Lunghezza |
| `unit_group_area` | Area | Superficie | Superficie |
| `unit_group_count` | Count | Unidades | Pezzi |

## 5. Codes and names per locale

| Unit | en code | es code | it code | en name | es name | it name |
|------|---------|---------|---------|---------|---------|---------|
| SquareMetre | m² | m² | m² | square metres | metros cuadrados | metri quadrati |
| SquareFoot | sq ft | pie² | ft² | square feet | pies cuadrados | piedi quadrati |
| SquareYard | sq yd | yd² | yd² | square yards | yardas cuadradas | iarde quadrate |
| CubicMetre | m³ | m³ | m³ | cubic metres | metros cúbicos | metri cubi |
| CubicFoot | cu ft | pie³ | ft³ | cubic feet | pies cúbicos | piedi cubi |
| CubicYard | cu yd | yd³ | yd³ | cubic yards | yardas cúbicas | iarde cubiche |

Savings templates follow the existing pattern, e.g. en "Save %1$s per sq ft
vs %2$s", es "Ahorras %1$s por pie² frente a %2$s", it "Risparmi %1$s per
ft² rispetto a %2$s" (full table in the contract).

`error_incompatible_units` gains area: en "…(weight, volume, length, area,
or count).", es "…(peso, volumen, longitud, superficie o unidades).", it
"…(peso, volume, lunghezza, superficie o unità).".

**Russian**: if the contributor's `values-ru` (#98) is in `main` when the
implementation PR is cut, it adds the Russian strings for everything above
(Marco, 2026-12-31: new strings are translated by us).

## 6. Rounding

Same presenter rule as 012 (at most six decimals, HALF_UP, trailing zeros
stripped). Example: 45.90 / 2.2 m² vs 39.99 / 20 sq ft gives a delta of
0.658803 per m².

## 7. Release

Target **0.1.18** / versionCode 19. If the Russian translation is merged
before the release cut, both ship together.
