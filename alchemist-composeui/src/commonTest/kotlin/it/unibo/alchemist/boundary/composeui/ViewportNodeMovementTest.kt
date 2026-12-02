/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui

import it.unibo.alchemist.boundary.composeui.model.InspectorState.NodeGroup
import it.unibo.alchemist.boundary.composeui.util.TestSnapshots.node
import it.unibo.alchemist.boundary.composeui.util.TestSnapshots.stateOf
import it.unibo.alchemist.boundary.modelview.SimulationSnapshot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class ViewportNodeMovementTest {
    @Test
    fun `the inspector shows the bounds of the group where the next snapshot puts it`() {
        val nodes = listOf(node(1, 0.0, 1.0), node(2, 4.0, 3.0))
        val state = stateOf(*nodes.toTypedArray()).withSelection(listOf(1, 2))
        val moved = listOf(node(1, 2.0, -0.5), node(2, 6.0, 1.5))
        val updated = state.withSnapshot(SimulationSnapshot(nodes = moved))
        val inspector = assertIs<NodeGroup>(updated.inspector)
        assertEquals(listOf(1, 2), updated.selectedNodeIds)
        assertEquals(2.0, inspector.position.first { it.label == "Min X" }.value)
        assertEquals(6.0, inspector.position.first { it.label == "Max X" }.value)
        assertEquals(-0.5, inspector.position.first { it.label == "Min Y" }.value)
        assertEquals(1.5, inspector.position.first { it.label == "Max Y" }.value)
    }
}
