# JupiterEvents validation — 2026-12-28

## Core science and export tests

`./gradlew --offline :core:test`: **10 tests passed**, no skips.

Eight airless topocentric Sun/Jupiter checks against retained JPL Horizons fixtures cover Athens, Sydney, Arctic and date-line sites. Maximum angular separation: **0.082144 arcminutes (4.929 arcseconds)**, below the predeclared 1 arcminute threshold. This sparse set does not establish all-date accuracy.

Each moon has 1,863 independent JPL geometric vector samples within 2000–2050, at ten-day spacing (7,452 comparisons total). Tests use J2000 ICRF, Jupiter centre, AU and TDB≈TT. The sub-2-ms time-scale approximation is negligible for the declared threshold. Maximum 3D vector error in conventional Jovian equatorial radii:

| Moon | Maximum error Rj | Threshold Rj |
|---|---:|---:|
| Io | 0.00394906 | 0.02 |
| Europa | 0.00351555 | 0.02 |
| Ganymede | 0.00464957 | 0.02 |
| Callisto | 0.01038313 | 0.02 |

Additional tests cover light-time/projection sanity, mathematical crossing brackets/order/deduplication, solar twilight thresholds, DST 23/25-hour nights, polar daylight, invalid inputs, optical sampling/magnification and ICS escaping/UTC dates. Internal crossing checks are not independent physical contact benchmarks.

## Catalogue integrity

Two catalogue tests check 11,818 sorted unique Galilean records, 282 mutual records, all eight planet–moon contact codes, UTC and body identity preservation, contact ordering, 29 February and 31 December 2028, and 31 December 2030. These validate the importer and coverage, not the underlying physical contact accuracy.

## Android build and lint

Final `:core:test :app:assembleDebug :app:lintDebug :app:assembleDebugAndroidTest` passed (exit 0). Lint has no errors; remaining suggestions concern Compose naming, boxed state, an unused icon, launcher shape and KTX style. Build evidence is retained in test-results/build.txt. No production signing or publication performed.

## Device tests

Dedicated read-only Android API 35 emulator with host GPU. Final four-test suite passed in 41.367 seconds. Additional two-test targeted run passed in 15.727 seconds; five unique tests in total:

- Location validation (reject latitude 91), saved site/time zone and English/Greek switching.
- Native destinations, real-photo GRS atlas and keyboard dismissal.
- Official catalogue rendering/export availability and Galilean time stepping/playback.
- Forecast parser: UTC spacing and null/missing values.
- Live forecast refresh/cache and updated retrieval timestamp; original Planetary Events website loading from the native entry (these checks span the two test methods recorded in the source).

The initial test attempt found an ambiguous test selector matching both the Settings title and navigation label; the selector was corrected. An earlier software-GPU emulator session had System UI ANRs and was discarded. Final host-GPU runs are the passing evidence. No instrumentation fixture tests were run on the Xiaomi.

## Live weather contract

Saved Postman v3 request at postman/collections/weather. Collection lint: no issues. Live Open-Meteo run using public example Athens coordinates: HTTP 200, four assertions passed, exit 0. Checks cover 168 ordered UTC hourly timestamps, aligned series, specified units and percentage ranges. Report upload was disabled; CLI sign-in was not required for the local run. A separate Android test exercised the real client and local cache on the emulator.

## Xiaomi verification

User-authorised installation succeeded after the user enabled/accepted the phone's USB installation flow. Xiaomi model 2412DPC0AG: package org.jupiterevents, versionName 0.2.0, versionCode 2, installed 28 December 2026 at 13:25 local. Launched MainActivity, verified the running process, and inspected the actual Tonight screen screenshot. App opened with Greenwich explicitly labelled as an example; no real user location was inferred or transmitted. MarsEvents was not replaced. The phone is left with JupiterEvents open for the user's own verification.

## Not established by these checks

Independent precision contact timing, grazing-event completeness beyond the provider's selection, full-date apparent projection accuracy, atmospheric seeing prediction, current GRS longitudes, full native parity with the original website, complete accessibility/OEM/minimum-API matrix, or public/commercial redistribution rights. The original advanced website remains an online English service with separate settings. See REFERENCE-REVIEW.md and PRIVACY-SOURCES.md.

## 0.2.1 icon and splash correction

Replaced the unpadded portrait launcher bitmap with an adaptive icon and explicit round-icon manifest entry. A real, full-disk Hubble photograph sits inside 18% drawable insets. The system splash has its own padded drawable on black, including a red-tinted variant. The in-app splash fits the full photo and now remains for 5.8 seconds (four seconds longer than 0.2). The red-mode text button is now an accessible eye icon with enable/disable descriptions in English and Greek. A targeted Android rendering check verifies visible photo content and no bright pixels outside the circular safe area; the same test exercises the eye toggle and persisted preference.

The 0.2.1 targeted eye/icon test passed (17.605 seconds). The subsequent explicit black background/white text splash was built successfully and visually verified on the emulator, and installed successfully on Xiaomi at 13:33 local. Splash duration remains 5.8 seconds.

## 0.3 local tool verification

Initial offline-tool test passed (20.878 seconds), including event-family coverage, GRS setting persistence, local origin/network blocking, and real CSV, ICS, GIF and MP4 exports. ffprobe independently decoded the resulting GIF (760×596, 5 frames) and H.264 MP4 (1280×1004, 8 frames); these are deliberately accelerated short test clips. The subsequent combined charts/local-tool run passed two tests in 37.811 seconds, including EN/EL Conditions tonight and 23/25-hour DST windows. Final three-test run passed in 64.248 seconds: forecast/Conditions tonight charts (English and Greek, including DST), local original calculations and exports plus explicitly triggered fresh Open-Meteo forecast/cache, and the full-bleed circular launcher/eye toggle/separate safe splash. Build, core tests and lint completed successfully (18-second final build). See test-results/device-features-0.3.0.txt and build-0.3.0.txt. The local host serves its private snapshot at jupiterevents.local. Remote resources are blocked by default; the explicit forecast button temporarily permits only Open-Meteo HTTPS forecast GET requests.

The requested 0.3 launcher uses the full photo without inset padding, filling the round launcher mask. Its system splash remains separately padded. All splash text is explicitly white on black, including photo cards and credits.

Xiaomi update: versionName 0.3.0 / versionCode 4 installed successfully on 28 December 2026 at 13:43:26 local. MainActivity cold launch succeeded (758 ms); inspected the actual black/white splash screenshot. The app-private offline page was installed and its SHA-256 matches local-tool-provenance.json. No phone preferences were cleared, and no instrumentation fixtures were run on the phone. The subsequent phone lock prevented an additional local-tool UI check; local-tool functionality was verified on the emulator.

## 0.3.1 connectivity, toast messages, support and splash

Build/core checks/lint passed. Two targeted emulator tests passed in 34.203 seconds: real Wi-Fi/mobile disconnection and restoration, foreground offline/reconnection toasts, offline refresh preserving cached data, bilingual support button, and interception of the ACTION_VIEW intent to verify the exact https://www.paypal.com/paypalme/insbhrs/4EUR destination. No PayPal screen was submitted and no payment was made. Both emulator radios were re-enabled. Live weather refresh/cache passed in the same run using the example Athens site.

The original local-tool regression passed separately in 23.531 seconds after moving its alerts and forecast/export results onto the native toast channel. It exercised the local engine, real file exports and explicitly requested weather refresh.

A cold-launch recording exposed Android restoring the old saved splash-dismissed flag. The launch state was moved to a ViewModel: a fresh process starts a 5.8-second intro, while the deadline survives configuration changes. The splash photo fades/scales in, its title reveals, decorative orbit dots move and a thin progress line advances. The background and typography remain black/white; Android's disabled-animation setting is honoured.

The animation-enabled emulator recording confirmed changing orbit positions and progress, with the splash retained on repeated process cold starts. The emulator initially had animator duration scale set to zero, so the static reduced-motion variant was also observed. A subsequent optional offline cold-start capture could not complete because the host-GPU emulator process stopped (graphics-context errors in its log); this does not alter the earlier passing disconnect/reconnect test. The dedicated emulator was restarted for user verification.

Xiaomi: 0.3.1 / versionCode 5 installed successfully at 13:56:22 on 28 December 2026 (Europe/Athens). MainActivity cold launch succeeded (901 ms). Existing preferences and the private offline snapshot were preserved.

## 0.4.0 native offline dashboard, hourly forecasts and languages

Verified 28 December 2026:

- Required offline Gradle build, app lint, APK and instrumentation APK assembly: passed. Twelve core tests passed, including five independent JPL System III samples (maximum difference 0.062907°) and a synthetic dated-feature crossing test. Reference scope/uncertainty is documented in SCIENCE.md.
- Five focused emulator tests passed in 69.907 seconds: native first page offline without a website snapshot; French/Spanish selection and native controls; hourly null parsing/UTC; observing risk thresholds and jet unit conversion; live seven-day refresh/cache. The offline test disables Wi-Fi/data, verifies the bundled globe and native chart, moves the time slider, plays/pauses, confirms no full-tool button and no website file, then restores connectivity.
- One additional localization regression passed in 9.561 seconds: IANA time-zone IDs and URLs remain unmodified in French and Spanish dynamic labels.
- Updated saved Postman request passed lint and all four live assertions: HTTP success, 168 UTC hours, alignment of all twelve requested series, and units/percentage ranges. Test location is the public Athens example.
- Final debug APK installed successfully on the user's Xiaomi 2412DPC0AG (Android 17), preserving observing preferences and notes. Native rendering and hourly forecast display inspected on-device. French/Spanish were selected for captures; English restored afterward.
- Ten unaltered 1220×2712 screenshots captured with ADB directly from the Xiaomi. No emulator screenshots or generated images were substituted.

The initial emulator startup attempt ran before Android unlocked its app storage and did not execute tests. The verified rerun above started after boot completed. Abandoned read-only emulator overlays caused temporary /tmp exhaustion; only two identified inactive overlays belonging to this task were removed. The final build and tests completed after recovery.

Limits: the globe is a historical photographic illustration, not today's cloud map. Native cloud bands are site forecasts, not sampled rays toward Jupiter. GRS/Oval BA transits require user-supplied dated System II longitude/drift. Contact bars show official catalogue phases rather than complete transit durations. These limits remain visible in the app.

## 0.5.0 original bundled Tonight interface

The original saved HTML/scripts/data/textures are bundled unchanged (SHA-256 in REFERENCE-REVIEW.md). MainActivity now hosts the original page directly. Loading waits for a measured viewport after the splash, avoiding zero-sized canvas initialization. The app-owned adapter hides the duplicate planet/language/night-vision row at the user’s request; native Settings remains available.

Required core tests, debug APK/test APK assembly and Android lint passed. Xiaomi installation succeeded without clearing data. On the real Xiaomi, CDP disabled networking only inside the app WebView, reloaded the page with cache bypass, and verified a new document at the local origin, four nonzero canvases, time-slider/playback advancement, next-day selection, expanded view, hidden duplicate row and zero captured JavaScript errors. Networking was restored afterward. This is a real-device offline WebView check, not an airplane-mode test. Evidence: test-results/xiaomi-bundled-offline-0.5.0.txt.

The earlier shared emulator was unstable (System UI ANR/WebView evaluation timeouts); those runs are not counted as passes.

The requested header row is hidden in the installed build. Visible credits were checked on Xiaomi and read “Xavier Meex and Ioannis (Yannis) A. Bouhras”. The app Events button opens the original calendar; its Event list button displays the original table (41 current filtered rows on the checked device). Clicking its first row opened the original EC animation with populated close-up/configuration canvases and no captured JavaScript errors. The same source/state is shared between Tonight and Events; the official 2030 catalogue is now reached from Settings.

The full three-test emulator suite passed in 262.538 seconds after correcting activity-recreation handling in the harness and reducing software-emulator display load. It covered offline controls, tab/state and language changes, and original calendar/list navigation plus credits/catalogue access (test-results/bundled-home-before-focus-0.5.0.txt). The subsequent Events-only change hides all other page sections/header/footer from the Events scroll area and keeps only Calendar and Event list buttons; switching to Tonight restores the full page. Its focused regression is recorded separately.

Final Xiaomi isolation check: exactly Calendar and List of events remained visible; Tonight, Forecast, Settings, header and footer each had zero layout height in Events. Scrolling to y=0 showed Calendar. Returning to Tonight restored a 326-CSS-pixel globe canvas with no captured JavaScript errors.

The final Events-only emulator regression passed in 132.493 seconds, including the two-panel restriction, restoration of Tonight without JavaScript errors, visible credit text, and the 2026–2030 catalogue in Settings (test-results/events-only-0.5.0.txt). Final core tests, APK/test APK builds and lint passed.

## 0.5.1 first-page cleanup

Tonight hides the original Events and Settings sections and their navigation buttons. Calendar/list remain exclusive to Events. Original filters and feature longitudes are retained under the native Settings destination. The source HTML remains unchanged. Required core/build/lint checks passed. Xiaomi verification found both removed sections at zero height, both buttons hidden, a 326-CSS-pixel Tonight globe, visible calendar/list in Events, and visible original settings controls, with no captured JavaScript errors.

The focused 0.5.1 emulator regression passed in 99.665 seconds: Events calendar/list, first-page section/button removal, preserved original feature controls in Settings, and official catalogue access.

## 0.5.2 — credits relocation

Moved the first-page credits to native Settings, retaining both authors and all original source/image attributions. Forecast unchanged per final request. Core tests, debug assembly and Android lint passed. Emulator UI confirmed Settings credits and hidden first-page credits; WebView reported no JavaScript errors. Xiaomi update installed without clearing data.

## 0.5.3 — original forecast in Weather

Weather now hosts the original bundled forecast section in the shared local WebView. Tonight hides that section and its navigation button while retaining Conditions tonight and altitude overlays. Original HTML remains unchanged. Explicit-refresh network gating and original forecast cache are retained.

Additional 0.5.3 scope: first-page footer links and section accordion removed; first page stays expanded. Added a cache-backed forecast explorer with day selectors, temperature/dew-point, cloud layers, estimated telescope-height wind/gusts, jet-stream and humidity graphs plus hourly rows. Weather displays the Settings site. Explicit refresh remains required; deliberate offline blocking is no longer treated as evidence of unsupported model coverage. Refresh stays visible with an empty cache. Dashboard fixtures are emulator-only and never saved to the user phone. Live ECMWF availability is not established by these local checks.

Validation: core tests, debug assembly and lint passed; focused emulator navigation/dashboard test passed (140.812 s). Xiaomi confirmed Athens 37.9838, 23.7275 from Settings, five cached graphs, 16 available dates and no JavaScript errors. Final layout refinement moves Conditions tonight to the bottom and redraws weather canvases on tab changes.

Final Xiaomi check: tonPanel is the last child on Tonight; weather canvas backing width 1059 for 326 CSS pixels (device scale), and no JavaScript errors. Weather mode shows only sec-prochaines-nuits, with five dashboard SVGs. Final build and lint passed (19 s).

## 0.5.4 — stable first-page scrolling

Disabled the original mobile navigation hide transform and kept its reserved height stable. First-page playback controls now scroll in normal document flow. Reapplying an already-selected WebView section is idempotent, preventing page callbacks from restarting section navigation. Original HTML remains unchanged.

Core tests, debug build and lint passed (25 s). Xiaomi Conditions tonight observation: eight one-second samples held scrollY=982.769226 with identical panel position, navigation transform none, and zero JavaScript errors.

Dedicated emulator regression firstPageScrollStaysStable passed (56.375 s), covering downward scrolling, upward scrolling, stable navigation geometry and repeated native section callbacks.

## 0.6.0 — catalogue integration and forecast graphs

Integrated all 11,818 bundled official contact records into the original calendar/list and first-page timeline, preserving begin/end/maximum timestamps. Extended date controls through 2030, added year selectors and 100-row list pagination, and retained a weekly default view. Original detailed-geometry season remains distinct from catalogue coverage. Source HTML SHA-256 remains b3342ddf7bf1979dd3316a9fecdcb2a43f8773b63a4999430cded0b7020483ad.

Forecast explorer now uses high-DPI canvas plots, plots individual points, and explicitly labels missing model data. Settings/Atlas match the bundled page palette and system sans-serif typography, including line heights and control spacing. Core tests, debug build and lint passed. Initial offline emulator integration test passed in 143.476 s, covering calendar/timeline contacts and visible data pixels in five charts. A final run additionally checks all 2,236 records in 2030 and the final record on 31 December. Synthetic chart data is used only on the emulator, not the user phone.

Final offline integration run passed: 2 tests, 178.964 s. Checks include all 2,236 official 2030 contacts, the last December 31 calendar hit, exact timeline contacts, five canvas plots with data pixels, and original Settings controls updating native observing-site preferences. Emulator System UI froze during startup and was recovered before the successful results.

Xiaomi checks: original site/filter/feature controls are embedded directly in Settings; duplicate native location editing and the intermediate controls button are removed. Original localStorage site is authoritative and synchronized to native preferences. Settings scroll reaches language, support and credits. Saved forecast charts have actual plotted pixels, including jet stream and humidity. No fresh weather request or fixture was sent to the phone.

A phone screenshot identified a second issue: global mobile table CSS transformed hourly forecast rows into oversized cards with hidden headings. Hourly details now use a separately styled accessible grid, with visible column labels and horizontal scrolling. Canvas redraws on viewport entry and Weather tab activation. Atlas chips now allow sufficient height for the matching font.

## 0.6.1 — language integration

Removed the forced English fallback for Greek in the embedded WebView. An app-owned language adapter adds Greek to the original language registry, locale and satellite-name tables at serving time; the original HTML asset remains byte-identical. Added all 830 original dictionary keys, including localized (condensed) help, with matching numbered placeholders. Greek additions cover the catalogue/contact dialog, forecast explorer and refresh messages; newly added native Settings headings now have French and Spanish translations. Native Greek text uses the same supplemental dictionary. No network translation is used.

Core tests, APK build and lint passed. The dedicated offline emulator passed `allFourLanguagesReachLocalScreens` (175.069 s), switching through Greek, French, Spanish and English and checking local controls, satellite labels and the Weather dashboard. See `test-results/languages-0.6.1.txt`.

Tonight heading layout: removed layout space reserved by the hidden return-to-tonight button, displayed a localized compact date range beside the heading, and placed observing hours on a separate full-width row. Real Xiaomi screenshots verify the same row in English (`Jupiter tonight`, `Dec 28 – 29`) and Greek (`Ο Δίας απόψε`, `28–29 Δεκ`), with no leading dash or JavaScript errors.

Splash photo frames: matching rounded outer frames and inner image borders, equal card sizes, compact spacing and globe size. Verified all four cards and footer fit without scrolling on Xiaomi. Core tests, build and lint passed after the final layout change.
