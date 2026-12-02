---
title: Prerequisites
description: Everything you need before installing XposedFakeLocation.
---

Before installing `XposedFakeLocation`, you must make sure your device meets the following requirements:

## Rooted Android device

A rooted Android device is a device that has been modified to allow root privileges. In other words, it is a device that has been jailbroken.

`XposedFakeLocation` requires a rooted Android device in order to work. 

In this guide, we will **NOT** provide instruction on how to root your device for two main reasons:

1. There are many different Android devices out there and each has its own way to root it.
2. Rooting a device is a risky operation and we will not take any responsibility for any damage or data loss your device may suffer due to lack of knowledge or wrong steps.

However, there are many online guides on how to root your device. You can probably find a good one on [XDA-Developers](https://www.xda-developers.com/root-android-device/) or other websites. 

Rooting a device involves using a root solution to gain root access to your device. Every root solution also includes a manager app to manage the root scope and settings. It doesn't matter which root solution you choose as `XposedFakeLocation` supports all of them, but our recommendations are:

- [Magisk](https://github.com/topjohnwu/Magisk/releases/latest)
- [APatch](https://github.com/bmax121/APatch/releases/latest)
- [KernelSU](https://kernelsu.org)

## LSPosed

`LSPosed` is a framework for `Xposed` modules. These modules can change the behavior of the system and the apps on the device at runtime without the need to modify the code of the apps themselves. 

`XposedFakeLocation` is an example of an `LSPosed` module.

There are two flavors of `LSPosed`: `Riru` and `Zygisk`. In this guide, we will assume you are using `Zygisk`, and this is also our recommended flavor.

Installing `LSPosed` is usually done by the following steps:
1. Downloading the latest build from the official Telegram channel: [t.me/LSPosed](https://t.me/LSPosed). 
2. Installing the build in your root solution manager app.

:::danger[LSPosed version]
`XposedFakeLocation` uses the **modern libxposed API (Xposed API 101+)**. Older LSPosed builds, EdXposed, and legacy Xposed are not supported. You have to make sure you are using the latest version of `LSPosed` to use `XposedFakeLocation`.
:::

## Zygisk

`Zygisk` is a feature of `Magisk` that was later ported to other root solutions such as `APatch` and `KernelSU`. In simple terms, it allows the code in the `LSPosed` modules to be injected into the system process and other apps. This is required by `LSPosed` modules (including `XposedFakeLocation`) to change the behavior of the system and the apps at runtime.  

After installing `LSPosed`, you need to install `zygisk` in your root solution manager app. 

There are multiple flavors for `Zygisk`, and all of them are supported by `XposedFakeLocation`. However, we recommend using `Zygisk-next` as it is the latest and most stable flavor. Installing it is exactly the same as installing `LSPosed` in your root solution manager app.

You can get the latest release of `ZygiskNext` from the [GitHub releases page](https://github.com/Dr-TSNG/ZygiskNext/releases).


:::note[Ready to install?]
Once your device is rooted, has `LSPosed` installed, and has `Zygisk` installed, you can head to the [Installation](/installation) section to set up `XposedFakeLocation`.
:::
