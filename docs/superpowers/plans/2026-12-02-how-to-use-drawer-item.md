# "How to use" Drawer Item — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add a "How to use" drawer item in the Navigation section that opens `https://xposedfakelocation.app/intro/` in the system browser.

**Architecture:** Single `DrawerItem` using the existing `Intent.ACTION_VIEW` pattern already used for Telegram/Discord/GitHub. No new screens, no new dependencies.

**Tech Stack:** Kotlin, Jetpack Compose, `android.content.Intent`, `android.net.Uri`

## Global Constraints

- Placement: Navigation section, immediately after the Settings `DrawerItem` (line ~141 in `Drawer.kt`).
- URL: `https://xposedfakelocation.app/intro/` — exact, including trailing slash.
- No `isSelected` parameter on this item — it is an external link, not an in-app destination.
- Icon: `LineAwesomeIcons.BookSolid` — add import `compose.icons.lineawesomeicons.BookSolid`.
- String key: `drawer_how_to_use`. Values: en=`How to use`, de=`Verwendung`, zh=`使用指南`.
- Insert `drawer_how_to_use` after `drawer_app_info` in each strings.xml file.
- Run build with: `.\gradlew :app:assembleDebug`
- Use PowerShell (not bash). Use `;` not `&&` to chain commands.

---

## Task 1: "How to use" drawer item

**Files:**
- Modify: `app/src/main/java/com/noobexon/xposedfakelocation/manager/ui/map/Drawer.kt`
- Modify: `app/src/main/res/values/strings.xml`
- Modify: `app/src/main/res/values-de/strings.xml`
- Modify: `app/src/main/res/values-zh/strings.xml`

**Interfaces:**
- Produces: tappable drawer item that opens `https://xposedfakelocation.app/intro/` and closes the drawer

---

- [ ] **Step 1: Add `drawer_how_to_use` to `values/strings.xml`**

After line 52 (`<string name="drawer_app_info">App Info</string>`), insert:

```xml
<string name="drawer_how_to_use">How to use</string>
```

- [ ] **Step 2: Add `drawer_how_to_use` to `values-de/strings.xml`**

After line 51 (`<string name="drawer_app_info">App-Info</string>`), insert:

```xml
<string name="drawer_how_to_use">Verwendung</string>
```

- [ ] **Step 3: Add `drawer_how_to_use` to `values-zh/strings.xml`**

After line 48 (`<string name="drawer_app_info">应用信息</string>`), insert:

```xml
<string name="drawer_how_to_use">使用指南</string>
```

- [ ] **Step 4: Add `BookSolid` import to `Drawer.kt`**

In the existing LineAwesome imports block (around lines 44–49), add:

```kotlin
import compose.icons.lineawesomeicons.BookSolid
```

- [ ] **Step 5: Add the `DrawerItem` to `Drawer.kt`**

After the Settings `DrawerItem` block (which ends around line 148):

```kotlin
DrawerItem(
    icon = LineAwesomeIcons.MobileAltSolid,
    label = stringResource(R.string.screen_target_apps),
    onClick = { navigateTo(Screen.TargetApps.route) },
    isSelected = currentRoute == Screen.TargetApps.route
)

DrawerItem(
    icon = Icons.Default.Settings,
    label = stringResource(R.string.screen_settings),
    onClick = { navigateTo(Screen.Settings.route) },
    isSelected = currentRoute == Screen.Settings.route
)
```

Add immediately after the Settings block:

```kotlin
DrawerItem(
    icon = LineAwesomeIcons.BookSolid,
    label = stringResource(R.string.drawer_how_to_use),
    onClick = {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://xposedfakelocation.app/intro/"))
        context.startActivity(intent)
        onCloseDrawer()
    }
)
```

- [ ] **Step 6: Build**

```
.\gradlew :app:assembleDebug
```
Expected: BUILD SUCCESSFUL, 0 errors.

- [ ] **Step 7: Commit**

```
git add app/src/main/java/com/noobexon/xposedfakelocation/manager/ui/map/Drawer.kt
git add app/src/main/res/values/strings.xml
git add app/src/main/res/values-de/strings.xml
git add app/src/main/res/values-zh/strings.xml
git commit -m "feat: add How to use drawer item linking to documentation website"
```
