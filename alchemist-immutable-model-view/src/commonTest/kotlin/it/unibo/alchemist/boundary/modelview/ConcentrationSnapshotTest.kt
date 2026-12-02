/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.modelview

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class ConcentrationSnapshotTest {
    @Test
    fun `numbers keep how the simulation writes them, and other values become text`() {
        assertEquals(ConcentrationSnapshot.Numeric(3.0, "3"), ConcentrationSnapshot.of(3))
        assertEquals(ConcentrationSnapshot.Flag(true), ConcentrationSnapshot.of(true))
        assertEquals(ConcentrationSnapshot.Text("null"), ConcentrationSnapshot.of(null))
    }

    @Test
    fun `collections and maps keep their structure, sets included`() {
        val value =
            assertIs<ConcentrationSnapshot.Items>(ConcentrationSnapshot.of(listOf(setOf("a"), mapOf(1 to true))))
        assertEquals(
            ConcentrationSnapshot.Items(listOf(ConcentrationSnapshot.Text("a")), unique = true),
            value.items[0],
        )
        val entry = ConcentrationSnapshot.Entry(
            ConcentrationSnapshot.Numeric(1.0, "1"),
            ConcentrationSnapshot.Flag(true),
        )
        assertEquals(ConcentrationSnapshot.Entries(listOf(entry)), value.items[1])
        assertEquals("[[a], {1=true}]", value.text)
    }

    @Test
    fun `iterables that are not collections, and arrays, are items too`() {
        val tuple = Iterable { listOf(1, 2, 3).iterator() }
        assertEquals(3, assertIs<ConcentrationSnapshot.Items>(ConcentrationSnapshot.of(tuple)).items.size)
        assertEquals("[1, 2]", ConcentrationSnapshot.of(intArrayOf(1, 2)).text)
    }

    @Test
    fun `a collection holding itself shows the cycle instead of recurring forever`() {
        val looping = mutableListOf<Any>(1)
        looping.add(looping)
        assertEquals("[1, ${ConcentrationSnapshot.CYCLE}]", ConcentrationSnapshot.of(looping).text)
    }
}
