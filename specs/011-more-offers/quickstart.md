# Quickstart: More Offers (Feature 011)

Manual checks after implementation. Automated coverage: JVM
`CompareViewModelOffersTest`, `OfferNamingTest`, updated Undo / Reset /
saved-state tests; instrumented `CompareScreenRemoveOfferTest` and the
updated Compare suites.

## Build & install

```bash
cd android
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Up to six offers (US1 / SC-001)

1. Cold start: Offer A and B, no remove buttons on the cards.
2. Tap "Add offer" four times: C, D, E, F appear; "Add offer" disappears.
3. Enter six mass offers with F the cheapest: "Offer F is cheaper", savings
   per kg against the second cheapest.

## Remove any offer (US2 / SC-003a)

1. With A–E filled (different prices), tap ✕ on Offer C.
2. Four offers remain; former D and E are now C and D; result updates.
3. Snackbar "Offer C removed" with Undo; tap Undo → five offers back in
   place.
4. Add an empty offer and remove it: no snackbar.
5. Remove offers down to two: the ✕ buttons disappear.

## Start over (US3 / SC-003)

1. Six filled offers → Reset → two empty offers, "Comparison cleared".
2. Undo → all six back.
3. Six filled offers, rotate the device: all six stay. Repeat with "Don't
   keep activities" on and switch apps.

## Accessibility and large font (US4 / SC-004)

1. TalkBack: ✕ reads "Remove Offer C". With the keyboard open, removing an
   offer or resetting closes it and the Undo message stays visible.
2. Font scale 200 %: six offers, scroll to every field, ✕ and the result;
   nothing overlaps.
3. Spanish: "Oferta A" … "Oferta F", "Quitar Oferta C", "Oferta C
   eliminada".

## Regression

- Two- and three-offer comparisons give the same results as 0.1.14 (units,
  currency symbol, tie, incompatible units).
