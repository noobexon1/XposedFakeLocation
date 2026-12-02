# Work Profile Apps Filter — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add a "Work apps" filter toggle to the Target Apps screen that surfaces apps installed in the Android work profile, displayed as separate rows with a "(Work)" label suffix.

**Architecture:** Approach B (shared scope) — work profile apps are fetched via `LauncherApps` (no special permissions), stored in the same `filteredApps` list with `isWorkProfile=true`/`userId` fields, and filtered by a new `showWorkApps` toggle. The scope key stays a plain `packageName`; selecting either the personal or work row writes the same package to scope (covers both).

**Tech Stack:** Kotlin, Jetpack Compose, `android.content.pm.LauncherApps`, `android.os.UserManager`, `android.os.UserHandle`

## Global Constraints

- Min SDK: API 29. `UserHandle.of(Int)` is available from API 24 — no version guard needed.
- `LauncherApps` requires no `AndroidManifest.xml` permission.
- No hook-side changes (`PreferencesUtil`, `ModuleEntry`, etc.) — out of scope.
- Scope key format stays as plain `packageName` strings — backward-compatible.
- New `TargetAppItem` fields must have defaults so all existing construction sites compile without changes.
- Label suffix for work profile apps: `"$label (Work)"` — append in `fetchInstalledApps()`, not in the UI.
- New string key: `target_apps_filter_work`. Must be added to all three locale files: `values/`, `values-de/`, `values-zh/`.
- Run tests with: `./gradlew :app:test --tests "com.noobexon.xposedfakelocation.manager.ui.targetapps.*"`

---

## Task 1: Data model + ViewModel

**Files:**
- Modify: `app/src/main/java/com/noobexon/xposedfakelocation/manager/ui/targetapps/TargetAppsViewModel.kt`
- Create: `app/src/test/java/com/noobexon/xposedfakelocation/manager/ui/targetapps/TargetAppsViewModelTest.kt`

**Interfaces:**
- Produces:
  - `TargetAppItem.isWorkProfile: Boolean = false`
  - `TargetAppItem.userId: Int = 0`
  - `TargetAppsUiState.showWorkApps: Boolean = false`
  - `fun TargetAppsViewModel.setShowWorkApps(show: Boolean)`
  - `fetchInstalledApps()` returns `List<TargetAppItem>` including work profile entries

---

- [ ] **Step 1: Write failing tests for `recompute()` with work profile apps**

Create `app/src/test/java/com/noobexon/xposedfakelocation/manager/ui/targetapps/TargetAppsViewModelTest.kt`:

```kotlin
package com.noobexon.xposedfakelocation.manager.ui.targetapps

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TargetAppsViewModelTest {

    private val personalChrome = TargetAppItem(
        label = "Chrome",
        packageName = "com.android.chrome",
        isSystemApp = true,
        isWorkProfile = false,
        userId = 0
    )

    private val workChrome = TargetAppItem(
        label = "Chrome (Work)",
        packageName = "com.android.chrome",
        isSystemApp = false,
        isWorkProfile = true,
        userId = 10
    )

    private val personalApp = TargetAppItem(
        label = "Maps",
        packageName = "com.google.android.maps",
        isSystemApp = false,
        isWorkProfile = false,
        userId = 0
    )

    private val allApps = listOf(personalChrome, workChrome, personalApp)

    @Test
    fun `work apps hidden when showWorkApps is false`() {
        val state = TargetAppsUiState(
            apps = allApps,
            showWorkApps = false,
            showUserApps = true,
            showSystemApps = true
        ).recompute()

        assertTrue(state.filteredApps.none { it.isWorkProfile })
    }

    @Test
    fun `work apps shown when showWorkApps is true`() {
        val state = TargetAppsUiState(
            apps = allApps,
            showWorkApps = true,
            showUserApps = true,
            showSystemApps = true
        ).recompute()

        assertTrue(state.filteredApps.any { it.isWorkProfile })
    }

    @Test
    fun `personal system app hidden when showSystemApps is false, work app unaffected by that flag`() {
        val state = TargetAppsUiState(
            apps = allApps,
            showWorkApps = true,
            showUserApps = true,
            showSystemApps = false
        ).recompute()

        assertTrue(state.filteredApps.none { it.packageName == "com.android.chrome" && !it.isWorkProfile })
        assertTrue(state.filteredApps.any { it.isWorkProfile })
    }

    @Test
    fun `search query filters work apps by label`() {
        val state = TargetAppsUiState(
            apps = allApps,
            showWorkApps = true,
            showUserApps = true,
            showSystemApps = true,
            searchQuery = "Work"
        ).recompute()

        assertEquals(1, state.filteredApps.size)
        assertTrue(state.filteredApps.first().isWorkProfile)
    }

    @Test
    fun `both personal and work rows checked when package in selectedPackages`() {
        val state = TargetAppsUiState(
            apps = allApps,
            showWorkApps = true,
            showUserApps = true,
            showSystemApps = true,
            selectedPackages = setOf("com.android.chrome")
        ).recompute()

        val chromeRows = state.filteredApps.filter { it.packageName == "com.android.chrome" }
        assertTrue(chromeRows.all { it.isSelected })
    }
}
```

- [ ] **Step 2: Run tests — expect compilation failure (fields don't exist yet)**

```
./gradlew :app:test --tests "com.noobexon.xposedfakelocation.manager.ui.targetapps.TargetAppsViewModelTest"
```
Expected: BUILD FAILED — `isWorkProfile` / `userId` unresolved.

- [ ] **Step 3: Add `isWorkProfile` and `userId` fields to `TargetAppItem`**

In `TargetAppsViewModel.kt`, update `TargetAppItem`:

```kotlin
@Immutable
data class TargetAppItem(
    val label: String,
    val packageName: String,
    val isSystemApp: Boolean = false,
    val isWorkProfile: Boolean = false,
    val userId: Int = 0,
    val isSelected: Boolean = false,
    val isPending: Boolean = false,
    val isRelaunching: Boolean = false
)
```

- [ ] **Step 4: Add `showWorkApps` field to `TargetAppsUiState`**

```kotlin
@Immutable
data class TargetAppsUiState(
    val apps: List<TargetAppItem> = emptyList(),
    val selectedPackages: Set<String> = emptySet(),
    val pendingPackages: Set<String> = emptySet(),
    val relaunchingPackages: Set<String> = emptySet(),
    val filteredApps: List<TargetAppItem> = emptyList(),
    val searchQuery: String = "",
    val showUserApps: Boolean = true,
    val showSystemApps: Boolean = true,
    val showWorkApps: Boolean = false,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isModuleActive: Boolean = true
)
```

- [ ] **Step 5: Update `recompute()` to handle work profile filtering**

Replace the existing `recompute()` body:

```kotlin
private fun TargetAppsUiState.recompute(): TargetAppsUiState {
    val query = searchQuery.trim()
    val typeFiltered = apps.filter {
        when {
            it.isWorkProfile -> showWorkApps
            it.isSystemApp   -> showSystemApps
            else             -> showUserApps
        }
    }
    val source = if (query.isEmpty()) typeFiltered else typeFiltered.filter {
        it.label.contains(query, ignoreCase = true) ||
            it.packageName.contains(query, ignoreCase = true)
    }
    return copy(
        filteredApps = source.map { app ->
            app.copy(
                isSelected = selectedPackages.contains(app.packageName),
                isPending = pendingPackages.contains(app.packageName),
                isRelaunching = relaunchingPackages.contains(app.packageName)
            )
        }
    )
}
```

- [ ] **Step 6: Add `setShowWorkApps()` to `TargetAppsViewModel`**

Add after the existing `setShowSystemApps()`:

```kotlin
/** Sets whether work profile apps appear in [TargetAppsUiState.filteredApps]. */
fun setShowWorkApps(show: Boolean) {
    _uiState.update { it.copy(showWorkApps = show).recompute() }
}
```

- [ ] **Step 7: Extend `fetchInstalledApps()` to include work profile apps**

Add these two imports at the top of `TargetAppsViewModel.kt`:
```kotlin
import android.content.pm.LauncherApps
import android.os.UserHandle
import android.os.UserManager
```

Replace the existing `fetchInstalledApps()`:

```kotlin
private suspend fun fetchInstalledApps(): List<TargetAppItem> = withContext(Dispatchers.IO) {
    val personalApps = fetchPersonalApps()
    val workApps = fetchWorkProfileApps()
    (personalApps + workApps)
        .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.label })
}

private fun fetchPersonalApps(): List<TargetAppItem> {
    val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    return packageManager.queryIntentActivities(launcherIntent, PackageManager.MATCH_ALL)
        .asSequence()
        .map { it.activityInfo.applicationInfo }
        .filter { it.packageName != MANAGER_APP_PACKAGE_NAME }
        .distinctBy { it.packageName }
        .map {
            TargetAppItem(
                label = it.loadLabel(packageManager).toString(),
                packageName = it.packageName,
                isSystemApp = (it.flags and ApplicationInfo.FLAG_SYSTEM) != 0,
                isWorkProfile = false,
                userId = 0
            )
        }
        .toList()
}

private fun fetchWorkProfileApps(): List<TargetAppItem> {
    val app = getApplication<Application>()
    val userManager = app.getSystemService(UserManager::class.java) ?: return emptyList()
    val launcherApps = app.getSystemService(LauncherApps::class.java) ?: return emptyList()
    val primaryHandle = UserHandle.of(0)

    return userManager.userProfiles
        .filter { it != primaryHandle }
        .flatMap { workHandle ->
            runCatching {
                launcherApps.getActivityList(null, workHandle)
                    .filter { it.applicationInfo.packageName != MANAGER_APP_PACKAGE_NAME }
                    .distinctBy { it.applicationInfo.packageName }
                    .map {
                        TargetAppItem(
                            label = "${it.label} (Work)",
                            packageName = it.applicationInfo.packageName,
                            isSystemApp = false,
                            isWorkProfile = true,
                            userId = workHandle.identifier
                        )
                    }
            }.getOrDefault(emptyList())
        }
}
```

- [ ] **Step 8: Run tests — expect pass**

```
./gradlew :app:test --tests "com.noobexon.xposedfakelocation.manager.ui.targetapps.TargetAppsViewModelTest"
```
Expected: BUILD SUCCESSFUL, all 5 tests PASSED.

- [ ] **Step 9: Compile-check the whole module**

```
./gradlew :app:compileDebugKotlin
```
Expected: BUILD SUCCESSFUL, 0 errors.

- [ ] **Step 10: Commit**

```
git add app/src/main/java/com/noobexon/xposedfakelocation/manager/ui/targetapps/TargetAppsViewModel.kt
git add app/src/test/java/com/noobexon/xposedfakelocation/manager/ui/targetapps/TargetAppsViewModelTest.kt
git commit -m "feat: add work profile app fetching and filter to TargetAppsViewModel"
```

---

## Task 2: Screen changes

**Files:**
- Modify: `app/src/main/java/com/noobexon/xposedfakelocation/manager/ui/targetapps/TargetAppsScreen.kt`

**Interfaces:**
- Consumes (from Task 1):
  - `TargetAppsUiState.showWorkApps: Boolean`
  - `TargetAppItem.userId: Int`
  - `TargetAppItem.isWorkProfile: Boolean`
  - `fun TargetAppsViewModel.setShowWorkApps(show: Boolean)`
- Produces: fully wired UI with Work apps filter item

---

- [ ] **Step 1: Wire `setShowWorkApps` in `TargetAppsScreen`**

In `TargetAppsScreen`, add `onSetShowWorkApps` to the `TargetAppsContent` call:

```kotlin
TargetAppsContent(
    uiState = uiState,
    snackbarHostState = snackbarHostState,
    onNavigateUp = { navController.navigateUp() },
    onSearchQueryChange = viewModel::updateSearchQuery,
    onToggle = viewModel::toggleApp,
    onRelaunch = viewModel::relaunchApp,
    onRefresh = viewModel::refresh,
    onSetShowUserApps = viewModel::setShowUserApps,
    onSetShowSystemApps = viewModel::setShowSystemApps,
    onSetShowWorkApps = viewModel::setShowWorkApps,
)
```

- [ ] **Step 2: Add `onSetShowWorkApps` parameter to `TargetAppsContent`**

Update the `TargetAppsContent` signature — add after `onSetShowSystemApps`:

```kotlin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TargetAppsContent(
    uiState: TargetAppsUiState,
    snackbarHostState: SnackbarHostState,
    onNavigateUp: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggle: (String) -> Unit,
    onRelaunch: (String) -> Unit,
    onRefresh: () -> Unit,
    onSetShowUserApps: (Boolean) -> Unit,
    onSetShowSystemApps: (Boolean) -> Unit,
    onSetShowWorkApps: (Boolean) -> Unit,
)
```

- [ ] **Step 3: Add "Work apps" filter item to the dropdown**

In the `DropdownMenu` block, add a third item after the existing System apps item:

```kotlin
DropdownMenuItem(
    text = { Text(stringResource(R.string.target_apps_filter_work)) },
    onClick = { onSetShowWorkApps(!uiState.showWorkApps) },
    leadingIcon = {
        Checkbox(
            checked = uiState.showWorkApps,
            onCheckedChange = null
        )
    }
)
```

- [ ] **Step 4: Update the empty-state filter condition**

Find this condition (around line 364):
```kotlin
uiState.filteredApps.isEmpty() && (!uiState.showUserApps || !uiState.showSystemApps) -> {
```

Replace with:
```kotlin
uiState.filteredApps.isEmpty() && (!uiState.showUserApps || !uiState.showSystemApps || uiState.showWorkApps) -> {
```

- [ ] **Step 5: Update `LazyColumn` item key to avoid duplicate-key crash**

Find this line (around line 384):
```kotlin
items(uiState.filteredApps, key = { it.packageName }) { app ->
```

Replace with:
```kotlin
items(uiState.filteredApps, key = { "${it.packageName}@${it.userId}" }) { app ->
```

- [ ] **Step 6: Update `AppIcon` to load icons for work profile apps**

Add these two imports at the top of `TargetAppsScreen.kt`:
```kotlin
import android.content.pm.LauncherApps
import android.os.UserHandle
```

Update the `AppIcon` composable signature and icon-loading logic:

```kotlin
@Composable
private fun AppIcon(
    packageName: String,
    label: String,
    userId: Int = 0,
) {
    val context = LocalContext.current
    val iconBitmap by produceState<Bitmap?>(initialValue = null, packageName, userId) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                if (userId == 0) {
                    context.packageManager.getApplicationIcon(packageName).toBitmap()
                } else {
                    val launcherApps = context.getSystemService(LauncherApps::class.java)
                    launcherApps
                        ?.getActivityList(packageName, UserHandle.of(userId))
                        ?.firstOrNull()
                        ?.getIcon(0)
                        ?.toBitmap()
                }
            }.getOrNull()
        }
    }
    // ... rest of composable body unchanged (bitmap != null branch / placeholder branch)
```

- [ ] **Step 7: Pass `userId` from `TargetAppRow` down to `AppIcon`**

In `TargetAppRow`, update the `AppIcon` call:

```kotlin
AppIcon(
    packageName = app.packageName,
    label = app.label,
    userId = app.userId
)
```

- [ ] **Step 8: Compile-check**

```
./gradlew :app:compileDebugKotlin
```
Expected: BUILD SUCCESSFUL, 0 errors.

- [ ] **Step 9: Commit**

```
git add app/src/main/java/com/noobexon/xposedfakelocation/manager/ui/targetapps/TargetAppsScreen.kt
git commit -m "feat: add Work apps filter item and work profile icon loading to TargetAppsScreen"
```

---

## Task 3: String resources

**Files:**
- Modify: `app/src/main/res/values/strings.xml`
- Modify: `app/src/main/res/values-de/strings.xml`
- Modify: `app/src/main/res/values-zh/strings.xml`

**Interfaces:**
- Consumes (from Task 2): `R.string.target_apps_filter_work` referenced in `TargetAppsScreen.kt`
- Produces: string key resolves in all three locales

---

- [ ] **Step 1: Add string to `values/strings.xml`**

After the line `<string name="target_apps_filter_system">System apps</string>`, insert:

```xml
<string name="target_apps_filter_work">Work apps</string>
```

- [ ] **Step 2: Add string to `values-de/strings.xml`**

After the line `<string name="target_apps_filter_system">System-Apps</string>`, insert:

```xml
<string name="target_apps_filter_work">Arbeitsprofilanwendungen</string>
```

- [ ] **Step 3: Add string to `values-zh/strings.xml`**

After the line `<string name="target_apps_filter_system">系统应用</string>`, insert:

```xml
<string name="target_apps_filter_work">工作应用</string>
```

- [ ] **Step 4: Full build to confirm resources resolve**

```
./gradlew :app:assembleDebug
```
Expected: BUILD SUCCESSFUL, 0 errors.

- [ ] **Step 5: Commit**

```
git add app/src/main/res/values/strings.xml
git add app/src/main/res/values-de/strings.xml
git add app/src/main/res/values-zh/strings.xml
git commit -m "feat: add target_apps_filter_work string to all locales"
```
