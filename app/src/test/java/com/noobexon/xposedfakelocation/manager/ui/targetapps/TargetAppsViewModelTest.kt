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
        assertEquals(2, state.filteredApps.size)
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
        assertEquals(3, state.filteredApps.size)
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
        assertEquals(2, chromeRows.size)
        assertTrue(chromeRows.all { it.isSelected })
    }
}
