/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.canvas.values

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ValueScaleTest {
    @Test
    fun `every scale goes from zero at the minimum to one at the maximum, and stops there`() {
        ValueScale.entries.forEach { scale ->
            listOf(0.0 to 10.0, -5.0 to 5.0, 1.0 to 1000.0, 10.0 to 0.0).forEach { (min, max) ->
                assertClose(0.0, scale.fraction(min, min, max), "$scale from $min")
                assertClose(1.0, scale.fraction(max, min, max), "$scale to $max")
                assertClose(1.0, scale.fraction(max + (max - min), min, max), "$scale beyond $max")
            }
        }
    }

    @Test
    fun `the scales spread the values in between differently`() {
        assertClose(0.25, ValueScale.LINEAR.fraction(2.5, 0.0, 10.0))
        assertClose(0.5, ValueScale.SQUARE_ROOT.fraction(2.5, 0.0, 10.0))
        assertClose(0.0625, ValueScale.SQUARE.fraction(2.5, 0.0, 10.0))
        assertClose(0.5, ValueScale.LOGARITHMIC.fraction(100.0, 10.0, 1000.0))
        // From zero, the values are moved up by one: 9 is halfway from 0 to 99.
        assertClose(0.5, ValueScale.LOGARITHMIC.fraction(9.0, 0.0, 99.0))
    }

    @Test
    fun `with the same minimum and maximum, values below are zero and the others one`() {
        ValueScale.entries.forEach { scale ->
            assertEquals(0.0, scale.fraction(4.0, 5.0, 5.0))
            assertEquals(1.0, scale.fraction(5.0, 5.0, 5.0))
            assertEquals(1.0, scale.fraction(6.0, 5.0, 5.0))
        }
    }

    private fun assertClose(expected: Double, actual: Double, message: String = "") =
        assertTrue(abs(expected - actual) < 1e-9, "$message: expected $expected, got $actual")
}
