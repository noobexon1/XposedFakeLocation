---
sidebar_position: 4
---

# Wi-Fi Identity

Override the Wi-Fi network information reported to target apps: SSID, BSSID, and signal strength (RSSI).

## Enabling Wi-Fi identity hooks

1. Open **Settings → Wi-Fi Identity**.
2. Enable **"Override Wi-Fi identity"**.
3. Set the SSID, BSSID, and RSSI you want to report.

Changes apply immediately — no reboot needed.

## What is covered

| API | Covered |
|---|---|
| `WifiManager.getConnectionInfo()` | ✅ SSID, BSSID, RSSI replaced |
| `WifiManager.getScanResults()` | ✅ Scan list cleared for target apps |
| `NetworkInfo` / connectivity APIs | ❌ Not covered |
| IP address | ❌ Not covered |

Wi-Fi identity hooks run inside `system_server`. They are active regardless of whether system-level hooks are enabled, as long as the module is scoped to `system`.

## BSSID format

Enter the BSSID in `AA:BB:CC:DD:EE:FF` format (colon-separated hex pairs).

## RSSI

RSSI is in dBm. Typical values: `-50` (strong), `-70` (fair), `-90` (weak).
