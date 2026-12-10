# Feature Specification: More Offers

**Feature Branch**: `011-more-offers`
**Created**: 2026-12-09
**Status**: Planning (2026-12-09) — plan, research, data-model,
contracts, quickstart and tasks on branch `011-more-offers`
**Input**: User description: "Raise the offer limit beyond three, per GitHub
issue #81: 'It would be nice if we could add much more offers, not just 3.
In some cases, we may want to compare quite a lot of products, sometimes
like 5 or more.'"

## Clarifications (2026-12-09)

1. **Maximum offers**: **6** (Marco), not unlimited.
2. **Removing offers**: each offer gets its own remove control, so the
   shopper can drop any offer, not only the last (Marco chose this over
   keeping "remove last").

## User Scenarios & Testing *(mandatory)*

### User Story 1 — Compare up to six offers (Priority: P1)

A shopper is choosing between several sizes and brands of the same
product, for example five packs of rice. Today they can only compare
three at a time and have to keep the cheapest in their head while they
try the rest. After this feature they keep tapping "Add offer" until all
the packs are on screen (up to six), and the result names the cheapest of
all of them and how much it saves against the next cheapest.

**Why this priority**: This is the whole request in issue #81. The
comparison rules from feature 005 (cheapest wins, savings against the
second cheapest) already make sense for any number of offers.

**Independent Test**: Cold launch, tap "Add offer" four times, check that
offers A–F are on screen and the add button is gone, then fill in six mass
offers and check that the cheapest is named as the winner and the savings
are measured against the second cheapest.

**Acceptance Scenarios**:

1. **Given** a cold launch,
   **When** the Compare screen opens,
   **Then** it shows two empty offers (A, B), as today.
2. **Given** fewer than six offers,
   **When** the shopper taps "Add offer",
   **Then** a new empty offer appears with the next letter (C, D, E, F)
   and the default unit (grams).
3. **Given** six offers,
   **When** the shopper looks at the controls,
   **Then** "Add offer" is no longer available.
4. **Given** six filled offers of the same kind of measure,
   **When** the result appears,
   **Then** it names the cheapest offer by letter and shows the savings
   per kg / L / m / piece and the percentage against the second-cheapest
   offer, using the existing wording.
5. **Given** two offers,
   **When** the shopper looks at them,
   **Then** neither offer can be removed.

---

### User Story 2 — Remove any offer (Priority: P1)

With six offers on screen, the shopper realises offer C is the wrong
product. They remove C directly from its card; the offers below move up
and take the next letters (D becomes C, E becomes D, F becomes E), and the
result updates. If they removed it by mistake, they can undo it.

**Why this priority**: With up to six offers, removing only the last one
forces the shopper to delete offers they want to keep. Marco chose a
per-offer remove for this feature.

**Independent Test**: Fill offers A–E with different prices, remove C,
check that four offers remain with the former D and E values now under C
and D, and that the result names the right letter; tap Undo and check
that the original five offers are back in their places.

**Acceptance Scenarios**:

1. **Given** three or more offers,
   **When** the shopper looks at any offer,
   **Then** it has its own remove control, labelled for that offer
   ("Remove Offer C").
2. **Given** offers A–E,
   **When** the shopper removes C,
   **Then** the remaining offers keep their order and are renamed A–D, and
   the result is recalculated with the new letters.
3. **Given** an offer with a price or quantity entered,
   **When** the shopper removes it,
   **Then** a message confirms the removal and offers Undo for the same
   time as reset; Undo puts back the offer set exactly as it was.
4. **Given** an empty offer,
   **When** the shopper removes it,
   **Then** it disappears without an Undo message (nothing was lost).
5. **Given** a removal brings the count down to two,
   **When** the shopper looks at the remaining offers,
   **Then** they no longer have remove controls.

---

### User Story 3 — Start over from many offers (Priority: P1)

After comparing five or six products, the shopper wants an empty form for
the next aisle without removing each offer by hand. Issue #81 asks for a
"clear everything" button; the existing reset action in the top bar
already does that, and it must keep doing it for any number of offers.

**Why this priority**: The more offers a shopper can add, the more it
costs to clear them by hand. The behaviour exists; this story pins it for
up to six offers.

**Independent Test**: Fill six offers, tap reset, check that two empty
offers remain, then tap Undo and check that all six come back with their
values and units.

**Acceptance Scenarios**:

1. **Given** six offers with values,
   **When** the shopper taps reset,
   **Then** the form returns to two empty offers (A, B) and Undo is
   offered for the usual time.
2. **Given** a reset from six offers,
   **When** the shopper taps Undo in time,
   **Then** all six offers come back with their prices, quantities and
   units.
3. **Given** six offers with values,
   **When** the app is sent to the background and the process is killed,
   **Then** on return all six offers are restored, as with three today.

---

### User Story 4 — Accessible with many offers (Priority: P2)

Six offers must stay usable with TalkBack, large fonts and the compact
offer row from feature 006.

**Why this priority**: Constitution principles II (accessibility) and III
(i18n) are release blockers.

**Independent Test**: With TalkBack on and font scale at 200%, add six
offers, fill them and reach the result; every field is reachable by
scrolling and announced with its offer letter, and nothing is clipped.

**Acceptance Scenarios**:

1. **Given** TalkBack is on,
   **When** focus moves through offers D, E and F,
   **Then** each field is announced with its offer name ("Price for Offer
   E"), like A–C today.
2. **Given** font scale at 200% and six offers,
   **When** the shopper scrolls the Compare screen,
   **Then** every offer, the add / remove controls and the result can be
   reached and nothing overlaps or is cut off.
3. **Given** a winning comparison with six offers,
   **When** TalkBack reads the result,
   **Then** it announces the winner's letter and the savings, as with
   three offers.
4. **Given** the keyboard is open or TalkBack is on,
   **When** the shopper removes an offer or resets,
   **Then** no field keeps focus, so the keyboard closes and does not
   cover the Undo message; when the removed offer had values, the Undo
   message ("Offer C removed") is announced. *(Device QA 2026-12-10:
   moving focus to a price field reopened the keyboard over Undo. This
   also replaces feature 002's "focus Price A after reset".)*
5. **Given** font scale at 200%,
   **When** the compact or adaptive offer layout is shown,
   **Then** each remove control is a full-size touch target and does not
   squeeze the price or quantity fields.

---

### Edge Cases

- **Blank offers**: as today, blank offers are ignored as long as at
  least two others are filled; a form with A, B and E filled compares
  those three.
- **Mixed measures**: if any filled offer uses a different kind of
  measure (for example D in ml among grams), the incompatible-units
  message shows and there is no winner.
- **Tie between the two cheapest**: the existing tie message shows, even
  if other offers are more expensive.
- **Result position**: the result stays below the offers. With six
  offers the shopper may need to scroll to see it; the screen does not
  jump to it on its own.
- **Process death mid-undo**: a pending Undo after resetting six offers
  or removing an offer survives process death, as reset Undo does today.
- **Remove then add**: removing C and then adding an offer appends a new
  empty offer at the end with the next free letter.
- **Remove during a pending Undo**: a new reset or removal replaces the
  previous Undo; only the most recent action can be undone.
- **Removing the winner**: the result is recalculated among the remaining
  offers.
- **Spanish labels**: offers are "Oferta A" … "Oferta F".

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The Compare screen MUST allow between 2 and 6 offers. It
  MUST start with 2.
- **FR-002**: "Add offer" MUST add one empty offer at the end, with the
  default unit, and MUST NOT be available at 6 offers.
- **FR-003**: When there are more than 2 offers, each offer MUST have its
  own remove control that removes that offer. At 2 offers no remove
  control is shown. The shared "Remove offer" button (removes the last)
  is replaced by these per-offer controls.
- **FR-004**: Offers MUST be named with consecutive letters A–F by
  position in both languages ("Offer D" / "Oferta D"), on screen, in
  content descriptions and in the result. After a removal the offers
  below move up and take the freed letters.
- **FR-004a**: Removing an offer that has a price or quantity entered
  MUST offer Undo, with the same duration and persistence as reset Undo,
  restoring the full previous offer set. Removing an empty offer MUST
  NOT show Undo.
- **FR-005**: Comparison rules MUST be the same for any number of offers:
  at least two filled offers, one kind of measure, cheapest wins, savings
  and percentage against the second cheapest, tie when the two cheapest
  match.
- **FR-006**: Reset MUST return to two empty offers from any count, and
  Undo MUST restore the full previous set, including the count.
- **FR-007**: The full form (count, values, units) and a pending Undo MUST
  survive configuration changes and process death for up to 6 offers.
- **FR-008**: All offers, the add / remove controls and the result MUST be
  reachable by scrolling at 200% font scale, with TalkBack labels for
  every offer and every remove control ("Remove Offer C" / "Quitar
  Oferta C"), and 48 dp touch targets.
- **FR-009**: No new permissions, network access or settings.

### Key Entities

- **Offer**: price, quantity and unit as entered, identified by its
  position (letter A–F).
- **Offer set**: the ordered list of 2–6 offers on the Compare screen,
  including its size; this is what reset and removal change and what
  Undo restores.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A tester can enter six offers and get the correct winner and
  savings against the second cheapest, in English and Spanish.
- **SC-002**: For two and three offers, results are identical to the
  previous release for the same inputs.
- **SC-003**: Reset from six offers and Undo restore exactly what was on
  screen; the form survives rotation and process death.
- **SC-003a**: A tester removes any offer from a set of six in one tap and
  can undo an accidental removal.
- **SC-004**: TalkBack and 200% font-scale smoke tests pass on a real
  device with six offers.
- **SC-005**: Cold start and offline behaviour are unchanged
  (constitution IV).

## Assumptions

- **Six, not unlimited**: issue #81 asks for "virtually unlimited" offers.
  Six covers the "5 or more" case from the issue while keeping the screen
  a quick side-by-side comparison in a shop aisle (the reason feature 005
  capped it). The limit can be raised later if users ask for more.
- **No new "clear everything" button**: the reset action in the top bar
  already clears all offers back to two empty ones, with Undo. The reply
  on issue #81 points the reporter to it.
- **Letters follow position**: offers are renamed after a removal rather
  than keeping gaps (A, B, D); the result always uses the current letter.
- **Undo only when something is lost**: removing an empty offer needs no
  Undo; removing a filled one reuses the reset Undo pattern so there is
  one way to recover.
- **Letters, not numbers**: offers keep letter names (A–F), as in feature
  005.
- **Release**: ships as its own release (0.1.15) after planning and
  implementation, unless another feature is ready at the same time.

## Out of Scope

- More than six offers.
- Reordering offers.
- Naming offers (shop or product names).
- Sorting or ranking all offers in the result; the result still names
  only the winner and compares it with the second cheapest.
- Scrolling to the result automatically.
