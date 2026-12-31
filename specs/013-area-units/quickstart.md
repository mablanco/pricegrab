# Quickstart: Area and Bulk Volume Units (Feature 013)

Manual checks after implementation.

## Grouped menu (US3)

1. Open Offer A's unit selector: Weight (g, kg, oz, lb), Volume (ml, L,
   fl oz, gal, m³, cu ft, cu yd), Length (cm, m, in, ft), Area (m², sq ft,
   sq yd), Count (pcs). Default is **g**.
2. Tap a header: nothing happens, the menu stays open.

## Area (US1)

1. A `45.90` / `2.2` **m²**, B `39.99` / `20` **sq ft** → A, "Save 0.658803
   per m² vs Offer B", "3.1% less".
2. A `29.99` / `1` **sq yd**, B `35` / `1` **m²** → B, "Save 0.867741 per m²
   vs Offer A".
3. A `9` / `9` **sq ft**, B `9` / `1` **sq yd** → tie.
4. A **m²**, B **m** (then **kg**, **pcs**): no winner, message mentions
   "area".

## Bulk volume (US2)

1. A `4.99` / `50` **L**, B `79` / `1` **m³** → B, "Save 20.8 per m³ vs
   Offer A".
2. A `150` / `1` **cu yd**, B `5.98` / `0.6` **cu ft** → A, "Save 119.1 per
   cu yd vs Offer B".

## Locales

- Spanish: header "Superficie", codes `pie²`, `yd³`; scenario 1 reads
  "Ahorras 0,658803 € por m² frente a Oferta B".
- Italian: header "Superficie", codes `ft²`, `ft³`.

## Accessibility

1. TalkBack: headers announced as headings; options as "square feet",
   "cubic yards" (es "pies cuadrados", it "piedi quadrati").
2. Font 200%: `cu ft` and `sq yd` shown in full.

## Regression

- Metric and US scenarios from 004, 009 and 012 unchanged.
- Reset / undo / remove / rotation keep the new units.
