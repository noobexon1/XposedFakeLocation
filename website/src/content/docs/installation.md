---
title: Installation
description: How to install XposedFakeLocation and enable it in LSPosed.
---

## 1. Install the APK

Download `XposedFakeLocation.apk` from the [latest release](https://github.com/noobexon1/XposedFakeLocation/releases/latest) and install it, **or** install it directly from the LSPosed Manager's built-in module repository.

## 2. Enable the module in LSPosed

1. Open **LSPosed Manager**.
2. Find **XposedFakeLocation** in the module list and toggle it **on**.
3. **Reboot** your device once.

:::note[Scope is managed automatically]
You do not need to touch the module scope in LSPosed. XposedFakeLocation manages its own scope based on the apps you select inside the app. Do not add or remove apps from the LSPosed scope manually.
:::

## 3. (Optional) Enable system-level hooks

System-level hooks extend spoofing into `system_server` and the telephony process (`com.android.phone`). This covers apps that bypass the standard location API.

1. Open XposedFakeLocation → **Settings**.
2. Enable **"Enable system-level hooks"**.
3. **Reboot** for the change to take effect.

To turn system-level hooks off, disable the toggle and reboot again.

## Updating

Install the new APK over the existing one. No reboot or LSPosed re-activation needed unless the release notes say otherwise.

## Uninstalling

1. Disable the module in LSPosed Manager.
2. Reboot.
3. Uninstall the APK.
