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
import it.unibo.alchemist.boundary.composeui.canvas.EffectParameter
import it.unibo.alchemist.boundary.composeui.canvas.effects.Nodes
import it.unibo.alchemist.boundary.composeui.canvas.values.ColorByValue
import it.unibo.alchemist.boundary.composeui.custom.Stripes
import it.unibo.alchemist.boundary.composeui.discovery.registryOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PalettesTest {
    private val palettes = registryOf(Palette.KIND)

    @Test
    fun `the palettes are the modes and the maps of matplotlib in the resources, then those on the classpath`() {
        assertEquals(
            listOf("Blend", "Hue", "Brightness") +
                listOf("Viridis", "Plasma", "Inferno", "Magma", "Cividis", "Turbo", "Rainbow", "Coolwarm") +
                "Stripes",
            palettes.all.map { it.name },
        )
    }

    @Test
    fun `a palette found on the classpath colors the values`() {
        val color = ColorByValue(Color.Gray, byValue = true, palette = Stripes.name)
        assertEquals(Color.Black, color.at(0.2f))
        assertEquals(Color.White, color.at(0.8f))
    }

    @Test
    fun `the maps keep their colors`() {
        val viridis = checkNotNull(palettes.named("Viridis"))
        assertEquals(Color(0xFF440154), viridis.at(0f, Color.Red, Color.Blue))
        assertEquals(Color(0xFFFDE725), viridis.at(1f, Color.Red, Color.Blue))
    }

    @Test
    fun `a color by value along a map follows it, needing no start nor end color`() {
        val color = ColorByValue(Color.Gray, byValue = true, palette = "Magma")
        val magma = checkNotNull(palettes.named("Magma"))
        assertEquals(magma.at(0.3f, Color.Red, Color.Blue), color.at(0.3f))
        assertEquals(magma.at(0.7f, Color.Red, Color.Blue), color.copy(reversed = true).at(0.3f))
        val parameters = color.parameters("Color") { Nodes() }
        assertFalse("Color start" in parameters.map { it.label })
        val choice = parameters.filterIsInstance<EffectParameter.Choice>().single { it.label == "Color map" }
        assertEquals(listOf("Blend", "Hue", "Brightness"), choice.options.take(3))
        assertTrue("Coolwarm" in choice.options)
        assertEquals("Magma", choice.options[choice.selected])
    }

    @Test
    fun `a palette not found blends the start and the end`() {
        val color = ColorByValue(Color.Gray, byValue = true, palette = "Nowhere", start = Color.Red, end = Color.Blue)
        assertEquals(Blend.between(Color.Red, Color.Blue, 0.4f), color.at(0.4f))
        assertTrue("Color start" in color.parameters("Color") { Nodes() }.map { it.label })
    }
}
