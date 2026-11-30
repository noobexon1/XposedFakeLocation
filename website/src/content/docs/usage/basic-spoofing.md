---
title: Basic Spoofing
description: Per-app vs system-level spoofing modes and location settings.
---

## Per-app vs system-level

By default XposedFakeLocation hooks only the apps you add to **Target Apps**. System-wide spoofing (covering `system_server` and the phone process) is opt-in via **Settings → Enable system-level hooks**, followed by a reboot.

| Mode | What's covered | Reboot on change? |
|---|---|---|
| Per-app (default) | Only selected Target Apps | No |
| System-level | All of the above + `system_server`, `com.android.phone` | Yes |

## Location settings

Open **Settings → Location** to fine-tune what the fake location reports:

| Setting | Description |
|---|---|
| Altitude | Override the altitude in metres. |
| Vertical accuracy | Accuracy of the altitude override (metres). |
| Mean sea level (MSL) | Override the geoid height above the ellipsoid. |
| MSL accuracy | Accuracy of the MSL override (metres). |
| Horizontal accuracy | Override the horizontal accuracy radius (metres). |
| Speed | Override the reported speed (m/s). |
| Speed accuracy | Accuracy of the speed override (m/s). |
| GPS noise | Add a small random jitter to each update so the location isn't perfectly static. |
| Randomization radius | Randomise the fake position within this radius (metres) around the pinned point. |

## Reactive updates

Changes made in the XposedFakeLocation UI (location, settings, start/stop) reach target apps that are already running without a force-stop. The only exception is the first time an app is added — force-stop it once to prime the hook.
