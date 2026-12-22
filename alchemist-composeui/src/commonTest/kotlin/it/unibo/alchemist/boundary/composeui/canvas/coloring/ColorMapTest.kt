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
import androidx.compose.ui.graphics.lerp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlinx.serialization.json.Json

class ColorMapTest {
    private val map = ColorMap("Three", listOf(Color.Red, Color.Green, Color.Blue))

    @Test
    fun `a map goes through its colors, evenly spaced, and stops at its ends`() {
        assertEquals(Color.Red, map.at(0f))
        assertEquals(lerp(Color.Red, Color.Green, 0.5f), map.at(0.25f))
        assertEquals(Color.Green, map.at(0.5f))
        assertEquals(Color.Blue, map.at(1f))
        assertEquals(Color.Red, map.at(-1f))
        assertEquals(Color.Blue, map.at(2f))
    }

    @Test
    fun `a map uses no start nor end color`() {
        assertFalse(map.usesEnds)
        assertEquals(map.at(0.25f), map.at(0.25f, Color.Black, Color.White))
    }

    @Test
    fun `maps are read from a JSON list of names and colors`() {
        val text = """[{ "name": "Mine", "stops": ["#FF0000", "#0000FF80"] }]"""
        val expected = ColorMap("Mine", listOf(Color.Red, Color.Blue.copy(alpha = 128 / 255f)))
        assertEquals(listOf(expected), Json.decodeFromString<List<ColorMap>>(text))
    }

    @Test
    fun `a map needs at least two colors`() {
        assertFailsWith<IllegalArgumentException> { ColorMap("One", listOf(Color.Red)) }
    }
}
