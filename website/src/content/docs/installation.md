---
title: Installation
description: How to install XposedFakeLocation and enable it in LSPosed.
---

:::danger[LSPosed version]
Please make sure all of the prerequisites are met before installing `XposedFakeLocation` as seen in the [Prerequisites](/docs/prerequisites) section.
:::

# Installation

There are three ways to install `XposedFakeLocation`:

### LSPosed Manager (recommended):

1. Open the `LSPosed Manager App`.
2. Head to the `Repository` tab.
3. Search for `XposedFakeLocation`. 
4. Download and install the `XposedFakeLocation` APK file as you would any other app.
5. Inside of the `LSPosed Manager App`, find the `XposedFakeLocation` module and toggle it **on**.
6. Reboot your device.

### Manual installation:

1. Download `XposedFakeLocation.apk` from the [latest releases page](https://github.com/noobexon1/XposedFakeLocation/releases/latest).
2. Install the `XposedFakeLocation` APK file as you would any other app.
3. Inside of the `LSPosed Manager App`, find the `XposedFakeLocation` module and toggle it **on**.
4. Reboot your device.

### Building from source:

1. Clone the repository from [GitHub](https://github.com/noobexon1/XposedFakeLocation).
2. Open the project in Android Studio.
3. Build the `XposedFakeLocation` APK file.
4. Install the `XposedFakeLocation` APK file as you would any other app.
5. Inside of the `LSPosed Manager App`, find the `XposedFakeLocation` module and toggle it **on**.
6. Reboot your device.

:::caution[Scope is managed automatically]
You do not need to touch the target apps in `LSPosed`. `XposedFakeLocation` manages its own scope based on the apps you select inside the app. Do not add or remove apps from the `LSPosed` scope manually!
:::

# Uninstallation

1. Disable the module in `LSPosed Manager App`.
2. Uninstall the `XposedFakeLocation` app as you would any other app.
3. Reboot your device.
