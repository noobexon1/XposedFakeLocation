---
title: Joystick
description: Steer the fake location in real time with a floating overlay.
---

The joystick lets you steer the fake location in real time while a target app is in the foreground.

## Setup

1. Grant the **"Display over other apps"** permission when prompted (or in Settings → Apps → XposedFakeLocation → Display over other apps).
2. Open XposedFakeLocation and tap the **joystick button** on the map toolbar.
3. The floating joystick appears over your screen. Switch to your target app — the joystick stays on top.

## Controls

- Drag the stick to move. The fake location updates continuously while the stick is displaced.
- Release to stop moving.
- Tap the **×** button on the joystick overlay to dismiss it.

## Speed presets

Configure speed presets in **Settings → Joystick**:
- Walk
- Run
- Bike
- Drive
- Custom

Tap the speed label on the joystick overlay to cycle through presets.

:::note
The joystick and route playback are mutually exclusive. If one is active, the other cannot be started until the first is stopped.
:::
