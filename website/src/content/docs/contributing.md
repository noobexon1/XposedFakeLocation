---
title: Contributing
description: How to contribute to XposedFakeLocation.
---

Thanks for your interest in contributing to XposedFakeLocation!

For the full contributing guide — project structure, development setup, coding guidelines, and the pull request process — see [`CONTRIBUTING.md`](https://github.com/noobexon1/XposedFakeLocation/blob/master/CONTRIBUTING.md) in the repository root.

## Quick links

- [Open issues](https://github.com/noobexon1/XposedFakeLocation/issues)
- [Pull requests](https://github.com/noobexon1/XposedFakeLocation/pulls)
- [Releases](https://github.com/noobexon1/XposedFakeLocation/releases)

## Building from source

```bash
git clone https://github.com/noobexon1/XposedFakeLocation.git
cd XposedFakeLocation
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Open the project in Android Studio for a full IDE experience with Gradle sync and device deployment.
