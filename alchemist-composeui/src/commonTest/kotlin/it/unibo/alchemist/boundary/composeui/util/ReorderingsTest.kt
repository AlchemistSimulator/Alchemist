/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.util

import it.unibo.alchemist.boundary.composeui.util.Reorderings.moved
import it.unibo.alchemist.boundary.composeui.util.Reorderings.swapped
import it.unibo.alchemist.boundary.composeui.util.Reorderings.without
import kotlin.test.Test
import kotlin.test.assertEquals

class ReorderingsTest {
    private val letters = listOf("a", "b", "c")

    @Test
    fun `an element moves before the one where it goes, or last`() {
        assertEquals(listOf("b", "a", "c"), letters.moved(0, 2, copy = false))
        assertEquals(listOf("b", "c", "a"), letters.moved(0, 3, copy = false))
        assertEquals(listOf("c", "a", "b"), letters.moved(2, 0, copy = false))
    }

    @Test
    fun `an element moved where it is stays there`() {
        assertEquals(letters, letters.moved(1, 1, copy = false))
        assertEquals(letters, letters.moved(1, 2, copy = false))
    }

    @Test
    fun `a copied element stays where it was too`() {
        assertEquals(listOf("a", "b", "c", "a"), letters.moved(0, 3, copy = true))
        assertEquals(listOf("c", "a", "b", "c"), letters.moved(2, 0, copy = true))
    }

    @Test
    fun `an element swaps with a neighbour, if it has one`() {
        assertEquals(listOf("b", "a", "c"), letters.swapped(0, 1))
        assertEquals(listOf("a", "c", "b"), letters.swapped(2, -1))
        assertEquals(letters, letters.swapped(2, 1))
        assertEquals(letters, letters.swapped(0, -1))
    }

    @Test
    fun `an element is removed by index`() {
        assertEquals(listOf("a", "c"), letters.without(1))
    }
}
