# Data Model: More Offers (Feature 011)

## Constants (`ui/compare/CompareUiState.kt`)

| Name | Before | After |
|------|--------|-------|
| `MIN_OFFERS` | 2 | 2 |
| `MAX_OFFERS` | 3 | **6** |

## `UndoReason` (new sealed interface)

| Variant | Meaning | Snackbar | Focus on create |
|---------|---------|----------|-----------------|
| `Reset` | Reset cleared the form | `comparison_cleared` | Offer A price |
| `RemovedOffer(index: Int)` | Offer at `index` (pre-removal position) was removed | `offer_removed` with that offer's name | Price of offer now at `min(index, size - 1)` |

## `UndoState` (modified)

| Field | Type | Notes |
|-------|------|-------|
| `snapshot` | `PreResetSnapshot` | Full offer set before the action (2–6 slots) |
| `expiresAtEpochMillis` | `Long` | Unchanged: now + 10 s |
| `reason` | `UndoReason` | **New**; default `Reset` |

`PreResetSnapshot` keeps its name (it is the pre-action snapshot).

## `CompareViewModel` API

| Before | After |
|--------|-------|
| `addOffer()` | unchanged (no-op at 6) |
| `removeOffer()` (last) | **`removeOffer(index: Int)`**; no-op at 2 or out of range |
| `undoReset()` | **`undo()`** — restores the snapshot for either reason |
| `resetComparison()`, `dismissUndo()` | unchanged |

`removeOffer(index)`:

1. `slot = offers[index]`; `hadValues = priceRaw.isNotBlank() || quantityRaw.isNotBlank()`.
2. New offers = offers without `index`.
3. If `hadValues`: persist offers + Undo (`reason = RemovedOffer(index)`),
   set `undoState`. Else: normal `update()` (clears any pending Undo).

## `SavedStateHandle` keys

| Key | Type | Change |
|-----|------|--------|
| `offerCount` | Int | Clamp range now 2..6 |
| `price{i}` / `quantity{i}` / `quantityUnit{i}` | String | `i` now up to 5 |
| `undoOfferCount`, `undoDeadline`, `undo*{i}` | — | `i` now up to 5 |
| `undoReason` | String | **New**: `"reset"` / `"remove"`; missing → reset |
| `undoRemovedIndex` | Int | **New**: required when reason is `"remove"`; must be in `0 until undoOfferCount` |

Invalid reason or index → `restoreUndoStateFromSavedState` returns
`null` (no Undo), like other bad values.

## Names and tags (`CompareScreenResult.kt`)

| Function | Rule |
|----------|------|
| `offerLetter(index)` | `'A' + index`; `require(index in 0 until MAX_OFFERS)` |
| `offerTitle(index)` (composable) | `stringResource(R.string.offer_title, offerLetter(index))` |
| `offerTestTag(index)` | `"offer" + offerLetter(index)` (`offerA`, …) |
| remove tag | `offerTestTag(index) + "_remove"` |

## Strings

| Key | en | es | Change |
|-----|----|----|--------|
| `offer_title` | `Offer %1$s` | `Oferta %1$s` | **New** |
| `offer_a_title` / `b` / `c` | — | — | **Removed** |
| `cd_remove_offer` | `Remove %1$s` | `Quitar %1$s` | **Changed** (was "Remove last offer") |
| `remove_offer` | — | — | **Removed** (no bottom button) |
| `offer_removed` | `%1$s removed` | `%1$s eliminada` | **New** |
