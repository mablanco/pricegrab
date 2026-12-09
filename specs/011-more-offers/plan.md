# Implementation Plan: More Offers

**Branch**: `011-more-offers` | **Date**: 2026-12-09 | **Spec**: [spec.md](./spec.md)
**Input**: Feature specification from `/specs/011-more-offers/spec.md`

## Summary

Raise the Compare screen from 2–3 to 2–6 offers (issue #81) and replace
the shared "Remove offer" (last) button with a remove control on each
offer. Offers are renamed by position after a removal; removing an offer
with values offers Undo through the existing reset Undo machinery.

Technical approach:

- **Limit**: `MAX_OFFERS` 3 → 6. Saved-state read / write already loops
  over `MAX_OFFERS`, so form and Undo persistence scale without new keys
  for the slots themselves.
- **Names**: one `offer_title` template (`Offer %1$s`) with the letter
  computed from the index (`'A' + index`), replacing `offer_a/b/c_title`.
  Test tags follow the same rule (`offerA` … `offerF`), so existing tags
  keep their values.
- **Remove**: `CompareViewModel.removeOffer(index)`. If the slot had a
  price or quantity, the pre-removal set becomes an Undo snapshot (same
  `UndoState`, lifetime and persistence as reset) tagged with
  `UndoReason.RemovedOffer(index)`; otherwise the slot just goes.
  `undoReset()` becomes `undo()` and restores either kind.
- **UI**: an `IconButton` (close icon, 48 dp) in each card's title row,
  shown only when there are more than `MIN_OFFERS` offers; content
  description "Remove Offer C". The bottom row keeps only "Add offer".
- **Snackbar**: message depends on the reason: "Comparison cleared"
  (reset, unchanged) or "Offer C removed".
- **Focus**: reset keeps focusing Offer A's price. Removal focuses the
  price field of the offer now at that position, or the new last offer;
  handled in the stateless screen with one `FocusRequester` per slot.

Ship via planning (**AN**) → implementation (**AO**) → release prep
(**AP**, 0.1.15).

## Technical Context

**Language/Version**: Kotlin 2.4.21 (built-in Kotlin in AGP 9.5.x), Gradle
9.9.x — unchanged.

**Primary Dependencies**: None new. Material 3 `IconButton` +
`Icons.Filled.Close` (material-icons-core, already used for Settings /
Refresh).

**Storage**: `SavedStateHandle` only (no DataStore change). Two new keys
for the Undo reason: `undoReason` (`"reset"` | `"remove"`) and
`undoRemovedIndex` (Int). Missing reason → reset (state written by 0.1.14
restores as before). Both are validated on read like the existing keys
(launch-extras hardening).

**Testing**:

- JVM unit:
  - `CompareViewModelOffersTest` (new): add up to 6, no 7th; remove by
    index keeps order and recomputes the outcome; remove at 2 is a no-op;
    remove empty → no Undo; remove filled → Undo with `RemovedOffer`;
    `undo()` restores the full set; new action replaces a pending Undo.
  - `CompareViewModelSavedStateHardeningTest`: 6-offer round trip; count
    above 6 clamps; bad `undoReason` / out-of-range `undoRemovedIndex`
    → no Undo.
  - `CompareViewModelUndoTest` / `ResetTest`: rename to `undo()`; reset
    still restores up to 6 slots.
  - `OfferNamingTest` (new): letters A–F, out-of-range fails.
- Compose UI / instrumented:
  - `CompareScreenMultiOfferTest`: add to six (add button disappears),
    winner among six, remove a middle offer renames the rest, no remove
    control at two offers.
  - New `CompareScreenRemoveOfferTest`: remove filled → snackbar "Offer C
    removed" + Undo restores; remove empty → no snackbar; focus lands on
    the next offer's price field.
  - `CompareScreenAccessibilityTest`: remove controls' content
    descriptions; 48 dp targets.
  - `CompareScreenLargeFontTest`: six offers at 200 %, everything
    reachable by scrolling; remove control does not overlap fields.
  - `CompareScreenConfigChangeTest`: six offers survive rotation.
  - Existing tests using `TEST_TAG_REMOVE_OFFER` move to the per-offer
    tag.
- Manual: [quickstart.md](./quickstart.md).

**Target Platform**: Android, `minSdk` 24, `targetSdk` 35, `compileSdk`
37 (37.1 once #84 merges) — unchanged by this feature.

**Project Type**: mobile-app — unchanged.

**Performance Goals**: Six cards in a scrolling `Column` (no lazy list
needed at this size). Cold start ≤ 2 s unchanged.

**Constraints**:

- Offline, no permissions, no new settings (FR-009).
- Comparison core (`OfferParser`, `PriceComparator`, `ComparisonGate`,
  `ResultPresenter`) unchanged: it already handles N offers (FR-005).
- Saved-state reads stay type-checked and clamped (exported activity).
- Strings in `en`, `es` and, if PR #77 has merged by then, `it` (lint's
  `MissingTranslation` is an error).

**Scale/Scope**: ~120–180 LOC production (ViewModel, keys, state, card
header, snackbar, focus) and ~300–400 LOC tests. No version bump in AO.

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle / section | Gate | Plan evidence | Status |
|---------------------|------|---------------|--------|
| I. Modern Mobile UX | M3, single-purpose flow, sensible defaults | Still starts with two offers; cap at six keeps a quick comparison; standard M3 icon button and snackbar. | ✅ |
| II. Accessibility (NON-NEGOTIABLE) | TalkBack, 200% font, 48 dp targets | Per-offer remove labelled with the offer name; 48 dp `IconButton`; focus moved after removal; 200 % test with six offers. | ✅ |
| III. Internationalization (ES/EN) | Strings in resources | `offer_title`, `cd_remove_offer`, `offer_removed` in `values` + `values-es` (+ `values-it-rIT` if present). | ✅ |
| IV. Offline-First Performance | No network, ≤ 2 s cold start | No I/O added; six cards in a scrolling column. | ✅ |
| V. Test-First Quality (NON-NEGOTIABLE) | Red → Green → Refactor; CI gates | JVM + instrumented tests first per tasks.md. | ✅ |
| Privacy & Platform | No trackers; exported-activity hardening | New saved-state keys validated on read; count clamped to 2..6. | ✅ |

**Post-design re-check**: Passes. See [research.md](./research.md),
[data-model.md](./data-model.md),
[contracts/offer-list.md](./contracts/offer-list.md).

## Project Structure

### Documentation (this feature)

```text
specs/011-more-offers/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   └── offer-list.md
├── checklists/
│   └── requirements.md
├── spec.md
└── tasks.md
```

### Source Code (touch list)

```text
android/app/src/main/kotlin/com/mablanco/pricegrab/ui/compare/
├── CompareUiState.kt          # MODIFY — MAX_OFFERS 6, UndoReason on UndoState
├── CompareViewModel.kt        # MODIFY — removeOffer(index), undo()
├── CompareViewModelKeys.kt    # MODIFY — undo reason keys + validation
├── CompareScreen.kt           # MODIFY — card remove button, bottom row, snackbar text, focus
└── CompareScreenResult.kt     # MODIFY — offerTitle / offerTestTag by letter

android/app/src/main/res/values{,-es}/strings.xml   # MODIFY (+ values-it-rIT if merged)

android/app/src/test/kotlin/com/mablanco/pricegrab/ui/compare/
├── CompareViewModelOffersTest.kt                  # NEW
├── OfferNamingTest.kt                             # NEW
└── CompareViewModel{Undo,Reset,SavedStateHardening}Test.kt  # MODIFY

android/app/src/androidTest/kotlin/com/mablanco/pricegrab/ui/compare/
├── CompareScreenRemoveOfferTest.kt                # NEW
└── CompareScreen{MultiOffer,Accessibility,LargeFont,ConfigChange,CompactRow}Test.kt  # MODIFY
```

**Structure Decision**: Single module; all changes in `ui/compare`. No
new files in `core/`.

## Complexity Tracking

> No constitution violations. Table left empty intentionally.

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|-------------------------------------|
| — | — | — |

## PR cadence

| Letter | Branch / PR | Contents |
|--------|-------------|----------|
| **AN** | `011-more-offers` (this branch) | Spec + plan + research + data-model + contracts + quickstart + tasks (planning only) |
| **AO** | `feat/040-more-offers-impl` | Implementation + tests |
| **AP** | `chore/041-fdroid-doc-sync-v0.1.15` | Release prep 0.1.15 (versionCode 16), README included |
