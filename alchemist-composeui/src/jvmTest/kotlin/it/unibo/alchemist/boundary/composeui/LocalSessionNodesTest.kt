/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui

import it.unibo.alchemist.boundary.composeui.model.AlchemistUiState
import it.unibo.alchemist.boundary.composeui.model.drag.NodePositionUpdate
import it.unibo.alchemist.boundary.composeui.util.TestSimulations
import it.unibo.alchemist.boundary.composeui.util.TestSimulations.runningInBackground
import it.unibo.alchemist.boundary.composeui.view.state.ComposeUiStateStore
import it.unibo.alchemist.boundary.modelview.ConcentrationSnapshot
import it.unibo.alchemist.boundary.modelview.MoleculeRequest
import it.unibo.alchemist.boundary.modelview.NodeIdsRequest
import it.unibo.alchemist.boundary.modelview.NodeRequest
import it.unibo.alchemist.boundary.modelview.RegionRequest
import it.unibo.alchemist.boundary.modelview.SnapshotRequest
import it.unibo.alchemist.model.molecules.SimpleMolecule
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.test.runTest

class LocalSessionNodesTest {
    private val store = ComposeUiStateStore(AlchemistUiState())

    @Test
    fun `a set value is parsed by the incarnation, reaches every node, and is sent`() = runTest {
        val simulation = TestSimulations.ticking(0.0 to 0.0, 1.0 to 1.0)
        val nodes = simulation.environment.nodes.current
        val session = LocalSession(simulation, store)
        val values = NodeRequest(molecules = MoleculeRequest.Only(setOf("x")))
        session.request(SnapshotRequest(region = RegionRequest(node = values)))
        simulation.runningInBackground {
            // Protelis runs the value as a program.
            session.nodes.setConcentration(nodes.map { it.id }, "x", "2 + 1")
        }
        nodes.forEach { assertEquals(3.0, it[MOLECULE].getOrNull()) }
        val sent = checkNotNull(session.snapshots.value).nodes.map { node -> node.molecules?.single()?.concentration }
        assertEquals(listOf(ConcentrationSnapshot.of(3.0), ConcentrationSnapshot.of(3.0)), sent)
    }

    @Test
    fun `removing a molecule skips the nodes without it`() = runTest {
        val simulation = TestSimulations.ticking(0.0 to 0.0, 1.0 to 1.0)
        val (withMolecule, without) = simulation.environment.nodes.current.toList()
        val session = LocalSession(simulation, store)
        simulation.runningInBackground {
            session.nodes.setConcentration(listOf(withMolecule.id), "x", "1")
            session.nodes.removeMolecule(listOf(withMolecule.id, without.id), "x")
        }
        assertFalse(MOLECULE in withMolecule)
        assertFalse(MOLECULE in without)
        assertNull(store.state.controls.dialog)
    }

    @Test
    fun `an edit that fails returns why and leaves the simulation running`() = runTest {
        val simulation = TestSimulations.ticking(0.0 to 0.0)
        val session = LocalSession(simulation, store)
        simulation.runningInBackground {
            assertTrue(session.nodes.setConcentration(listOf(MISSING_NODE), "x", "1").isFailure)
            // Typing in the large editor sends a value at each key, so a failure must not open a dialog.
            assertNull(store.state.controls.dialog)
            session.transport.step()
            assertTrue(simulation.step > 0)
        }
    }

    @Test
    fun `only the requested nodes are sent with their reactions`() = runTest {
        val simulation = TestSimulations.ticking(0.0 to 0.0, 1.0 to 1.0)
        val (first, second) = simulation.environment.nodes.current.toList()
        val session = LocalSession(simulation, store)
        session.request(SnapshotRequest(nodes = NodeIdsRequest(setOf(first.id), NodeRequest(reactions = true))))
        simulation.runningInBackground {
            session.transport.step()
        }
        val sent = checkNotNull(session.snapshots.value).nodes.associate { it.id to it.reactions }
        assertEquals(first.reactions.current.size, sent[first.id]?.size)
        assertNull(sent[second.id])
    }

    @Test
    fun `moved nodes are sent at their new positions`() = runTest {
        val simulation = TestSimulations.ticking(0.0 to 0.0, 2.0 to 3.0)
        val environment = simulation.environment
        val (first, second) = environment.nodes.current.sortedBy { environment.currentPositionOf(it).x }
        val session = LocalSession(simulation, store)
        session.request(EVERY_NODE)
        simulation.runningInBackground {
            session.nodes.move(
                listOf(
                    NodePositionUpdate(first.id, persistentListOf(1.5, -2.0)),
                    NodePositionUpdate(second.id, persistentListOf(3.5, 1.0)),
                ),
            )
        }
        assertEquals(listOf(1.5, -2.0), environment.currentPositionOf(first).coordinates.toList())
        val sent = checkNotNull(session.snapshots.value).nodes.associate { it.id to it.coordinates }
        assertEquals(mapOf(first.id to listOf(1.5, -2.0), second.id to listOf(3.5, 1.0)), sent)
    }

    @Test
    fun `a clone has the molecules of its original, at the given position`() = runTest {
        val simulation = TestSimulations.ticking(0.0 to 0.0)
        val environment = simulation.environment
        val original = environment.nodes.current.single()
        val session = LocalSession(simulation, store)
        simulation.runningInBackground {
            session.nodes.setConcentration(listOf(original.id), "x", "1")
            session.nodes.clone(listOf(NodePositionUpdate(original.id, persistentListOf(4.0, 5.0))))
        }
        val clone = environment.nodes.current.single { it.id != original.id }
        assertEquals(listOf(4.0, 5.0), environment.currentPositionOf(clone).coordinates.toList())
        assertEquals(original[MOLECULE].getOrNull(), clone[MOLECULE].getOrNull())
    }

    @Test
    fun `deleted nodes leave the simulation and, once sent, the selection`() = runTest {
        val simulation = TestSimulations.ticking(0.0 to 0.0, 1.0 to 1.0)
        val environment = simulation.environment
        val (deleted, kept) = environment.nodes.current.toList()
        val session = LocalSession(simulation, store)
        session.request(EVERY_NODE)
        val selected = simulation.runningInBackground {
            session.transport.step()
            val before = AlchemistUiState()
                .withSnapshot(checkNotNull(session.snapshots.value))
                .withSelection(listOf(deleted.id, kept.id))
            session.nodes.delete(listOf(deleted.id))
            before.withSnapshot(checkNotNull(session.snapshots.value)).selectedNodeIds
        }
        assertEquals(listOf(kept), environment.nodes.current.toList())
        assertEquals(listOf(kept.id), selected)
    }

    private companion object {
        const val MISSING_NODE = 42
        val MOLECULE = SimpleMolecule("x")

        /** Every node, with its position only. */
        val EVERY_NODE = SnapshotRequest(region = RegionRequest())
    }
}
