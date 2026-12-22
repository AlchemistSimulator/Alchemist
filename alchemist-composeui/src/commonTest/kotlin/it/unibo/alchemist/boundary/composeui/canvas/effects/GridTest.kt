/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.canvas.effects

import it.unibo.alchemist.boundary.composeui.canvas.EffectParameter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs

class GridTest {
    @Test
    fun `the lines of the grid must be apart`() {
        assertFailsWith<IllegalArgumentException> { Grid(spacing = 0f) }
    }

    @Test
    fun `the grid is in world units by default, and switching units starts again from their defaults`() {
        val units = Grid(spacing = 30f, thickness = 3f).parameters.single {
            it.label == "World units"
        }
        val screen = assertIs<EffectParameter.Toggle>(units).set(false)
        assertEquals(
            Grid(spacing = Grid.SCREEN_SPACING, thickness = Grid.SCREEN_THICKNESS, worldUnits = false),
            screen,
        )
        val toggle = screen.parameters.single { it.label == "World units" }
        val back = assertIs<EffectParameter.Toggle>(toggle).set(true)
        assertEquals(Grid(), back)
        assertEquals(Grid(spacing = Grid.WORLD_SPACING, thickness = Grid.WORLD_THICKNESS, worldUnits = true), Grid())
    }
}
