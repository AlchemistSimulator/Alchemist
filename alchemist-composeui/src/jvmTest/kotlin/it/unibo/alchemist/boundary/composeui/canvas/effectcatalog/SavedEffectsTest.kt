/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.canvas.effectcatalog

import androidx.compose.ui.graphics.Color
import it.unibo.alchemist.boundary.composeui.canvas.dsl.effectGroups
import it.unibo.alchemist.boundary.composeui.canvas.effects.Backdrop
import it.unibo.alchemist.boundary.composeui.canvas.effects.Grid
import it.unibo.alchemist.boundary.composeui.canvas.effects.Nodes
import it.unibo.alchemist.boundary.composeui.canvas.grouping.EffectConfiguration
import it.unibo.alchemist.boundary.composeui.canvas.grouping.SimpleEffectGroup
import it.unibo.alchemist.boundary.composeui.canvas.values.ColorByValue
import it.unibo.alchemist.boundary.composeui.canvas.values.NumberByValue
import it.unibo.alchemist.boundary.composeui.util.TestCatalogs
import java.io.File
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class SavedEffectsTest {
    private val catalog = TestCatalogs.BUILT_IN

    @Test
    fun `the effects saved in a file are read back`() {
        val effects = EffectConfiguration(listOf(SimpleEffectGroup("Mine", listOf(Grid(), Nodes()))))
        val file = File.createTempFile("effects", ".json").apply { deleteOnExit() }
        file.writeText(catalog.write(effects))
        assertEquals(effects, SavedEffects.read(file.absolutePath, catalog))
    }

    @Test
    fun `the effects are read from the classpath, if no file has that path`() {
        val group = SavedEffects.read("effects/night.json", catalog).groups.single()
        assertEquals("Night", group.name)
        val backdrop = Backdrop(top = Color.Black, bottom = Color(0xFF101820))
        assertEquals(listOf(backdrop, Nodes(color = ColorByValue(Color(0xFF22D3EE)))), group.effects)
    }

    @Test
    fun `the effects are read from maps and lists, as a simulation file writes them`() {
        val written = mapOf(
            "version" to 1,
            "groups" to listOf(
                mapOf(
                    "name" to "Night",
                    "opacity" to 0.5,
                    "effects" to listOf(
                        mapOf(
                            "effectType" to "Nodes",
                            "color" to mapOf("fixed" to "#22D3EE"),
                            "radius" to mapOf("fixed" to 9),
                        ),
                    ),
                ),
            ),
        )
        // The settings left out of a nested setting are its own defaults: here, every radius is 9.
        val nodes = Nodes(color = ColorByValue(Color(0xFF22D3EE)), radius = NumberByValue(9f))
        val expected = EffectConfiguration(listOf(SimpleEffectGroup("Night", listOf(nodes), opacity = 0.5f)))
        assertEquals(expected, SavedEffects.read(written, catalog))
    }

    @Test
    fun `the effects are described in Kotlin, drawn in the order written`() {
        val described = effectGroups {
            group("Back") { +Backdrop(top = Color.Black, bottom = Color.Black) }
            group("Front", enabled = false) {
                +Grid()
                +Nodes()
            }
        }
        val expected = EffectConfiguration(
            listOf(
                SimpleEffectGroup("Back", listOf(Backdrop(top = Color.Black, bottom = Color.Black))),
                SimpleEffectGroup("Front", listOf(Grid(), Nodes()), enabled = false),
            ),
        )
        assertEquals(expected, SavedEffects.read(described, catalog))
    }

    @Test
    fun `a source that is neither a file nor a resource is refused, naming it`() {
        val error = assertFailsWith<IllegalArgumentException> { SavedEffects.read("nowhere/effects.json", catalog) }
        assertContains(error.message.orEmpty(), "nowhere/effects.json")
    }
}
