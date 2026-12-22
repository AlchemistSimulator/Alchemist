/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.canvas.effects

import it.unibo.alchemist.boundary.composeui.util.DisplayValues.formatSignificant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ScaleBarTest {
    @Test
    fun `lengths and their halves are written out in full`() {
        assertEquals(
            listOf("1", "20", "5000000000", "0.5", "0.02", "0.0000001", "2.5", "0.25", "25", "100", "0", "-1.25"),
            listOf(1.0, 20.0, 5e9, 0.5, 0.02, 1e-7, 2.5, 0.25, 25.0, 100.0, 0.0, -1.25).map { it.formatSignificant() },
        )
    }

    @Test
    fun `infinite values and NaN are written out as symbols`() {
        assertEquals(
            listOf("∞", "-∞", "NaN"),
            listOf(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NaN).map { it.formatSignificant() },
        )
    }

    @Test
    fun `the bar cannot be empty`() {
        assertFailsWith<IllegalArgumentException> { ScaleBar(width = 0f) }
    }
}
