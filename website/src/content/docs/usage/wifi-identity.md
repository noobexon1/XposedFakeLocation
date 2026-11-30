---
title: Wi-Fi Identity
description: Override the Wi-Fi network information reported to target apps.
---

Override the Wi-Fi network information reported to target apps: SSID, BSSID, and signal strength (RSSI).

## Enabling Wi-Fi identity hooks

1. Open **Settings → Wi-Fi Identity**.
2. Enable **"Enable Wi-Fi identity hooks"**.
3. Set the SSID, BSSID, and RSSI you want to report.

Changes apply immediately — no reboot needed.

## What is covered

| API | Covered |
|---|---|
| `WifiManager.getConnectionInfo()` | ✅ SSID, BSSID, RSSI replaced |
| `WifiManager.getScanResults()` | ✅ Scan list cleared for target apps |
| `NetworkInfo` / connectivity APIs | ❌ Not covered |
| IP address | ❌ Not covered |

Wi-Fi identity hooks apply only to the apps in **Target Apps** and only while location spoofing is active.

## BSSID format

Enter the BSSID in `AA:BB:CC:DD:EE:FF` format (colon-separated hex pairs).

## RSSI

RSSI is in dBm. Typical values: `-50` (strong), `-70` (fair), `-90` (weak).
