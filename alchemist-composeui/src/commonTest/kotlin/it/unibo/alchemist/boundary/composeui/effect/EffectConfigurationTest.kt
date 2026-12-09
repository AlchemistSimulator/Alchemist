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
import it.unibo.alchemist.boundary.composeui.model.AlchemistUiState
import it.unibo.alchemist.boundary.modelview.MoleculeRequest
import it.unibo.alchemist.boundary.modelview.NodeRequest
import it.unibo.alchemist.boundary.modelview.RegionRequest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject

class EffectConfigurationTest {
    @Test
    fun `only the effects drawn ask for values`() {
        val effects = EffectConfiguration(
            listOf(
                SimpleEffectGroup("shown", listOf(Reading("a", "x"), Reading("b", "y", enabled = false))),
                SimpleEffectGroup("hidden", listOf(Reading("c", "z")), enabled = false),
            ),
        )
        assertEquals(NodeRequest(molecules = MoleculeRequest.Only(setOf("x"))), effects.nodeRequest)
    }

    @Test
    fun `every node carries the values the effects drawn read`() {
        val effects = EffectConfiguration(
            listOf(SimpleEffectGroup("shown", listOf(Reading("a", "x"), Reading("b", "y")))),
        )
        assertEquals(
            RegionRequest(node = NodeRequest(molecules = MoleculeRequest.Only(setOf("x", "y")))),
            AlchemistUiState(effects = effects).snapshotRequest.region,
        )
    }

    @Test
    fun `by default the snapshots carry every node, with its position and links`() {
        assertEquals(RegionRequest(node = NodeRequest(links = true)), AlchemistUiState().snapshotRequest.region)
    }

    @Test
    fun `by default one group draws the background, the grid, the links, the nodes and the scale bar`() {
        val group = EffectConfiguration.DEFAULT.groups.single()
        assertEquals(EffectConfiguration.DEFAULT_LOOK, group.name)
        assertEquals(listOf(Backdrop(), Grid(), PlainLinks(), PlainNodes(), ScaleBar()), group.effects)
    }

    @Test
    fun `hiding the links stops asking for them`() {
        val default = EffectConfiguration.DEFAULT
        val links = default.groups[0].effects.indexOfFirst { it is PlainLinks }
        val hidden = default.withGroup(0) { it.withEffect(links, PlainLinks(enabled = false)) }
        assertEquals(NodeRequest(), hidden.nodeRequest)
        assertTrue(AlchemistUiState(effects = default).snapshotRequest.asksForLinks)
    }

    @Test
    fun `effects are tuned through their parameters, and groups through their opacity`() {
        val effects = EffectConfiguration(listOf(SimpleEffectGroup("Scale", listOf(ScaleBar()))))
        val parameters = effects.groups[0].effects[0].parameters
        val corner = assertIs<EffectParameter.Choice>(parameters.single { it.label == "Corner" })
        assertEquals(ScreenCorner.entries.map { it.label }, corner.options)
        val tuned = effects
            .withGroup(0) { it.withEffect(0, corner.set(ScreenCorner.TOP_RIGHT.ordinal)) }
            .withGroup(0) { it.withOpacity(0.25f) }
        val expected = SimpleEffectGroup("Scale", listOf(ScaleBar(corner = ScreenCorner.TOP_RIGHT)), opacity = 0.25f)
        assertEquals(EffectConfiguration(listOf(expected)), tuned)
    }

    @Test
    fun `the canvas has the color of the backdrops shown, each as opaque as its group`() {
        assertEquals(Backdrop().backdrop, EffectConfiguration.DEFAULT.canvasOver(Color.Red))
        val black = SimpleEffectGroup("Dark", listOf(Backdrop(top = Color.Black, bottom = Color.Black)))
        assertEquals(Color.Red, EffectConfiguration(listOf(black.withEnabled(false))).canvasOver(Color.Red))
        val grey = EffectConfiguration(listOf(black.withOpacity(0.5f))).canvasOver(Color.White)
        assertEquals(0.5f, grey.red, absoluteTolerance = 0.01f)
        assertEquals(1f, grey.alpha)
    }

    @Test
    fun `an effect hidden in a shown group is not drawn`() {
        val group = SimpleEffectGroup("Nodes", listOf(PlainNodes(), PlainLinks()))
        val hidden = group.withEffect(1, group.effects[1].withEnabled(false))
        assertEquals(listOf<Effect>(PlainNodes()), hidden.shown)
    }

    @Test
    fun `a configuration is read back from JSON as it was written`() {
        val effects = EffectConfiguration(
            listOf(
                SimpleEffectGroup(
                    name = "Nodes",
                    effects = listOf(PlainNodes(color = Color(red = 1, green = 2, blue = 3, alpha = 4), radius = 3f)),
                    opacity = 0.5f,
                ),
                SimpleEffectGroup(
                    name = "Hidden",
                    effects = listOf(
                        PlainNodes(enabled = false),
                        PlainLinks(width = 2f),
                        ScaleBar(corner = ScreenCorner.TOP_RIGHT, width = 80f),
                        Grid(axisColor = Color(red = 5, green = 6, blue = 7), spacing = 20f),
                        Backdrop(top = Color(red = 8, green = 9, blue = 10), bottom = Color.Black),
                    ),
                    enabled = false,
                ),
            ),
        )
        val catalog = EffectCatalog.BUILT_IN
        assertEquals(effects, catalog.read(catalog.write(effects)))
    }

    @Test
    fun `configurations are saved with their format version and effect types, and newer versions are refused`() {
        val catalog = EffectCatalog.BUILT_IN
        val saved = catalog.json.parseToJsonElement(catalog.write(EffectConfiguration.DEFAULT)).jsonObject
        assertEquals(JsonPrimitive(EffectFile.VERSION), saved["version"])
        // Not "type", which simulation files take for a class to build.
        val group = saved.getValue("groups").jsonArray.single().jsonObject
        assertEquals(setOf("name", "effects"), group.keys)
        val backdrop = group.getValue("effects").jsonArray.first().jsonObject
        assertEquals(JsonPrimitive("Backdrop"), backdrop[EffectCatalog.EFFECT_TYPE])
        val newer = JsonObject(saved + ("version" to JsonPrimitive(EffectFile.VERSION + 1)))
        val error = assertFailsWith<IllegalArgumentException> { catalog.read(newer.toString()) }
        assertContains(error.message.orEmpty(), "version ${EffectFile.VERSION + 1}")
    }

    private data class Reading(
        override val name: String,
        val molecule: String,
        override val enabled: Boolean = true,
    ) : Effect {
        override val nodeRequest: NodeRequest
            get() = NodeRequest(molecules = MoleculeRequest.Only(setOf(molecule)))

        override fun withEnabled(enabled: Boolean) = copy(enabled = enabled)

        override fun withName(name: String) = copy(name = name)
    }
}
