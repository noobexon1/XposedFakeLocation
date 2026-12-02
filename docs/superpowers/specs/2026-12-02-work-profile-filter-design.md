# Work Profile Apps Filter — Design Spec

**Date:** 2026-12-02  
**Scope:** `TargetAppsScreen.kt`, `TargetAppsViewModel.kt`, `strings.xml` (all locales)  
**Approach:** B — shared scope (plain `packageName`); no hook-side changes

---

## 1. Goal

Surface apps installed in the Android work profile inside the Target Apps screen, controlled by a new "Work apps" filter toggle in the existing filter dropdown.

---

## 2. Data Model

### `TargetAppItem` (new fields)
```kotlin
val isWorkProfile: Boolean = false   // true for apps from a managed-profile UserHandle
val userId: Int = 0                  // 0 = personal; work profile is typically 10+
```
Both fields default to `false`/`0` — fully backward-compatible.

### `TargetAppsUiState` (new field)
```kotlin
val showWorkApps: Boolean = false    // default off; most users have no work profile
```

### Scope key
Remains plain `packageName`. Selecting work Chrome and personal Chrome both write `com.android.chrome` to `selectedPackages` — both rows show as checked. This is the accepted Approach B trade-off.

### `LazyColumn` item key
Changes from `packageName` to `"${packageName}@${userId}"` to prevent duplicate-key crashes when the same package exists in both profiles.

---

## 3. Fetching Work Profile Apps

`fetchInstalledApps()` is extended to query two sources and merge them:

**Personal apps (unchanged)**  
`PackageManager.queryIntentActivities(launcherIntent, MATCH_ALL)` → `userId=0, isWorkProfile=false`

**Work profile apps (new)**  
Using `LauncherApps` service — requires no special permissions:
1. `UserManager.getUserProfiles()` → list of `UserHandle`s
2. Filter out handles where `handle == UserHandle.of(0)` (primary user)
3. For each remaining work `UserHandle`:  
   `launcherApps.getActivityList(null, workHandle)` → `List<LauncherActivityInfo>`
4. Filter out manager package (`MANAGER_APP_PACKAGE_NAME`)
5. Map to `TargetAppItem(label="$label (Work)", isWorkProfile=true, userId=handle.identifier)`

If no work profile exists, `getUserProfiles()` returns only the primary handle → work list is empty → no crash, no visible change in the UI.

**Merged list:** personal + work apps, sorted alphabetically (case-insensitive). The existing `sortedBySelection()` is applied on top.

---

## 4. Icon Loading

`AppIcon` composable receives a new `userId: Int` parameter.

- `userId == 0` → existing path: `PackageManager.getApplicationIcon(packageName)`
- `userId != 0` → new path: `launcherApps.getActivityList(packageName, UserHandle.of(userId)).firstOrNull()?.getIcon(0)`

Falls back to the letter-placeholder surface on any exception, same as today. No work badge applied (per design decision).

---

## 5. ViewModel Changes

### New method
```kotlin
fun setShowWorkApps(show: Boolean) {
    _uiState.update { it.copy(showWorkApps = show).recompute() }
}
```

### `recompute()` update
```kotlin
val typeFiltered = apps.filter {
    when {
        it.isWorkProfile -> showWorkApps
        it.isSystemApp   -> showSystemApps
        else             -> showUserApps
    }
}
```

---

## 6. Screen Changes

### `TargetAppsContent` new parameter
```kotlin
onSetShowWorkApps: (Boolean) -> Unit,
```
Wired in `TargetAppsScreen` as `viewModel::setShowWorkApps`.

### Filter dropdown — new item (after System apps)
```kotlin
DropdownMenuItem(
    text = { Text(stringResource(R.string.target_apps_filter_work)) },
    onClick = { onSetShowWorkApps(!uiState.showWorkApps) },
    leadingIcon = {
        Checkbox(checked = uiState.showWorkApps, onCheckedChange = null)
    }
)
```

### Empty-state condition update
Existing condition:
```kotlin
uiState.filteredApps.isEmpty() && (!uiState.showUserApps || !uiState.showSystemApps)
```
Becomes:
```kotlin
uiState.filteredApps.isEmpty() && (!uiState.showUserApps || !uiState.showSystemApps || uiState.showWorkApps)
```
Reuses existing `target_apps_filter_no_results` string — no new string needed here.

---

## 7. String Resources

Add to `values/strings.xml` and all locale files (`values-de`, `values-zh`):

| Key | en | de | zh |
|---|---|---|---|
| `target_apps_filter_work` | `Work apps` | `Arbeitsprofilanwendungen` | `工作应用` |

---

## 8. Files Changed

| File | Change |
|---|---|
| `TargetAppsViewModel.kt` | New fields on `TargetAppItem` + `TargetAppsUiState`; extend `fetchInstalledApps()`; add `setShowWorkApps()`; update `recompute()` |
| `TargetAppsScreen.kt` | New `onSetShowWorkApps` param; new filter item; updated empty-state condition; `LazyColumn` key; `AppIcon` userId param |
| `values/strings.xml` | Add `target_apps_filter_work` |
| `values-de/strings.xml` | Add `target_apps_filter_work` |
| `values-zh/strings.xml` | Add `target_apps_filter_work` |

**No hook-side changes.** No `AndroidManifest.xml` changes (`LauncherApps` requires no permission declaration).
