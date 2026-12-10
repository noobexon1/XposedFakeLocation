package com.noobexon.xposedfakelocation.xposed.hooks

import android.location.Location
import android.location.LocationListener
import android.os.Build
import android.util.Log
import com.noobexon.xposedfakelocation.xposed.utils.LocationUtil
import com.noobexon.xposedfakelocation.xposed.utils.PreferencesUtil
import io.github.libxposed.api.XposedInterface
import java.util.function.Consumer

/**
 * Updates location objects as Android delivers them to the app. Copies, parcels, and distance
 * calculations then see the same coordinates as the getters.
 */
class LocationManagerApiHooks(
    private val module: XposedInterface,
    private val classLoader: ClassLoader
) {
    private val tag = "[LocationManagerApiHooks]"
    private val listeners = WrapperCache<LocationListener>(
        isWrapper = { it is DeliveryListener },
        create = ::DeliveryListener,
        weakValues = true,
    )

    fun init() {
        val manager = Class.forName("android.location.LocationManager", false, classLoader)
        hookLastKnownLocation(manager)
        val callbacks = CallbackArgumentHooks(module, tag)
        callbacks.hookRegister(manager, "requestLocationUpdates", LocationListener::class.java, listeners)
        callbacks.hookRegister(manager, "requestSingleUpdate", LocationListener::class.java, listeners)
        callbacks.hookUnregister(manager, "removeUpdates", LocationListener::class.java, listeners)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            callbacks.hookCallbackArgument(manager, "requestFlush", LocationListener::class.java) { listener, proceed ->
                proceed(listeners.find(listener))
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            callbacks.hookCallbackArgument(manager, "getCurrentLocation", Consumer::class.java) { consumer, proceed ->
                @Suppress("UNCHECKED_CAST")
                proceed(if (consumer is DeliveryConsumer) consumer else DeliveryConsumer(consumer as Consumer<Location?>))
            }
        }
    }

    private fun hookLastKnownLocation(manager: Class<*>) {
        runCatching {
            val method = manager.getDeclaredMethod("getLastKnownLocation", String::class.java)

            module.hook(method).intercept { chain ->
                val original = chain.proceed() as? Location
                synchronized(LocationUtil) {
                    if (PreferencesUtil.getIsPlaying() == true && LocationUtil.updateLocation()) {
                        LocationUtil.createFakeLocation(provider = chain.getArg(0) as String)
                    } else original
                }
            }
        }.onFailure { module.log(Log.ERROR, tag, "Error hooking LocationManager - ${it.message}") }
    }

    private fun copyLocation(location: Location): Location = LocationUtil.copyAppLocations(listOf(location)).single()

    private inner class DeliveryListener(private val listener: LocationListener) : LocationListener by listener {
        override fun onLocationChanged(location: Location) = listener.onLocationChanged(copyLocation(location))

        override fun onLocationChanged(locations: List<Location>) = listener.onLocationChanged(LocationUtil.copyAppLocations(locations))
    }

    private inner class DeliveryConsumer(private val consumer: Consumer<Location?>) : Consumer<Location?> {
        override fun accept(location: Location?) = consumer.accept(location?.let(::copyLocation))
    }
}
