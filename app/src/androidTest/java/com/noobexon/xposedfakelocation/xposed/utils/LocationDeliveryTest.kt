package com.noobexon.xposedfakelocation.xposed.utils

import android.content.Context
import android.content.SharedPreferences
import android.location.Location
import android.location.LocationManager
import android.os.Parcel
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.gson.Gson
import com.noobexon.xposedfakelocation.data.KEY_IS_PLAYING
import com.noobexon.xposedfakelocation.data.KEY_LAST_CLICKED_LOCATION
import com.noobexon.xposedfakelocation.data.KEY_RANDOMIZE_RADIUS
import com.noobexon.xposedfakelocation.data.KEY_USE_RANDOMIZE
import com.noobexon.xposedfakelocation.data.model.LastClickedLocation
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class LocationDeliveryTest {
    private val selected = LastClickedLocation(39.9075, 116.3912)
    private val preferencesName = "location-delivery-test-${UUID.randomUUID()}"
    private lateinit var context: Context
    private lateinit var preferences: SharedPreferences

    @Before
    fun createPreferences() {
        context = InstrumentationRegistry.getInstrumentation().targetContext
        preferences = context.getSharedPreferences(preferencesName, Context.MODE_PRIVATE)
        PreferencesUtil.init(preferences)
    }

    @After
    fun deletePreferences() {
        context.deleteSharedPreferences(preferencesName)
    }

    @Test
    fun deliveredCoordinatesSurviveCopyAndParcelWithoutMutatingOriginal() {
        configurePlayback(playing = true)
        val original = inputLocation(LocationManager.GPS_PROVIDER, 1_000L)
        val delivered = LocationUtil.copyAppLocations(listOf(original)).single()

        assertNotSame(original, delivered)
        assertEquals(48.8584, original.latitude, 0.0)
        assertEquals(2.2945, original.longitude, 0.0)

        listOf(delivered, Location(delivered), roundTripThroughParcel(delivered)).forEach { fix ->
            assertEquals(selected.latitude, fix.latitude, 0.0)
            assertEquals(selected.longitude, fix.longitude, 0.0)
            assertEquals(original.provider, fix.provider)
            assertEquals(original.time, fix.time)
            assertEquals(original.elapsedRealtimeNanos, fix.elapsedRealtimeNanos)
            assertEquals(original.accuracy, fix.accuracy, 0f)
        }
    }

    @Test
    fun inactivePlaybackReturnsTheOriginalBatch() {
        configurePlayback(playing = false)
        val originals = listOf(inputLocation(LocationManager.GPS_PROVIDER, 1_000L))

        assertSame(originals, LocationUtil.copyAppLocations(originals))
    }

    @Test
    fun randomizedBatchSharesOneCoordinateSnapshot() {
        val radius = 200.0
        configurePlayback(playing = true, randomRadius = radius)
        val originals = listOf(
            inputLocation(LocationManager.NETWORK_PROVIDER, 1_000L),
            inputLocation(LocationManager.GPS_PROVIDER, 2_000L),
        )

        val delivered = LocationUtil.copyAppLocations(originals)
        assertEquals(originals.size, delivered.size)
        val first = delivered.first()
        val distance = FloatArray(1)
        Location.distanceBetween(selected.latitude, selected.longitude, first.latitude, first.longitude, distance)
        assertTrue(distance[0] > 0.0 && distance[0] <= radius + 2.0)

        originals.zip(delivered).forEach { (original, fix) ->
            assertNotSame(original, fix)
            assertEquals(first.latitude, fix.latitude, 0.0)
            assertEquals(first.longitude, fix.longitude, 0.0)
            assertEquals(original.provider, fix.provider)
            assertEquals(original.time, fix.time)
        }
    }

    private fun configurePlayback(playing: Boolean, randomRadius: Double = 0.0) {
        assertTrue(
            preferences.edit()
                .putBoolean(KEY_IS_PLAYING, playing)
                .putString(KEY_LAST_CLICKED_LOCATION, Gson().toJson(selected))
                .putBoolean(KEY_USE_RANDOMIZE, randomRadius > 0.0)
                .putLong(KEY_RANDOMIZE_RADIUS, randomRadius.toRawBits())
                .commit(),
        )
    }

    private fun inputLocation(provider: String, timestamp: Long): Location = Location(provider).apply {
        latitude = 48.8584
        longitude = 2.2945
        accuracy = 4.5f
        time = timestamp
        elapsedRealtimeNanos = timestamp * 1_000_000L
    }

    private fun roundTripThroughParcel(location: Location): Location {
        val parcel = Parcel.obtain()
        try {
            location.writeToParcel(parcel, 0)
            parcel.setDataPosition(0)
            return Location.CREATOR.createFromParcel(parcel)
        } finally {
            parcel.recycle()
        }
    }
}
