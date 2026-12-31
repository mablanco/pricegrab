# F-Droid submission playbook

This document is the canonical place for everything related to listing
PriceGrab on [F-Droid](https://f-droid.org/). It contains the
ready-to-copy build recipe, the upstream signing-key fingerprint, and
the GitLab merge-request workflow. Keep it in sync whenever the build
changes (Gradle plugin bumps, signing-key rotations, repo layout
changes, …).

The release-cutting playbook lives in [`release.md`](./release.md).
This file picks up *after* a tag has shipped on GitHub Releases.

## 1. One-time decisions

Locked in as of v0.1.4 (Mode B switch landed in v0.1.2; v0.1.4 is
the first version F-Droid will actually publish — see §5 chronology
for how we got here from the original v0.1.0 plan):

| Decision | Value | Why |
|----------|-------|-----|
| Distribution model | **F-Droid Mode B — reproducible builds, exclusive developer-signed APK.** F-Droid rebuilds the APK from source, verifies it byte-for-byte against the upstream-signed APK on GitHub Releases, and distributes the upstream binary unchanged. F-Droid never signs PriceGrab with its own key. | Reviewer guidance after the initial submission. Eliminates dual-signature confusion: every channel ships exactly one APK, signed by the upstream developer key. Pinned via `Binaries:` + `AllowedAPKSigningKeys` (see §3). Requires the upstream build to be byte-reproducible — see §4 gotcha 3. |
| Source location | `https://github.com/mablanco/pricegrab.git` | Public repository under the personal `mablanco` GitHub account. |
| License | MIT | F-Droid accepts MIT as a [free license](https://www.gnu.org/licenses/license-list.html). |
| Author identity | `Marco Antonio Blanco <marcoantonio.blanco@protonmail.com>` | Public identity used in the F-Droid listing. ProtonMail address is intentionally separate from any work email. |
| Categories | `Money` (primary). | Closest fit in F-Droid's [category list](https://gitlab.com/fdroid/fdroidserver/-/blob/master/fdroidserver/data/categories.yml); the app helps with everyday purchasing decisions. |
| Anti-features | None expected. | App is offline, has no telemetry, no tracking, no ads, no proprietary deps, no network calls of any kind. |

## 2. Upstream signing-key fingerprint

Every APK published in GitHub Releases (v0.1.0, v0.1.1, v0.1.2,
v0.1.3, v0.1.4, …) is signed with the same certificate. Its SHA-256 is the value pinned in
`AllowedAPKSigningKeys` and must never change without a coordinated
update to the F-Droid recipe:

```text
SHA-256 (cert) = 70:a9:70:9c:e5:a4:82:96:68:d9:d5:04:11:b9:59:bb:90:ad:2e:19:d0:2e:20:69:ad:0f:f3:52:81:81:a9:fb
```

For F-Droid the fingerprint must be lowercase and **without** the colon
separators, exactly as it appears in the YAML below:

```text
70a9709ce5a4829668d9d50411b959bb90ad2e19d02e2069ad0ff3528181a9fb
```

If you ever need to re-extract this value (for example after a
key rotation), the canonical command is:

```bash
APK=/path/to/PriceGrab-<versionName>.apk
$ANDROID_HOME/build-tools/<latest>/apksigner verify --print-certs "$APK" \
  | grep -i 'SHA-256.*certificate' \
  | sed 's/[^0-9a-f]//gi' | tr 'A-F' 'a-f'
```

> Never overwrite or rotate this key without first opening a
> coordinated MR against `fdroiddata` to update
> `AllowedAPKSigningKeys`. A signature mismatch on an already-shipped
> package is rejected by every device that installed an earlier
> version, *and* by F-Droid's buildserver.

## 3. Build recipe (`metadata/com.mablanco.pricegrab.yml`)

This is the file that will live in
[`fdroiddata`](https://gitlab.com/fdroid/fdroiddata) under
`metadata/com.mablanco.pricegrab.yml`. Copy verbatim into the GitLab
fork:

```yaml
Categories:
  - Money
License: MIT
AuthorName: Marco Antonio Blanco
AuthorEmail: marcoantonio.blanco@protonmail.com
SourceCode: https://github.com/mablanco/pricegrab
IssueTracker: https://github.com/mablanco/pricegrab/issues

AutoName: PriceGrab

RepoType: git
Repo: https://github.com/mablanco/pricegrab.git

Binaries: https://github.com/mablanco/pricegrab/releases/download/v%v/app-release.apk

Builds:
  - versionName: 0.1.17
    versionCode: 18
    commit: 5138afef5fd6e0bbdc9aabca809b6a244b14af30
    subdir: android/app
    gradle:
      - yes

AllowedAPKSigningKeys: 70a9709ce5a4829668d9d50411b959bb90ad2e19d02e2069ad0ff3528181a9fb

AutoUpdateMode: Version
UpdateCheckMode: Tags
CurrentVersion: 0.1.17
CurrentVersionCode: 18
```

**Why these fields.**

- `WebSite:` is **omitted** on purpose. The
  [Build Metadata Reference](https://f-droid.org/en/docs/Build_Metadata_Reference/#WebSite)
  requires `WebSite` to be a *different* URL from `SourceCode` (a
  product page or marketing site, not the repo), and PriceGrab does
  not have one. F-Droid's reviewer enforced this on MR
  [!37136](https://gitlab.com/fdroid/fdroiddata/-/merge_requests/37136)
  by removing the `WebSite:` line directly in the MR; this doc is
  the upstream twin of that change so the next sync stays clean.
  When/if a marketing page lands, set `WebSite:` to that page —
  never to the GitHub repo URL again.
- `Binaries:` points at the upstream-signed APK on GitHub Releases.
  `v%v` is `fdroidserver`'s substitution for `versionName`. In Mode B,
  F-Droid downloads the upstream APK from this URL after rebuilding
  from source and compares the two byte-for-byte; on success it
  publishes the upstream APK (not its rebuild) to keep the developer
  signature intact.
- `AllowedAPKSigningKeys` pins the SHA-256 of the developer signing
  certificate from §2. Combined with `Binaries:`, this is what makes
  the recipe Mode B: F-Droid will never publish an F-Droid-signed
  fallback for this package.
- `Builds[0].commit:` uses the **full 40-character SHA-1** of the
  v0.1.8 commit, not the tag name. F-Droid prefers immutable commit
  hashes over mutable tags; this convention is also what
  `AutoUpdateMode` itself writes when it auto-generates entries for
  future tags, so the style stays consistent across manual and
  auto-generated `Builds` blocks.
- `subdir: android/app` — points to the directory that contains the
  application module's `build.gradle.kts`. F-Droid walks up to the
  Gradle root (`android/`, where `settings.gradle.kts` and `gradlew`
  live) automatically. Confirmed working against fdroidserver in MR
  [!37136](https://gitlab.com/fdroid/fdroiddata/-/merge_requests/37136).
- `gradle: [yes]` — uses the default release variant; we have no
  product flavours.
- `AutoUpdateMode: Version` together with `UpdateCheckMode: Tags`
  means: every time a new `vX.Y.Z` tag lands in the upstream repo,
  fdroidserver picks it up automatically and adds a fresh `Builds`
  entry — no manual MR per release. The schema only accepts `None`,
  `Version`, or `Version +<suffix>`; older docs that mention the
  `v%v` placeholder are obsolete.
- The store metadata (title, descriptions, screenshots, changelogs,
  **store icon**) is **not** restated here. F-Droid auto-discovers it
  from `fastlane/metadata/android/{en-US,es-ES}/` at the repo root,
  which is exactly where this repo keeps it. The 512×512 store icon
  lives at `…/<locale>/images/icon.png` and is regenerated
  deterministically by `branding/regenerate-icons.py` from the same
  `branding/icon-source.png` that produces the launcher mipmaps —
  one source of truth for both the in-app icon and the F-Droid list
  thumbnail. (Required by F-Droid review on MR !37136, 2026-04-26.)
- v0.1.0 through v0.1.3 are intentionally **absent** from
  `Builds:`. v0.1.0/v0.1.1 were initially submitted as `disable:`d
  entries (with inline notes on why each was unbuildable /
  non-reproducible), but the F-Droid reviewer asked us to drop them:
  F-Droid only wants to track versions it can actually publish. v0.1.2
  was buildable and reproducible (it's the version where Mode B
  landed), but we never shipped its `Builds:` entry to F-Droid — we
  jumped straight from "submission opened" to v0.1.3 because v0.1.3
  is the first version with the final launcher icon. v0.1.3 itself
  was on track to become the first published version (see §5
  chronology step 6) until v0.1.4 landed during review with the
  Reset/Undo feature; we then bumped the recipe one more notch so the
  first F-Droid publication includes that feature too. Existing
  GitHub-Releases users (v0.1.0 through v0.1.3) keep updating via
  F-Droid once it lists v0.1.4, because `AllowedAPKSigningKeys`
  accepts the same upstream key, so no upgrade path is broken.

## 4. F-Droid build-server gotchas the upstream code must respect

The F-Droid buildserver applies *automatic, undocumented* patches to
the source tree before invoking Gradle. Two of them have already
bitten this project; future contributors must keep the upstream code
resilient to both:

1. **`signingConfigs { create("release") { … } }` is stripped.** Any
   reference downstream (typically inside `buildTypes.release`) must
   handle the case where the named signing config does not exist:

   ```kotlin
   val releaseSigningConfig = signingConfigs.findByName("release")
   if (releaseSigningConfig?.storeFile != null) {
       signingConfig = releaseSigningConfig
   }
   ```

   Using `signingConfigs.getByName("release")` will throw on F-Droid
   because the lookup happens after the strip.

2. **`gradle/wrapper/gradle-wrapper.jar` is removed** and replaced by
   F-Droid's own `gradlew-fdroid` wrapper, which downloads a fresh
   gradle distribution per the `distributionUrl` in
   `gradle-wrapper.properties`. Anything that hashes or executes the
   committed `gradle-wrapper.jar` (custom CI checks, build-script
   plugins) must be skippable when the file is absent.

3. **AGP `vcsInfo` embedding is non-reproducible** and must be
   disabled in `release` builds for Mode B to work. AGP 8.3+ writes
   the local git revision and project path into
   `META-INF/version-control-info.textproto` by default. Two
   checkouts of the same source on different machines / paths
   necessarily produce different bytes there, so the upstream-signed
   APK and F-Droid's rebuild can never match byte-for-byte. We turn
   this off in `app/build.gradle.kts`:

   ```kotlin
   release {
       // ...
       vcsInfo.include = false
   }
   ```

   Landed in v0.1.2. Re-enabling `vcsInfo` in the future would mean
   abandoning Mode B and falling back to F-Droid signing the APK with
   its own key.

4. **Native libraries must never be stripped.** Since the 2026-11
   toolchain upgrade, AndroidX ships small prebuilt `.so` files
   (`libdatastore_shared_counter.so`, `libandroidx.graphics.path.so`).
   AGP strips them only when an NDK is installed, so the GitHub runner
   and F-Droid's build server could emit different bytes. We pin the
   behaviour in `app/build.gradle.kts`:

   ```kotlin
   packaging {
       jniLibs {
           keepDebugSymbols += "**/*.so"
       }
   }
   ```

If any of these four invariants ever has to be relaxed, document
the reason and the workaround here so we never re-debug it from
scratch.

### If `issuebot` complains about `subdir: android/app`

For now `android/app` works. If a future restructure breaks it, the
fall-back layouts to try are, in order:

1. `subdir: android` — run gradle from the gradle root and let it
   assemble all subprojects (we only have `:app`, so this is fine).
2. Restructure the upstream repo so the gradle root is at the
   repository root (no `android/` wrapper). This is intrusive and
   would touch every CI/script reference.

Document whichever option ends up landing in `fdroiddata` so the next
maintainer doesn't have to re-derive it.

## 5. Submission workflow

1. **Create a GitLab account** (free, required: F-Droid only accepts
   MRs through `gitlab.com/fdroid/fdroiddata`, not GitHub PRs or
   email). New accounts must complete identity verification before
   any pipeline runs, otherwise the first push will look like it
   succeeded but `issuebot` will never trigger.
2. **Fork** [`fdroid/fdroiddata`](https://gitlab.com/fdroid/fdroiddata)
   into your personal GitLab namespace.
3. **Create a branch** in the fork named after the package:
   `add-com.mablanco.pricegrab`.
4. **Add the file** `metadata/com.mablanco.pricegrab.yml` with the
   exact contents from §3.
5. **Commit** with the conventional title F-Droid uses:
   `New app: com.mablanco.pricegrab`.
6. **Push** and **open a Merge Request** from the fork against
   `fdroid/fdroiddata`'s `master` branch.
7. Wait for [`issuebot`](https://gitlab.com/fdroid/issuebot) to run
   automated checks (`fdroid lint`, `fdroid rewritemeta`, `schema
   validation`, `fdroid build`, `check apk`, …). Iterate on the YAML
   and the upstream code until it passes.
8. A human F-Droid maintainer reviews and merges. **First-time
   submissions can take days to weeks**; that is expected and not a
   sign anything is wrong.

We deliberately skip running the local Docker validation step
(`fdroid build`, `fdroid lint`) — `issuebot` runs the same checks in
CI, and the local Docker images are large and slow to set up. If a
specific MR keeps failing CI for a non-obvious reason, that is when
running the local toolchain pays off.

### Current submission state

| Item | Value |
|------|-------|
| Merge Request | [`fdroid/fdroiddata!37136`](https://gitlab.com/fdroid/fdroiddata/-/merge_requests/37136) — **merged 2026-04-27** |
| Submitting branch | `add-com.mablanco.pricegrab` on [`mabnavarrete/fdroiddata`](https://gitlab.com/mabnavarrete/fdroiddata) |
| Distribution model | Mode B (reproducible builds, exclusive developer-signed APK) |
| First published version | [`v0.1.5`](https://github.com/mablanco/pricegrab/releases/tag/v0.1.5) (versionCode 6), pinned by full SHA `139697036839c8355ce098db035ed5349fca1fdc` |
| F-Droid package page | [`com.mablanco.pricegrab`](https://f-droid.org/packages/com.mablanco.pricegrab/) |
| Status | **Live on F-Droid** since 2026-04-28. Future releases auto-picked via `AutoUpdateMode: Version` + `UpdateCheckMode: Tags`. |

What it took to get to the current state, in chronological order:

1. `schema validation` rejected `AutoUpdateMode: Version v%v` —
   modern fdroidserver only accepts `None`, `Version`, or
   `Version +<suffix>`. Fixed by switching to `AutoUpdateMode: Version`.
2. `fdroid build` rejected the unconditional `signingConfigs.getByName("release")`
   call in `app/build.gradle.kts`. Fixed in [PR #12](https://github.com/mablanco/pricegrab/pull/12)
   for the v0.1.1 tag (see §4 gotcha 1).
3. `fdroid rewritemeta` rejected an over-long `disable:` value on the
   then-still-present v0.1.0 entry; fixed by shortening the note. Now
   obsolete: there are no `disable:` entries left after step 5 below.
4. **Mode A → Mode B switch** after the reviewer asked us to add
   `Binaries:` and `AllowedAPKSigningKeys` so F-Droid can publish the
   upstream-signed APK rather than its own. v0.1.2 added with
   `vcsInfo.include = false` (see §4 gotcha 3) so the upstream build
   becomes byte-reproducible. Landed in
   [PR #14](https://github.com/mablanco/pricegrab/pull/14).
5. **Reviewer asked to drop v0.1.0 / v0.1.1 entries** entirely (no
   value in tracking versions F-Droid will never publish) and to
   replace `commit: v0.1.2` with the full SHA-1 of that tag. Both
   applied directly in the GitLab fork.
6. **Bumped target tag from v0.1.2 to v0.1.3** so the first version
   F-Droid actually publishes is the one with the final launcher
   icon. Same Mode B story (reproducible, signed with the same
   upstream key); only the `Builds:` block, `CurrentVersion` and
   `CurrentVersionCode` move forward by one. Landed in
   [PR #17](https://github.com/mablanco/pricegrab/pull/17).
7. **Bumped target tag from v0.1.3 to v0.1.4** while the upstream MR
   was still in review, so the Reset/Undo feature
   ([PR #20](https://github.com/mablanco/pricegrab/pull/20))
   ships in the first F-Droid publication too. Same Mode B contract
   — toolchain, signing key and reproducibility constraints are
   unchanged from step 6 — so the upstream MR edit is a single bump
   of `Builds[0]` (commit, versionName, versionCode), `CurrentVersion`
   and `CurrentVersionCode`, with no need to reopen earlier reviewer
   feedback. Recipe sync landed in
   [PR #21](https://github.com/mablanco/pricegrab/pull/21).
8. **Reviewer feedback on the v0.1.4 review pass** (2026-04-26):
   (a) `WebSite:` had to be removed — F-Droid's
   [Build Metadata Reference](https://f-droid.org/en/docs/Build_Metadata_Reference/#WebSite)
   only allows `WebSite:` when it is **distinct** from `SourceCode:`,
   and PriceGrab has no marketing page yet. Reviewer applied the
   removal directly in the MR; this repo's twin landed in
   [PR #24](https://github.com/mablanco/pricegrab/pull/24).
   (b) The fastlane tree was missing the 512×512 store icon at
   `fastlane/metadata/android/<locale>/images/icon.png`. Generated
   deterministically from `branding/icon-source.png` by the existing
   `branding/regenerate-icons.py` pipeline (extended in the same PR
   to also emit the fastlane icon, so the launcher mipmaps and the
   fastlane store icon stay in lock-step from a single source of
   truth). No tag bump needed: the fastlane tree is metadata only,
   not part of the APK, so reproducibility for v0.1.4 is unaffected.
9. **Bumped target tag from v0.1.4 to v0.1.5** (2026-04-27) so the
   first version F-Droid actually publishes is the one that ships
   feature 003 (visual polish & branding —
   [PR #23](https://github.com/mablanco/pricegrab/pull/23)). v0.1.5
   was already tagged from `main` and the signed APK was pushed to
   [GitHub Releases](https://github.com/mablanco/pricegrab/releases/tag/v0.1.5)
   while the v0.1.4 review pass was still ongoing — same Mode B
   contract (toolchain, signing key and reproducibility constraints
   unchanged from step 6/7) — and the reviewer explicitly confirmed
   they were happy to switch the target tag rather than publish
   v0.1.4 first. Recipe sync (this section, plus `Builds[0].commit /
   versionName / versionCode`, `CurrentVersion`, `CurrentVersionCode`)
   landed in [PR #25](https://github.com/mablanco/pricegrab/pull/25).
10. **First publication on F-Droid** (2026-04-27 / 2026-04-28): maintainer
    merged MR !37136 into `fdroiddata/master` on 2026-04-27. F-Droid's
    build farm picked up v0.1.5 (versionCode 6), passed the Mode B
    byte-for-byte reproducibility check against the upstream-signed
    APK on GitHub Releases, and published the package to the main repo
    on 2026-04-28. The app is live at
    [`f-droid.org/packages/com.mablanco.pricegrab`](https://f-droid.org/packages/com.mablanco.pricegrab/).
    Store metadata (descriptions, screenshots, changelogs, 512×512
    icon) is auto-discovered from the upstream `fastlane/` tree at
  commit `1396970`. Future tags are picked up automatically — no
  manual `fdroiddata` MR per release unless the recipe shape changes.
11. **Upstream playbook sync for v0.1.7** (2026-05-23): feature 004
    (quantity units for offer comparison —
    [PR #30](https://github.com/mablanco/pricegrab/pull/30)) merged to
    `main` at `4d94807` with implementation only; release prep (version
    bump to `0.1.7` / `versionCode` 8, en/es changelogs for code 8,
    `ART_SCALE` 0.82 icon regen) and this §3 / §5 recipe twin land in
    PR T (`chore/021-fdroid-doc-sync-v0.1.7`). Same Mode B contract as
    v0.1.5 — toolchain, signing key, and `vcsInfo.include = false` are
    unchanged. F-Droid auto-update via `AutoUpdateMode: Version` +
    `UpdateCheckMode: Tags` picks up the `v0.1.7` tag once Marco ships
    it after manual verification (T036); the `Builds[0].commit` in §3
    points at the tagged release commit on `main`.
12. **Upstream playbook sync for v0.1.8** (2026-07-19): feature 005
    (compare up to three offers) lands via PR U/V; this PR W bumps to
    `0.1.8` / `versionCode` 9, changelogs for code 9, and
    `ART_OFFSET_Y_PX` icon vertical nudge. F-Droid still has v0.1.7
    marked `disable: not repro` in fdroiddata — a clean `v0.1.8` tag
    is the intended auto-update target. Same Mode B contract.
13. **Upstream playbook sync for v0.1.9** (2026-07-22): feature 006
    (compact offer input row — PR X/Y) lands on `main`; this PR Z bumps
    to `0.1.9` / `versionCode` 10 and en/es changelogs for code 10. No
    icon regen. Same Mode B contract; `UpdateCheckMode: Tags` should
    pick up `v0.1.9` after Marco tags from `main` post-QA. Update
    `Builds[0].commit` in this twin to the tagged SHA when convenient
    (auto-update does not require a manual fdroiddata MR).
14. **Upstream playbook sync for v0.1.10** (2026-07-24): feature 007
    (Settings appearance — theme System/Light/Dark + opt-in Material You;
    PR AA/AB) lands on `main`; this PR AC bumps to `0.1.10` /
    `versionCode` 11 and en/es changelogs for code 11. No icon regen.
    Same Mode B contract; `UpdateCheckMode: Tags` should pick up
    `v0.1.10` after Marco tags from `main`. Update `Builds[0].commit`
    in this twin to the tagged SHA when convenient.
15. **Upstream playbook sync for v0.1.11** (2026-07-25): feature 008
    (richer result card — visible absolute + percent savings; PR AD/AE)
    lands on `main`; this PR AF bumps to `0.1.11` / `versionCode` 12 and
    en/es changelogs for code 12. No icon regen. Same Mode B contract;
    `UpdateCheckMode: Tags` should pick up `v0.1.11` after Marco tags
    from `main`. Update `Builds[0].commit` in this twin to the tagged
    SHA when convenient.
16. **Upstream playbook sync for v0.1.12** (2026-11-12): security
    hardening (#60: validated launch-extras state, explicit backup rules,
    SHA-pinned CI, Gradle wrapper checksum) and the `release` GitHub
    Environment for the signing secrets (#62) land on `main`; this PR AG
    bumps to `0.1.12` / `versionCode` 13 and en/es changelogs for code
    13. No icon regen. Same signing key, same Mode B contract;
    `UpdateCheckMode: Tags` should pick up `v0.1.12` after Marco tags
    from `main`. Update `Builds[0].commit` in this twin to the tagged
    SHA when convenient.
17. **Upstream playbook sync for v0.1.13** (2026-11-12): toolchain
    upgrade (#69: Gradle 9.9.0, AGP 9.5.1 with built-in Kotlin, Kotlin
    2.4.21, compileSdk 37, Compose BOM 2026.09.00, datastore 1.3.0) lands
    on `main`; this PR AH bumps to `0.1.13` / `versionCode` 14 and en/es
    changelogs for code 14. No icon regen, no user-visible change. First
    release with AndroidX native libs (kept unstripped, gotcha 4 in §4)
    and with Gradle 9 via `gradlew-fdroid` (9.9.0 is in the
    gradle-transparency-log). Same signing key, same Mode B contract.
    If verification fails, diff with `diffoscope` before touching
    anything else. Outcome: tagged 2026-12-01, verified and published by
    F-Droid on 2026-12-04.
18. **Upstream playbook sync for v0.1.14** (2026-12-09): features 009
    (length units cm / m, #72) and 010 (currency symbol, #74) land on
    `main`; this PR AM bumps to `0.1.14` / `versionCode` 15 and en/es
    changelogs for code 15. No icon regen, no build config change. The
    currency preference uses the existing `appearance_preferences`
    DataStore file, so backup rules are unchanged. Same signing key,
    same Mode B contract. Outcome: tagged 2026-12-09; F-Droid pickup
    pending as of 2026-12-10.
19. **Upstream playbook sync for v0.1.15** (2026-12-10): feature 011
    (up to six offers with a remove control on each, #86) and the Italian
    translation (#77) land on `main`, together with the Compose BOM
    2026.11.01 / compileSdk 37.1 bump (#84). This PR AP bumps to `0.1.15` /
    `versionCode` 16 and en/es changelogs for code 16. `localeFilters` now
    include `it`. No icon regen. Saved state gains two Undo keys; no new
    persisted files, so backup rules are unchanged. Same signing key, same
    Mode B contract. Outcome: tagged 2026-12-10, but the APK shipped without
    the Italian strings (`values-it-rIT` is dropped by the `it` locale
    filter). F-Droid pickup pending as of 2026-12-11.
20. **Upstream playbook sync for v0.1.16** (2026-12-11): hotfix release.
    #88 moves the Italian strings to `values-it` so the APK carries them;
    #89 makes the status bar icons follow the in-app theme. This PR AS
    bumps to `0.1.16` / `versionCode` 17 and en/es changelogs for code 17.
    No icon regen, no new persisted state. Same signing key, same Mode B
    contract. Outcome: tagged 2026-12-12 and verified (versionCode 17,
    same signing certificate, Italian strings in the APK). The F-Droid bot
    added it to fdroiddata on 2026-12-12; published under Mode B by
    2026-12-21. fdroiddata never got 0.1.14 or 0.1.15: the bot only adds the
    latest tag it sees when it checks.
21. **Upstream playbook sync for v0.1.17** (2026-12-12): feature 012, US
    customary units (oz, lb, fl oz, gal, in, ft; #93) and a unit selector
    that grows with large font sizes (#94). This PR AX bumps to `0.1.17` /
    `versionCode` 18, adds en/es/it changelogs for code 18 and mentions the
    US units in the en/es/it descriptions. No icon regen, no new persisted
    state (units are saved by enum name). Same signing key, same Mode B
    contract. Outcome: tagged 2026-12-21 and verified (versionCode 18, same
    signing certificate, US unit strings in the APK); published under Mode B
    by 2026-12-31.

The byte-for-byte reproducibility verification for the **first**
publication happened on F-Droid's main build farm via `fdroid publish`
after step 10 above and succeeded for v0.1.5. If a **future** release
fails verification, the iteration loop is: read the `diffoscope`
output, fix the upstream code, ship `vX.Y.Z+`, and let
`AutoUpdateMode` pick up the new tag (or bump `Builds[0]` manually
if auto-update is disabled). The `AllowedAPKSigningKeys` value does
not need to change as long as the upstream signing key is the same.

## 6. Ongoing release-time obligations

After every new tag (`vX.Y.Z`) lands on `main`:

1. Make sure
   [`fastlane/metadata/android/{en-US,es-ES}/changelogs/<versionCode>.txt`](../fastlane/metadata/android/en-US/changelogs)
   exists for the new build, with at most ~500 characters of plain
   text per locale.
2. Push the tag from `main`. The release workflow attaches the signed
   APK to GitHub Releases.
3. Verify `apksigner verify --print-certs` against the published APK
   and confirm the SHA-256 matches §2. If it does **not**, stop and
   open a coordination MR before the next F-Droid build cycle.
4. Do nothing else. With `AutoUpdateMode: Version` and
   `UpdateCheckMode: Tags`, F-Droid's bot picks the release up
   automatically within ~24 hours.

## 7. References

- [F-Droid Inclusion Policy](https://f-droid.org/docs/Inclusion_Policy/)
- [Build Metadata Reference](https://f-droid.org/docs/Build_Metadata_Reference/)
- [Submitting to F-Droid Quick Start Guide](https://f-droid.org/docs/Submitting_to_F-Droid_Quick_Start_Guide/)
- [Reproducible Builds](https://f-droid.org/docs/Reproducible_Builds/) — the framework that defines Mode B; required reading for anyone debugging an `fdroid publish` verification failure.
- [`fdroid/fdroiddata` repository](https://gitlab.com/fdroid/fdroiddata)
- [`fdroid/issuebot` repository](https://gitlab.com/fdroid/issuebot)
