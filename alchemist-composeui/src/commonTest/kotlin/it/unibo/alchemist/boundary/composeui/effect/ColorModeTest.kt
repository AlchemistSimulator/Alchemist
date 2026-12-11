/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.effect

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ColorModeTest {
    @Test
    fun `every mode starts at the start color and ends at the end one`() {
        listOf(ColorMode.BLEND, ColorMode.HUE).forEach { mode ->
            assertSame(Color.Red, mode.between(Color.Red, Color.Blue, 0f))
            assertSame(Color.Blue, mode.between(Color.Red, Color.Blue, 1f))
        }
    }

    @Test
    fun `blending mixes the two colors`() {
        assertEquals(lerp(Color.Red, Color.Blue, 0.5f), ColorMode.BLEND.between(Color.Red, Color.Blue, 0.5f))
    }

    @Test
    fun `the hue goes around the color wheel, through green from red to blue`() {
        assertSame(Color.Green, ColorMode.HUE.between(Color.Red, Color.Blue, 0.5f))
    }

    @Test
    fun `brightness keeps the hue of the start, from its brightness to that of the end`() {
        assertSame(Color.Red, ColorMode.BRIGHTNESS.between(Color.Red, Color.Black, 0f))
        assertSame(Color(red = 0.5f, green = 0f, blue = 0f), ColorMode.BRIGHTNESS.between(Color.Red, Color.Black, 0.5f))
        assertSame(Color.Black, ColorMode.BRIGHTNESS.between(Color.Red, Color.Black, 1f))
        assertSame(Color.Red, ColorMode.BRIGHTNESS.between(Color.Red, Color.Blue, 1f))
    }

    private fun assertSame(expected: Color, actual: Color) = assertTrue(
        listOf(expected.red - actual.red, expected.green - actual.green, expected.blue - actual.blue)
            .all { abs(it) < 0.01f } && abs(expected.alpha - actual.alpha) < 0.01f,
        "expected $expected, got $actual",
    )
}
