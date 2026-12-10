# Contract: Offer List (Feature 011)

Pins behaviour for adding, removing and naming offers. Extends feature
005 (multi-offer) and 002 (reset / undo); the comparison rules there are
unchanged.

## ViewModel

| Start | Action | Offers after | `undoState` |
|-------|--------|--------------|-------------|
| 2 empty | `addOffer()` ×4 | A–F (6) | unchanged |
| 6 | `addOffer()` | 6 (no-op) | unchanged |
| A=1, B=2, C=3, D=4, E=5 (prices) | `removeOffer(2)` | A=1, B=2, C=4, D=5 | `RemovedOffer(2)`, snapshot of the 5 |
| A, B, C (C empty, unit kg) | `removeOffer(2)` | A, B | `null` |
| any | `removeOffer(i)` at 2 offers | unchanged | unchanged |
| any | `removeOffer(i)`, `i` out of range | unchanged | unchanged |
| after removal with Undo | `undo()` | snapshot restored exactly | `null` |
| after removal with Undo | type in any field | — | `null` (Undo dropped) |
| after removal with Undo | `resetComparison()` | 2 empty | `Reset`, snapshot of the post-removal set |
| 6 filled | `resetComparison()` → `undo()` | the 6 restored | `null` |

## Saved state

| Stored | Restored |
|--------|----------|
| `offerCount` = 6 + six slots | 6 offers |
| `offerCount` = 9 | clamped to 6 |
| Undo with no `undoReason` | Undo with `Reset` |
| `undoReason` = `"remove"`, `undoRemovedIndex` = 2, count 5 | Undo with `RemovedOffer(2)` |
| `undoReason` = `"remove"`, index missing or ≥ count | no Undo |
| `undoReason` = anything else | no Undo |

## Compare screen

| Surface | 2 offers | 3–5 offers | 6 offers |
|---------|----------|------------|----------|
| Card titles | Offer A, Offer B | A … | A … F |
| Remove control per card | hidden | shown | shown |
| "Add offer" | shown | shown | hidden |
| Bottom "Remove offer" | removed | removed | removed |

| Event | Snackbar (en / es) | Focus |
|-------|--------------------|-------|
| Reset | "Comparison cleared" / unchanged copy | cleared (keyboard closes) |
| Remove filled Offer C | "Offer C removed" / "Oferta C eliminada", action Undo | cleared (keyboard closes) |
| Remove empty offer | none | cleared (keyboard closes) |

| Accessibility | Value |
|---------------|-------|
| Remove control content description | "Remove Offer C" / "Quitar Oferta C" |
| Remove control size | ≥ 48 × 48 dp |
| Field descriptions | "Price for Offer E" etc., unchanged pattern |
