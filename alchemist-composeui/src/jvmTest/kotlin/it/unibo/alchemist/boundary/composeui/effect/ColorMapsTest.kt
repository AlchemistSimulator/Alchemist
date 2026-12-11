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
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class ColorMapsTest {
    @Test
    fun `the maps of matplotlib are read from the resources`() = runTest {
        ColorMaps.load()
        assertEquals(
            listOf("Viridis", "Plasma", "Inferno", "Magma", "Cividis", "Turbo", "Rainbow", "Coolwarm"),
            ColorMaps.all.map { it.name },
        )
        val viridis = checkNotNull(ColorMaps.named("Viridis"))
        assertEquals(Color(0xFF440154), viridis.at(0f))
        assertEquals(Color(0xFFFDE725), viridis.at(1f))
    }

    @Test
    fun `a color by value along a map follows it, needing no start nor end color`() = runTest {
        ColorMaps.load()
        val color = ColorByValue(Color.Gray, byValue = true, palette = "Magma")
        assertEquals(checkNotNull(ColorMaps.named("Magma")).at(0.3f), color.at(0.3f))
        assertEquals(checkNotNull(ColorMaps.named("Magma")).at(0.7f), color.copy(reversed = true).at(0.3f))
        val labels = color.parameters("Color") { Nodes() }.map { it.label }
        assertFalse("Color start" in labels)
        val choice = color.parameters("Color") { Nodes() }
            .filterIsInstance<EffectParameter.Choice>()
            .single { it.label == "Color map" }
        assertEquals(listOf("Blend", "Hue", "Brightness"), choice.options.take(3))
        assertTrue("Coolwarm" in choice.options)
        assertEquals("Magma", choice.options[choice.selected])
    }

    @Test
    fun `a palette that is no map nor mode blends the start and the end`() = runTest {
        ColorMaps.load()
        val color = ColorByValue(Color.Gray, byValue = true, palette = "Nowhere", start = Color.Red, end = Color.Blue)
        assertEquals(ColorMode.BLEND.between(Color.Red, Color.Blue, 0.4f), color.at(0.4f))
        assertTrue("Color start" in color.parameters("Color") { Nodes() }.map { it.label })
    }
}
