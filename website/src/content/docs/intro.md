---
title: Introduction
description: What XposedFakeLocation is, how it differs from mock location, and what it can do.
---

**XposedFakeLocation** is an Android app and Xposed module that spoofs your device's GPS for the apps you choose — without using the "mock location" toggle in developer options.

## How it differs from mock location

Standard mock location sets a flag (`Location.isFromMockProvider()`) that apps can detect and block. XposedFakeLocation intercepts the Android location framework before that flag is set, so the spoofed coordinates are indistinguishable from real GPS to any app.

## Compatibility

| Component | Requirement |
|---|---|
| Android | 10 (API 29) or newer |
| CPU | 64-bit or 32-bit ARM |
| Root | Magisk, KernelSU, or APatch |
| Xposed manager | LSPosed with libxposed API (Xposed API 101+) |

:::caution[LSPosed version]
This module uses the **modern libxposed API (Xposed API 101+)**. Older LSPosed builds, EdXposed, and legacy Xposed are not supported. Download the latest LSPosed from the official Telegram channel: **[t.me/LSPosed](https://t.me/LSPosed)**.
:::

## Key features

- **Per-app spoofing** — choose exactly which apps are affected
- **System-level hooks** — optional, covers `system_server` and the telephony stack
- **Routes** — play back a path along real roads at configurable speed
- **Joystick** — steer the fake location live as a floating overlay
- **Wi-Fi identity** — spoof SSID/BSSID/RSSI alongside GPS
- **GNSS/NMEA** — full fake satellite sky matching the spoofed position
- **Headless mode** — control via broadcast intents from another app or `adb shell`
- **Offline maps** — download map tiles for use without a connection

Ready to get started? Head to [Installation](/installation).
