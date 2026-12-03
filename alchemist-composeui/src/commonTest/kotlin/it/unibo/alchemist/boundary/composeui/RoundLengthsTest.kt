/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui

import it.unibo.alchemist.boundary.composeui.util.RoundLengths
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class RoundLengthsTest {
    @Test
    fun `the longest round length within a length`() {
        assertEquals(
            listOf(1.0, 2.0, 5.0, 5.0, 10.0, 200.0, 0.05),
            listOf(1.0, 2.5, 5.0, 9.99, 10.0, 499.0, 0.07).map(RoundLengths::atMost),
        )
    }

    @Test
    fun `the shortest round length beyond a length`() {
        assertEquals(
            listOf(1.0, 5.0, 5.0, 10.0, 10.0, 500.0, 0.1),
            listOf(1.0, 2.5, 5.0, 9.99, 10.0, 499.0, 0.07).map(RoundLengths::atLeast),
        )
    }

    @Test
    fun `there is no round length without a positive length`() {
        listOf(0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY).forEach {
            assertNull(RoundLengths.atMost(it))
            assertNull(RoundLengths.atLeast(it))
        }
    }

    @Test
    fun `the multiples within a range are counted from the origin`() {
        assertEquals(-2L..3L, RoundLengths.multiples(step = 5.0, min = -12.0, max = 15.0))
        assertEquals(1L..1L, RoundLengths.multiples(step = 0.5, min = 0.1, max = 0.9))
    }
}
