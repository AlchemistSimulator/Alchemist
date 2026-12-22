/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.discovery

import kotlin.reflect.safeCast
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

class DiscoveryTest {
    private val kind = DiscoverableKind(Thing::class)

    @Test
    fun `the discoverers are asked in order, and of the things with the same name the first is kept`() {
        val first = Finding(Thing("a", "first"), Thing("b", "first"))
        val second = Finding(Thing("b", "second"), Thing("c", "second"))
        val things = kind.discoverWith(listOf(first, second))
        assertEquals(listOf(Thing("a", "first"), Thing("b", "first"), Thing("c", "second")), things.all)
        assertEquals(Thing("c", "second"), things.named("c"))
        assertNull(things.named("d"))
    }

    @Test
    fun `the resources hold a JSON list of the things of a kind, each tagged by its type`() {
        val written = DiscoverableKind(
            Thing::class,
            SerializersModule { polymorphic(Thing::class) { subclass(Thing::class, Thing.serializer()) } },
        )
        val files = mapOf("files/discovery/Thing.json" to """[{ "type": "Thing", "name": "a", "from": "file" }]""")
        assertEquals(listOf(Thing("a", "file")), ResourceDiscoverer(files::get).discover(written))
    }

    @Test
    fun `a kind with no file has nothing in the resources`() {
        assertTrue(ResourceDiscoverer { null }.discover(kind).isEmpty())
    }

    @Serializable
    @SerialName("Thing")
    private data class Thing(override val name: String, val from: String) : Discoverable

    private class Finding(vararg val things: Thing) : Discoverer {
        override fun <T : Discoverable> discover(kind: DiscoverableKind<T>): List<T> =
            things.mapNotNull(kind.type::safeCast)
    }
}
