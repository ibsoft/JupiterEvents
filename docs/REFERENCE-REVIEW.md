# Planetary Events local integration — 28 December 2026

Source: https://planetary-events.github.io/?planet=jupiter&lang=en
Repository: https://github.com/planetary-events/planetary-events.github.io

Version 0.5 bundles the exact saved original HTML as `app/src/main/assets/local-tool/index.html`, including inline JavaScript, numerical tables, gazetteer and textures. It is the first page, hosted locally at the reserved `jupiterevents.local` origin. No initial download or previous private snapshot is required. The bundled original source/model code are unchanged; the host injects its CSP and app-owned adapter. At the user’s request, an adapter style hides the duplicate top row containing the Jupiter/Mars switch, language selector and Night vision button. Native Settings remains available for language/red mode. Authors' attribution and scientific explanations remain inside the page.

Bundled reference SHA-256: `b3342ddf7bf1979dd3316a9fecdcb2a43f8773b63a4999430cded0b7020483ad`.

## Feature mapping

| Capability | Local delivery |
|---|---|
| Mutual events, eclipses, transits and shadows | Bundled official 2026–2030 contacts in the original calendar/list and first-page timeline; original detailed geometry season retained separately |
| Tonight, site visibility, altitude charts, filters and calendar | Original local calculations and interface plus native Tonight/Events |
| GRS/Oval BA drift, longitude systems, custom atmospheric features | Original locally executed controls and predictions |
| Multiple simultaneous transits, textured globe, event detail, photometry and animation | Original locally executed renderer and models |
| CSV, ICS, GIF and video exports | Original encoders plus local Android document picker; video codec depends on device WebView |
| Printable view/PDF | Android print framework, via the original print control |
| Site selection and gazetteer | Local embedded city database and manual coordinates; native settings seed first launch |
| Night mode and persistent settings | Original localStorage and native eye toggle |
| English/Greek | Native screens support EN/EL/FR/ES; original page has EN/FR/ES but no Greek |
| Weather | Native online refresh and cached charts, plus original forecast refresh explicitly enabled for one minute on tap; both retain cached data locally |
| Stellarium and references | External links, explicitly opened in the browser; external services are not represented as offline |
| Shared observer map, visitor counts, online city search | These remote-service features cannot operate offline; local host blocks them, including telemetry |

## Boundaries

“All local” applies to the bundled astronomical calculations, built-in data, rendering and exports. It does not extend an original table's date range or produce new meteorological forecasts without an internet connection. Original season event data were generated 30 November 2026 and differ from the native SE-OP/LTE catalogue. Do not equate the two lists or claim the original photometric model has been validated through 2030. Full original Greek translation is not supplied.

The local copy is for personal use on the requested devices. Public redistribution rights for the original site are not established. The private APK/source now includes the original page at the user’s explicit request, as well as the host/adapter, native implementation and separately attributed assets/catalogue. It has not been published. App-private data should be backed up separately if the user later removes the app; ordinary APK updates preserve it.

The app Events tab reuses the same WebView/state: Calendar (the default) and Event list expose only those two original panels. Other sections/header/footer are hidden in Events, and restored on Tonight. Hidden Tonight canvases are guarded from zero-width redraws. The 2026–2030 catalogue remains reachable from a dedicated Settings button. The app adapter adds Ioannis (Yannis) A. Bouhras alongside Xavier Meex in visible footer credits, without changing original source metadata.

In 0.5.1, Tonight hides the original phenomena/settings sections and their navigation buttons. Calendar/list remain in Events. Original filters and feature-longitude controls move into the original settings section, exposed via the native Settings destination; these remain local and use the same persistent state.

0.6 integration: the app-owned catalogue adapter extends the served calendar metadata without changing the original HTML asset. It keeps original geometry-season limits separate and uses the existing longer LTAB/E5 illustration path outside that season. It does not derive new mutual events or silently treat source contact phases as full transits.
