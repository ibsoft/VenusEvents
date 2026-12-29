# Validation — 29 December 2026

## Build and scientific calculations

Release assembly, Android release lint and all six JUnit tests passed. The tests cover UTC/engine epoch conversion, a published IMCCE reference for the January 2027 western elongation, ordered events in every year 2026–2030, geometric half-phase roots, location-dependent altitude, input validation, and 23/25-hour daylight-saving days.

## Emulator

Android API 35, x86_64. Checked first-page rendering, phase playback/pause, altitude chart, 2030 calendar/list, cloud atlas, scientific-image viewer, selectable atmospheric layers, Greek language switching and journal navigation. A clearly labelled test observation was saved, survived an app restart, and was deleted. Final image checks also cover the equatorial and polar samples and English/Greek atmosphere diagrams.

## Xiaomi

Xiaomi 2412DPC0AG (rodin), connected over ADB. Installed the signed release and checked the native screens, real-image splash, calendar, cloud sample selection and atmosphere diagram viewer. Actual phone captures are in `screenshot/`; they are not mockups.

## Package and offline behaviour

Package: org.ibsoft.venusevents. Version 1.0.0 (1). Minimum API 26; target API 37. Non-debuggable release build. APK alignment and v2/v3 signature verification passed. The app requests location permissions and has no INTERNET permission; ephemerides, charts, atlas images, atmosphere diagrams and journal do not depend on a website.

The existing local Android certificate is the machine's Android Debug certificate. It provides continuity with this testing workflow, but is not a Google Play production signing setup. Its SHA-256 fingerprint is recorded in release/signature-verification.txt; the private keystore is not included.

## Limits of this validation

Only the listed emulator and Xiaomi were tested. A live outdoor GPS fix, every Android version, very large imported camera images and every external browser/document provider were not exhaustively tested. Atmospheric illustrations show representative ranges. No live cloud-discontinuity forecast is asserted. Weather forecasting is not included in this release.
