# Implementation Plan: US Customary Units (oz, lb, fl oz, gal, in, ft)

**Branch**: `012-us-units` | **Date**: 2026-12-12 | **Spec**: [spec.md](./spec.md)
**Input**: Feature specification from `/specs/012-us-units/spec.md`

## Summary

Add **oz, lb, fl oz, gal, in** and **ft** to every offer's unit selector
(GitHub issue #75). The new units join the existing measure kinds (weight,
volume, length), so a kg offer can be compared with a lb offer. The savings
line follows the **winning** offer's unit system: per lb, per gal or per ft
when a US unit wins, per kg, per L or per m otherwise.

Technical approach: six new `QuantityUnit` values with exact factors to the
existing base units (g, ml, cm). The one structural change is the savings
display unit: a new `DisplayUnit` enum (kg, L, m, piece, lb, gal, ft) with
its factor per base unit replaces `Dimension.displayUnitScale`, and each
`QuantityUnit` names its `displayUnit`. The screen passes the winner's
display unit to `ResultPresenter` and picks the savings template from it.
`PriceComparator`, `ComparisonGate`, `OfferParser`, `CompareViewModel` and
saved-state handling need **no** change. Ship via planning (**AU**) →
implementation (**AV**) → release prep (**AW**).

## Technical Context

**Language/Version**: Kotlin 2.4.21 (built-in Kotlin in AGP 9.5.1),
Gradle 9.9.0 — unchanged.

**Primary Dependencies**: None new. The Material 3 `ExposedDropdownMenu`
already renders the selector from `QuantityUnit.entries` and scrolls when
the list is taller than the window.

**Storage**: N/A. Units persist only through the existing
`SavedStateHandle` keys, which store `QuantityUnit.name`; the six new names
round-trip with no key or migration change.

**Testing**:

- JVM unit:
  - `QuantityUnitTest`: dimension, exact multiplier and display unit of
    each new unit; `entries` order; 16 oz = 1 lb, 128 fl oz = 1 gal,
    12 in = 1 ft in base units; every unit's display unit factor equals
    the matching unit's multiplier.
  - `OfferTest`: `5.98 / 2 lb` and `5.98 / 32 oz` have equal unit price.
  - `PriceComparatorTest`: oz vs lb, gal vs fl oz, ft vs in, kg vs lb
    (both winners), 16 oz vs 1 lb tie, three US mass offers.
  - `ResultPresenterTest`: migrate to `DisplayUnit`; add Pound, Gallon,
    Foot scale cases and the "0.5" rounding case.
  - `CompareViewModelUnitsTest`: oz vs fl oz, lb vs L, ft vs kg, gal vs
    pcs → incompatible; kg vs lb → compares; reset / undo with US units.
  - `CompareViewModelSavedStateHardeningTest`: `FluidOunce` restores.
- Compose UI / instrumented:
  - `CompareScreenUnitsTest`: selector order (scrolling to `pcs`); the
    oz vs lb scenario shows "per lb"; the kg vs lb scenario follows the
    winner (per lb, then per kg after swapping prices).
  - `CompareScreenIncompatibleUnitsTest`: lb vs L shows the unchanged
    message.
  - `CompareScreenAccessibilityTest`: US options expose their full names.
  - `CompareScreenLargeFontTest` / `CompareScreenCompactRowTest`: `fl oz`
    at 200% is not clipped.
  - `LocalizedResourcesTest`: `result_savings_per_ft` in es is
    "…por pie…" and in it "…per ft…".
- Manual: [quickstart.md](./quickstart.md) on Marco's device, TalkBack +
  200%, en / es / it.
- Coverage: JaCoCo core gate unchanged; `DisplayUnit` and the new branches
  are in `core/model` and covered by the JVM tests.

**Target Platform**: Android, `minSdk` 24, `targetSdk` 35, `compileSdk` 37
— unchanged.

**Project Type**: mobile-app (single Android application, no backend).

**Performance Goals**: O(1) `BigDecimal` arithmetic as today; six more
dropdown items. Cold start ≤ 2 s unchanged.

**Constraints**:

- Fully offline; no new permissions; F-Droid Mode B reproducibility
  invariants (`docs/fdroid.md` §4) untouched — no build config change.
- EN, ES and IT for every new string.
- `UNIT_SELECTOR_WIDTH` (100 dp) changes only if the `fl oz` test proves it
  necessary (research §6).
- Do not change comparison math, rounding, tie rules or the six-offer cap.

**Scale/Scope**: ~60–90 LOC production (one new enum, six enum values,
branches, presenter signature) + strings in three locales + ~200–300 LOC
tests. No version bump in the implementation PR; release prep targets
**0.1.17** (versionCode 18).

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle / section | Gate | Plan evidence | Status |
|---------------------|------|---------------|--------|
| I. Modern Mobile UX | M3, single-purpose flow, clear invalid states | Same dropdown with six more options; mixed measure kinds reuse the existing error; no new setting. | ✅ |
| II. Accessibility (NON-NEGOTIABLE) | TalkBack, 200% font, 48 dp targets | Full-name content descriptions for every new option; result live region reads the visible line; 200% test covers `fl oz`. | ✅ |
| III. Internationalization | All copy in resources, locale numerals | New codes, names and three savings templates in `values`, `values-es`, `values-it`; Spanish `pulg` / `pie`. | ✅ |
| IV. Offline-First Performance | No network, ≤ 2 s cold start, config-change safe | No I/O or deps; saved state stores enum names. | ✅ |
| V. Test-First Quality (NON-NEGOTIABLE) | Red → Green → Refactor; CI gates | Failing JVM + instrumented tests first (tasks Phase 2–3); coverage gate unchanged. | ✅ |
| Privacy & Platform | No trackers, F-Droid-compatible | No permissions, storage, network or build changes. | ✅ |

**Post-design re-check**: Passes. Decisions in [research.md](./research.md),
entities in [data-model.md](./data-model.md), behaviour pinned in
[contracts/us-units.md](./contracts/us-units.md).

## Project Structure

### Documentation (this feature)

```text
specs/012-us-units/
├── plan.md              # This file
├── research.md          # Phase 0
├── data-model.md        # Phase 1
├── quickstart.md        # Phase 1 manual verification
├── contracts/
│   └── us-units.md      # Phase 1
├── checklists/
│   └── requirements.md
├── spec.md
└── tasks.md             # /speckit.tasks
```

### Source Code (touch list)

```text
android/app/src/main/kotlin/com/mablanco/pricegrab/
├── core/model/Dimension.kt          # MODIFY — drop displayUnitScale
├── core/model/DisplayUnit.kt        # NEW
├── core/model/QuantityUnit.kt       # MODIFY — six units, displayUnit
└── ui/compare/
    ├── ResultPresenter.kt           # MODIFY — takes DisplayUnit
    ├── CompareScreen.kt             # MODIFY — passes the winner's display unit
    ├── CompareScreenResult.kt       # MODIFY — template per DisplayUnit; resultDisplayUnit
    └── CompareScreenUnits.kt        # MODIFY — codeRes / nameRes branches

android/app/src/main/res/values{,-es,-it}/strings.xml   # MODIFY

android/app/src/test/kotlin/com/mablanco/pricegrab/
├── core/model/{QuantityUnitTest,OfferTest}.kt
├── core/calc/PriceComparatorTest.kt
└── ui/compare/{ResultPresenterTest,CompareViewModelUnitsTest,CompareViewModelSavedStateHardeningTest}.kt

android/app/src/androidTest/kotlin/com/mablanco/pricegrab/
├── LocalizedResourcesTest.kt
└── ui/compare/
    ├── CompareScreenUnitsTest.kt
    ├── CompareScreenIncompatibleUnitsTest.kt
    ├── CompareScreenAccessibilityTest.kt
    └── CompareScreenLargeFontTest.kt (or CompactRowTest)
```

**Structure Decision**: Single module `android/app`. One new production
file (`DisplayUnit.kt`). `PriceComparator`, `ComparisonGate`,
`OfferParser`, `CompareViewModel`, `CompareViewModelKeys` stay untouched.

## Complexity Tracking

> No constitution violations. Table left empty intentionally.

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|-------------------------------------|
| — | — | — |

## Implementation phases (preview for `/speckit.tasks`)

1. **Tests first (red)**: JVM tests for the new units, exact conversions,
   display units, comparator cases and presenter scales; ViewModel gate
   tests; instrumented selector / result / a11y / large-font assertions.
2. **Model**: `DisplayUnit`, six `QuantityUnit` values, drop
   `Dimension.displayUnitScale`.
3. **Presenter + UI + strings**: `ResultPresenter` takes `DisplayUnit`;
   `resultDisplayUnit` replaces `resultDimension`; template per display
   unit; `codeRes` / `nameRes` branches; strings in en / es / it.
4. **Regression + manual**: full unit + instrumented suites, lint, detekt,
   JaCoCo; quickstart on device (TalkBack, 200%, three locales).
5. **Release prep** (separate PR): **0.1.17** / versionCode 18,
   changelogs en/es for code 18, store descriptions en/es/it, README,
   `docs/fdroid.md`, `docs/project-status.md`; comment on issue #75 after
   the tag.

## PR cadence

| Letter | Branch / PR | Contents |
|--------|-------------|----------|
| **AU** | `012-us-units` (this branch) | Spec + plan + research + data-model + contracts + quickstart + tasks (planning only; no app source) |
| **AV** | `feat/046-us-units-impl` | Implementation + tests |
| **AW** | `fix/047-unit-selector-large-font` | Selector width follows the longest code at large font sizes (found in manual QA) |
| **AX** | `chore/048-fdroid-doc-sync-v0.1.17` | Version, changelogs, store listing, status / F-Droid docs |

Global ledger: `specs/001-unit-price-comparison/tasks.md` gains the AU
entry in this planning PR.
