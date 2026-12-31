---
description: "Task list for feature 001 — unit-price comparison screen"
---

# Tasks: Unit-Price Comparison Screen

**Input**: Design documents from `/specs/001-unit-price-comparison/`
**Prerequisites**: plan.md (required), spec.md (required), research.md,
data-model.md, contracts/price-comparator.md, quickstart.md

**Tests**: INCLUDED. The spec (FR-011) and the constitution (Principle V,
NON-NEGOTIABLE) both require tests, so every story below explicitly lists
its test tasks and they must be written **before** the corresponding
implementation tasks (TDD).

**Organization**: tasks are grouped by user story from `spec.md`.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: can run in parallel (different files, no dependencies on
  incomplete tasks).
- **[Story]**: `[US1]` or `[US2]`. Setup, Foundational and Polish phases
  carry no story label.
- File paths are absolute within the repository.

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Project initialization — produces a buildable, lintable,
testable Android module that ships a placeholder screen. No feature logic.

- [ ] T001 Create Gradle wrapper at `android/gradlew`, `android/gradlew.bat`, `android/gradle/wrapper/gradle-wrapper.jar`, `android/gradle/wrapper/gradle-wrapper.properties` (Gradle 8.11.1).
- [ ] T002 Create version catalog at `android/gradle/libs.versions.toml` with pinned toolchain, Compose BOM, lifecycle, test and static-analysis versions.
- [ ] T003 Create root Gradle scripts at `android/settings.gradle.kts` (pluginManagement + repositories + `include(":app")`) and `android/build.gradle.kts` (top-level plugin aliases only).
- [ ] T004 Create `android/gradle.properties` with JVM args, AndroidX flag, non-transitive R class, Kotlin official code style.
- [ ] T005 Create `android/app/build.gradle.kts` wiring AGP + Kotlin + Compose compiler + detekt + JaCoCo, declaring `namespace = "com.mablanco.pricegrab"`, `minSdk` 24, `targetSdk` 35, `compileSdk` 35, Compose BOM dependencies, unit + Compose UI test dependencies, a `signingConfigs.release` sourced from environment variables, and a `jacocoTestReport` task covering `testDebugUnitTest`.
- [ ] T006 Create `android/app/proguard-rules.pro` (start minimal; only add keep rules when R8 strips something needed).
- [ ] T007 Create `android/app/src/main/AndroidManifest.xml` with no runtime permissions, no `INTERNET`, a `dataExtractionRules` / `fullBackupContent` reference, `MainActivity` as launcher.
- [ ] T008 [P] Create the placeholder launcher icon at `android/app/src/main/res/drawable/ic_launcher.xml` (vector; replace with final art before v1.0.0).
- [ ] T009 [P] Create `android/app/src/main/res/xml/backup_rules.xml` (empty) and `android/app/src/main/res/xml/data_extraction_rules.xml` (empty cloud-backup + device-transfer).
- [ ] T010 [P] Create bridging XML theme at `android/app/src/main/res/values/themes.xml` (parent `Theme.Material.Light.NoActionBar`, transparent system bars).
- [ ] T011 [P] Create `android/app/src/main/res/values/strings.xml` with only `app_name` + placeholder-screen message.
- [ ] T012 [P] Create `android/app/src/main/res/values-es/strings.xml` mirroring T011 in Spanish.
- [ ] T013 [P] Create Material 3 theme scaffolding: `android/app/src/main/kotlin/com/mablanco/pricegrab/ui/theme/Color.kt`, `Theme.kt` (light + dark + dynamic color on API ≥ 31), `Type.kt`.
- [ ] T014 Create `android/app/src/main/kotlin/com/mablanco/pricegrab/MainActivity.kt` as an edge-to-edge `ComponentActivity` that sets `PriceGrabApp()` as content.
- [ ] T015 Create `android/app/src/main/kotlin/com/mablanco/pricegrab/PriceGrabApp.kt` with `PriceGrabTheme { Scaffold { placeholder text from strings } }` + `@Preview`.
- [ ] T016 Create `android/app/src/test/kotlin/com/mablanco/pricegrab/ScaffoldSmokeTest.kt` — a trivial JUnit 4 passing test so the unit-test task is never empty. Deleted or replaced when Phase 2 tests land.
- [ ] T017 [P] Create `android/detekt.yml` (builds upon default config; relaxes `MaxLineLength` to 120 and allows PascalCase function names for Composables).
- [ ] T018 [P] Create `android/.editorconfig` (4-space indent for Kotlin, 2-space for YAML/XML/TOML, LF endings, final newline).
- [ ] T019 Create `.github/workflows/android-ci.yml` with jobs: `build` (lint + detekt + unit tests + JaCoCo + assembleDebug; uploads APK & reports), `instrumented-tests` (gated by `run-instrumented` label until Phase 3; runs `connectedDebugAndroidTest` on `reactivecircus/android-emulator-runner@v2` API 34 ATD), and `release` (tag-triggered, decodes `SIGNING_KEYSTORE_BASE64`, runs `assembleRelease`, uploads signed APK to the tag's GitHub Release).

**Checkpoint**: `./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:detekt` all green on CI. Placeholder screen launches on a device/emulator.

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Pure-Kotlin domain + calculation core. Test-first. Required by
both US1 and US2 before any UI work.

**⚠️ CRITICAL**: no user-story work begins until this phase passes.

### Tests (write first, watch them fail)

- [ ] T020 [P] Write `android/app/src/test/kotlin/com/mablanco/pricegrab/core/calc/PriceComparatorTest.kt` containing the eleven-case canonical suite from `specs/001-unit-price-comparison/contracts/price-comparator.md` (cases 1–11). Suite MUST fail to compile initially (classes don't exist yet) → fail → turn green after T024–T026.
- [ ] T021 [P] Write `android/app/src/test/kotlin/com/mablanco/pricegrab/core/format/LocaleNumberFormatterTest.kt` asserting parse/format round-trips for `en-US` and `es-ES` (commas vs dots, grouping, large numbers, locale-sensitive decimal separator).
- [ ] T022 [P] Write `android/app/src/test/kotlin/com/mablanco/pricegrab/core/format/OfferParserTest.kt` asserting every `OfferParseResult` variant (`Success`, `InvalidPrice`, `InvalidQuantity`, `NegativePrice`, `NonPositiveQuantity`).

### Implementation

- [ ] T023 [P] Create `android/app/src/main/kotlin/com/mablanco/pricegrab/core/model/Offer.kt` (immutable; `price: BigDecimal`, `quantity: BigDecimal`; `unitPrice` as a derived computed property using `MathContext.DECIMAL64`; `require` validation).
- [ ] T024 [P] Create `android/app/src/main/kotlin/com/mablanco/pricegrab/core/model/ComparisonOutcome.kt` (sealed interface: `Tie`, `AWins(perUnitDelta, percentDelta)`, `BWins(perUnitDelta, percentDelta)`).
- [ ] T025 [P] Create `android/app/src/main/kotlin/com/mablanco/pricegrab/core/format/LocaleNumberFormatter.kt` wrapping `NumberFormat.getInstance(locale)`; exposes `parse(String, Locale): BigDecimal?` and `format(BigDecimal, Locale, fractionDigits): String`.
- [ ] T026 [US0] Create `android/app/src/main/kotlin/com/mablanco/pricegrab/core/format/OfferParser.kt` mapping a `(priceRaw, qtyRaw, Locale)` triple to an `OfferParseResult` (uses T025 + T023).
- [ ] T027 Create `android/app/src/main/kotlin/com/mablanco/pricegrab/core/calc/PriceComparator.kt` per the contract in `specs/001-unit-price-comparison/contracts/price-comparator.md`; throws `IllegalArgumentException` on precondition violation.
- [ ] T028 Run `./gradlew :app:testDebugUnitTest :app:jacocoTestReport` and confirm all tests pass locally.
- [ ] T029 Add a JaCoCo coverage-gate task `jacocoCoverageVerification` in `android/app/build.gradle.kts` with a `minimum = 0.90` rule scoped to classes under `com/mablanco/pricegrab/core/calc/**`; wire it into `:app:check`.
- [ ] T030 Delete `android/app/src/test/kotlin/com/mablanco/pricegrab/ScaffoldSmokeTest.kt` now that real tests exist.

**Checkpoint**: calculator green, formatter green, coverage gate green, CI still green.

---

## Phase 3: User Story 1 — Identify Cheaper Offer (Priority: P1) 🎯 MVP

**Goal**: A shopper enters the price and quantity for two offers and the
screen tells them which one is cheaper per unit, with a non-color cue and
an accessible announcement. No quantitative savings shown yet (US2 adds that).

**Independent test**: open the app, enter the two example pairs from
`spec.md` Acceptance Scenario A1 (or A4), observe that the correct offer is
highlighted and named as cheaper; rotate the device and confirm state
survives; enable TalkBack and confirm the result is announced; switch the
device language to Spanish and confirm the UI and decimal separator follow.

### Tests for User Story 1 (write first, watch them fail)

- [ ] T031 [P] [US1] Write `android/app/src/androidTest/kotlin/com/mablanco/pricegrab/ui/compare/CompareScreenIdentifyWinnerTest.kt` — happy path: enter A=(2.50, 500), B=(4.00, 1000); assert that the result node shows the "Offer B is cheaper" string (non-color cue present: icon + text + position).
- [ ] T032 [P] [US1] Write `android/app/src/androidTest/kotlin/com/mablanco/pricegrab/ui/compare/CompareScreenTieTest.kt` — same unit price both sides → result announces a tie.
- [ ] T033 [P] [US1] Write `android/app/src/androidTest/kotlin/com/mablanco/pricegrab/ui/compare/CompareScreenValidationTest.kt` — quantity = 0 in either offer suppresses the winner and shows the "quantity must be greater than zero" error on that field.
- [ ] T034 [P] [US1] Locale-aware parsing (comma decimal separator in `es-ES`) is covered at the JVM-unit-test level by `LocaleNumberFormatterTest` and `OfferParserTest`. The originally-planned `CompareScreenLocaleEsTest` instrumented test was dropped: `Locale.setDefault` from `@BeforeClass` does not reliably propagate into the target app's process on the AOSP ATD image, and per-app locale APIs (`LocaleManager.setApplicationLocales`) are Android 13+ only while `minSdk` is 24. Revisit when Android 13 becomes the minimum supported version.
- [ ] T035 [P] [US1] Write `android/app/src/androidTest/kotlin/com/mablanco/pricegrab/ui/compare/CompareScreenConfigChangeTest.kt` — enter both offers, rotate via `activityRule.scenario.recreate()`, assert all four fields and the result are preserved.
- [ ] T036 [P] [US1] Write `android/app/src/androidTest/kotlin/com/mablanco/pricegrab/ui/compare/CompareScreenAccessibilityTest.kt` — assert every interactive node has a non-empty `contentDescription`; result node is a polite live region; touch targets ≥ 48 dp.

### Implementation for User Story 1

- [ ] T037 [P] [US1] Create `android/app/src/main/kotlin/com/mablanco/pricegrab/ui/compare/CompareUiState.kt` (data class + `InputError` enum as in `data-model.md`).
- [ ] T038 [US1] Create `android/app/src/main/kotlin/com/mablanco/pricegrab/ui/compare/CompareViewModel.kt` that holds a `MutableStateFlow<CompareUiState>`, uses `SavedStateHandle` for all four `*Raw` fields, parses via `OfferParser`, computes via `PriceComparator`, and exposes a `state: StateFlow<CompareUiState>`.
- [ ] T039 [US1] Create `android/app/src/main/kotlin/com/mablanco/pricegrab/ui/compare/CompareScreen.kt` — composable with two (price, quantity) input groups (`OutlinedTextField`, `KeyboardType.Decimal`, labelled `contentDescription`), inline error text, and a result card that shows a localized "Offer X is cheaper" message with an icon and no reliance on color alone. Wrap the result in `Modifier.semantics { liveRegion = Polite; contentDescription = localized summary }`.
- [ ] T040 [US1] Extend `android/app/src/main/res/values/strings.xml` and `android/app/src/main/res/values-es/strings.xml` with every user-visible string for US1 (field labels, hints, errors, winner messages, tie message, accessibility descriptions).
- [ ] T041 [US1] Wire `CompareScreen` into `PriceGrabApp.kt` behind the theme; remove the placeholder message.
- [ ] T042 [US1] Run `./gradlew :app:connectedDebugAndroidTest` locally on an API 34 emulator and ensure all US1 instrumented tests are green. Remove the Phase 1 instrumented-tests gate by deleting the `run-instrumented` label check in `.github/workflows/android-ci.yml`.
- [x] T043 [US1] `README.md` rewritten in PR D (`chore/005-release-polish`): status badge moved to *pre-release*, "Project status" sections updated, a "How to build" section added pointing at `quickstart.md`, and the distribution section now links to the fastlane metadata. Real screenshots remain a follow-up (T054).

**Checkpoint**: MVP is demo-able. US1 passes independently of US2. CI green, instrumented tests green, coverage gate intact.

---

## Phase 4: User Story 2 — Quantify Savings (Priority: P2)

**Goal**: The result card now shows *by how much* the cheaper offer is
cheaper, both as an absolute per-unit delta in locale-appropriate format and
as a percentage rounded to one decimal place. The TalkBack announcement is
enriched accordingly.

**Independent test**: repeat Acceptance Scenario A1 from `spec.md` and
confirm that the result now reads something like "Offer B is cheaper — saves
0.001 per unit (20% less)." Rotate to confirm the numbers are preserved.
TalkBack announces the savings phrase.

### Tests for User Story 2 (write first, watch them fail)

- [x] T044 [P] [US2] Added `CompareScreenSavingsTest.bWinsShowsAbsoluteAndPercentSavings` covering 2.50/500 vs 4.00/1000 → "0.001 per unit, 20%". The polite live region is verified by `CompareScreenAccessibilityTest.resultPaneAnnouncesHeadlineAndSavings`.
- [x] T045 [P] [US2] Added `CompareScreenSavingsTest.freeOfferShowsHundredPercentSavings` (0/100 vs 5/100 → 0.05 per unit, 100% less) plus `tieHidesSavingsRow` to lock in the tie behavior.
- [x] T046 [P] [US2] Added `ResultPresenterTest` with happy paths, tie/null elision, half-up percent rounding, very small percent edge case and an `es-ES` locale assertion (comma decimal separator).

### Implementation for User Story 2

- [x] T047 [US2] Added `android/app/src/main/kotlin/com/mablanco/pricegrab/ui/compare/ResultPresenter.kt` (pure-Kotlin) returning `SavingsPresentation(perUnitDelta, percentDelta)` ready for a `<string>` template; unit-tested under `android/app/src/test/kotlin/com/mablanco/pricegrab/ui/compare/ResultPresenterTest.kt`. The headline mapping stays inside `CompareScreen.kt` so the presenter remains Android-resource-free.
- [x] T048 [US2] `ResultCard` in `CompareScreen.kt` now stacks the headline and a body-medium savings line in a `Column`; the savings line is omitted on tie / no outcome.
- [x] T049 [US2] The result card's polite live-region content description now reads `"<headline>. <savings line>"` in both locales (the savings template is provided by the localized string resource).
- [x] T050 [US2] Added `savings_template` to `values/strings.xml` (en) and `values-es/strings.xml` with the canonical "Saves X per unit (Y% less)" / "Ahorras X por unidad (Y% menos)" wording.
- [ ] T051 [US2] Pending: run `./gradlew :app:connectedDebugAndroidTest` on device. Locally we don't have an emulator; the `instrumented-tests` job in the PR's CI run is the proxy for this task and must be green before merge.

**Checkpoint**: US1 + US2 both work end-to-end; spec's `SC-001 … SC-007`
measurable criteria should now be demonstrable on device.

---

## Phase 5: Polish & Cross-Cutting Concerns

**Purpose**: improvements that affect multiple stories or cross the Android
boundary (F-Droid, release, docs).

- [x] T052 [P] Added `fastlane/metadata/android/en-US/{title,short_description,full_description}.txt` plus `changelogs/1.txt` (initial release notes). Originally landed in PR D under `android/fastlane/...`; moved to the repo-root `fastlane/...` in PR `chore/009-fdroid-prep` to match the path F-Droid auto-discovers.
- [x] T053 [P] Added the `fastlane/metadata/android/es-ES/` mirror with translated title, short and full descriptions, and the matching `changelogs/1.txt`. Both locales respect F-Droid's 50/80/4000/500-character limits. Same path migration as T052.
- [x] T054 [P] **Done.** Captured three screenshots per locale on a Motorola moto g71 5G running Android 12 (1080×2400, 420 dpi) with the signed `v0.1.0` APK installed: `01_empty.png` (initial state), `02_winner.png` (Offer B wins, ~12.3% savings), and `03_tie.png` (both per-unit prices equal). Sit under `fastlane/metadata/android/{en-US,es-ES}/images/phoneScreenshots/` and respect F-Droid's aspect-ratio limits.
- [x] T055 **Done.** Cold start measured on the same Moto G71 5G (Snapdragon 695, 6 GB — Pixel 4a-class) with the R8-shrunk signed `v0.1.0` APK. Five `am start -W` runs with `force-stop` between them: 463, 239, 244, 241, 232 ms. **Median 241 ms; worst case 463 ms**, both ~4–8× below the 2 000 ms budget defined in `plan.md`.
- [x] T056 **Done — measured at the v0.1.0 release.** `app-release.apk` for `versionCode = 1` weighs **952 469 bytes (≈ 0.91 MB)**, well under the 5 MB budget defined in `plan.md`. R8 + resource shrinking are doing their job; no further investigation needed.
- [x] T057 **Done — `v0.1.0` released.** Marco generated the PKCS12 upload keystore, uploaded `SIGNING_KEYSTORE_BASE64`, `SIGNING_KEYSTORE_PASSWORD`, `SIGNING_KEY_ALIAS`, `SIGNING_KEY_PASSWORD` as GitHub Actions secrets, and pushed the `v0.1.0` tag. The `Signed release APK` job ran green on workflow run [24927324754](https://github.com/mablanco/pricegrab/actions/runs/24927324754) and attached the signed APK to the [v0.1.0 GitHub Release](https://github.com/mablanco/pricegrab/releases/tag/v0.1.0). Playbook in [`docs/release.md`](../../docs/release.md) was followed verbatim with the PKCS12 password clarification applied in this same closing PR.
- [x] T058 Walked `quickstart.md` end-to-end against the actual `android/` tree; removed the "directory does not exist yet" disclaimer, replaced the obsolete `keystore.properties` flow with the `PRICEGRAB_*` env-var flow that matches `app/build.gradle.kts`, and updated the F-Droid section to point at the metadata that now lives in the repo.
- [x] T059 **Done — held green by CI on every push.** `./gradlew :app:lint :app:detekt` ran clean on the `v0.1.0` tag (workflow run [24927324754](https://github.com/mablanco/pricegrab/actions/runs/24927324754)) and on every PR before it. No `app/lint-baseline.xml` is needed because there are zero legacy findings to suppress; if a future Android Gradle Plugin or detekt bump introduces new warnings we can add the baseline at that point.
- [x] T060 **Submitted — awaiting F-Droid maintainer review.** Opened [`fdroid/fdroiddata!37136`](https://gitlab.com/fdroid/fdroiddata/-/merge_requests/37136) from a personal GitLab fork (`mabnavarrete/fdroiddata`, branch `add-com.mablanco.pricegrab`) with `metadata/com.mablanco.pricegrab.yml`. Pipeline [`#2479489359`](https://gitlab.com/mabnavarrete/fdroiddata/-/pipelines/2479489359) finished with all 8 visible jobs green: `fdroid build` (compiled v0.1.1 from source), `check apk` (matched the `AllowedAPKSigningKeys` SHA-256), `check source code`, `fdroid lint`, `fdroid rewritemeta`, `git redirect`, `schema validation`, `tools check scripts`. Three upstream-side fixes were needed and are documented in [`docs/fdroid.md`](../../docs/fdroid.md) §5 "Current submission state". Now waiting on a human F-Droid maintainer to merge; this typically takes days to weeks for first-time submissions.
- [x] T062 **Done — final launcher icon shipped.** Replaced the T008 placeholder
  vector (`drawable/ic_launcher.xml`, plain green-on-white "pg" tag) with a
  full adaptive-icon set generated from `branding/icon-source.png` (an
  illustration of a balance scale with melons and price tags on a dark-teal
  rounded square). `branding/regenerate-icons.py` produces
  deterministic PNGs at `mipmap-{m,h,xh,xxh,xxxhdpi}/` for both the foreground
  layer (108 dp canvas, 5 % inset, transparent padding) and the legacy /
  round square icons (48 dp canvas, full bleed). The adaptive-icon
  `<background>` is the same `#2F5C73` sampled from inside the rounded
  square, so device masks see a uniform colour field with the design centred
  in the safe zone — no visible seam under any launcher mask. Source PNG and
  generator script committed under `branding/` so the asset pipeline is
  reproducible from-scratch (matters for F-Droid Mode B). Themed-icon
  monochrome layer intentionally omitted; Android 13+ devices fall back to
  the regular icon, which is the documented graceful path.
- [ ] T061 **In progress — Mode B Reproducible Builds for F-Droid.** Reviewer asked us to commit to publishing the developer-signed APK rather than F-Droid-signed. Plan in four phases: (1) bump to v0.1.2 with `vcsInfo.include = false` so AGP doesn't embed the git revision in `META-INF/version-control-info.textproto`, the most common reproducibility blocker for Kotlin/Compose apps; (2) update `metadata/com.mablanco.pricegrab.yml` in the GitLab fork to add `Binaries: https://github.com/mablanco/pricegrab/releases/download/v%v/app-release.apk` and a v0.1.2 build entry, and disable the v0.1.1 entry which is non-reproducible by construction; (3) iterate against `diffoscope` output if F-Droid's verify-build fails, tagging v0.1.3+ as needed; (4) once verify passes, rewrite [`docs/fdroid.md`](../../docs/fdroid.md) §1/§3/§5 with the corrected three-mode framework (A/B/C) and the actual settled state. PriceGrab is well-suited (pure Kotlin/Compose, no NDK, no baseline profiles, AGP 8.7.3, `dependenciesInfo.includeInApk = false` already set); reasonable expectation is 1-3 iterations.

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: no dependencies.
- **Foundational (Phase 2)**: depends on Setup completion. Blocks US1 and US2.
- **User Story 1 (Phase 3)**: depends on Foundational. Independent of US2.
- **User Story 2 (Phase 4)**: depends on Foundational *and* US1 (US2 extends the US1 screen).
- **Polish (Phase 5)**: depends on US1 and US2 being demo-able.

### Within a phase

- Tests marked `[P]` can be written in parallel before their implementation.
- All `[P]` implementation tasks can proceed in parallel (different files).
- Tasks without `[P]` must wait for the immediately preceding non-`[P]` task
  in the same phase.

### Parallel opportunities

Within Setup, T008–T013 and T017–T018 are `[P]`. Within Foundational,
T020–T022 (tests) can all be written in parallel before any of
T023–T027. Within US1, all six test files (T031–T036) and `CompareUiState`
(T037) are `[P]`.

---

## Implementation Strategy (PRs)

To keep PRs small and reviewable, land the phases as three separate pull
requests on dedicated feature branches:

### PR A — `feat/002-android-scaffold-and-ci`

Covers **Phase 1** + `tasks.md`. Delivers a buildable, lintable, testable
Android module with a placeholder screen and a green CI pipeline. No feature
logic. This is what lives on this branch right now.

### PR B — `feat/003-us1-compare-cheaper`

Covers **Phase 2 + Phase 3** (Foundational + US1). Test-first calculator,
formatter and parser, then the MVP Compose screen. Flips the instrumented-
tests CI job to always-on.

### PR C — `feat/004-us2-quantify-savings`

Covers **Phase 4**. UI-only extension showing absolute + percent savings.

### PR D — `chore/005-release-polish`

Covers the writable slice of **Phase 5**: F-Droid fastlane metadata in
both locales (`title`, `short_description`, `full_description`,
`changelogs/1.txt`), the README rewrite from T043, the `quickstart.md`
drift cleanup from T058, and the keystore + tag-push playbook in
`docs/release.md`. The remaining tasks (T054 screenshots, T055 cold
start, T056 APK size, T057 keystore + secrets + first signed release,
T059 final lint/detekt sweep) are device- or Marco-bound and ship as
follow-up PRs (E and F), not as part of this PR.

### PR E — `chore/006-close-t057-and-fix-keystore-doc`

Bookkeeping after `v0.1.0` shipped. Closed **T056** (signed APK ≈ 0.91 MB,
~5× under the 5 MB budget) and **T057** (keystore generated, four GitHub
secrets uploaded, `v0.1.0` tag pushed, signed APK attached to the
release). Also corrected the PKCS12 password guidance in `docs/release.md`
and swapped the README badge from *pre-release* to a live release badge.

### PR F — `chore/007-close-feature-001-on-device`

Final closure for feature 001. With the signed `v0.1.0` APK installed
on a Motorola moto g71 5G (Android 12, 1080×2400) we captured the six
real screenshots required by F-Droid (3 per locale, see T054) and
measured cold start with `am start -W` (median 241 ms, ~8× under the
2 s budget — see T055). T059 was confirmed green: `lint` and `detekt`
have stayed clean on every CI run since the v0.1.0 tag, no baseline
needed.

### PR G — `chore/011-fdroid-submission-status`

Bookkeeping after the F-Droid pipeline turned green. Closes
**T060** (F-Droid MR submitted, all `issuebot` checks pass, awaiting
human review), syncs the `disable:` note in [`docs/fdroid.md`](../../docs/fdroid.md)
§3 with the shorter form that finally satisfied `fdroid rewritemeta`,
documents the three CI failures and fixes in a new "Current
submission state" subsection, and adds guard-rail wording on why the
`disable:` note must stay short.

### PR H — `feat/012-app-icon`

Closes **T062**. Drops the Phase-1 placeholder launcher vector
(`drawable/ic_launcher.xml`) and ships a full adaptive-icon set generated
deterministically from `branding/icon-source.png` by
`branding/regenerate-icons.py`. Touches only icon assets and the manifest;
no behaviour change, no version bump (the icon will land for users with
the next tagged release).

### PR I — `chore/013-fdroid-doc-sync`

Bookkeeping after the F-Droid reviewer feedback. Pure docs-only change to
[`docs/fdroid.md`](../../docs/fdroid.md):

- §1 distribution-model row rewritten to describe Mode B (reproducible
  builds, exclusive developer-signed APK) instead of the original
  Mode-A-with-pinned-key plan.
- §3 build recipe updated to the post-reviewer-feedback YAML: only the
  v0.1.2 build entry, pinned by the full 40-character commit SHA
  (`365adf7b…`); `Binaries:` line added; `CurrentVersion` / `CurrentVersionCode`
  bumped to `0.1.2` / `3`. v0.1.0 / v0.1.1 entries removed per reviewer ask.
- §3 "Why these fields" rewritten to explain `Binaries`, the full-SHA
  convention, and why the older versions are intentionally absent.
- §4 added gotcha 3 (`vcsInfo.include = false` is mandatory for Mode B
  reproducibility, landed in v0.1.2).
- §5 "Current submission state" rewritten with the actual chronology of
  reviewer iterations through the Mode-A → Mode-B transition.

No source code changes. The actual GitLab MR edits to drop v0.1.0/v0.1.1
and switch to the full-SHA `commit:` value are applied separately by
Marco in the GitLab web editor; this PR keeps the upstream playbook in
sync with that state.

### PR J — `feat/014-prep-v0.1.3`

Pure release-cut. Bumps `versionCode` 3 → 4 and `versionName`
"0.1.2" → "0.1.3" in [`app/build.gradle.kts`](../../android/app/build.gradle.kts);
adds [`fastlane/metadata/android/{en-US,es-ES}/changelogs/4.txt`](../../fastlane/metadata/android/en-US/changelogs/4.txt)
in both locales recording that the only user-visible delta from
v0.1.2 is the final launcher icon (whose source landed on `main` in
PR H but never shipped a tag of its own). After merge, Marco pushes
the `v0.1.3` tag from `main`; the existing release workflow signs
the APK and attaches it to GitHub Releases. F-Droid then picks up
v0.1.3 (not v0.1.2) as the first publishable version on its store.

### PR K — `chore/015-fdroid-doc-sync-v0.1.3`

Follow-up doc sync. Once `v0.1.3` exists, [`docs/fdroid.md`](../../docs/fdroid.md)
needs to point at the new tag's full SHA
(`cc853d7eaaa5f978db57cb4e74b16f280c661980`) and bump
`CurrentVersion` / `CurrentVersionCode` to `0.1.3` / `4`. Same kind
of pure-doc change as PR I: the actual GitLab YAML edit is still
done by hand in the web editor, this PR keeps the upstream playbook
truthful.

### PR L — `002-reset-comparison` *(feature 002 — planning only)*

Spec + plan + research + tasks for feature 002 (Reset / Start a
new comparison). No source code touched. Sets the contract Marco
reviews and signs off on before any Kotlin / XML lands. See the
detailed PR strategy inside
[`specs/002-reset-comparison/tasks.md`](../../specs/002-reset-comparison/tasks.md)
for the cadence (PR L → PR M → PR N) introduced in feature 002.

### PR M — `feat/016-reset-comparison-impl`

Feature 002 implementation. Phases 1–3 (T001–T020) plus the
release-prep tasks (T021–T024). Lands the Reset/Undo loop end to
end: foundational shell (Scaffold, top app bar, undo state types),
US1 one-tap reset (resetComparison + focus + tests), US2 undo
(undoReset + dismissUndo + Snackbar wiring + ON_STOP hook + tests),
the version bump 0.1.3 → 0.1.4, and en/es changelogs for
`versionCode 5`. Branched off `main` *after* PR L merged, so the
planning artefacts were on `main` before any code landed.

### PR N — `chore/017-fdroid-doc-sync-v0.1.4` *(feature 002 — release cut)*

Phase 4 release-cut tasks (T025–T027). Tag `v0.1.4` is pushed from
`main` outside this PR (the tag itself is the release artefact, not
a source change); CI publishes the signed APK to GitHub Releases
automatically. This PR is the pure-doc twin: it bumps `docs/fdroid.md`
to point at v0.1.4's full SHA, updates `Builds:` /
`CurrentVersion` / `CurrentVersionCode`, and extends the §5
chronology with the v0.1.3 → v0.1.4 bump. Same cadence as PR K for
v0.1.3. Manual on-device verification of the 9-step walkthrough
(`specs/002-reset-comparison/plan.md` §10) gates the upstream MR
edit, not this PR.

### PR O — `003-visual-polish-branding` *(feature 003 — planning only)*

Spec + plan + research + tasks for feature 003 (Visual polish &
branding for the Compare screen). No source code touched. Sets
the contract Marco reviews and signs off on before any Kotlin /
drawable / theme change lands. See the detailed PR strategy
inside
[`specs/003-visual-polish-branding/tasks.md`](../../specs/003-visual-polish-branding/tasks.md)
for the cadence (PR O → PR P → PR Q), which mirrors feature 002's
PR L → PR M → PR N.

### PR P — `feat/018-visual-polish-impl`

Feature 003 implementation. Phases 1–3 (T001–T017) plus the
release-prep tasks (T018–T021). Lands the brand-derived palette
(MTB TonalSpot scheme seeded from the launcher icon's `#2F5C73`,
WCAG 2.1 AA verified for every text/background pair), the
explicit Material 3 typography hierarchy, the centralised
`Spacing` `CompositionLocal`, the in-app `ic_brandmark` glyph in
the top app bar, and the elevated `HeroResultCard` with its
`Modifier.semantics { heading() }` headline. Bumps the app to
0.1.4 → 0.1.5 with en/es changelogs for `versionCode 6`.
Branched off `main` *after* PR O merged, so the planning
artefacts were on `main` before any code landed.

### PR Q — `chore/019-fdroid-doc-sync-v0.1.5` *(feature 003 — release cut)*

Phase 4 release-cut tasks (T022–T024). Tag `v0.1.5` is pushed
from `main` outside this PR (the tag itself is the release
artefact, not a source change); CI publishes the signed APK to
GitHub Releases automatically. This PR is the pure-doc twin: it
bumps `docs/fdroid.md` to point at v0.1.5's full SHA, updates
`Builds:` / `CurrentVersion` / `CurrentVersionCode`, and extends
the §5 chronology with the v0.1.4 → v0.1.5 bump. Same cadence as
PR N for v0.1.4. Manual on-device verification of the 9-step
walkthrough (`specs/003-visual-polish-branding/plan.md`
§"Manual verification") gates the upstream MR edit, not this PR.

### PR R — `004-quantity-units` *(feature 004 — planning only — PR #29)*

Spec + plan + research + data-model + contracts + tasks for feature
004 (quantity units for offer comparison). No source code touched.
Sets the contract Marco reviews and signs off on before any Kotlin /
XML / icon asset change lands. See the detailed PR strategy inside
[`specs/004-quantity-units/tasks.md`](../../specs/004-quantity-units/tasks.md)
for the cadence (PR R → PR S → PR T), which mirrors feature 003's
PR O → PR P → PR Q.

### PR S — `feat/020-quantity-units-impl` *(feature 004 — implementation — PR #30, merged)*

Feature 004 implementation. Phases 1–3 (T001–T030). Lands `QuantityUnit` /
`Dimension`, normalized `Offer.unitPrice`, unit dropdowns on the Compare
screen, cross-dimension rejection, per kg / per L / per piece savings
copy, and reset/undo unit snapshot integration. Release-prep T031–T034
deferred to PR T. Merged to `main` at `4d94807` (2026-05-23).

### PR T — `chore/021-fdroid-doc-sync-v0.1.7` *(feature 004 — release cut)*

Phase 4 release prep (T031–T034) plus doc-sync (T038): version bump
0.1.6 → 0.1.7 (`versionCode` 8), en/es changelogs, `ART_SCALE` 0.82
icon regeneration, and `docs/fdroid.md` §3 / §5 sync. Tag `v0.1.7` is
pushed from `main` outside this PR; CI publishes the signed APK to
GitHub Releases automatically. Same cadence as PR Q for v0.1.5. Manual
on-device verification of the 11-step walkthrough
(`specs/004-quantity-units/plan.md` § Manual verification) gates the
tag push (T037), not this PR.

### PR U — `005-multi-offer-compare` *(feature 005 — planning only)*

Spec + plan + research + data-model + contracts + tasks for comparing up
to three offers (`+`/`−`), winner vs second-cheapest, and icon vertical
nudge in release prep. No source code. Cadence: PR U → PR V → PR W
(mirrors 004’s R → S → T). See
[`specs/005-multi-offer-compare/tasks.md`](../../specs/005-multi-offer-compare/tasks.md).

### PR V — `feat/023-multi-offer-impl` *(feature 005 — implementation)*

Phases 1–3 (T001–T020): list-based `ComparisonOutcome.Winner`,
`compareMany`, Compare UI with up to three cards, reset/undo, tests.

### PR W — `chore/024-fdroid-doc-sync-v0.1.8` *(feature 005 — release cut)*

versionCode 9 / 0.1.8, changelogs, `ART_OFFSET_Y` icon regen, `docs/fdroid.md`.
Tag `v0.1.8` from `main` after manual QA (do not re-tag 0.1.7).

### PR X — `006-compact-offer-row` *(feature 006 — planning only)*

Spec + plan + research + data-model + contracts + quickstart + tasks for
compact single-row offer inputs (price | quantity | unit) at default font
scale, with adaptive two-row layout at large font (incl. 200%). No Android
source. Cadence: PR X → PR Y → PR Z (mirrors 005’s U → V → W). See
[`specs/006-compact-offer-row/tasks.md`](../../specs/006-compact-offer-row/tasks.md).

### PR Y — `feat/025-compact-offer-row-impl` *(feature 006 — implementation)*

Phases 2–6 (T003–T024): `OfferInputArrangement`, `OfferCard` compact /
adaptive layouts, geometry + large-font + a11y tests. No version bump.

### PR Z — `chore/026-fdroid-doc-sync-v0.1.9` *(feature 006 — release cut)*

versionCode 10 / 0.1.9, changelogs en/es for code 10, `docs/fdroid.md` +
`docs/project-status.md`. No icon regen. Tag `v0.1.9` from `main` after
manual QA (`specs/006-compact-offer-row/quickstart.md`).

### PR AA — `007-settings-appearance` *(feature 007 — planning only)*

Spec + plan + research + data-model + contracts + quickstart + tasks for
Settings appearance (System/Light/Dark + optional Material You). No Android
source. Cadence: PR AA → PR AB → PR AC (letters continue after Z). See
[`specs/007-settings-appearance/`](../../specs/007-settings-appearance/).
Release target stays **0.1.10** (not 0.2.0).

### PR AB — `feat/027-settings-appearance-impl` *(feature 007 — implementation)*

Settings screen, DataStore preferences, theme wiring, tests. No version bump.
Merged as [#50](https://github.com/mablanco/pricegrab/pull/50).

### PR AC — `chore/028-fdroid-doc-sync-v0.1.10` *(feature 007 — release cut)*

versionCode 11 / **0.1.10**, changelogs en/es for code 11, `docs/fdroid.md` +
`docs/project-status.md`. No icon regen. Tag `v0.1.10` from `main` after
this PR merges (Settings QA already done on AB).

### PR AD — `008-richer-result-card` *(feature 008 — planning only)*

Spec + plan + research + data-model + contracts + quickstart + tasks for
richer result card (visible absolute + percent savings on the hero). No
Android source. Cadence: PR AD → PR AE → PR AF. See
[`specs/008-richer-result-card/`](../../specs/008-richer-result-card/).
Release target stays **0.1.11** (not 0.2.0).

### PR AE — `feat/029-richer-result-card-impl` *(feature 008 — implementation)*

Phases 2–6 (T004–T021): percent companion line on hero, a11y summary,
savings/a11y tests. No version bump. Merged as
[#53](https://github.com/mablanco/pricegrab/pull/53).

### PR AF — `chore/030-fdroid-doc-sync-v0.1.11` *(feature 008 — release cut)*

versionCode 12 / **0.1.11**, changelogs en/es for code 12, `docs/fdroid.md` +
`docs/project-status.md`. No icon regen. Tag `v0.1.11` from `main` after
manual QA (richer result card quickstart).

### PR AG — `chore/032-fdroid-doc-sync-v0.1.12` *(security hardening — release cut)*

No feature spec: ships the hardening from a source-only security audit
([#60](https://github.com/mablanco/pricegrab/pull/60)) and the `release`
signing environment ([#62](https://github.com/mablanco/pricegrab/pull/62)).
versionCode 13 / **0.1.12**, changelogs en/es for code 13, `docs/fdroid.md`
+ `docs/project-status.md`. No icon regen. Tag `v0.1.12` from `main`.

### PR AH — `chore/034-fdroid-doc-sync-v0.1.13` *(toolchain upgrade — release cut)*

No feature spec: ships the coordinated toolchain upgrade
([#69](https://github.com/mablanco/pricegrab/pull/69): Gradle 9.9, AGP 9.5,
Kotlin 2.4, compileSdk 37, Compose BOM 2026.09). versionCode 14 /
**0.1.13**, changelogs en/es for code 14, `docs/fdroid.md` +
`docs/project-status.md`. No icon regen, no user-visible change. Tag
`v0.1.13` from `main`.

### PR AI — `009-length-units` *(feature 009 — planning only)*

Spec + plan + research + data-model + contracts + quickstart + tasks for
length units (cm, m; results per m), requested in
[#56](https://github.com/mablanco/pricegrab/issues/56). No Android source.
Cadence: PR AI → PR AJ → PR AM (release cut shared with feature 010). See
[`specs/009-length-units/`](../../specs/009-length-units/). Release target
**0.1.14**, after `v0.1.13` is tagged.

### PR AK — `010-currency-symbol` *(feature 010 — planning only)*

Spec + plan + research + data-model + contracts + quickstart + tasks for a
currency symbol on prices and savings (automatic from the device region,
custom symbol in Settings), requested in
[#57](https://github.com/mablanco/pricegrab/issues/57). No Android source.
Cadence: PR AK → PR AL → PR AM (release cut shared with feature 009, target
**0.1.14**). See [`specs/010-currency-symbol/`](../../specs/010-currency-symbol/).

### PR AJ — `feat/035-length-units-impl` *(feature 009 — implementation)*

Length dimension (display scale 100) with `cm` and `m`, savings per m,
incompatible-units copy mentions length, JVM + instrumented tests
([#72](https://github.com/mablanco/pricegrab/pull/72)).

### PR AL — `feat/036-currency-symbol-impl` *(feature 010 — implementation)*

`MoneyFormatter` affixes from the locale's currency pattern, currency
preference in the existing appearance DataStore file, `LocalCurrencySymbol`,
symbol in the price field label and the savings line, Settings Currency
section, JVM + instrumented tests
([#74](https://github.com/mablanco/pricegrab/pull/74)).

### PR AM — `chore/037-fdroid-doc-sync-v0.1.14` *(features 009 + 010 — release cut)*

versionCode 15 / **0.1.14**, changelogs en/es for code 15, `docs/fdroid.md`
+ `docs/project-status.md`. No icon regen. Tag `v0.1.14` from `main`, then
close issues #56 and #57.

### PR AN — `011-more-offers` *(feature 011 — planning only)*

Spec + plan + research + data-model + contracts + quickstart + tasks for up
to six offers with a remove control on each offer, requested in
[#81](https://github.com/mablanco/pricegrab/issues/81). No Android source.
Cadence: PR AN → PR AO → PR AP (release cut, target **0.1.15**). See
[`specs/011-more-offers/`](../../specs/011-more-offers/).

### PR AO — `feat/040-more-offers-impl` *(feature 011 — implementation)*

`MAX_OFFERS` = 6 with names from one `offer_title` string, an ✕ on each
offer card that removes it (Undo when it had input), Undo reason kept in
saved state, focus cleared on reset and removal so the keyboard never covers
Undo, JVM + instrumented tests
([#86](https://github.com/mablanco/pricegrab/pull/86)).

### PR AP — `chore/041-fdroid-doc-sync-v0.1.15` *(feature 011 — release cut)*

versionCode 16 / **0.1.15**, changelogs en/es for code 16 (six offers and
the Italian translation from #77), README, `docs/fdroid.md` +
`docs/project-status.md`. No icon regen. Tag `v0.1.15` from `main`, then
close issue #81.

### PR AQ — `fix/042-ship-italian-strings` *(hotfix, target 0.1.16)*

v0.1.15 shipped without Italian: the strings sat in `values-it-rIT`, and
`localeFilters` `it` drops that folder. Moves them to `values-it` and adds an
instrumented test that reads `es`, `it` and the English fallback from the
installed APK.

### PR AR — `fix/043-status-bar-icons` *(hotfix, target 0.1.16)*

`enableEdgeToEdge()` took the status bar icon colour from the system dark
mode, so with the app forced to Dark on a light system the icons were dark on
a dark bar. `PriceGrabTheme` now sets the status bar appearance from the
in-app theme; instrumented test included.

### PR AS — `chore/044-fdroid-doc-sync-v0.1.16` *(hotfix release cut)*

versionCode 17 / **0.1.16**, changelogs en/es for code 17, README,
`docs/fdroid.md` + `docs/project-status.md`. No icon regen. Tag `v0.1.16`
from `main`.

### PR AT — `docs/045-store-listing-refresh` *(store listing)*

New en/es short and full descriptions: up to six offers, units, currency
symbol, Reset/Undo, themes with opt-in Material You, ES/EN/IT. They also
drop the old "full dynamic colour" claim. Five new phone screenshots each
for en-US, es-ES and the new it-IT, replacing the v0.1.0 set. First
it-IT listing texts (title, short and full description).

### PR AU — `012-us-units` *(feature 012 — planning only)*

Spec + plan + research + data-model + contracts + quickstart + tasks for US
customary units (oz, lb, fl oz, gal, in, ft), requested in
[#75](https://github.com/mablanco/pricegrab/issues/75). Savings follow the
winning offer's unit system (per lb / gal / ft vs per kg / L / m). No
Android source. Cadence: PR AU → PR AV → PR AW (release cut, target
**0.1.17**). See [`specs/012-us-units/`](../../specs/012-us-units/).

### PR AV — `feat/046-us-units-impl` *(feature 012 — implementation)*

oz, lb, fl oz, gal, in and ft in the unit selector with exact factors to g,
ml and cm; `DisplayUnit` replaces `Dimension.displayUnitScale` so savings
follow the winner (per lb / gal / ft or per kg / L / m); strings in en, es
(`pulg`, `pie`) and it; JVM + instrumented tests.


### PR AW — `fix/047-unit-selector-large-font` *(feature 012 — QA fix, target 0.1.17)*

Manual QA at 200% font on a real device showed the 100 dp unit selector
clipping codes wider than two letters (`fl oz`, `pulg`, and `uds` already in
0.1.16). The selector now measures the longest localized code with the
current font and grows to fit it, at least 100 dp; all selectors share that
width. 106 dp in Spanish at 100% font (`pulg`). Large-font test asserts the
growth.

### PR AX — `chore/048-fdroid-doc-sync-v0.1.17` *(feature 012 — release cut)*

versionCode 18 / **0.1.17**, changelogs en/es/it for code 18, US units in the
en/es/it store descriptions, README, `docs/fdroid.md` +
`docs/project-status.md`. No icon regen. Tag `v0.1.17` from `main`, then
comment on issue #75.

### PR AY — `docs/049-post-v0.1.17-sync` *(docs)*

Record that F-Droid published 0.1.16 and 0.1.17 (`docs/fdroid.md` entries 20
and 21, `docs/project-status.md`), and tick 012 T033 (comment on #75).

### PR AZ — `013-area-units` *(feature 013 — planning only)*

Spec + plan + research + data-model + contracts + quickstart + tasks for
area units (m², sq ft, sq yd) and bulk volume units (m³, cu ft, cu yd), the
rest of [#75](https://github.com/mablanco/pricegrab/issues/75). Each new unit
is its own savings unit; the unit menu is grouped by kind with headers. No
Android source. Cadence: PR AZ → PR BA → PR BB (release cut, target
**0.1.18**, possibly with the Russian translation from #98). See
[`specs/013-area-units/`](../../specs/013-area-units/).

### PR BA — `feat/050-area-units-impl` *(feature 013 — implementation)*

m², sq ft, sq yd (new `Area` kind, base cm²) and m³, cu ft, cu yd (volume)
with exact factors, each its own savings unit. The unit menu is grouped by
kind under non-clickable heading rows. Strings in en, es (`pie²`, `pie³`)
and it (`ft²`, `ft³`); the incompatible-units message names area. detekt
ignores one-line `when` branches in its complexity count. JVM + instrumented
tests.

### Notes

- Each PR must keep the main branch green (lint, detekt, unit tests, JaCoCo
  coverage gate, and from PR B onward, instrumented tests).
- Commit after each task or logical group; keep the commit message in
  English, Conventional Commits prefix (`feat:`, `test:`, `chore:`, …).
- Stop at each phase checkpoint and validate before moving on.
- If a `[NEEDS CLARIFICATION]` surfaces while executing a task, STOP and
  raise it with Marco rather than inventing an answer.
