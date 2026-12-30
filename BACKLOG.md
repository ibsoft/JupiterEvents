# JupiterEvents status after 0.4

Delivered native: offline planetary coordinates and altitude chart; site/time-zone/language/settings; real-photo launch and observing atlas; 2026–2030 official Galilean catalogue; moon geometry/playback; local weather with explicit refresh/cache/error handling; optics and private journal.

The first page now uses a native offline globe, shared playback clock, altitude/weather bands, contact timeline and moon diagram. French/Spanish join English/Greek. Hourly weather adds dew point, jet-stream and estimated telescope wind/gusts. Dated GRS/BA references support local transit markers. The full-event-tool button has been removed; the legacy activity is retained only in source. A source review and capability mapping are in docs/REFERENCE-REVIEW.md.

Remaining engineering gates:
- Independent sky-plane orientation, finite-disk contact and grazing-event validation beyond vector fixtures and catalogue integrity.
- Independent validation of the original local shadow/eclipsing geometry, mutual photometry, simultaneous-event timeline, feature drift and GRS/Oval BA predictions. Retained source implementation is not an independent scientific validation.
- More saved observing sites, optional geocoding/GPS, configurable horizon masks and thresholds.
- Journal edit/delete, attachments, versioned import/backup and report export.
- Notification/reminder workflow; comprehensive accessibility and device matrix; Greek terminology review by an observer.
- Public/commercial data licences, release signing and store/GitHub publication. None authorised or performed in this task.


## myPlayStore updates — 2026-12-30
Automatic daily update checks and a manual Settings action are integrated. See `docs/APP-UPDATES.md` for network/privacy behavior, notification permissions, API contract and rollout. Core features remain offline. Validation is recorded separately in `docs/UPDATER-VERIFICATION.md`.
