# "How to use" Drawer Item — Design Spec

**Date:** 2026-12-02  
**Scope:** `Drawer.kt`, `strings.xml` (3 locales)  
**Approach:** System browser via `Intent.ACTION_VIEW`

---

## Goal

Add a "How to use" entry in the Navigation section of the app drawer. Tapping it opens `https://xposedfakelocation.app/intro/` in the system browser and closes the drawer.

---

## Drawer placement

Navigation section, immediately after the existing **Settings** item.

```
Navigation
  Map
  Favorites
  Target Apps
  Settings
  How to use   ← new
```

---

## Implementation

**`Drawer.kt`** — one new `DrawerItem` after the Settings item:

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

- No `isSelected` parameter — external links are never an active destination.
- `Intent` and `Uri` are already imported.
- `context` is already available via `LocalContext.current`.
- `LineAwesomeIcons.BookSolid` import added.

---

## String resources

| File | Key | Value |
|---|---|---|
| `values/strings.xml` | `drawer_how_to_use` | `How to use` |
| `values-de/strings.xml` | `drawer_how_to_use` | `Verwendung` |
| `values-zh/strings.xml` | `drawer_how_to_use` | `使用指南` |

Inserted after the existing `drawer_navigation` / `drawer_community` / `drawer_app_info` block — exact line adjacent to other drawer strings.

---

## Files changed

| File | Change |
|---|---|
| `app/src/main/java/.../manager/ui/map/Drawer.kt` | Add `DrawerItem` + `BookSolid` import |
| `app/src/main/res/values/strings.xml` | Add `drawer_how_to_use` |
| `app/src/main/res/values-de/strings.xml` | Add `drawer_how_to_use` |
| `app/src/main/res/values-zh/strings.xml` | Add `drawer_how_to_use` |

No new dependencies. No new screens. No `AndroidManifest.xml` changes.
