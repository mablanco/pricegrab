# Implementation Plan: Area and Bulk Volume Units

**Branch**: `013-area-units` | **Date**: 2026-12-31 | **Spec**: [spec.md](./spec.md)
**Input**: Feature specification from `/specs/013-area-units/spec.md`

## Summary

Add **m², sq ft, sq yd** (a new Area kind) and **m³, cu ft, cu yd** (joining
Volume) to every offer's unit selector, finishing GitHub issue #75. Each new
unit is its own savings unit (per sq ft, per cu yd, …), and the winner still
decides the savings unit (012). With 19 units the menu is grouped under
headers: Weight, Volume, Length, Area, Count.

Technical approach: `Dimension.Area`, six `QuantityUnit` values reordered so
each kind is contiguous, six `DisplayUnit` values. `QuantityUnitSelector`
groups `QuantityUnit.entries` by dimension and emits a non-clickable heading
row per group. New strings in en / es / it (and ru if `values-ru` exists).
`PriceComparator`, `ComparisonGate`, `OfferParser`, `CompareViewModel`,
`ResultPresenter` and saved state need **no** change. Ship via planning
(**AZ**) → implementation (**BA**) → release prep (**BB**).

## Technical Context

**Language/Version**: Kotlin 2.4.21, AGP 9.5.1, Gradle 9.9.0 — unchanged.

**Primary Dependencies**: None new. Material 3 `ExposedDropdownMenu` with a
plain `Text` row per header (`semantics { heading() }`).

**Storage**: N/A. Saved state stores enum names; reordering is safe.

**Testing**:

- JVM unit:
  - `QuantityUnitTest`: new units' kind, exact factor and display unit;
    grouped `entries` order; units of a kind contiguous and in `Dimension`
    order; 9 sq ft = 1 sq yd, 27 cu ft = 1 cu yd, 1 m³ = 1000 L.
  - `OfferTest`, `PriceComparatorTest`: the contract's flooring, carpet,
    mulch and concrete cases and both ties.
  - `ResultPresenterTest`: the six new scales.
  - `CompareViewModelUnitsTest`: area vs m / kg / L / pcs → incompatible;
    m³ vs L → compares; reset / undo / restore with `SquareFoot`.
- Instrumented:
  - `CompareScreenUnitsTest`: menu headers and units in order (positions in
    root, as fixed in #93); headers not clickable; flooring and concrete
    scenarios show per m² / per cu yd.
  - `CompareScreenIncompatibleUnitsTest`: updated message, m² vs m.
  - `CompareScreenAccessibilityTest`: headers are headings; option names.
  - `CompareScreenLargeFontTest`: `cu ft` at 200%.
  - `LocalizedResourcesTest`: es `pie²`, it `ft³`, es header "Superficie".
- Manual: [quickstart.md](./quickstart.md) on Marco's device.

**Constraints**: offline; no permissions; F-Droid Mode B untouched;
comparison math, rounding, tie rules and the six-offer cap unchanged.

**Scale/Scope**: ~60–100 LOC production (enum values, header rows) +
strings in three or four locales + ~250 LOC tests. Release prep targets
**0.1.18** (versionCode 19), possibly with the Russian translation (#98).

## Constitution Check

| Principle / section | Gate | Plan evidence | Status |
|---------------------|------|---------------|--------|
| I. Modern Mobile UX | M3, clear invalid states | Grouped menu keeps 19 units scannable; area mixes reuse the error state. | ✅ |
| II. Accessibility (NON-NEGOTIABLE) | TalkBack, 200% font, 48 dp | Headers are headings; options keep full-name descriptions; selector already grows with font. | ✅ |
| III. Internationalization | All copy in resources | Codes, names, headers, savings and the updated message in en / es / it (+ ru). | ✅ |
| IV. Offline-First Performance | No network, ≤ 2 s cold start | No I/O or deps. | ✅ |
| V. Test-First Quality (NON-NEGOTIABLE) | Red → Green; CI gates | Failing JVM + instrumented tests first. | ✅ |
| Privacy & Platform | F-Droid-compatible | No permissions, storage, network or build changes. | ✅ |

**Post-design re-check**: Passes. See [research.md](./research.md),
[data-model.md](./data-model.md), [contracts/area-units.md](./contracts/area-units.md).

## Project Structure

```text
specs/013-area-units/
├── plan.md  research.md  data-model.md  quickstart.md  spec.md  tasks.md
├── contracts/area-units.md
└── checklists/requirements.md
```

Source touch list:

```text
android/app/src/main/kotlin/com/mablanco/pricegrab/
├── core/model/{Dimension,DisplayUnit,QuantityUnit}.kt   # MODIFY
└── ui/compare/
    ├── CompareScreenUnits.kt      # MODIFY — grouped menu, code/name branches
    └── CompareScreenResult.kt     # MODIFY — six savings templates
android/app/src/main/res/values{,-es,-it}/strings.xml (+ values-ru)
android/app/src/test/…  android/app/src/androidTest/…   # tests above
```

## Complexity Tracking

> No constitution violations.

## PR cadence

| Letter | Branch / PR | Contents |
|--------|-------------|----------|
| **AZ** | `013-area-units` (this branch) | Planning only; no app source |
| **BA** | `feat/050-area-units-impl` | Implementation + tests |
| **BB** | `chore/051-fdroid-doc-sync-v0.1.18` | Version, changelogs, listing, docs |
