# JupiterEvents — Android observing companion

Native Kotlin/Jetpack Compose Jupiter companion based on the offline astronomy foundation of [IBSoft MarsEvents](https://github.com/ibsoft/MarsEvents). Separate package `org.jupiterevents` installs beside MarsEvents. This is a private educational test edition.

## Included in 0.6.1

- The Tonight screen is the original Planetary Events interface bundled in the APK: original textured globe, altitude/conditions graph, night-event timeline, satellite configuration, sliders, speed/play/stop/live controls, fullscreen charts and event animations. It works on a fresh install offline; no website download or separate full-tool button. The original source is preserved, with a small Android export/network adapter.
- The duplicate planet/language/night-vision row is hidden, as requested; language and red mode stay in native Settings.
- Tonight no longer shows the duplicate Events or Settings sections/buttons. Calendar/list are exclusive to Events; original event filters and feature longitudes are available through the main Settings tab.
- Events uses the original calendar and list format with all 11,818 bundled official contact records for 2026–2030. The first-page timeline uses the same records. Year buttons, date selection and 100-row list pages remain offline. Detail dialogs preserve official UTC/local contact times; optional night animations are labelled orbital illustrations.
- Visible credits include Xavier Meex and Ioannis (Yannis) A. Bouhras.
- Original CM I / CM II / CM III readouts follow the animation clock. Original site/date/orientation and GRS controls remain available locally.
- Seven selectable nights in Conditions tonight, hourly readouts, dew point and temperature curves, humidity, jet-stream winds at 250/300 hPa, estimated telescope-height wind/gusts, risk thresholds and explicit model labels. Cloud layers are explicitly labelled as forecasts at the observing site.

- Foreground offline/reconnection detection and a shared native toast channel for transient feedback (English/Greek).
- Settings support button opens https://www.paypal.com/paypalme/insbhrs/4EUR; payment is reviewed and confirmed in PayPal.
- English/Greek/French/Spanish native interface, dark/red observing modes, MarsEvents-style startup with real Hubble/Cassini/Juno photographs, edge-to-edge Jupiter adaptive icon and 5.8-second animated black splash with white text, a real-photo reveal and decorative orbit.
- Tonight, Events, Weather, Atlas and Settings destinations; moon playback and equipment/journal available within them.
- Persistent observing coordinates, elevation, IANA time zone, city examples, language and equipment. No automatic location assumptions: Greenwich begins as an example.
- Offline topocentric Jupiter/Sun coordinates and labelled 24-hour altitude chart, local civil-time ticks, darkness shading and numeric samples. Conventional Jupiter diameter and Earth distance.
- **11,818 official Galilean event records from 1 January 2026 through 31 December 2030**, including **282 mutual events**. Transit/shadow ingress/egress, occultation/eclipse disappearance/reappearance, and satellite–satellite events. Year, interval, moon, type, mutual and visibility filters; contact-phase definitions; calendar export.
- Light-time-corrected Galilean sky-plane diagram, hour stepping, playback and mirror orientation. Diagram uses enlarged symbols, not fake photographs.
- Open-Meteo seven-day hourly weather: cloud layers, temperature, humidity, wind and precipitation probability. Explicit refresh, site-specific cache, retrieval time and old-cache/error labels. This is not a seeing forecast.
- Four-language photo atlas: commonly named belts/zones, intermittent equatorial band, high-latitude domains, GRS and both polar regions; practical visual expectations and spacecraft/eyepiece distinction.
- Equipment sampling, magnification, focal ratio, exit pupil, private observing journal and explicit file export.
- Weather and Conditions tonight charts: total/low/middle/high cloud cover, temperature, wind and precipitation probability; local-time axes, hour slider, cache age and missing-data gaps.

## Scientific and distribution boundaries

Official catalogue times are geocentric UTC and source-provided, not independently validated by this app. Local visibility filters check the start only. Contact phase duration is not the whole transit/eclipse duration. Genuine mutual events occur in the returned 2026–2027 season; zero records in later years is not filled with invented events. Catalogue filtering preserves the service's returned Galilean events and its observability rules.

The native moon projection and optional experimental centre crossings are not finite-disk contact predictions. Benchmarking vectors does not validate the custom projection or timing. GRS/Oval BA central-meridian predictions run locally from explicitly entered, dated System II longitudes and linear drift. No current feature longitude is invented from the historical photograph. The first page runs the bundled original application in an Android WebView with remote requests blocked, except a one-minute Open-Meteo window after an explicit forecast refresh. Native screens support English, Greek, French and Spanish. The original page supports English/French/Spanish but does not include Greek; Greek native settings fall back to English for that page. Native Events retains the official catalogue through 2030. No automatic website update or source download occurs.

SE-OP/LTE catalogue terms permit private, teaching and noncommercial research use. This delivered catalogue/APK is for private educational verification, **not approved for public/commercial redistribution**. Resolve those rights before publishing. Open-Meteo's free endpoint is noncommercial. Detailed credits and data/privacy model: `docs/PRIVACY-SOURCES.md`.

## Build and tests

JDK 17; Android SDK 37.2; Gradle 9.6. Set `sdk.dir` in your own untracked local.properties.

```sh
./gradlew :core:test :app:assembleDebug :app:lintDebug :app:assembleDebugAndroidTest
postman collection lint postman/collections/weather
postman collection run postman/collections/weather --report-events=false
```

Run instrumentation only on a dedicated test emulator. It uses synthetic city/example data. Never run fixture tests on a real user's installation or clear real user data. Dependency versions inherit the MarsEvents toolchain. Debug APK is `app/build/outputs/apk/debug/app-debug.apk`; release signing remains owner-controlled.

See `docs/VALIDATION.md`, `docs/SCIENCE.md`, `docs/catalogue-provenance.json` and `docs/REFERENCE-REVIEW.md`.

Weather hosts the original bundled forecast plus an hourly graph dashboard. Both use the Settings location and original local forecast cache. Tap Refresh forecasts explicitly for new data.

Settings and Atlas now share the first-page navy palette, blue panel borders, rounded controls and system sans-serif typography. Forecast explorer uses responsive high-DPI canvas charts with explicit missing-data states.

Settings embeds the original observing location, display thresholds, event filters and feature longitudes directly. That location is the single source for the local tool and native astronomy. Hourly Weather details use an isolated scrollable grid so the event tool's mobile table rules cannot hide their headings.

## APK and screenshots

- [Latest tested APK and checksum](release/README.md)
- [Xiaomi screenshots, including the updated splash](screenshot/README.md)

Version 0.6.1 connects English, Greek, French and Spanish throughout the native and bundled-tool screens. Greek translations, including graph labels, are bundled for offline use.


## myPlayStore updates — 2026-12-30
Automatic daily update checks and a manual Settings action are integrated. See `docs/APP-UPDATES.md` for network/privacy behavior, notification permissions, API contract and rollout. Core features remain offline. Validation is recorded separately in `docs/UPDATER-VERIFICATION.md`.
