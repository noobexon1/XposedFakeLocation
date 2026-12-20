package com.noobexon.xposedfakelocation.xposed.hooks

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SystemServicesHooksTest {

    class FakeProviderManager {
        abstract class Registration {
            abstract fun acceptLocationChange(result: Any?): Any?
        }

        class LocationRegistration : Registration() {
            override fun acceptLocationChange(result: Any?): Any? = result
        }

        class GetCurrentLocationListenerRegistration : Registration() {
            override fun acceptLocationChange(result: Any?): Any? = result
        }

        class UnrelatedInner {
            fun otherMethod() = Unit
        }
    }

    @Test
    fun findsConcreteAcceptLocationChangeClassesAndSkipsAbstractBase() {
        val found = SystemServicesHooks.findAcceptLocationChangeClasses(
            providerClass = FakeProviderManager::class.java,
            classLoader = FakeProviderManager::class.java.classLoader!!
        )

        assertEquals(
            setOf(
                FakeProviderManager.LocationRegistration::class.java,
                FakeProviderManager.GetCurrentLocationListenerRegistration::class.java
            ),
            found.toSet()
        )
        assertEquals(2, found.size)
    }

    @Test
    fun fallsBackToExplicitInnerClassLookupWhenDeclaredClassesAreEmpty() {
        val found = SystemServicesHooks.findAcceptLocationChangeClasses(
            providerClass = FakeProviderManager::class.java,
            classLoader = FakeProviderManager::class.java.classLoader!!,
            declaredClasses = emptyList()
        )

        assertEquals(
            setOf(
                FakeProviderManager.LocationRegistration::class.java,
                FakeProviderManager.GetCurrentLocationListenerRegistration::class.java
            ),
            found.toSet()
        )
        assertEquals(2, found.size)
    }

    @Test
    fun returnsEmptyWhenNoMatchingInnerClassesExist() {
        val found = SystemServicesHooks.findAcceptLocationChangeClasses(
            providerClass = EmptyOuterProvider::class.java,
            classLoader = EmptyOuterProvider::class.java.classLoader!!,
            declaredClasses = emptyList()
        )

        assertTrue(found.isEmpty())
    }

    class EmptyOuterProvider
}
