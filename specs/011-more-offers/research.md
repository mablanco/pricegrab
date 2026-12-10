# Research: More Offers (Feature 011)

## 1. How far the code already scales

**Finding**: The comparison core never assumed three offers.
`ComparisonGate` / `PriceComparator` take a list; the winner is the
lowest unit price and savings are against the second lowest.
`SavedStateHandle` persistence (`persistOffersToSavedState`,
`persistUndoToSavedState`, `clearUndoFromSavedState`) loops up to
`MAX_OFFERS`, and reads clamp the stored count to
`MIN_OFFERS..MAX_OFFERS`.

**Hard-coded to three**: `offer_a/b/c_title` strings, `offerTitleRes` /
`offerTestTag` `when` blocks (throw past index 2), and the three
`TEST_TAG_OFFER_*` constants.

**Decision**: Change `MAX_OFFERS` to 6 and derive names and tags from the
index.

## 2. Offer names

**Decision**: One string `offer_title` = `Offer %1$s` / `Oferta %1$s`
(/ `Offerta %1$s`), with the letter `('A' + index)`. A Kotlin helper
`offerLetter(index)` rejects indices outside `0 until MAX_OFFERS`.

**Rationale**: Letters are the same in every supported language. One
template avoids six near-identical strings per locale.

**Alternatives considered**: Six `offer_x_title` strings — rejected
(translation churn). Numbers (Offer 1…6) — rejected; feature 005 chose
letters and existing copy ("vs Offer A") uses them.

## 3. Removal model

**Decision**: `removeOffer(index)` removes that slot and shifts later
ones up; names follow position. Undo only if the slot had a non-blank
price or quantity. A unit change alone does not count as values (nothing
typed is lost).

**Rationale**: Renaming keeps the letters contiguous, so "vs Offer C"
always refers to a visible card. Skipping Undo for empty slots avoids a
snackbar for a no-loss action.

**Alternatives considered**: Stable letters with gaps (A, B, D) —
rejected in spec review. Undo for every removal — rejected: noise for
empty cards. Confirmation dialog — rejected: slower than Undo and
inconsistent with reset.

## 4. Reusing the Undo machinery

**Decision**: Keep a single `UndoState(snapshot, expiresAt)` and add
`reason: UndoReason` (`Reset` | `RemovedOffer(index)`). The snapshot is
always the full pre-action offer set, so `undo()` is the same for both
reasons: restore the snapshot. Persist the reason under `undoReason`
(`"reset"` / `"remove"`) and `undoRemovedIndex`.

**Rationale**: Restoring a full snapshot is simpler and safer than
re-inserting one slot. Same 10 s lifetime, same "typing dismisses Undo"
rule (`update()` already clears it), same process-death behaviour.

**Compatibility**: A saved state without `undoReason` (written by 0.1.14)
reads as `Reset`. An unknown reason or a `undoRemovedIndex` outside the
snapshot → no Undo (same policy as other bad saved-state values).

**Alternatives considered**: A separate "removed slot" undo — rejected:
second code path, two snackbars to coordinate.

## 5. Remove control placement

**Decision**: An `IconButton` with `Icons.Filled.Close` at the end of the
card's title row, `contentDescription = "Remove Offer C"`, test tag
`offerC_remove`. Shown only when `offers.size > MIN_OFFERS`. The bottom
row keeps "Add offer" only.

**Rationale**: The title row has free horizontal space in both compact
and adaptive layouts, so the input row (feature 006 geometry) is
untouched. `IconButton` gives 48 dp by default. At two offers the title
row looks exactly as today.

**Alternatives considered**: Swipe to dismiss — rejected: hidden gesture,
hard with TalkBack. Overflow menu per card — rejected: two taps for a
common action.

## 6. Focus after removal and reset

**First decision (superseded)**: move focus to the price field of the offer
that took the removed one's place, and keep feature 002's "focus Price A
after reset".

**Device QA (2026-12-10)**: focusing a price field opens the soft
keyboard, which covers the Undo snackbar. Hiding the keyboard right after
`requestFocus()` races with the asynchronous IME show and only worked on
the first removal. `KeyboardOptions.showKeyboardOnFocus = false` would
avoid it, but Compose ignores it for the String-based `OutlinedTextField`
the app uses.

**Decision**: clear focus (`LocalFocusManager.clearFocus()`) when the
shopper taps reset or a remove control. The keyboard closes, Undo stays
visible, and the shopper taps a field to type again. TalkBack announces
the Undo message; when the removed card's position still exists, its
remove control stays where accessibility focus was.

## 7. Snackbar message

**Decision**: `comparison_cleared` for reset (unchanged);
`offer_removed` = `%1$s removed` / `%1$s eliminada` (/ `%1$s rimossa`)
with the removed offer's name at the time of removal.

## 8. Layout with six offers

**Finding**: The Compare `Column` already uses `verticalScroll`. Six
cards at default font fit in roughly two screens on a 6" phone; at 200 %
about four. A `LazyColumn` is not needed at this size and would
complicate focus and the existing layout tests.

**Decision**: Keep the scrolling `Column`. No auto-scroll to the result
(spec Out of Scope).

## 9. Italian translation (PR #77)

If #77 merges before AO, every new or removed string must be mirrored in
`values-it-rIT` (lint `MissingTranslation` is an error). AO removes
`offer_a/b/c_title`, `remove_offer` and `cd_remove_offer`'s old text there
too.

## 10. Release

**Decision**: Ship alone as **0.1.15** (release-prep **AP**), including the
README update now required by `docs/release.md`.
