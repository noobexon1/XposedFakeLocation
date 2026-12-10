package com.noobexon.xposedfakelocation.xposed.hooks

import java.lang.ref.Reference
import java.lang.ref.ReferenceQueue
import java.lang.ref.WeakReference

/** Tracks mutable objects without retaining them or depending on their field-based hash codes. */
internal class WeakIdentitySet<T : Any> {
    private val collected = ReferenceQueue<T>()
    private val references = HashSet<Reference<out T>>()

    @Synchronized
    operator fun contains(value: T): Boolean {
        removeCollected()
        return IdentityReference(value) in references
    }

    @Synchronized
    fun add(value: T) {
        removeCollected()
        references.add(IdentityReference(value, collected))
    }

    @Synchronized
    fun remove(value: T) {
        removeCollected()
        references.remove(IdentityReference(value))
    }

    private fun removeCollected() {
        while (true) {
            val reference = collected.poll() ?: return
            references.remove(reference)
        }
    }

    private class IdentityReference<T : Any>(value: T, queue: ReferenceQueue<T>? = null) :
        WeakReference<T>(value, queue) {
        private val identity = System.identityHashCode(value)

        override fun hashCode(): Int = identity

        override fun equals(other: Any?): Boolean =
            this === other || other is IdentityReference<*> && get()?.let { it === other.get() } == true
    }
}
