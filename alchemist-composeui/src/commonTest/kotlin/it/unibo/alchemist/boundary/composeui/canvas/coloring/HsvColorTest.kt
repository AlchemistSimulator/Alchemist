/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.canvas.coloring

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals

class HsvColorTest {
    @Test
    fun `a color reads back from its hue, saturation and value`() {
        listOf(
            Color.Red,
            Color.Green,
            Color.Blue,
            Color.Black,
            Color.White,
            Color(0xFF336699),
            Color(red = 200, green = 120, blue = 10, alpha = 128),
        ).forEach { color -> assertEquals(color, HsvColor.of(color).toColor()) }
    }
}
