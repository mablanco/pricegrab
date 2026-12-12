---
description: "Task list for feature 012 — US customary units (oz, lb, fl oz, gal, in, ft)"
---

# Tasks: US Customary Units

**Input**: Design documents from `/specs/012-us-units/`
**Prerequisites**: plan.md, spec.md, research.md, data-model.md,
contracts/us-units.md, quickstart.md

**Tests**: REQUIRED. Constitution Principle V and plan.md mandate
test-first (Red → Green → Refactor). New JVM and instrumented tests MUST
fail (or not compile) before the model, presenter and strings change.

**Organization**: Tasks grouped by user story from `spec.md`.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: can run in parallel (different files, no dependencies on
  incomplete tasks).
- **[Story]**: `[US1]` / `[US2]` / `[US3]`. Setup, Foundational, and Polish
  phases carry no story label.
- Paths are relative to the git root (`pricegrab/`). Kotlin paths are
  abbreviated: `main/…` = `android/app/src/main/kotlin/com/mablanco/pricegrab/…`,
  `test/…` = `android/app/src/test/kotlin/com/mablanco/pricegrab/…`,
  `androidTest/…` = `android/app/src/androidTest/kotlin/com/mablanco/pricegrab/…`,
  `res/…` = `android/app/src/main/res/…`.

---

## Phase 1: Setup (Shared infrastructure)

**Purpose**: Point Spec Kit / docs / PR letter ledger at 012 (planning PR
**AU**). No Android source changes.

- [x] T001 [P] Append PR **AU** cadence entry for feature 012 to
      `specs/001-unit-price-comparison/tasks.md` — done in planning commit.
- [x] T002 [P] Point `docs/project-status.md` Active Spec Kit feature at
      `specs/012-us-units`, add the 012 row (AU / AV / AW → v0.1.17) to the
      cadence table and update the US units backlog line — done in planning
      commit.
- [x] T003 [P] Point `.specify/feature.json` and the SPECKIT block in
      `.cursor/rules/specify-rules.mdc` at `specs/012-us-units` — done in
      planning commit.

**Checkpoint**: Pointer / ledger / status coherent; no `android/` source in
PR AU.

---

## Phase 2: Foundational (Model and display unit)

**Purpose**: The units and the display-unit model every story depends on.
Exhaustive `when` expressions stop compiling until Phase 3 adds the UI
branches, so T008–T010 land in one commit with T015–T019.

**⚠️ CRITICAL**: `PriceComparator`, `ComparisonGate`, `OfferParser`,
`CompareViewModel` and `CompareViewModelKeys` stay untouched (research §1).
If a change there seems necessary, stop and re-check the plan.

- [x] T004 [P] Write failing JVM tests in `test/core/model/QuantityUnitTest.kt`:
      each new unit's `dimension`, exact `toBaseMultiplier` and
      `displayUnit` (data-model table); `entries` names in the FR-001
      order; `DEFAULT == Gram`; 16 oz = 1 lb, 128 fl oz = 1 gal,
      12 in = 1 ft in base units (`compareTo == 0`); for every unit,
      `displayUnit` is in the same dimension. Replace the
      `Dimension.Length.displayUnitScale` assertion with
      `DisplayUnit.Metre.perBaseUnit == 100`.
- [x] T005 [P] Write failing JVM tests in `test/core/model/OfferTest.kt`:
      `5.98 / 2 lb` and `5.98 / 32 oz` have equal `quantityInBaseUnits`
      and `unitPrice`; `1 gal` = `128 fl oz`; `1 ft` = `12 in`.
- [x] T006 [P] Write failing JVM tests for `DisplayUnit` factors
      (Kilogram 1000, Litre 1000, Metre 100, Piece 1, Pound 453.59237,
      Gallon 3785.411784, Foot 30.48) in
      `test/core/model/QuantityUnitTest.kt` (or a new
      `DisplayUnitTest.kt`).
- [x] T007 [P] Migrate `test/ui/compare/ResultPresenterTest.kt` to the
      `DisplayUnit` parameter (existing cases keep their expected strings)
      and add: Pound scale (delta per g × 453.59237), Gallon, Foot, and the
      16 oz @ 3.49 vs 2 lb @ 5.98 delta rendering as `"0.5"`.
- [x] T008 Add `main/core/model/DisplayUnit.kt` (enum with
      `perBaseUnit`, data-model table).
- [x] T009 Add `Ounce, Pound, FluidOunce, Gallon, Inch, Foot` between
      `Metre` and `Piece` in `main/core/model/QuantityUnit.kt`; extend
      `dimension` and `toBaseMultiplier`; add `displayUnit`.
- [x] T010 Remove `displayUnitScale` from `main/core/model/Dimension.kt`;
      change `ResultPresenter.present` in
      `main/ui/compare/ResultPresenter.kt` to take `displayUnit:
      DisplayUnit?` and scale by `perBaseUnit`; update its KDoc.

**Checkpoint**: T004–T007 green once Phase 3 branches make the module
compile.

---

## Phase 3: User Story 1 — Compare offers priced in US units (Priority: P1) 🎯 MVP

**Goal**: US units selectable; US-unit winners show savings per lb / gal /
ft.

**Independent Test**: Offer A 3.49 / 16 oz, Offer B 5.98 / 2 lb → Offer B,
"Save 0.5 per lb vs Offer A", "14.3% less" (quickstart §US units).

### Tests for User Story 1 (write first, must fail)

- [x] T011 [P] [US1] Add comparator cases in
      `test/core/calc/PriceComparatorTest.kt`: oz vs lb (B wins, percent
      ≈ 14.33), gal vs fl oz (A wins, ≈ 12.88), ft vs in (B wins, ≈ 6.67),
      16 oz @ 3 vs 1 lb @ 3 tie, three US mass offers.
- [x] T012 [P] [US1] Add ViewModel cases in
      `test/ui/compare/CompareViewModelUnitsTest.kt`: oz vs lb produces an
      outcome; Reset returns US units to `Gram`; Undo restores them.
- [x] T013 [P] [US1] Add a saved-state restore case for `FluidOunce` in
      `test/ui/compare/CompareViewModelSavedStateHardeningTest.kt`.
      *(Landed in `CompareViewModelUnitsTest.kt`, next to the 009 length
      restore case.)*
- [x] T014 [P] [US1] Add instrumented cases in
      `androidTest/ui/compare/CompareScreenUnitsTest.kt`: selector lists the
      FR-001 order (scroll to reach `pcs`) and defaults to g; the oz vs lb,
      gal vs fl oz and ft vs in scenarios show "per lb", "per gal" and
      "per ft" (en-US).

### Implementation for User Story 1

- [x] T015 [P] [US1] Add EN strings in `res/values/strings.xml`: six
      `unit_code_*`, six `unit_name_*` and `result_savings_per_lb` /
      `_gal` / `_ft` (contract tables).
- [x] T016 [P] [US1] Add ES strings in `res/values-es/strings.xml`
      (`pulg`, `pie`, "por pie").
- [x] T017 [P] [US1] Add IT strings in `res/values-it/strings.xml`.
- [x] T018 [US1] Add the six branches to `codeRes()` and `nameRes()` in
      `main/ui/compare/CompareScreenUnits.kt`.
- [x] T019 [US1] In `main/ui/compare/CompareScreenResult.kt`: replace
      `resultDimension` with `resultDisplayUnit` (the winner's
      `quantityUnit.displayUnit`, `null` otherwise); pick the savings
      template with an exhaustive `when` over `DisplayUnit`; pass it
      through `main/ui/compare/CompareScreen.kt`.
- [x] T020 [US1] Run `./gradlew :app:testDebugUnitTest` (from `android/`):
      T004–T007, T011–T013 green; then the instrumented T014.

**Checkpoint**: US1 independently testable — the three US scenarios work
end to end.

---

## Phase 4: User Story 2 — Mix metric and US units (Priority: P1)

**Goal**: Same-kind units compare across systems; savings follow the
winner; mixed kinds stay blocked.

**Independent Test**: 10 / 1 kg vs 8 / 2 lb → per lb; 4 / 1 kg vs
8 / 2 lb → per kg (quickstart §Mixed systems).

### Tests for User Story 2 (write first, must fail)

- [x] T021 [P] [US2] Add comparator cases in
      `test/core/calc/PriceComparatorTest.kt`: 10 / 1 kg vs 8 / 2 lb (B
      wins) and 4 / 1 kg vs 8 / 2 lb (A wins).
- [x] T022 [P] [US2] Add presenter / result cases: the kg vs lb outcomes
      render "0.535924" with `DisplayUnit.Pound` and "4.81849" with
      `DisplayUnit.Kilogram` (`test/ui/compare/ResultPresenterTest.kt`).
- [x] T023 [P] [US2] Add ViewModel cases in
      `test/ui/compare/CompareViewModelUnitsTest.kt`: oz vs fl oz, lb vs L,
      ft vs kg, gal vs pcs → `incompatibleUnits == true`, `outcome ==
      null`; kg vs lb → outcome.
- [x] T024 [P] [US2] Add instrumented cases: kg vs lb shows "per lb", then
      after changing Offer A's price to 4 shows "per kg"
      (`androidTest/ui/compare/CompareScreenUnitsTest.kt`); lb vs L shows
      the unchanged incompatible message
      (`androidTest/ui/compare/CompareScreenIncompatibleUnitsTest.kt`).

### Implementation for User Story 2

- [x] T025 [US2] No production change expected beyond T019 (the gate is
      generic and the display unit already follows the winner). If T021–
      T024 fail, fix in `CompareScreenResult.kt` only.

**Checkpoint**: US1 + US2 green.

---

## Phase 5: User Story 3 — Accessible, localized US units (Priority: P2)

**Goal**: New options announced with full names in three locales; `fl oz`
fits at 200%.

### Tests for User Story 3

- [x] T026 [P] [US3] Add a case in
      `androidTest/ui/compare/CompareScreenAccessibilityTest.kt`: the `fl oz`
      and `ft` options expose "fluid ounces" / "feet"; the oz vs lb result
      live region contains "per lb".
- [x] T027 [P] [US3] Add a 200% font case in
      `androidTest/ui/compare/CompareScreenLargeFontTest.kt` (or
      `CompareScreenCompactRowTest.kt`): an offer set to `fl oz` shows the
      full code without clipping and keeps the feature 006 layout.
- [x] T028 [P] [US3] Extend `androidTest/LocalizedResourcesTest.kt`:
      `unit_code_ft` is "pie" in es-ES and "ft" in it-IT;
      `unit_name_fluid_ounce` is "onzas líquidas" / "once liquide".

### Implementation for User Story 3

- [x] T029 [US3] *(Not needed: `UNIT_SELECTOR_WIDTH` unchanged.)* If T027 fails, widen `UNIT_SELECTOR_WIDTH` in
      `main/ui/compare/CompareScreenUnits.kt` only as far as needed and
      rerun the compact-row and layout tests (research §6).

**Checkpoint**: All three stories green.

---

## Phase 6: Polish & Cross-Cutting Concerns

- [x] T030 Run the full gate from `android/`: `./gradlew lint detekt
      testDebugUnitTest jacocoTestReport` plus
      `connectedDebugAndroidTest`; JaCoCo core threshold must hold.
- [ ] T031 Manual [quickstart.md](./quickstart.md) on Marco's device (en,
      es, it, TalkBack, 200%, rotation, reset / undo / remove, metric
      regression).
- [ ] T032 Release prep (separate PR **AX**): versionCode 18 / **0.1.17**
      in `android/app/build.gradle.kts`;
      `fastlane/metadata/android/{en-US,es-ES}/changelogs/18.txt`; store
      descriptions en / es / it mention US units; README version link and
      feature list; `docs/fdroid.md` history + twin metadata;
      `docs/project-status.md` (shipped row 012, versionCode map, cadence
      row, backlog); ledger entries AV / AW.
- [ ] T033 After the `v0.1.17` tag: comment on issue #75 that oz, lb,
      fl oz, gal, in and ft shipped and that area units (sq ft, cu ft,
      cu yd, m², m³) are a separate feature.

---

## Dependencies & Execution Order

- **Phase 1** done in the planning PR.
- **Phase 2** (T004–T010) blocks everything. T009 / T010 break the
  exhaustive `when`s and the presenter callers until T018 / T019 land, so
  commit T008–T010 and T015–T019 together (one green commit after the red
  tests).
- **US1** (Phase 3) is the MVP. **US2** (Phase 4) needs only Phase 2 and
  T019; its tests can be written in parallel with US1's.
- **US3** (Phase 5) depends on T015–T018.
- **Phase 6** after all stories; T032 / T033 in later PRs.

## Parallel Example: User Story 1

```text
# Red tests, different files, in parallel:
T011 PriceComparatorTest   T012 CompareViewModelUnitsTest
T013 SavedStateHardeningTest   T014 CompareScreenUnitsTest
# Strings in parallel:
T015 values/strings.xml   T016 values-es/strings.xml   T017 values-it/strings.xml
```

## Implementation Strategy

1. **MVP**: Phases 2 + 3 → the three US scenarios work.
2. **Same PR (AV)**: Phases 4 + 5 + T030–T031. Small enough for one PR.
3. **Release prep (AW)**: T032; then Marco tags `v0.1.17` and T033.

## Notes

- Commit after each logical group; English Conventional Commits,
  GPG-signed.
- Total: 33 tasks (3 done in planning). US1: 10, US2: 5, US3: 4.
- If a `[NEEDS CLARIFICATION]` surfaces while executing, stop and ask Marco.
