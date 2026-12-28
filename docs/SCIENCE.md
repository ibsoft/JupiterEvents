# Methods and accuracy boundaries

## Planet / observer geometry

Astronomy Engine 2.1.19 `equator` calculates topocentric apparent equatorial coordinates of date with corrected aberration. `horizon` uses no refraction. Latitude/longitude are degrees, east positive; elevation is metres. Azimuth runs N=0, E=90. Moon projection is geocentric and must not be conflated with topocentric planet coordinates. UTC is approximated as UT1; upstream delta-T estimates TT. Input engineering interval is 2000–2050, with UI margins for interval searches.

Jupiter diameter = 2 atan(71492 km / distance), displayed in arcseconds. The conventional equatorial and polar radii 71492/66854 km match the historical JPL benchmark convention. NASA's 2026 Juno shape update is linked in the guide; this version does not claim that its conventional radius is the newest measured value.

## Galilean projection

`geoVector(Jupiter, time, None)` supplies the retarded planet-to-Earth direction and distance. Evaluate `jupiterMoons` at observation time minus Jupiter centre light time using 173.1446326846693 AU/day. All vectors are J2000 equatorial. Project the Jupiter pole into the sky plane for the north axis; east = north cross the Earth-to-Jupiter unit vector. Coordinates are in conventional Jupiter equatorial radii. Projected polar ratio is sqrt(sin² beta + (Rp/Re)² cos² beta). Negative line-of-sight depth is nearer Earth.

Limitations: orthographic geocentric view, common centre light-time correction rather than per-moon retarded times, no observer parallax in moon projection, no differential aberration, finite moon silhouettes, shadow cones or photometry. Symbols are enlarged, photographs are dated reference material, not current cloud positions. Vector benchmark success does not validate this entire rendering pipeline.

## Event definitions

A moon **centre** crosses the projected ellipsoid when x²+(y/b)²−1 changes sign. Scan at two-minute intervals, refine brackets with eight bisections. Negative depth classifies the crossing as transit geometry; positive depth as occultation geometry. This is not a finite-disk ingress/egress definition. Short/grazing events may be missed. Numerical refinement below one second is not physical timing accuracy. UI times are shown to minutes with experimental labels; ICS retains the numerical instant and limitations.

Twilight uses Sun centre at −6/−12/−18 degrees. Jupiter rise/set uses geometric centre at zero altitude, unlike apparent upper-limb solar sunrise/sunset. Horizon events from site-local noon-to-noon searches are clipped to the selected 48-hour UTC interval and deduplicated. Filters test only the event instant: Jupiter ≥25° and Sun ≤−6°. No weather/seeing inference is made. The altitude chart samples 30-minute intervals; its maximum is not exact meridian transit.

## Optics and privacy

Sampling = 206.264806 × pixel size in µm / effective focal length in mm. Magnification = effective focal length / eyepiece focal length. Exit pupil = aperture / magnification. These are geometrical estimates. Preferences and journal are local SharedPreferences in Android private app storage, not an independently encrypted database. Backup is disabled; exports are opt-in through Android's document picker. The app requests INTERNET for explicit weather refresh and the optional original website; no location/storage runtime permission. Native astronomy is offline. See PRIVACY-SOURCES.md for provider, cache and original-site data policies.


## Official catalogue (0.2)

The official SE-OP/LTE catalogue is a separate path from the experimental model. It preserves UTC begin/end/maximum timestamps and causing/affected body IDs from geocentric SE-OP/LTE–SAI results (INPOP19a/NOE-5-2021). Coverage and requests, including the leap-year tail, are recorded in catalogue-provenance.json. Records are sorted and deduplicated and restricted to Jupiter and the four Galilean moons. The tests verify parsing, coverage boundaries, body mapping and preserved source records; they do not establish the underlying prediction accuracy. Source terms and contact definitions are in PRIVACY-SOURCES.md.

Times remain UTC internally. Local labels use Java's IANA time-zone conversion and include offsets on official contacts. A local start-altitude filter is not a topocentric contact correction or a full-event visibility guarantee. Penumbral events are retained and explicitly labelled p; their subtle brightness variations may not be visually detectable. No weather or seeing assumptions are folded into event times.

## Central meridians

Geocentric west longitude is W − atan2(observer·(pole×node), observer·node), wrapped to [0,360), where node = z×pole. The Jupiter-to-observer direction and IAU pole are evaluated with the planet's light-time correction. J2000 rotation origins/rates: System I 67.10° + 877.900°/day; II 43.30° + 870.270°/day; III 284.95° + 870.536°/day. See https://atmos.nmsu.edu/jsdap/encyclopediawork.html and https://www2.mps.mpg.de/homes/fraenz/systems/systems3art.pdf. These are geometric central meridians, not the bisector of the illuminated disk.

Five JPL Horizons quantity-14 geocentric System III samples at six-hour intervals, 2026-12-28 through 29, agree within 0.063°. Raw reference output is retained in central-meridian-horizons.json. Astronomy Engine uses an estimated TT−UT conversion; TT approximates TDB, and future leap seconds are unknown. This narrow comparison is not a guarantee of 0.1° accuracy throughout 2000–2050. Display precision is 0.1°. System I/II use the conventional rotation offsets; their atmospheric features drift independently.

## Hourly observing weather

Explicit refresh retrieves seven UTC days from Open-Meteo Best Match. Each selected site-local day/night uses the correct zone offset, including DST. Jet speed at 250 hPa (300 hPa fallback) is converted from km/h to m/s. Temperature, dew point and humidity remain nullable; missing data never receives a favourable classification. Telescope-height wind/gust estimates are 0.60 and 0.75 times the 10 m model values, respectively: illustrative shelter-dependent estimates, not measured 2 m winds. Thresholds follow the observing guide shown in the UI and do not predict seeing.

Native cloud-layer values describe the observing site. They are not direction-of-Jupiter cloud ray samples. The automatic API model is Best Match; the app does not claim that every location uses AROME/ARPEGE.


## Native first-page animation

The globe is a local orthographic illustration projected from the bundled, unaltered Hubble 2019 photographic map, with conventional polar flattening and illustrative limb shading. It is an equatorial reference view, not a fully illuminated topocentric cloud prediction. It rotates with System III, but historical clouds do not forecast the present GRS/BA longitude; map gaps above ±80° remain black. Current satellite coordinates and central meridians are computed independently by the native astronomy core. Satellite symbols are enlarged and eclipse/shadow rendering is not implied by the moon diagram.

The altitude chart samples 97 points over local noon-to-noon (23/24/25 real hours across DST), with common time selection for plots and animation. Weather bands read only cached site hourly forecasts. Event bars are source catalogue ingress/egress/disappearance/reappearance phases, not invented full transit durations; mutual bars retain first-to-last-contact intervals. The first page needs no website or private source download.


Feature transits: users supply a System II west longitude, UTC reference epoch and linear drift in degrees/day (positive westward). Empty feature longitudes disable predictions; zero drift is an explicit assumption. The local solver scans at ten-minute intervals and brackets positive crossings of CM II minus feature longitude, excluding the ±180° wrap, then bisects. A synthetic functional test recovers a constructed crossing within 0.1 seconds; this is solver correctness, not a physical timing accuracy claim. Real uncertainty is controlled by the reference observation and evolving feature drift.

## Integrated catalogue calendar and timeline (0.6)

The preserved 11,818 SE-OP/LTE catalogue contact records now feed the original calendar/list and first-page timeline. Source begin, end and maximum milliseconds remain unchanged. Single-body records denote ingress/egress/disappearance/reappearance phases, not full transit durations. Mutual-event records retain source impact and flux-drop values. Original GRS/feature estimates and multiple-transit illustrations remain separately labelled; original single-event records are excluded from the displayed catalogue to avoid duplicates.

The original detailed geometry season is preserved independently of the extended calendar range. Existing LTAB ephemerides cover the extended dates for altitude and Sun visibility; existing future-night E5 calculations remain illustrative geometry. Catalogue detail dialogs show source UTC and local times. Their optional night animation is explicitly an orbital illustration, not validation of finite-disk contact geometry or photometry. No new mutual events are inferred outside the source catalogue.
