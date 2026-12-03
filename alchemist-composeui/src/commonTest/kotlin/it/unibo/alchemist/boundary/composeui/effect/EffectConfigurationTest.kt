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
import kotlin.test.assertEquals
import kotlin.test.assertTrue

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
    fun `by default the snapshots carry every node, with its position only`() {
        assertEquals(RegionRequest(), AlchemistUiState().snapshotRequest.region)
    }

    @Test
    fun `showing the links group asks for the links`() {
        val default = EffectConfiguration.DEFAULT
        val shown = default.withGroupToggled(default.groups.indexOfFirst { it.name == "Links" })
        assertEquals(NodeRequest(links = true), shown.nodeRequest)
        assertTrue(AlchemistUiState(effects = shown).snapshotRequest.asksForLinks)
        assertEquals(default, shown.withGroupToggled(default.groups.indexOfFirst { it.name == "Links" }))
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
                    ),
                    enabled = false,
                ),
            ),
        )
        val json = EffectFormats.json
        val serializer = EffectConfiguration.serializer()
        assertEquals(effects, json.decodeFromString(serializer, json.encodeToString(serializer, effects)))
    }

    private data class Reading(
        override val name: String,
        val molecule: String,
        override val enabled: Boolean = true,
    ) : Effect {
        override val nodeRequest: NodeRequest
            get() = NodeRequest(molecules = MoleculeRequest.Only(setOf(molecule)))
    }
}
