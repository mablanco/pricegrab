---
description: "Task list for feature 011 — more offers"
---

# Tasks: More Offers

**Input**: Design documents from `/specs/011-more-offers/`
**Prerequisites**: plan.md, spec.md, research.md, data-model.md,
contracts/offer-list.md, quickstart.md

**Tests**: REQUIRED. Constitution Principle V: Red → Green → Refactor.

**Organization**: Tasks grouped by user story from `spec.md`.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: parallelizable (different files, no dependencies on incomplete
  tasks).
- **[Story]**: `[US1]` … `[US4]`.
- Path abbreviations: `main/…` = `android/app/src/main/kotlin/com/mablanco/pricegrab/…`,
  `test/…` = `android/app/src/test/kotlin/com/mablanco/pricegrab/…`,
  `androidTest/…` = `android/app/src/androidTest/kotlin/com/mablanco/pricegrab/…`,
  `res/…` = `android/app/src/main/res/…`.

---

## Phase 1: Setup (Shared infrastructure)

- [x] T001 [P] Add PR **AN** entry to
      `specs/001-unit-price-comparison/tasks.md` — done in planning commit.
- [x] T002 [P] Point `docs/project-status.md`, `.specify/feature.json` and
      `.cursor/rules/specify-rules.mdc` at `specs/011-more-offers`; add the
      011 cadence row — done in planning commit.

---

## Phase 2: Foundational (limit, names, undo reason)

- [x] T003 [P] Write failing `test/ui/compare/OfferNamingTest.kt`:
      `offerLetter(0..5)` = A–F, index 6 and -1 throw; `offerTestTag`
      gives `offerA` … `offerF`.
- [x] T004 [P] Extend `test/ui/compare/CompareViewModelSavedStateHardeningTest.kt`
      per the contract's saved-state table (6-slot round trip, clamp 9 →
      6, missing reason → Reset, bad reason / index → no Undo).
- [x] T005 `main/ui/compare/CompareUiState.kt`: `MAX_OFFERS = 6`;
      `UndoReason` (`Reset`, `RemovedOffer(index)`); `UndoState.reason`
      defaulting to `Reset`.
- [x] T006 `main/ui/compare/CompareScreenResult.kt`: `offerLetter`,
      composable `offerTitle(index)`, letter-based `offerTestTag`; drop
      `offerTitleRes`. Replace `TEST_TAG_OFFER_A/B/C` usages or keep them
      as `offerTestTag(0..2)` aliases for existing tests.
- [x] T007 `main/ui/compare/CompareViewModelKeys.kt`: `UNDO_REASON`,
      `UNDO_REMOVED_INDEX`; persist / clear / validate them.
- [x] T008 [P] Strings in `res/values/strings.xml` and
      `res/values-es/strings.xml` (and `values-it-rIT` if PR #77 merged):
      add `offer_title`, `offer_removed`; change `cd_remove_offer`;
      remove `offer_a/b/c_title`, `remove_offer`.

**Checkpoint**: T003–T004 green.

---

## Phase 3: User Story 1 — Up to six offers (P1) 🎯 MVP

### Tests (write first)

- [x] T009 [P] [US1] Create `test/ui/compare/CompareViewModelOffersTest.kt`
      (add part): add to six, seventh is a no-op; winner and second
      cheapest among six.
- [x] T010 [P] [US1] Extend `androidTest/ui/compare/CompareScreenMultiOfferTest.kt`:
      add to six, "Add offer" disappears, titles A–F, winner among six.

### Implementation

- [x] T011 [US1] Use `offerTitle(index)` / `offerTestTag(index)` in
      `CompareScreen.kt` and the result text; verify no other code
      assumes three offers (`grep -rn "offer_c\|OFFER_C\|MAX_OFFERS"`).

**Checkpoint**: US1 green; existing two- / three-offer suites unchanged.

---

## Phase 4: User Story 2 — Remove any offer (P1)

### Tests (write first)

- [x] T012 [P] [US2] Add removal cases to `CompareViewModelOffersTest.kt`
      per the contract's ViewModel table (middle removal renames, empty →
      no Undo, filled → `RemovedOffer`, `undo()` restores, typing / reset
      replace the Undo, no-op at two and out of range).
- [x] T013 [P] [US2] Create `androidTest/ui/compare/CompareScreenRemoveOfferTest.kt`:
      remove filled Offer C → snackbar "Offer C removed", Undo restores;
      remove empty → no snackbar; no remove control at two offers; focus
      cleared after removal *(changed after device QA, research §6)*.
- [x] T014 [US2] Move existing `TEST_TAG_REMOVE_OFFER` usages
      (`CompareScreenMultiOfferTest`, `CompareScreenCompactRowTest`,
      helpers) to the per-offer remove tag.

### Implementation

- [x] T015 [US2] `CompareViewModel`: `removeOffer(index)` and `undo()`
      (rename from `undoReset`, update `CompareViewModelUndoTest` /
      `ResetTest` call sites).
- [x] T016 [US2] `CompareScreen.kt`: `onRemoveOffer: (Int) -> Unit`;
      title row with close `IconButton` when `offers.size > MIN_OFFERS`;
      bottom row keeps only "Add offer"; snackbar message by
      `UndoReason`; clear focus on reset and removal so the keyboard
      never covers Undo *(replaces the per-slot focus plan, research §6)*.
- [x] T017 [US2] *(No new preview: the existing three-offer preview now
      shows the remove controls.)* Update `CompareScreenPreviews.kt` for the new signature
      and add a five-offer preview.

**Checkpoint**: US1 + US2 green.

---

## Phase 5: User Story 3 — Start over from many offers (P1)

- [x] T018 [P] [US3] `CompareViewModelResetTest` / `UndoTest`: reset and
      undo with six offers.
- [x] T019 [P] [US3] `androidTest/ui/compare/CompareScreenConfigChangeTest.kt`:
      six filled offers survive recreation; `CompareScreenUndoTest`: reset
      from six and Undo.

---

## Phase 6: User Story 4 — Accessibility and large font (P2)

- [x] T020 [P] [US4] `CompareScreenAccessibilityTest`: remove control
      content descriptions and ≥ 48 dp size.
- [x] T021 [P] [US4] `CompareScreenLargeFontTest`: six offers at 200 %,
      every field, remove control and result reachable by scrolling, no
      overlap with the price field.
- [x] T022 [US4] *(None needed locally; re-check after CI.)* Fix any layout or semantics gaps found by T020 / T021.

---

## Phase 7: Polish & Cross-Cutting Concerns

- [x] T023 Full gate from `android/`: `lintDebug`, `detekt`,
      `testDebugUnitTest`, `jacocoTestReport`, `connectedDebugAndroidTest`.
- [x] T024 Run `deslop-code` on the branch diff.
- [x] T025 Manual [quickstart.md](./quickstart.md) on Marco's device.
- [x] T026 Release prep **AP**: 0.1.15 / versionCode 16, changelogs
      `16.txt` en / es, README (version link + "up to six offers" in
      tagline, intro and feature list), `docs/fdroid.md`,
      `docs/project-status.md`, ledger AO / AP.
- [ ] T027 After `v0.1.15`: comment on issue #81 and close it.

---

## Dependencies & Execution Order

- Phase 2 blocks all stories (names and limit are used everywhere).
- US2 depends on US1 (removal tests need more than two offers).
- US3 and US4 after US2 (they cover removal and six offers together).
- T026 / T027 happen in later PRs.

## Parallel Example

```text
T003 OfferNamingTest   T004 SavedStateHardeningTest   T008 strings
T009 ViewModel offers test   T010 MultiOffer UI test
```

## Implementation Strategy

1. MVP: Phase 2 + US1 (six offers, remove-last still works until US2).
2. Same PR (AO): US2 per-offer remove, US3, US4, polish.
3. Release prep AP as 0.1.15.

## Notes

- Total 27 tasks (2 done in planning). US1: 3, US2: 6, US3: 2, US4: 3.
- If any task needs a change in `OfferParser`, `PriceComparator`,
  `ComparisonGate` or `ResultPresenter`, stop and re-check the plan: the
  comparison core already supports N offers.
