# Feature Specification: US Customary Units (oz, lb, fl oz, gal, in, ft)

**Feature Branch**: `012-us-units`
**Created**: 2026-12-12
**Status**: Planning (2026-12-12) — plan, research, data-model,
contracts, quickstart and tasks on branch `012-us-units` (PR AU)
**Input**: GitHub issue #75: "Adding US Customary Units, especially oz,
lb, in, and ft, would be helpful so I don't have to convert first. Square
foot and cubic foot (or even cubic yard) would be helpful for flooring and
construction materials (like concrete)." Product decisions (Marco,
2026-12-12): savings follow the winning offer's unit system; US units are
always listed, after the metric ones; fl oz and gal are included.

## User Scenarios & Testing *(mandatory)*

### User Story 1 — Compare offers priced in US units (Priority: P1)

A shopper in the US compares a 16 oz bag of coffee for 3.49 with a 2 lb
bag for 5.98, or a gallon of milk with a 64 fl oz carton, or two boards
priced by the foot. Today PriceGrab only offers metric units, so the
shopper must convert first. After this feature each unit selector also
offers **oz, lb, fl oz, gal, in** and **ft**, and the savings line uses US
units when a US-unit offer wins: **per lb**, **per gal** or **per ft**.

**Why this priority**: It is the request in issue #75 and the whole
feature.

**Independent Test**: On a cold install, set Offer A to 3.49 for 16 **oz**
and Offer B to 5.98 for 2 **lb**, and verify that Offer B wins with
"Save 0.5 per lb vs Offer A" and "14.3% less", with no manual conversion.

**Acceptance Scenarios**:

1. **Given** an empty Compare screen,
   **When** the shopper opens any offer's unit selector,
   **Then** the list is g, kg, ml, L, cm, m, oz, lb, fl oz, gal, in, ft,
   pcs, and the default unit is still **grams (`g`)**.
2. **Given** Offer A = 3.49 for 16 **oz** and Offer B = 5.98 for 2 **lb**,
   **When** the comparison completes,
   **Then** Offer B is cheaper, the savings line reads "Save 0.5 per lb vs
   Offer A" and the percent line reads "14.3% less".
3. **Given** Offer A = 3.99 for 1 **gal** and Offer B = 2.29 for 64
   **fl oz**,
   **When** the comparison completes,
   **Then** Offer A wins with "Save 0.59 per gal vs Offer B" and "12.9%
   less".
4. **Given** Offer A = 12.00 for 8 **ft** and Offer B = 14.00 for 120
   **in**,
   **When** the comparison completes,
   **Then** Offer B wins with "Save 0.1 per ft vs Offer A" and "6.7% less".
5. **Given** three or more offers (features 005 and 011) all in US mass
   units,
   **When** the comparison completes,
   **Then** the cheapest per pound wins and savings are named vs the
   second-cheapest, exactly as for metric units.

---

### User Story 2 — Mix metric and US units of the same kind (Priority: P1)

Imported products are often labelled in both systems, and a store may
price one pack in grams and another in ounces. A shopper can compare a
1 kg pack with a 2 lb pack directly. The savings line uses the unit system
of the **winning** offer.

**Why this priority**: Weight is weight: blocking kg vs lb would be a
wrong error, and choosing the display unit is the design question raised
in the issue thread.

**Independent Test**: Offer A = 10.00 for 1 **kg**, Offer B = 8.00 for
2 **lb**: Offer B wins and the savings line names **per lb**. Swap the
prices so the kg offer wins: the line names **per kg**.

**Acceptance Scenarios**:

1. **Given** Offer A = 10.00 for 1 **kg** and Offer B = 8.00 for 2 **lb**,
   **When** the comparison completes,
   **Then** Offer B wins (4.00 per lb vs 4.54 per lb) and the savings line
   reads "Save 0.535924 per lb vs Offer A".
2. **Given** Offer A = 4.00 for 1 **kg** and Offer B = 8.00 for 2 **lb**,
   **When** the comparison completes,
   **Then** Offer A wins and the savings line names **per kg**.
3. **Given** any US unit and a metric unit of a different kind (e.g. **lb**
   vs **L**, **ft** vs **kg**, **gal** vs **pcs**),
   **When** all numeric fields are valid,
   **Then** no winner is shown and the existing incompatible-units message
   appears (weight, volume, length or count).
4. **Given** **oz** (weight) and **fl oz** (volume),
   **When** all numeric fields are valid,
   **Then** they are incompatible, like g vs ml.

---

### User Story 3 — Accessible, localized US units (Priority: P2)

The new options must be announced and labelled correctly in English,
Spanish and Italian for TalkBack users and fit the compact offer row at
large font sizes.

**Why this priority**: Constitution principles II (accessibility) and III
(i18n) are release blockers for any new control or copy.

**Independent Test**: With TalkBack on, in each locale, select `lb` on an
offer and complete a winning comparison; the option announces the full
unit name ("pounds" / "libras" / "libbre") and the result announces the
visible savings line with "per lb" / "por lb".

**Acceptance Scenarios**:

1. **Given** TalkBack is enabled,
   **When** focus lands on a US unit option,
   **Then** the announcement is the full unit name (ounces, pounds, fluid
   ounces, gallons, inches, feet; ES onzas, libras, onzas líquidas,
   galones, pulgadas, pies; IT once, libbre, once liquide, galloni,
   pollici, piedi).
2. **Given** the device locale is `es-ES`,
   **When** the unit selector is open,
   **Then** inches and feet show as `pulg` and `pie`; the other US codes
   are the same as in English.
3. **Given** system font scale at 200%,
   **When** an offer uses `fl oz` (the widest new code),
   **Then** the offer row behaves as today (adaptive layout from feature
   006), with no clipped unit label.

---

### Edge Cases

- **Reset / Undo (feature 002)**: US units are cleared to the default
  (`g`) on reset and restored by undo, like every other unit.
- **Remove offer (feature 011)**: removing an offer keeps the other
  offers' US units.
- **Process death / rotation**: a selected US unit survives configuration
  changes and process death.
- **Unknown saved unit**: saved state with an unrecognised unit name falls
  back to the default unit (current behaviour).
- **Exact conversions**: 16 oz = 1 lb, 128 fl oz = 1 gal and 12 in = 1 ft
  exactly, so 16 oz @ 3.00 vs 1 lb @ 3.00 is a **tie**.
- **Tie across systems**: a tie between kg and lb is possible only when
  the unit prices are exactly equal; no rounding tolerance is added.
- **Free offer**: zero-price semantics unchanged; the savings line still
  names the winner's display unit.
- **Long savings figures**: mixed-system savings can have many decimals
  (0.535924); they use the existing rule of at most six decimals with
  trailing zeros stripped.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Each offer's unit selector MUST add **oz, lb, fl oz, gal, in,
  ft**, so the full list is **g, kg, ml, L, cm, m, oz, lb, fl oz, gal, in,
  ft, pcs** in that order.
- **FR-002**: The default unit on cold launch, for new offers and after
  Reset MUST stay **g**.
- **FR-003**: The new units MUST belong to the existing measure kinds:
  oz and lb to weight, fl oz and gal to volume, in and ft to length. They
  MUST use the exact international definitions: 1 oz = 28.349523125 g,
  1 lb = 453.59237 g, 1 US fl oz = 29.5735295625 ml, 1 US gal =
  3785.411784 ml, 1 in = 2.54 cm, 1 ft = 30.48 cm.
- **FR-004**: Offers of the same measure kind MUST be comparable whatever
  their unit system; mixing measure kinds MUST still be rejected with the
  existing incompatible-units message (unchanged text).
- **FR-005**: The savings line MUST be expressed in the display unit of
  the **winning** offer's unit system: **per kg / per L / per m** when the
  winner uses a metric unit, **per lb / per gal / per ft** when it uses a
  US unit, and **per piece** for count.
- **FR-006**: The percent line, tie handling, multi-offer behaviour, hero
  card and currency symbol (features 005, 008, 010, 011) MUST work for US
  units exactly as for metric units.
- **FR-007**: Unit codes, accessible names and the three new savings lines
  MUST exist in `en`, `es` and `it`; TalkBack MUST announce the full unit
  name on the unit options and read the visible savings line in the
  result.
- **FR-008**: No new permissions, network access, settings or persisted
  data; existing reset, undo, remove and saved-state behaviour extends to
  the new units.

### Key Entities

- **QuantityUnit**: gains Ounce, Pound, FluidOunce, Gallon, Inch and Foot,
  each mapped to an existing measure kind with an exact factor to its base
  unit (g, ml, cm).
- **Display unit**: the unit a savings figure is expressed in. Each
  selectable unit names its display unit: kg for g and kg, lb for oz and
  lb, L for ml and L, gal for fl oz and gal, m for cm and m, ft for in and
  ft, piece for pcs. Replaces "one display unit per measure kind".

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A tester completes the 16 oz vs 2 lb, 1 gal vs 64 fl oz and
  8 ft vs 120 in scenarios in English and sees the per lb, per gal and per
  ft savings lines above, with no manual conversion.
- **SC-002**: In a kg vs lb comparison the savings line follows the
  winner: per lb when the lb offer wins, per kg when the kg offer wins.
- **SC-003**: Every pairing of a US unit with a unit of another measure
  kind shows no winner and the incompatible-units message.
- **SC-004**: TalkBack and 200% font-scale smoke tests pass on a real
  device for the new options and result copy, in `en`, `es` and `it`, with
  no regression on metric units.
- **SC-005**: All existing unit, compare, reset/undo, remove and
  multi-offer tests stay green; new tests cover the six conversions, the
  winner-based display unit and the new strings.
- **SC-006**: Cold start and offline behaviour are unchanged
  (constitution IV).

## Assumptions

- **Unit set**: oz, lb, in, ft from the issue, plus fl oz and gal so US
  volume can be compared (decided by Marco). Yards, quarts, pints and
  cups are left out: they are rare on shelf labels compared with gal and
  fl oz, and each can be added later as one more enum value.
- **US definitions**: fluid ounce and gallon are the **US** units, not the
  imperial (UK) ones. The selector shows the plain codes; the changelog
  and store listing say "US".
- **Display per lb / gal / ft**: mirrors US shelf tags, which price per
  lb, per gal or per foot, and the metric convention of per kg / L / m.
- **Selector order**: US units after the metric ones, grouped by measure
  kind small → large, with pcs last as the generic fallback (as in 009).
- **Spanish codes**: `pulg` and `pie` for inch and foot, as on Spanish
  language US store labels; `oz`, `lb`, `fl oz`, `gal` are used as is.
  Italian keeps the English codes (`in`, `ft`), as Italian technical usage
  does.
- **No setting**: US units are always available; no "unit system" choice
  is added.

## Out of Scope

- Area and volume-of-material units (sq ft, cu ft, cu yd and their metric
  equivalents m², m³) from the second half of issue #75. Area is a new
  measure kind and is tracked as a separate feature.
- Imperial (UK) fluid ounce and gallon; yards, quarts, pints, cups.
- A per-user choice of display unit or unit system.
- Remembering the last selected unit across app restarts.
