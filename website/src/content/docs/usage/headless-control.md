---
title: Headless Control
description: Control XposedFakeLocation via broadcast intents from adb shell or another app.
---

XposedFakeLocation can expose a `BroadcastReceiver` that lets any app — or `adb shell` — control spoofing without opening the UI.

## Enabling

The receiver is **off by default**. To turn it on:

> **Settings → External Control → "Allow external broadcast control"**

:::caution[Security note]
When enabled, **any app on the device** can send these broadcasts regardless of signing key or permissions. A malicious app could silently toggle spoofing or move the fake location. Keep this off unless you need it.
:::

## Actions

| Action | Extras | Effect |
|---|---|---|
| `com.noobexon.xposedfakelocation.action.START` | optional `latitude` (double), `longitude` (double) | Starts spoofing. If lat/lon are provided, updates the location first. |
| `com.noobexon.xposedfakelocation.action.STOP` | — | Stops spoofing. |
| `com.noobexon.xposedfakelocation.action.SET_LOCATION` | required `latitude` (double), `longitude` (double); optional `accuracy` (float); optional `start` (boolean) | Updates the fake location. If `start=true`, also starts spoofing. |

Latitude is clamped to `[-90, 90]`, longitude to `[-180, 180]`, accuracy must be finite and in `[0, 100000]` m.

## adb examples

```bash
# Start faking at the last-set location
adb shell am broadcast \
  -a com.noobexon.xposedfakelocation.action.START \
  -n com.noobexon.xposedfakelocation/.manager.control.ControlReceiver

# Start faking at specific coordinates
adb shell am broadcast \
  -a com.noobexon.xposedfakelocation.action.START \
  -n com.noobexon.xposedfakelocation/.manager.control.ControlReceiver \
  --ed latitude 37.7749 --ed longitude -122.4194

# Update location without starting
adb shell am broadcast \
  -a com.noobexon.xposedfakelocation.action.SET_LOCATION \
  -n com.noobexon.xposedfakelocation/.manager.control.ControlReceiver \
  --ed latitude 48.8566 --ed longitude 2.3522 --ef accuracy 5.0

# Update location and immediately start
adb shell am broadcast \
  -a com.noobexon.xposedfakelocation.action.SET_LOCATION \
  -n com.noobexon.xposedfakelocation/.manager.control.ControlReceiver \
  --ed latitude 48.8566 --ed longitude 2.3522 --ez start true

# Stop faking
adb shell am broadcast \
  -a com.noobexon.xposedfakelocation.action.STOP \
  -n com.noobexon.xposedfakelocation/.manager.control.ControlReceiver
```

## Kotlin caller snippet

```kotlin
import android.content.Context
import android.content.Intent

object FakeLocationControl {
    private const val PKG = "com.noobexon.xposedfakelocation"
    private const val RECEIVER = "$PKG.manager.control.ControlReceiver"

    fun start(context: Context, lat: Double? = null, lon: Double? = null) {
        val intent = Intent("$PKG.action.START").apply {
            setClassName(PKG, RECEIVER)
            if (lat != null && lon != null) {
                putExtra("latitude", lat)
                putExtra("longitude", lon)
            }
        }
        context.sendBroadcast(intent)
    }

    fun stop(context: Context) {
        context.sendBroadcast(Intent("$PKG.action.STOP").apply {
            setClassName(PKG, RECEIVER)
        })
    }

    fun setLocation(
        context: Context,
        lat: Double,
        lon: Double,
        accuracy: Float? = null,
        startFaking: Boolean = false,
    ) {
        val intent = Intent("$PKG.action.SET_LOCATION").apply {
            setClassName(PKG, RECEIVER)
            putExtra("latitude", lat)
            putExtra("longitude", lon)
            if (accuracy != null) putExtra("accuracy", accuracy)
            if (startFaking) putExtra("start", true)
        }
        context.sendBroadcast(intent)
    }
}
```

No `<uses-permission>` is needed in the caller app's manifest.
