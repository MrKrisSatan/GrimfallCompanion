# Browser controller prototype: automated test report

**Date:** 30 November 2026  
**Source commit:** [87a0443](https://github.com/MrKrisSatan/GrimfallCompanion/commit/87a0443757d4ce18ada81b37d429dbbcd8065a72)  
**GitHub Actions run:** [Build Android APK](https://github.com/MrKrisSatan/GrimfallCompanion/actions/runs/46417221414)  
**Result:** 8 tests passed, 0 failed, 0 skipped.

## Automated tests

| Test | Result |
|---|---|
| Trigger range normalises to 0..1 | Pass |
| Diagonal stick output stays inside the unit circle | Pass |
| Full stick deflection rescales to 1 | Pass |
| Invalid and out-of-range values are safely clamped | Pass |
| Stick centre and values inside the radial deadzone return zero | Pass |
| Non-standard stick axis ranges normalise to -1..1 | Pass |
| Response curve is linear at exponent 1 and symmetric otherwise | Pass |
| Hardware flat zone suppresses drift without stacking a second deadzone | Pass |

The XML test report is attached to the Actions run as the `controller-unit-test-results` artifact.

## APK artifact

The Actions run produced the debug APK artifact `GrimfallCompanion-debug-apk`.

A local copy of that artifact was extracted and checked:

- APK size: 41,890 bytes
- SHA-256: `369dd5e8364271e8fafc95d22f0a121121bff6c36935eb57d63abc61c97a589a`

This is a debug APK, not a release-signed build.

## What this does and does not prove

The tests exercise pure JVM input mathematics: axis-range conversion, hardware flat-zone handling, trigger conversion, radial deadzone behaviour, diagonal output, clamping and response curves. The GitHub Actions build also verifies that the Android project compiles and packages.

They do **not** verify Android's live controller event delivery, AYN Thor button/axis names, WebView handling of app-dispatched multi-touch events, Grimfall's touch recognisers, camera response, action activation, login or gameplay. Those require the app to be installed on the AYN Thor and tested in a live Grimfall session.

## Next acceptance test

On the Thor, enter the game and calibrate the six touch points. Verify left-stick movement and release, right-stick camera movement and release, both sticks together, then one harmless action button. Record the controller device name, whether Debug reports the expected axis values, and pass/fail for each test in [BROWSER_INPUT.md](BROWSER_INPUT.md). Do not begin the elaborate second-screen action-bar UI until the touch bridge has passed that test.
