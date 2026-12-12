# Quickstart: US Customary Units (Feature 012)

Manual checks after implementation. Automated coverage lives in the JVM
unit suites and `CompareScreenUnitsTest`, `CompareScreenIncompatibleUnitsTest`,
`CompareScreenAccessibilityTest`, the large-font tests and
`LocalizedResourcesTest`.

## Build & install

```bash
cd android
./gradlew :app:assembleDebug
./gradlew :app:connectedDebugAndroidTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Selector (US1)

1. Launch Compare (fresh or after Reset). Units show **g**.
2. Open Offer A's unit selector and scroll: g, kg, ml, L, cm, m, **oz**,
   **lb**, **fl oz**, **gal**, **in**, **ft**, pcs.

## US units (US1 / SC-001)

1. Offer A `3.49` / `16` **oz**, Offer B `5.98` / `2` **lb** → Offer B,
   "Save 0.5 per lb vs Offer A", "14.3% less".
2. Offer A `3.99` / `1` **gal**, Offer B `2.29` / `64` **fl oz** → Offer
   A, "Save 0.59 per gal vs Offer B", "12.9% less".
3. Offer A `12` / `8` **ft**, Offer B `14` / `120` **in** → Offer B,
   "Save 0.1 per ft vs Offer A", "6.7% less".
4. Offer A `3` / `16` **oz**, Offer B `3` / `1` **lb** → tie.

## Mixed systems (US2 / SC-002)

1. Offer A `10` / `1` **kg**, Offer B `8` / `2` **lb** → Offer B, savings
   **per lb**.
2. Change Offer A's price to `4` → Offer A, savings **per kg**.
3. Offer A **lb**, Offer B **L** (then **oz** vs **fl oz**, **ft** vs
   **kg**): no winner, incompatible-units message.

## Locales (US3)

1. Spanish: inches and feet show `pulg` and `pie`; scenario 3 reads
   "Ahorras 0,1 por pie frente a Oferta A".
2. Italian: scenario 1 reads "Risparmi 0,5 per lb rispetto a Offerta A".

## Reset / undo / remove / rotation

1. Set Offer A to **fl oz**, rotate: still **fl oz**.
2. Reset: units back to **g**. Undo: **fl oz** is back.
3. Add a third offer in **gal**, remove Offer B: Offer A keeps **fl oz**,
   the new Offer B keeps **gal**.

## Accessibility (SC-004)

1. TalkBack on, open the selector: the US options are read as full names
   ("fluid ounces", "onzas líquidas", "once liquide").
2. Complete scenario 1: the result announcement includes "per lb".
3. Font scale 200%: an offer with **fl oz** shows the code unclipped and
   the row layout behaves as with **kg**.

## Regression

- Metric scenarios from features 004 and 009 still show per kg / per L /
  per m / per piece.
