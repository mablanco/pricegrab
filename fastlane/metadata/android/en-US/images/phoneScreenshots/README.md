# Phone screenshots (en-US)

Five screenshots F-Droid shows on the app listing:

| File                 | State                                                         |
|----------------------|---------------------------------------------------------------|
| `01_compare.png`     | Three offers in g and kg (`2.49 / 500 g`, `4.20 / 1 kg`, `1.35 / 250 g`); B wins. |
| `02_five_offers.png` | Five offers in pieces, scrolled to the result; D wins.        |
| `03_length.png`      | Length: `49 / 5 m` vs `22 / 250 cm`; B wins.                  |
| `04_settings.png`    | Settings: theme, Material You, currency symbol.               |
| `05_dark.png`        | Same comparison as `01` in dark theme.                        |

Captured on a Motorola moto g71 5G running Android 12 (1080×2400,
420 dpi) from debug builds of `main`: 0.1.15 for `en-US`, 0.1.16 for
`es-ES` and `it-IT`. The screens are the same in both versions. The system
language was English (United States), so prices show `$` and a decimal
point.

## How to regenerate

The shots come from a throwaway instrumented test that is not part of the
repo. Each scenario fills the form with `createAndroidComposeRule<MainActivity>()`
and then runs `screencap -p` through `UiAutomation.executeShellCommand`:

1. Set the system language on the phone (en-US, es-ES or it-IT).
2. Before each shot, turn on SystemUI demo mode (clock 10:00, battery 100%
   unplugged, full signal, no notifications).
3. Hide the keyboard and clear focus before each capture.
4. Set the in-app theme to Light for `01`–`03` so the system dark mode
   doesn't leak in. For `05`, use `cmd uimode night yes`.
5. Run the test with `connectedDebugAndroidTest`, then pull
   `/sdcard/Download/…` into each locale's `phoneScreenshots/`.

The same set exists for `es-ES` and `it-IT`.
