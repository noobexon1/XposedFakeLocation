package com.noobexon.xposedfakelocation.xposed.hooks

import android.location.Location
import android.os.Build
import android.util.Log
import com.noobexon.xposedfakelocation.xposed.utils.LocationUtil
import com.noobexon.xposedfakelocation.xposed.utils.PreferencesUtil
import io.github.libxposed.api.XposedInterface

/**
 * Fallback for locations received outside the [LocationManagerApiHooks] delivery paths.
 * For latitude and longitude, preserve values explicitly set on a delivered or transformed fix.
 */
class LocationApiHooks(private val module: XposedInterface, private val classLoader: ClassLoader) {
    private val tag = "[LocationApiHooks]"
    private val assignedLatitudes = WeakIdentitySet<Location>()
    private val assignedLongitudes = WeakIdentitySet<Location>()

    /** Installs all `android.location.Location` getter hooks. */
    fun init() {
        hookLocation()
        module.log(Log.INFO, tag, "Instantiated hooks successfully")
    }

    /**
     * Resolves `android.location.Location` via [classLoader] and installs a [hookMethod]
     * interceptor on each spoofable getter. Failures are caught and logged without crashing
     * the target app.
     */
    private fun hookLocation() {
        runCatching {
            val locationClass = Class.forName("android.location.Location", false, classLoader)
            with(locationClass) {
                hookCoordinateAssignments()
                hookMethod("getLatitude", enabled = { true }) { LocationUtil.latitude }
                hookMethod("getLongitude", enabled = { true }) { LocationUtil.longitude }
                hookMethod("getAccuracy", enabled = { PreferencesUtil.getUseAccuracy() == true }) { LocationUtil.accuracy }
                hookMethod("getAltitude", enabled = { PreferencesUtil.getUseAltitude() == true }) { LocationUtil.altitude }
                hookMethod("getVerticalAccuracyMeters", enabled = { PreferencesUtil.getUseVerticalAccuracy() == true }) { LocationUtil.verticalAccuracy }
                hookMethod("getSpeed", enabled = { LocationUtil.motionOverride || PreferencesUtil.getUseSpeed() == true }) { LocationUtil.speed }
                hookMethod("getSpeedAccuracyMetersPerSecond", enabled = { LocationUtil.motionOverride || PreferencesUtil.getUseSpeedAccuracy() == true }) { LocationUtil.speedAccuracy }
                hookMethod("getBearing", enabled = { LocationUtil.motionOverride }) { LocationUtil.bearing }
                hookMethod("hasSpeed", enabled = { LocationUtil.motionOverride }) { true }
                hookMethod("hasBearing", enabled = { LocationUtil.motionOverride }) { true }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    hookMethod("getMslAltitudeMeters", enabled = { PreferencesUtil.getUseMeanSeaLevel() == true }) { LocationUtil.meanSeaLevel }
                    hookMethod("getMslAltitudeAccuracyMeters", enabled = { PreferencesUtil.getUseMeanSeaLevelAccuracy() == true }) { LocationUtil.meanSeaLevelAccuracy }
                } else {
                    module.log(Log.INFO, tag, "getMslAltitudeMeters() and getMslAltitudeAccuracyMeters() not available on this API level")
                }
            }
        }.onFailure { module.log(Log.ERROR, tag, "Error hooking Location class - ${it.message}") }
    }

    private fun Class<*>.hookCoordinateAssignments() {
        hookCoordinateAssignment("setLatitude", assignedLatitudes)
        hookCoordinateAssignment("setLongitude", assignedLongitudes)
        // The platform's copy constructor delegates to set(Location).
        module.hook(getDeclaredMethod("set", Location::class.java)).intercept { chain ->
            val destination = chain.thisObject as Location
            val source = chain.getArg(0)
            chain.proceed().also {
                for (assignments in listOf(assignedLatitudes, assignedLongitudes)) {
                    if (source is Location && source in assignments) assignments.add(destination)
                    else assignments.remove(destination)
                }
            }
        }
        module.hook(getDeclaredMethod("reset")).intercept { chain ->
            val location = chain.thisObject as Location
            chain.proceed().also {
                assignedLatitudes.remove(location)
                assignedLongitudes.remove(location)
            }
        }
    }

    private fun Class<*>.hookCoordinateAssignment(setter: String, assignments: WeakIdentitySet<Location>) {
        module.hook(getDeclaredMethod(setter, java.lang.Double.TYPE)).intercept { chain ->
            chain.proceed().also { assignments.add(chain.thisObject as Location) }
        }
    }

    /**
     * Extension on [Class] that hooks [methodName] and replaces its return value with
     * [spoofed] when [PreferencesUtil.getIsPlaying] is `true` and [enabled] returns `true`.
     *
     * @param methodName Name of the no-arg getter to hook on this [Class].
     * @param enabled Additional condition that must hold alongside `isPlaying` for spoofing
     *   to activate — use `{ true }` for fields that have no separate toggle.
     * @param spoofed Lambda returning the spoofed value to substitute when active.
     */
    private fun Class<*>.hookMethod(
        methodName: String,
        enabled: () -> Boolean,
        spoofed: () -> Any?,
    ) {
        module.hook(getDeclaredMethod(methodName)).intercept { chain ->
            val original = chain.proceed()
            val location = chain.thisObject as Location
            val hasAssignedValue = when (methodName) {
                "getLatitude" -> location in assignedLatitudes
                "getLongitude" -> location in assignedLongitudes
                else -> false
            }
            if (hasAssignedValue || PreferencesUtil.getIsPlaying() != true) {
                return@intercept original
            }
            synchronized(LocationUtil) {
                if (LocationUtil.updateLocation() && enabled()) spoofed() else original
            }
        }
    }
}
