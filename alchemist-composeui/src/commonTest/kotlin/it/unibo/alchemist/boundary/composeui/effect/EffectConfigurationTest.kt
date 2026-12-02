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
import kotlin.test.Test
import kotlin.test.assertEquals

class EffectConfigurationTest {
    @Test
    fun `only the effects drawn ask for values`() {
        val effects = EffectConfiguration(
            listOf(
                SimpleEffectGroup("shown", listOf(Reading("a", "x"), Reading("b", "y", enabled = false))),
                SimpleEffectGroup("hidden", listOf(Reading("c", "z")), enabled = false),
            ),
        )
        assertEquals(setOf("x"), effects.values)
    }

    @Test
    fun `the snapshots carry the values the effects drawn read`() {
        val effects = EffectConfiguration(
            listOf(SimpleEffectGroup("shown", listOf(Reading("a", "x"), Reading("b", "y")))),
        )
        assertEquals(setOf("x", "y"), AlchemistUiState(effects = effects).snapshotRequest.values)
    }

    @Test
    fun `the default configuration reads no values`() {
        assertEquals(emptySet(), AlchemistUiState().snapshotRequest.values)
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
                SimpleEffectGroup("Hidden", listOf(PlainNodes(enabled = false)), enabled = false),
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
        override val values: Set<String>
            get() = setOf(molecule)
    }
}
