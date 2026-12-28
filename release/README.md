# JupiterEvents 0.6.0

Latest tested APK, version code 12, prepared 28 December 2026.

- `JupiterEvents-0.6.0-debug.apk`: installable debug-signed build, matching the latest Xiaomi installation; not a production-signed release. Android 8.0 (API 26) or newer.
- `SHA256SUMS.txt`: checksum for download verification.
- Ten fresh Xiaomi screenshots are in `../screenshot/`.

This build includes offline events through 2030, the original observing controls directly in Settings, the shared observing location, and corrected hourly Weather details. Astronomy and saved forecasts work offline; fresh weather requires explicit Refresh.

Validation: core tests, debug assembly and lint passed; two offline emulator integration tests passed. Original bundled tool and assets retain their existing private-use/provenance restrictions; see `../docs/local-tool-provenance.json`.
