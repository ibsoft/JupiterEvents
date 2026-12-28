# JupiterEvents contributor instructions

Use Kotlin / Jetpack Compose and keep offline astronomy separate from Android UI. Preserve `org.jupiterevents` as a separate application from MarsEvents. Read README.md, docs/SCIENCE.md and BACKLOG.md before extending scientific capability.

Do not invent current feature longitudes, weather, event datasets or precision claims. Independent vector tests do not establish contact timing accuracy. Preserve visible experimental labels until matched independent event validation is recorded. Keep fixture provenance, licences, frames and time scales with tests. Use original UI and assets; Planetary Events is functional inspiration, not a redistribution licence.

Run `./gradlew :core:test :app:assembleDebug :app:lintDebug` after changes. Run instrumentation only on a dedicated test emulator. Never clear a real user's data for tests. Do not publish, alter signing credentials or install updates on devices without the user's authorization.

No network-dependent core astronomy, analytics or secrets. Treat site and journal information as private. Preserve explicit file export consent. Add network integrations only with a documented privacy/data/source model and appropriate API testing.

For the owner-requested private 0.5 integration, preserve the bundled original Planetary Events HTML byte for byte; app-specific layout, navigation and credits changes belong in local-tool/adapter.js. Keep its provenance and private-use boundaries. Tonight and Events deliberately share the same local WebView/state; never replace the local asset with a live website load.
