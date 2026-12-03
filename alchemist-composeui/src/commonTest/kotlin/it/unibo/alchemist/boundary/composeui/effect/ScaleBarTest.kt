/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.effect

import it.unibo.alchemist.boundary.composeui.effect.ScaleBar.Companion.roundLength
import it.unibo.alchemist.boundary.composeui.effect.ScaleBar.Companion.toLabel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class ScaleBarTest {
    @Test
    fun `the bar takes the longest round length that fits`() {
        assertEquals(
            listOf(1.0, 2.0, 5.0, 5.0, 10.0, 200.0, 0.05),
            listOf(1.0, 2.5, 5.0, 9.99, 10.0, 499.0, 0.07).map(::roundLength),
        )
    }

    @Test
    fun `there is no bar without a positive length to measure`() {
        listOf(0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY).forEach { assertNull(roundLength(it)) }
    }

    @Test
    fun `lengths and their halves are written out in full`() {
        assertEquals(
            listOf("1", "20", "5000000000", "0.5", "0.02", "0.0000001", "2.5", "0.25", "25", "100"),
            listOf(1.0, 20.0, 5e9, 0.5, 0.02, 1e-7, 2.5, 0.25, 25.0, 100.0).map { it.toLabel() },
        )
    }

    @Test
    fun `the bar cannot be empty`() {
        assertFailsWith<IllegalArgumentException> { ScaleBar(width = 0f) }
    }
}
