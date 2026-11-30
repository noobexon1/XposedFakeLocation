---
title: FAQ
description: Frequently asked questions about XposedFakeLocation.
---

## General

### How is this different from mock location in developer options?

Mock location sets `Location.isFromMockProvider() = true`, which apps can detect and block. XposedFakeLocation hooks into the Android location framework before that flag is applied, so apps cannot distinguish the spoofed coordinates from real GPS.

### Which Android versions are supported?

Android 10 (API 29) and above on a 64-bit or 32-bit ARM device.

### Which LSPosed version do I need?

A recent LSPosed build that supports the **libxposed API (Xposed API 101+)**. Download the latest from the official Telegram channel: [t.me/LSPosed](https://t.me/LSPosed). Legacy EdXposed and older LSPosed builds are not supported.

### Does this work with KernelSU or APatch?

Yes, as long as LSPosed is installed and functional on top of them.

## Scope & target apps

### Do I need to manage the LSPosed scope manually?

No. Add apps in XposedFakeLocation → Target Apps. The module scope updates automatically.

### What happens to apps not in Target Apps?

They keep their real GPS. Only Target Apps receive the fake location.

### My target app still sees the real location after I add it.

Force-stop the app once (use the relaunch button in Target Apps, or do it manually). This is only needed the first time you add an app.

## System-level hooks

### What do system-level hooks add?

They extend spoofing into `system_server` and `com.android.phone`, covering apps that query location through the system directly (bypassing the standard `LocationManager` API).

### Do system-level hooks require a reboot?

Yes — enabling or disabling them requires a reboot to take effect.

## Routes & joystick

### Can I use the joystick and a route at the same time?

No. They are mutually exclusive — if one is active, the other cannot be started until the first is stopped.

### My route segment shows a red ⚠ badge.

The road path for that segment failed to load from the routing server. Tap it to retry, or set that segment to Straight to skip road following for it.

## Headless / external control

### Can I start and stop spoofing from a script or another app?

Yes — enable **Settings → External Control → Allow external broadcast control** and use the broadcast intent API. See the [Headless Control](/usage/headless-control/) guide.
