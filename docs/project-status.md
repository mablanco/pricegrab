# PriceGrab — project status & backlog

> Canonical agent/project memory for “where we are” and “what’s next”.
> Keep this file current when shipping a release or parking a deferred idea.
> Last updated: **2026-12-31** (v0.1.17 tagged and published on F-Droid).

## Snapshot

| Field | Value |
|-------|--------|
| App version | **0.1.17** (`versionCode` **18**) |
| Latest tag / Release | [`v0.1.17`](https://github.com/mablanco/pricegrab/releases/tag/v0.1.17), tagged 2026-12-21 (previous: [`v0.1.16`](https://github.com/mablanco/pricegrab/releases/tag/v0.1.16)) |
| Active Spec Kit feature pointer | `.specify/feature.json` → `specs/013-area-units` (implementation, PR BA) |
| Distribution | **F-Droid Mode B** + **GitHub Releases**; **not** on Google Play |
| F-Droid package | https://f-droid.org/packages/com.mablanco.pricegrab/ — **suggested 0.1.17** as of 2026-12-31 (also lists 0.1.16 / 0.1.13; 0.1.14 and 0.1.15 were never picked up; first publish was **v0.1.5**) |
| Owner | Marco Antonio Blanco — chat in Spanish; engineering artifacts in English |
| Repo path | `~/Repos/PriceGrab/pricegrab` (git root). Parent `~/Repos/PriceGrab` holds keystore tooling + source art only. |
| Cursor workspace | Prefer root `~/Repos/PriceGrab` (parent); always run git/Gradle/`gh` from `pricegrab/`. |

## Shipped features

| # | Slug | One-liner | Tag |
|---|------|-----------|-----|
| 001 | `unit-price-comparison` | Two-offer unit-price compare → cheaper + savings | v0.1.0+ |
| 002 | `reset-comparison` | Reset clears form; Snackbar Undo ~10s | v0.1.4 |
| 003 | `visual-polish-branding` | Brandmark + steel-blue M3 (`#2F5C73`); hero result; no dynamic color | v0.1.5 |
| 004 | `quantity-units` | Units `{g,kg,ml,L,pcs}`; same-dimension only; savings per kg/L/piece | v0.1.7 |
| 005 | `multi-offer-compare` | Up to 3 offers (`+`/`−`); cheapest wins; savings **vs second-cheapest** (named in UI) | v0.1.8 |
| 006 | `compact-offer-row` | Single-row offer inputs; adaptive two-row at large font (200%) | v0.1.9 |
| 007 | `settings-appearance` | Settings: System/Light/Dark + opt-in Material You (default off) | v0.1.10 |
| 008 | `richer-result-card` | Hero shows absolute + percent savings (visible + TalkBack) | v0.1.11 |
| 009 | `length-units` | Length units `{cm, m}`; savings per m | v0.1.14 |
| 010 | `currency-symbol` | Currency symbol on prices and savings: device region by default, custom in Settings | v0.1.14 |
| 011 | `more-offers` | Up to 6 offers (A–F); ✕ on each offer removes it, with Undo | v0.1.15 |
| 012 | `us-units` | oz, lb, fl oz, gal, in, ft; savings in the winner's unit system | v0.1.17 |

### versionCode map

| Code | Name | Notes |
|------|------|--------|
| 1–5 | 0.1.0–0.1.4 | MVP → Reset/Undo |
| 6 | 0.1.5 | Visual polish; **first F-Droid** |
| 7 | 0.1.6 | Icon safe-zone scale |
| 8 | 0.1.7 | Quantity units; **fdroiddata `disable: not repro`** |
| 9 | 0.1.8 | Three offers + icon optical fix (QA) |
| 10 | 0.1.9 | Compact offer row + adaptive large-font layout |
| 11 | 0.1.10 | Settings appearance (theme + Material You) |
| 12 | 0.1.11 | Richer result card (absolute + percent visible) |
| 13 | 0.1.12 | Security hardening (launch-extras state, backup rules, release CI) |
| 14 | 0.1.13 | Toolchain upgrade (Gradle 9.9, AGP 9.5, Kotlin 2.4, compileSdk 37) |
| 15 | 0.1.14 | Length units (cm, m) + currency symbol |
| 16 | 0.1.15 | Up to six offers with per-offer remove (the Italian strings were left out of the APK; fixed in 0.1.16) |
| 17 | 0.1.16 | Italian strings actually shipped + status bar icons follow the in-app theme |
| 18 | 0.1.17 | US units (oz, lb, fl oz, gal, in, ft) + unit selector grows with large fonts |

## Spec Kit cadence

Global PR letter ledger lives in `specs/001-unit-price-comparison/tasks.md`.

| Feature | Planning | Implementation | Release cut |
|---------|----------|----------------|-------------|
| 002 | L | M | N → v0.1.4 |
| 003 | O | P | Q → v0.1.5 |
| 004 | R | S | T → v0.1.7 |
| 005 | U | V | W → v0.1.8 |
| 006 | X | Y | Z → v0.1.9 |
| 007 | AA | AB | AC → v0.1.10 |
| 008 | AD | AE | AF → v0.1.11 |
| 009 | AI | AJ | AM → v0.1.14 (with 010) |
| 010 | AK | AL | AM → v0.1.14 (with 009) |
| 011 | AN | AO | AP → v0.1.15 |
| hardening | — | #60, #62 | AG → v0.1.12 |
| toolchain | — | #69 | AH → v0.1.13 |
| 0.1.16 hotfixes | — | AQ (Italian), AR (status bar) | AS → v0.1.16 |
| 012 | AU | AV, AW (selector width) | AX → v0.1.17 |
| 013 | AZ | BA | BB → v0.1.18 |

Next free letter after **BB** (BA and BB reserved for 013). Pattern: planning PR → impl PR → chore release-prep (version, changelogs, `docs/fdroid.md`, icons) → **tag from `main` after manual QA**.

**Version policy cue for agents**: When a later feature would warrant a
**MINOR** bump (0.2.0+), **prompt Marco** before choosing the version —
do not invent a minor bump.

Release playbook: `docs/release.md`. F-Droid playbook: `docs/fdroid.md`.

## Icon pipeline (current)

`branding/regenerate-icons.py` ← `branding/icon-source.png` → mipmaps + fastlane icons.

| Constant | Value (post v0.1.8 QA #43; unchanged in v0.1.14) |
|----------|----------------------------|
| `ART_SCALE` | `0.72` |
| `ART_OFFSET_X_PX` | `-17` |
| `ART_OFFSET_Y_PX` | `-45` |

History (short): 0.86 → 0.82 → 0.76 → 0.72 scale; Y nudge planned ~−95 sat too high → QA settled −45. Always verify under **circular** launcher masks. Prefer bundling icon tweaks in release-prep, not micro-releases.

## Open / operational

1. **F-Droid v0.1.7 `not repro`** — fdroiddata still marks that build `disable: not repro`. **Do not re-tag 0.1.7.** Later tags (0.1.8+) are the recovery path. As of **2026-09-08**, the public index **suggestedVersionCode is 12 (0.1.11)** and also serves 0.1.9 / 0.1.8. If a new tag fails Mode B, investigate with `diffoscope` (`docs/fdroid.md`).
2. **Constitution header** still has obsolete `TODO(PROJECT_SCAFFOLD)` (Android + GHA already shipped) — housekeeping only; do not invent new scaffold work.
3. **GitHub Issues** — empty as of 2026-07-19; backlog lives here + Out of Scope sections in specs.
4. **F-Droid pickup** — every tag since `v0.1.12` that F-Droid picked up verified under Mode B, a few days to a week after tagging. The bot adds only the latest tag it sees when it checks, so 0.1.14 and 0.1.15 (tagged close to 0.1.16) were skipped.
5. **Signing secrets** — live only in the `release` GitHub Environment (deployment policy: `v*` tags). Repository-level `SIGNING_*` secrets were deleted on 2026-11-12 after v0.1.12 signed successfully from the environment. Keystore + passphrase are backed up outside the repo.
6. **Issue #75** — open for the area and material-volume units (sq ft, cu ft, cu yd, m², m³); the US units shipped in 0.1.17.

## Next-feature cue (planning chat, 2026-07-19)

Agent recommendation when Marco asks “what next?” (not a locked decision):

1. **Preferred next Spec Kit feature**: **free-text offer labels** (shop/product names instead of only Offer A/B/C) — high aisle value after 3 offers + named second-cheapest savings; small UI; offline.
2. **Then**: copy/share result → favorites/templates → buy-N or pack-vs-loose.
3. **Avoid as immediate next**: 4+ offers (list redesign), density g↔ml, Google Play, live FX.

**Material You note**: Explained in chat as wallpaper-derived dynamic color. Shipped in **007** / **v0.1.10** as an **opt-in** Settings toggle (**default off**); brand steel-blue palette remains the default look.

## Product backlog (deferred)

Captured from `specs/*/spec.md` and `research.md` Out of Scope / deferred notes. Not scheduled; pick via a new Spec Kit feature when Marco prioritizes.

### Comparison & units
- **4+ offers** — hard cap is 3; more needs list chrome / scroll redesign (`005`).
- **Density conversion (g↔ml)** — never guess; keep incompatible-units error (`004`/`005`).
- **Area and bulk volume units** (m², sq ft, sq yd, m³, cu ft, cu yd) — feature 013, issue #75.
- **Currency symbol / FX** — bare decimals only (`001`/`004`).
- **“How many will you buy?” N-input** — purchase-qty framing deferred (`001`).
- **Remember last selected unit** — only if Marco asks (`004`).

### Persistence & accounts
- No on-disk history of past comparisons, no accounts, no cloud sync (`001` data-model).

### UX / branding polish
- Android 12+ **SplashScreen** branding (`003`).
- ~~**Settings** screen / theme override / Material You toggle~~ — **shipped** in **007** / **v0.1.10**.
- **Custom font** (APK/cold-start risk) (`003`).
- Extra **motion / Lottie** beyond M3 defaults (`003`).
- **Landscape / tablet / foldable** redesign (portrait-first today) (`003`).
- Formal **STYLE.md** brand governance (inline docs + icon script enough for now) (`003`).
- **WCAG contrast in CI** when tooling matures (`003`).

### Reset / undo
- OS “confirm destructive actions” dialog before Reset (`002` — Undo is the safety net).
- Per-field clear affordance (`002`).
- Undo across process death; multi-level undo stack (`002`).

### Distribution policy (constitution)
- **Google Play** — out unless constitution amended.
- **Network / analytics / trackers** — forbidden without constitution amendment.
- Signing key rotation requires coordinating `AllowedAPKSigningKeys` with F-Droid first.

### Ideas (discussed, not yet Spec Kit features)

Parked from post-v0.1.8 planning chat. Still need `/speckit.specify` before
implementation; none are scheduled. (**Preferred next:** free-text labels — see
cue above.)

- **Free-text offer labels** — shop/product names (“Mercadona”, “Carrefour”)
  instead of only Offer A/B/C. *(agent preferred next)*
- **Favorites / templates** — saved presets (e.g. “milk 1 L”, “rice 1 kg”) that
  prefill price + quantity + unit.
- **Copy result to clipboard** — shareable plain-text summary (e.g. WhatsApp).
- **Export / share** — share sheet for text or a result screenshot.
- **Home-screen widget or shortcut** — open straight into an empty comparison.
- **Pack vs loose mode** — pack price / N pieces vs unit price (buy-N variant).
- ~~**Richer result card**~~ — **shipped** in **008** / **v0.1.11**.
- ~~**Settings / Material You**~~ — **shipped** in **007** / **v0.1.10**.

## Authoritative sources (priority)

1. `.specify/memory/constitution.md`
2. `.cursor/rules/project-conventions.mdc`
3. This file (`docs/project-status.md`) + `docs/release.md` + `docs/fdroid.md`
4. Active feature under `specs/<nnn-slug>/` (see `.specify/feature.json`)
5. PR letter ledger: `specs/001-unit-price-comparison/tasks.md`
6. Icon constants: `branding/regenerate-icons.py`

## Agent operating reminders

- Never push/merge `main`; only Marco merges PRs.
- Feature branches `<type>/<short-slug>`; Conventional Commits in **English**.
- Chat with Marco in **Spanish** by default; specs/plans/commits/code comments in **English**.
- User-facing strings and store metadata: **ES + EN**.
- Never overwrite a tag that produced an installable APK; bump version instead.
- When a future change would warrant a **MINOR** SemVer bump (0.2.0+), **prompt
  Marco** before choosing the version.
