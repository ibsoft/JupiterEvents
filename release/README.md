# JupiterEvents 0.6.1

Latest tested APK: version 0.6.1, code 13, prepared 28 December 2026.

- `JupiterEvents-0.6.1-debug.apk`: latest installable debug-signed build, matching the Xiaomi update; not production-signed. Android 8.0 (API 26) or newer.
- `JupiterEvents-0.6.0-debug.apk`: previous build.
- `JupiterEvents-0.6.1-release-unsigned.apk`: non-debuggable release build. Requires the owner’s release signing key before installation or distribution; this file is not an installable signed release.
- `SHA256SUMS.txt`: checksums for all APKs.
- `../screenshot/00-splash.png`: updated Xiaomi splash screenshot from this 0.6.1 build. The ten other functionality screenshots were captured with 0.6.0.

0.6.1 adds offline Greek translations to the embedded astronomy tool, event catalogue, weather charts and original Settings controls, and fills missing native Settings headings in French and Spanish. The selected language is shared by the native and embedded screens.

Includes offline events through 2030, original observing controls directly in Settings, the shared observing location and corrected hourly Weather details. Fresh weather requires explicit Refresh.

Original bundled tool and assets retain their existing private-use/provenance restrictions; see `../docs/local-tool-provenance.json`.

The latest build also aligns the Tonight heading and localized date, and adds equal rounded splash photo frames with compact spacing so the complete splash fits the Xiaomi screen without scrolling.
