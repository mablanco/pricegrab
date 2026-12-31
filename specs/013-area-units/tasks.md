---
description: "Task list for feature 013 — area and bulk volume units (m², sq ft, sq yd, m³, cu ft, cu yd)"
---

# Tasks: Area and Bulk Volume Units

**Input**: Design documents from `/specs/013-area-units/`

**Tests**: REQUIRED (constitution V). New JVM and instrumented tests MUST
fail before the model, menu and strings change.

Paths: `main/…`, `test/…`, `androidTest/…`, `res/…` as in
[`specs/012-us-units/tasks.md`](../012-us-units/tasks.md).

## Phase 1: Setup

- [x] T001 [P] Ledger entry **AZ** in `specs/001-unit-price-comparison/tasks.md`
      — done in planning commit.
- [x] T002 [P] `docs/project-status.md`: active feature, cadence row
      (AZ / BA / BB → v0.1.18), backlog line for area units — done in
      planning commit.
- [x] T003 [P] `.specify/feature.json` and `.cursor/rules/specify-rules.mdc`
      → `specs/013-area-units` — done in planning commit.

## Phase 2: Foundational (model)

**⚠️ CRITICAL**: `PriceComparator`, `ComparisonGate`, `OfferParser`,
`ResultPresenter`, `CompareViewModel` and `CompareViewModelKeys` stay
untouched.

- [x] T004 [P] Failing tests in `test/core/model/QuantityUnitTest.kt`: new
      units' kind, exact factor and display unit; grouped `entries` order
      (contract); each kind contiguous and in `Dimension` order; 9 sq ft =
      1 sq yd, 27 cu ft = 1 cu yd, 1 m³ = 1000 L; extend the display-unit
      factor test to the six new values.
- [x] T005 [P] Failing tests in `test/core/model/OfferTest.kt`: 20 sq ft and
      the equivalent m² give equal unit price; 1 m³ = 1000 L.
- [x] T006 Add `Area` between `Length` and `Count` in `main/core/model/Dimension.kt`.
- [x] T007 Add the six `DisplayUnit` values.
- [x] T008 Add the six `QuantityUnit` values and reorder `entries` into the
      grouped order; extend `dimension`, `toBaseMultiplier`, `displayUnit`.

## Phase 3: US1 — area (P1) 🎯 MVP

- [x] T009 [P] [US1] Comparator cases (flooring, carpet, sq ft / sq yd tie)
      in `test/core/calc/PriceComparatorTest.kt`.
- [x] T010 [P] [US1] Presenter scales for SquareMetre, SquareFoot,
      SquareYard in `test/ui/compare/ResultPresenterTest.kt`.
- [x] T011 [P] [US1] ViewModel: area vs m / kg / L / pcs → incompatible;
      reset / undo / restore with `SquareFoot`
      (`test/ui/compare/CompareViewModelUnitsTest.kt`).
- [x] T012 [P] [US1] Instrumented flooring scenario (per m²) and m² vs m
      with the updated message (`CompareScreenUnitsTest`,
      `CompareScreenIncompatibleUnitsTest`).
- [x] T013 [P] [US1] Strings en / es / it: area codes, names, savings
      templates, updated `error_incompatible_units`.
- [x] T014 [US1] `codeRes` / `nameRes` branches and the six templates in
      `formatSavingsLine`.

## Phase 4: US2 — bulk volume (P1)

- [x] T015 [P] [US2] Comparator cases: mulch (L vs m³), concrete (cu yd vs
      cu ft), cu ft / cu yd tie; presenter scales for the three volume
      display units.
- [x] T016 [P] [US2] Instrumented concrete scenario (per cu yd).
- [x] T017 [P] [US2] Strings en / es / it for m³, cu ft, cu yd.

## Phase 5: US3 — grouped menu (P2)

- [x] T018 [P] [US3] Instrumented: headers and units in the contract order
      (positions in root); tapping a header leaves the menu open and the
      unit unchanged; headers carry `heading()` semantics
      (`CompareScreenUnitsTest`, `CompareScreenAccessibilityTest`).
- [x] T019 [P] [US3] Header strings en / es / it.
- [x] T020 [US3] Grouped menu in `main/ui/compare/CompareScreenUnits.kt`:
      one non-clickable heading row per `Dimension` before its units.
- [x] T021 [P] [US3] `LocalizedResourcesTest`: es `pie²` and "Superficie",
      it `ft³`.
- [x] T022 [P] [US3] 200% font: `cu ft` shown in full
      (`CompareScreenLargeFontTest`).
- [x] T023 [US3] Update existing order assertions (012 menu-order test,
      `selectUnit` scroll helper if headers shift items).

## Phase 6: Russian (only if `values-ru` is in `main`)

- [ ] T024 *(skipped in PR BA: `values-ru` is not in `main` yet)* Add every new string (codes, names, headers, savings, updated
      message) to `res/values-ru/strings.xml`.

## Phase 7: Polish

- [ ] T025 Full gate: `lint detekt testDebugUnitTest jacocoTestReport` +
      `connectedDebugAndroidTest`.
- [ ] T026 Manual [quickstart.md](./quickstart.md) on Marco's device
      (en / es / it, TalkBack, 200%).
- [ ] T027 Release prep (PR **BB**): versionCode 19 / **0.1.18**; changelogs
      en / es / it for code 19; area and bulk units in the en / es / it
      descriptions; README; `docs/fdroid.md`; `docs/project-status.md`;
      ledger BA / BB.
- [ ] T028 After the `v0.1.18` tag: comment on and close issue #75.

## Dependencies

- T006–T008 break exhaustive `when`s until T014 lands: commit them together
  after the red tests.
- US1 and US2 share the model; US3 depends on T008 (grouped order).
