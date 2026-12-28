# JupiterEvents 0.3 — private educational test edition

## Data and privacy

Offline astronomy, event data, equipment and notes are stored locally. Android backup is disabled. No location or storage runtime permission. No native analytics or accounts. Explicit exports use the Android document picker. User-written journal text is not translated.

Weather refresh sends the selected latitude, longitude and elevation, plus the network IP inherent in an HTTPS request, to `api.open-meteo.com`. It never sends the site name, equipment or journal. No automatic refresh. A single-location forecast is cached with retrieval timestamp; changing coordinates hides the old site's cache. Data older than six hours is labelled. Missing values show a dash; failed requests retain labelled cached data. A forecast is a model prediction, not measured seeing. Forecast dates refer to today, not the app's selected historical/future astronomy time.

Open-Meteo data: CC BY 4.0, https://open-meteo.com/en/terms . The free endpoint is for noncommercial use. A commercial app requires an appropriate provider agreement. Attribution appears in the Weather screen. Requests use Unix UTC timestamps, converted by the site's IANA zone; no fixed-offset DST arithmetic.

As of 0.5.0, the original Planetary Events HTML/scripts/textures are bundled in the private APK/source archive, at the user’s explicit request. No download is required. It runs at an intercepted local HTTPS origin without remote requests by default, visit counters or shared-observer location uploads. The user explicitly authorised sending the selected latitude and longitude to Open-Meteo when tapping Refresh forecasts; only HTTPS GET requests to its forecast endpoint are permitted for the following minute. Native site settings seed the first local launch and are applied again when the native site changes; otherwise original-tool site/feature settings persist locally. Fresh forecasts remain available in the native Weather tab and via the original tool’s explicit Refresh forecasts button. Original forecast data are cached in its localStorage. External HTTPS links open the browser only on a user gesture. A restricted JavaScript bridge accepts export bytes into a temporary cache file, capped at 100 MB, then opens Android's document picker; no arbitrary paths or network access are exposed. Printing uses Android Print/PDF. The original source attribution, methods, data periods and limitations are retained.

## Official event catalogue

Source: https://ssp.imcce.fr/forms/satellites-events
Documentation: https://ssp.imcce.fr/forms/satellites-events/doc
Terms: https://ssp.imcce.fr/forms/legal-notice

The predictions of natural satellite phenomena were carried out by the Space Service (SE-OP) of Laboratoire Temps Espace at Paris Observatory through its Solar System portal (https://ssp.imcce.fr).

Downloaded 28 December 2026 using the service's own public request endpoint. Model: SE-OP/LTE–SAI, INPOP19a and NOE-5-2021 for Jupiter. Geocentre, Gregorian calendar, UTC. Kept only bodies 501–504 and 599. The service supplies other satellites too; those are outside this Galilean catalogue. 11,818 phase/event records, including 282 mutual records, beginning in [2026-01-01, 2031-01-01). Explicit extra request covers 31 December of leap year 2028. See catalogue-provenance.json for source requests and original hashes.

SE-OP/LTE terms permit private, teaching and noncommercial research reproduction; other uses require a licence. This APK and its bundled catalogue are delivered for the user's private educational verification, not authorised for public/commercial redistribution. Do not publish the data to a new GitHub repository or store listing without resolving those rights. Scientific timing is source-provided, not independently established by this app's parser tests.

For planet–moon events, duration is the contact phase (ingress, egress, disappearance or reappearance), not an entire transit/eclipse. For mutual phenomena it is first-to-last contact. A maximum timestamp is retained. The official service's event selection omits phenomena hidden behind Jupiter; catalogue completeness means preservation of returned Galilean records, not all geometrically possible overlaps. Local filtering uses Jupiter >=25° and Sun <=-6° at the first contact only. No local topocentric contact correction is applied. Long/grazing events and the source's disk/photometry assumptions need specialist care for timing campaigns.

## Real photographs

No generated Jupiter imagery or artificial atmospheric textures are used in native screens. Moon position symbols are explicitly diagrams, not photographs. Atlas overlays identify approximate visual regions and are not calibrated latitude measurements.

- JunoCam PIA21775, 11 July 2017 02:10 UTC (10 July PDT), natural-colour processing: NASA/JPL-Caltech/SwRI/MSSS/Björn Jónsson. https://science.nasa.gov/photojournal/jupiters-great-red-spot-in-true-color/
- Cassini PIA04866, 29 December 2000, true-colour mosaic: NASA/JPL/Space Science Institute. https://science.nasa.gov/photojournal/cassini-jupiter-portrait/
- JunoCam PIA21031, 27 August 2016, north polar region, contrast-enhanced visible-light observations: NASA/JPL-Caltech/SwRI/MSSS. https://science.nasa.gov/photojournal/close-up-views-of-jupiters-north-pole/
- JunoCam PIA21032, 27 August 2016, south polar view: NASA/JPL-Caltech/SwRI/MSSS. https://science.nasa.gov/photojournal/jupiter-down-under/

Photojournal JPEGs are bundled unaltered. Android scales them to fit; red mode applies a display-only red modulation. Version 0.2.1 uses the full-disk Hubble visible-light photograph of 27 June 2019 for the launcher and main splash. Credit: NASA, ESA, A. Simon (GSFC), M.H. Wong (UC Berkeley). Source: https://science.nasa.gov/asset/hubble/jupiter-2019/ . In 0.3 the launcher photo fills the adaptive mask without padding, as requested; a separate inset splash drawable preserves its full disk. NASA/JPL image use guidance: https://www.jpl.nasa.gov/jpl-image-use-policy/ . No endorsement is implied. Credits and capture dates appear in the app.

The original bilingual observing text draws on standard Jovian nomenclature, BAA observing guidance and NASA mission descriptions; it is not copied from the original website. Photo detail substantially exceeds amateur visual resolution. Polar face-on views and aurorae are not promised at an amateur eyepiece. Atmospheric belts are variable; numbered high-latitude jet domains are not necessarily separate visible stripes.

## Connectivity and optional support (0.3.1)

ACCESS_NETWORK_STATE reads Android's validated internet capability locally. Foreground listeners are unregistered when each activity stops; they do not track location or send probes. Offline and reconnection notices, save/export results and forecast actions use native Toast notifications. Persistent scientific explanations, data dates and empty-state labels remain readable on screen.

The optional Settings support button launches the user-provided PayPal.Me address with /4EUR. No PayPal SDK, payment credentials, background payment request or automatic payment is added. The user reviews and confirms any payment in PayPal. Amount/currency URL syntax follows https://www.paypal.com/be/cshelp/article/what-is-paypalme-help432 . The recipient address was supplied by the user; no payment was made during testing.

The splash animation transforms the existing real photograph only for its entrance. Its orbit dots are decorative branding, not a physical moon ephemeris. System-disabled animations are respected; the splash stays black with white type.


### 0.4 hourly forecasts and native first page

Native explicit refresh adds dew point, 10 m gusts, and 250/300 hPa wind speeds to the existing Open-Meteo request; coordinates/elevation and refresh-only consent remain unchanged. Day/hour selection reads the local cache. The first-page Kotlin/Compose dashboard uses bundled photos, bundled official events and the offline astronomy engine. It does not instantiate a WebView, load HTML/JavaScript, request a website or require a downloaded snapshot. The full-event-tool button has been removed. Previously saved private snapshots are not deleted from the user's device.

Bundled globe map: NASA/ESA/A. Simon (GSFC)/M. H. Wong (UC Berkeley), Hubble OPAL, 27 June 2019, released 8 August 2019. Source: https://science.nasa.gov/asset/hubble/jupiter-global-map-2019/ . Unaltered 1000×500 PNG from NASA's download link, SHA-256 3c1dc9ffb6b5372188c5ca7d3b9af5184131ef5bf4bb3cd0fdd783a335a847f4. The application projects that historical texture at runtime. Polar gaps are retained; cloud features are not represented as current observations.

### 0.5 original bundled first page

The 0.4 native first-page rendering described above is superseded by the original bundled interface in a locally hosted WebView. The source is not fetched at runtime. Astronomy/graphs/animation use its inline scripts/data/textures; the original refresh button explicitly enables Open-Meteo access. Automatic requests remain blocked before this action. WebView has no file/content access or geolocation permission. Cached forecast data can be viewed offline; new forecasts cannot be generated offline. Online search, observer sharing and other remote services are unavailable offline.
