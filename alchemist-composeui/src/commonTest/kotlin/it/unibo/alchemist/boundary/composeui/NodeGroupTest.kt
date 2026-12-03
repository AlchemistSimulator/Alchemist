/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui

import it.unibo.alchemist.boundary.composeui.demo.DemoSnapshots.molecule
import it.unibo.alchemist.boundary.composeui.model.AlchemistUiState
import it.unibo.alchemist.boundary.composeui.model.InspectorState.NodeGroup
import it.unibo.alchemist.boundary.composeui.model.InspectorState.NodeGroup.Companion.MIXED_CONCENTRATION_PLACEHOLDER
import it.unibo.alchemist.boundary.composeui.model.InspectorState.SingleNode
import it.unibo.alchemist.boundary.composeui.model.Labeled
import it.unibo.alchemist.boundary.composeui.model.NodeValue
import it.unibo.alchemist.boundary.composeui.util.TestSnapshots.node
import it.unibo.alchemist.boundary.composeui.util.TestSnapshots.stateOf
import it.unibo.alchemist.boundary.modelview.CapabilitySnapshot
import it.unibo.alchemist.boundary.modelview.ConcentrationSnapshot
import it.unibo.alchemist.boundary.modelview.Snapshot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlinx.collections.immutable.persistentListOf

class NodeGroupTest {
    @Test
    fun `group inspector aggregates bounds and concentrations`() {
        val state = stateOf(
            node(10, -2.0, 5.0, molecules = listOf(molecule("shared", 1), molecule("variant", "A"))),
            node(
                20,
                4.0,
                -1.0,
                molecules = listOf(molecule("shared", 1), molecule("variant", "B"), molecule("partial", "yes")),
            ),
        )

        val inspector = assertIs<NodeGroup>(state.withSelection(listOf(10, 20)).inspector)

        assertEquals(listOf(10, 20), inspector.nodeIds)
        assertEquals(-2.0, inspector.position.first { it.label == "Min X" }.value)
        assertEquals(4.0, inspector.position.first { it.label == "Max X" }.value)
        assertEquals(-1.0, inspector.position.first { it.label == "Min Y" }.value)
        assertEquals(5.0, inspector.position.first { it.label == "Max Y" }.value)
        assertEquals(ConcentrationSnapshot.of(1), inspector.concentrations.first { it.label == "shared" }.value)
        assertEquals(MIXED_CONCENTRATION_PLACEHOLDER, inspector.concentrations.first { it.label == "variant" }.value)
        assertEquals(MIXED_CONCENTRATION_PLACEHOLDER, inspector.concentrations.first { it.label == "partial" }.value)
        assertEquals<List<NodeValue>>(
            listOf(
                NodeValue(10, ConcentrationSnapshot.of("A"), "String"),
                NodeValue(20, ConcentrationSnapshot.of("B"), "String"),
            ),
            inspector.valuesByNode.getValue("variant"),
        )
        assertEquals(
            listOf(NodeValue(10), NodeValue(20, ConcentrationSnapshot.of("yes"), "String")),
            inspector.valuesByNode.getValue("partial"),
        )
    }

    @Test
    fun `a node shows its capabilities by type, described only when the description says more`() {
        val capabilities = listOf(CapabilitySnapshot("Device", "Device"), CapabilitySnapshot("Walker", "Walker(1.4)"))
        val state = stateOf(node(1, 0.0, 0.0, capabilities = capabilities))

        val inspector = assertIs<SingleNode>(state.withSelection(listOf(1)).inspector)

        assertEquals(listOf(Labeled("Device", ""), Labeled("Walker", "Walker(1.4)")), inspector.capabilities)
    }

    @Test
    fun `a group shows each capability type with how many of its nodes have it`() {
        val device = CapabilitySnapshot("Device", "Device")
        val state = stateOf(
            node(1, 0.0, 0.0, capabilities = listOf(device, CapabilitySnapshot("Walker", "Walker(1.4)"))),
            node(2, 1.0, 0.0, capabilities = listOf(device, CapabilitySnapshot("Walker", "Walker(2.0)"))),
            node(3, 2.0, 0.0, capabilities = listOf(device)),
        )

        val inspector = assertIs<NodeGroup>(state.withSelection(listOf(1, 2, 3)).inspector)

        assertEquals(listOf(Labeled("Device", "3 of 3"), Labeled("Walker", "2 of 3")), inspector.capabilities)
    }

    @Test
    fun `selection is cleared when all selected nodes disappear from the snapshot`() {
        val state = AlchemistUiState(
            snapshot = Snapshot(nodes = listOf(node(1, 0.0, 0.0))),
            selectedNodeIds = persistentListOf(1),
            inspector = SingleNode(
                nodeId = 1,
                subtitle = "Live node snapshot",
                position = persistentListOf(),
                concentrations = persistentListOf(),
                capabilities = persistentListOf(),
            ),
        )

        val refreshed = state.withSnapshot(Snapshot())

        assertEquals(emptyList(), refreshed.selectedNodeIds)
        assertNull(refreshed.inspector)
    }
}
