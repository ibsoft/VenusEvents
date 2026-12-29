# VenusEvents

Native Android observing companion focused on Venus cloud discontinuity, atmospheric layers and cloud patterns. English and Greek; Android 8.0+ (API 26). Created by Ioannis (Yannis) A. Bouhras · IBSoft.

- Animated splash using a real, credited Mariner 10 image.
- Local phase, illumination, apparent diameter, magnitude, distance, altitude, azimuth and solar separation.
- Date selection, local-time slider, playback and altitude/Sun graphs.
- Offline event calendar and list for 2026–2030: elongations, conjunctions, peak visual brightness and geometric half phase.
- Cloud-discontinuity atlas with real amateur infrared observations, original credits, pinch zoom and observing protocol.
- UV Y pattern, equatorial mottling, mid-latitude streaks and polar structures; clear distinction between amateur and spacecraft observations.
- Bilingual, zoomable atmosphere cross-section illustration.
- Separate real-image samples for the Y feature, equatorial mottling, streaks and polar hoods.
- Selectable atmospheric layers, approximate altitude ranges, temperature/pressure landmarks and wavelength sensitivity.
- GPS/manual location and saved sites; red night tint, credits and optional support link.
- Local observation journal, optional image attachment, candidate/non-detection classifications, JSON export.

## Scientific limits

The ephemeris and guide work without a network connection. There is no INTERNET permission, no embedded website and no online weather forecast. External research and support links open the browser only when tapped. GPS may require an outdoor fix.

Historical photographs do not show current cloud conditions. No automatic discontinuity transit forecast is claimed. The 5.11 ± 0.09 day period describes the published 2022 campaign; an Earth-observed recurrence also depends on geometry and current atmospheric behaviour. Cloud layer boundaries and thermodynamic values are representative, not a measured live profile. Wavelength contribution functions overlap.

Times use the device time zone. Athens is the initial location: select your actual observing site. Geometric half phase is not necessarily the observed dichotomy. Conjunction times use heliocentric relative longitude, not minimum angular separation. Altitude uses standard refraction and does not model local obstructions. Solar separation is not a safety guarantee.

Journal export includes text and private image filenames, not image bytes. Preserve original image files and export notes before uninstalling.

## Build

JDK 17; Android SDK 37.2; Gradle wrapper 9.6. Cached dependencies allow `./gradlew --offline :app:assembleRelease :app:testDebugUnitTest :app:lintRelease`.

Astronomy Engine by Don Cross is bundled under MIT; see `app/src/main/assets/ASTRONOMY-LICENSE.txt`. Image credits, source URLs and CC BY 4.0 attribution are in `app/src/main/assets/IMAGE-CREDITS.txt`.

The release signing script uses the existing local Android certificate and does not copy its keystore into the project. This is a non-debuggable release build signed with the computer's existing debug certificate for direct installation/testing; it is not a Google Play production signing setup.
