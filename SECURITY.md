# Security Policy

## Reporting a Vulnerability
If you discover a security or privacy issue in **Aurora TV**, please open a private security advisory via GitHub Security Advisories rather than posting exploit details publicly.

## Security & Privacy Principles
- **No root or system modifications:** Aurora TV installs as a standard user APK and never modifies system partitions or disables OEM launchers.
- **No accounts, analytics, or paid APIs:** All settings stay locally on the TV in Jetpack DataStore.
- **Minimal permissions:**
  - `ACCESS_NETWORK_STATE` / `ACCESS_WIFI_STATE` — displays real network telemetry inside the Wi-Fi panel and status bar.
  - `READ_EPG_DATA` — optional read access for Android TV Watch Next (`SecurityException` handled gracefully when restricted by OEM firmware).
  - Targeted `<queries>` manifest declarations for Android 11+ package visibility instead of broad `QUERY_ALL_PACKAGES`.
- **Safe recovery:** Stock/original launchers always remain installed and recoverable via Android's Home chooser or `scripts/restore-launcher.sh`.
