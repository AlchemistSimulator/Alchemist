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
import it.unibo.alchemist.boundary.modelview.SnapshotRequest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class EffectConfigurationTest {
    @Test
    fun `only the effects drawn ask for values`() {
        val effects = EffectConfiguration(
            listOf(
                SimpleEffectGroup("shown", listOf(Reading("a", "x"), Reading("b", "y", enabled = false))),
                SimpleEffectGroup("hidden", listOf(Reading("c", "z")), enabled = false),
            ),
        )
        assertEquals(SnapshotRequest(values = setOf("x")), effects.request)
    }

    @Test
    fun `the snapshots carry the values the effects drawn read`() {
        val effects = EffectConfiguration(
            listOf(SimpleEffectGroup("shown", listOf(Reading("a", "x"), Reading("b", "y")))),
        )
        assertEquals(setOf("x", "y"), AlchemistUiState(effects = effects).snapshotRequest.values)
    }

    @Test
    fun `by default the snapshots carry no values and no links`() {
        val request = AlchemistUiState().snapshotRequest
        assertEquals(emptySet(), request.values)
        assertNull(request.maxLinks)
    }

    @Test
    fun `showing the links group asks for the links`() {
        val default = EffectConfiguration.DEFAULT
        val shown = default.withGroupToggled(default.groups.indexOfFirst { it.name == "Links" })
        val links = assertNotNull(AlchemistUiState(effects = shown).snapshotRequest.maxLinks)
        assertEquals(SnapshotRequest(maxLinks = links), shown.request)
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
                    effects = listOf(PlainNodes(enabled = false), PlainLinks(width = 2f)),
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
        override val request: SnapshotRequest
            get() = SnapshotRequest(values = setOf(molecule))
    }
}
