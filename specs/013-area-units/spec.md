# Feature Specification: Area and Bulk Volume Units (m², sq ft, sq yd, m³, cu ft, cu yd)

**Feature Branch**: `013-area-units`
**Created**: 2026-12-31
**Status**: Planning (2026-12-31) — plan, research, data-model,
contracts, quickstart and tasks on branch `013-area-units` (PR AZ)
**Input**: The second half of GitHub issue #75: "Square foot and cubic foot
(or even cubic yard) would be helpful for flooring and construction
materials (like concrete). Their metric equivalents would be helpful as
well." Feature 012 shipped the linear US units in 0.1.17. Product decisions
(Marco, 2026-12-31): area units are m², sq ft and sq yd; m³, cu ft and cu yd
join the existing volume kind, each with its own savings unit; the unit menu
is grouped by kind with headers.

## User Scenarios & Testing *(mandatory)*

### User Story 1 — Compare offers priced by area (Priority: P1)

A shopper in a DIY store compares a box of laminate flooring covering
2.2 m² for 45.90 with a box covering 20 sq ft for 39.99, or carpet sold per
square yard with carpet sold per square metre. Today PriceGrab has no area
units, so the shopper must convert by hand. After this feature each unit
selector also offers **m², sq ft** and **sq yd**, and the savings line uses
the winning offer's own area unit.

**Why this priority**: It is the main remaining request in issue #75.

**Independent Test**: On a cold install, set Offer A to 45.90 for 2.2 **m²**
and Offer B to 39.99 for 20 **sq ft**, and verify that Offer A wins with
"Save 0.658803 per m² vs Offer B" and "3.1% less".

**Acceptance Scenarios**:

1. **Given** Offer A = 45.90 for 2.2 **m²** and Offer B = 39.99 for
   20 **sq ft**,
   **When** the comparison completes,
   **Then** Offer A wins, the savings line reads "Save 0.658803 per m² vs
   Offer B" and the percent line "3.1% less".
2. **Given** Offer A = 29.99 for 1 **sq yd** and Offer B = 35.00 for 1 **m²**,
   **When** the comparison completes,
   **Then** Offer B wins with "Save 0.867741 per m² vs Offer A" and "2.4%
   less".
3. **Given** Offer A = 9.00 for 9 **sq ft** and Offer B = 9.00 for 1
   **sq yd**,
   **When** the comparison completes,
   **Then** the result is a tie (9 sq ft = 1 sq yd exactly).
4. **Given** an area unit and a unit of any other kind (weight, volume,
   length, count),
   **When** all numeric fields are valid,
   **Then** no winner is shown and the incompatible-units message, which now
   lists area, appears.

---

### User Story 2 — Compare bulk materials by volume (Priority: P1)

A shopper compares a 50 L bag of mulch for 4.99 with a 1 m³ big bag for
79.00, or a cubic yard of ready-mix concrete for 150 with 0.6 cu ft bags at
5.98. **m³, cu ft** and **cu yd** are volume, so they compare with each
other and with ml, L, fl oz and gal. When one of them wins, the savings line
uses that unit (per m³, per cu ft, per cu yd), not per L or per gal.

**Why this priority**: Concrete, soil and mulch are the issue's other
example; they are priced per m³ or per cu yd, and per-litre figures would be
meaningless for them.

**Independent Test**: Offer A = 4.99 for 50 **L**, Offer B = 79.00 for 1
**m³**: Offer B wins with "Save 20.8 per m³ vs Offer A".

**Acceptance Scenarios**:

1. **Given** Offer A = 4.99 for 50 **L** and Offer B = 79.00 for 1 **m³**,
   **When** the comparison completes,
   **Then** Offer B wins with "Save 20.8 per m³ vs Offer A" and "20.8% less".
2. **Given** Offer A = 150.00 for 1 **cu yd** and Offer B = 5.98 for 0.6
   **cu ft**,
   **When** the comparison completes,
   **Then** Offer A wins with "Save 119.1 per cu yd vs Offer B" and "44.3%
   less".
3. **Given** Offer A = 54.00 for 27 **cu ft** and Offer B = 54.00 for 1
   **cu yd**,
   **When** the comparison completes,
   **Then** the result is a tie (27 cu ft = 1 cu yd exactly).
4. **Given** a litre offer that beats an m³ offer,
   **When** the comparison completes,
   **Then** the savings line names **per L**, because the winner decides.

---

### User Story 3 — Find units in a grouped menu (Priority: P2)

With 19 units the flat list is long. The menu groups units under headers:
**Weight, Volume, Length, Area, Count**, with metric units first and US
units after them inside each group. Headers cannot be selected.

**Why this priority**: Without grouping, finding `sq ft` means scrolling a
19-item list; grouping keeps the menu scannable.

**Independent Test**: Open any unit selector: the headers appear in order,
each followed by its units, and tapping a header does nothing.

**Acceptance Scenarios**:

1. **Given** an empty Compare screen,
   **When** the shopper opens a unit selector,
   **Then** the menu reads: Weight (g, kg, oz, lb), Volume (ml, L, fl oz,
   gal, m³, cu ft, cu yd), Length (cm, m, in, ft), Area (m², sq ft, sq yd),
   Count (pcs), and the default unit is still **g**.
2. **Given** TalkBack is on,
   **When** focus moves through the menu,
   **Then** headers are announced as headings and options by their full unit
   names (e.g. "square feet", "cubic yards").
3. **Given** the device locale is `es-ES` or `it-IT`,
   **When** the menu is open,
   **Then** headers, codes and names are localized (e.g. "Superficie",
   `pie²`, "pies cuadrados").

---

### Edge Cases

- **Reset / Undo / Remove / rotation / process death**: the new units
  behave like every other unit; saved state stores enum names, so the new
  menu order does not affect restored selections.
- **Unknown saved unit**: falls back to the default unit (current behaviour).
- **Exact conversions**: 9 sq ft = 1 sq yd, 27 cu ft = 1 cu yd and
  1 m³ = 1000 L exactly.
- **Large font**: the widest new codes (`cu ft`, `cu yd`, `sq ft`, `sq yd`)
  fit, since the selector already grows to the widest code (#94).
- **Long savings figures**: mixed-unit savings can show six decimals
  (0.658803), as in feature 012.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The selector MUST add **m², sq ft, sq yd, m³, cu ft, cu yd**.
- **FR-002**: The menu MUST group units under the headers Weight, Volume,
  Length, Area and Count, in that order; inside each group metric units come
  first, then US units, each from small to large. Headers MUST NOT be
  selectable and MUST be announced as headings.
- **FR-003**: Area MUST be a new measure kind. m³, cu ft and cu yd MUST
  belong to the existing volume kind. Exact definitions: 1 sq ft =
  0.09290304 m², 1 sq yd = 0.83612736 m², 1 cu ft = 0.028316846592 m³,
  1 cu yd = 0.764554857984 m³, 1 m³ = 1000 L.
- **FR-004**: Mixing area with any other kind MUST be rejected with the
  incompatible-units message, updated to list area in en, es and it.
- **FR-005**: The savings line MUST use the winning offer's display unit.
  The six new units are their own display units (per m², per sq ft, per
  sq yd, per m³, per cu ft, per cu yd). Existing units keep theirs (012).
- **FR-006**: Default unit (g), percent line, ties, up to six offers, hero
  card and currency symbol MUST work unchanged.
- **FR-007**: Codes, accessible names, group headers, the six savings lines
  and the updated incompatible message MUST exist in `en`, `es` and `it`, and
  in `ru` if the Russian strings (#98) are in `main` when this ships.
- **FR-008**: No new permissions, network access, settings or persisted
  data.

### Key Entities

- **Measure kind**: gains **Area**. Each kind has a localized group header.
- **QuantityUnit**: gains SquareMetre, SquareFoot, SquareYard (area) and
  CubicMetre, CubicFoot, CubicYard (volume). Declaration order becomes the
  grouped menu order.
- **Display unit**: gains one value per new unit.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: The flooring, carpet, mulch and concrete scenarios above show
  the listed winners and savings lines in English, with no manual
  conversion.
- **SC-002**: Every pairing of an area unit with a non-area unit shows the
  updated incompatible-units message and no winner.
- **SC-003**: A tester finds any unit in the grouped menu without scrolling
  past unrelated kinds, and TalkBack announces headers as headings.
- **SC-004**: All existing tests stay green after updating the expected menu
  order; new tests cover the conversions, display units, grouping and
  strings.
- **SC-005**: Cold start and offline behaviour are unchanged.

## Assumptions

- **Area base unit**: cm², not selectable, so every area factor is an exact
  decimal ≥ 1 (same reasoning as cm for length).
- **Codes**: English uses `m²`, `sq ft`, `sq yd`, `m³`, `cu ft`, `cu yd` as on
  US labels. Spanish uses `pie²`, `yd²`, `pie³`, `yd³`, matching `pie` from
  012. Italian uses `ft²`, `yd²`, `ft³`, `yd³`.
- **Menu order**: grouping by kind moves the US units next to their metric
  peers. The previous order (metric, then US, then pcs) is replaced.
- **Release**: target **0.1.18**, possibly together with the Russian
  translation (#98) if both are ready.

## Out of Scope

- Converting between area and length (e.g. a 2 m board vs flooring per m²)
  or between area and volume.
- Coverage rates (paint m² per litre).
- cm², sq in, acres and hectares.
- Converting bag weight to volume (e.g. an 80 lb concrete bag to cu ft).
- A per-user choice of display unit.
