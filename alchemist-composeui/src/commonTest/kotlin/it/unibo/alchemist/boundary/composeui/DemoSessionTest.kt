/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui

import it.unibo.alchemist.boundary.composeui.demo.DemoSession
import it.unibo.alchemist.boundary.composeui.demo.DemoSnapshots
import it.unibo.alchemist.boundary.composeui.model.AlchemistUiState
import it.unibo.alchemist.boundary.composeui.model.InspectorState.SingleNode
import it.unibo.alchemist.boundary.composeui.model.Labeled
import it.unibo.alchemist.boundary.composeui.model.drag.NodePositionUpdate
import it.unibo.alchemist.boundary.composeui.util.TestControllers.catchUp
import it.unibo.alchemist.boundary.composeui.util.TestControllers.syncedDemo
import it.unibo.alchemist.boundary.composeui.view.state.ComposeUiStateStore
import it.unibo.alchemist.boundary.modelview.ConcentrationSnapshot
import it.unibo.alchemist.boundary.modelview.MoleculeRequest
import it.unibo.alchemist.boundary.modelview.NodeIdsRequest
import it.unibo.alchemist.boundary.modelview.NodeRequest
import it.unibo.alchemist.boundary.modelview.RegionRequest
import it.unibo.alchemist.boundary.modelview.Snapshot
import it.unibo.alchemist.boundary.modelview.SnapshotRequest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.test.runTest

class DemoSessionTest {
    private val session = DemoSession(ComposeUiStateStore(AlchemistUiState()))

    private val snapshot: Snapshot get() = checkNotNull(session.snapshots.value)

    @Test
    fun `snapshots hold only what the request asks for`() {
        assertTrue(snapshot.nodes.isEmpty())
        assertNull(snapshot.links)
        session.request(
            SnapshotRequest(
                region = RegionRequest(node = NodeRequest(links = true)),
                nodes = NodeIdsRequest(setOf(1), NodeRequest(molecules = MoleculeRequest.All)),
            ),
        )
        assertEquals(listOf(1), snapshot.nodes.filter { it.molecules != null }.map { it.id })
        assertNull(snapshot.nodes.first().reactions)
        assertEquals(DemoSnapshots.initial.links, snapshot.links)
    }

    @Test
    fun `a set molecule keeps its place if there, and goes last otherwise`() = runTest {
        session.request(inspecting(1))
        session.nodes.setConcentration(listOf(1), "signal", "5")
        session.nodes.setConcentration(listOf(1), "extra", "text")
        val molecules = checkNotNull(snapshot.nodes.first { it.id == 1 }.molecules)
        assertEquals(listOf("signal", "gradient", "extra"), molecules.map { it.name })
        assertEquals(ConcentrationSnapshot.of(5.0), molecules[0].concentration)
        assertEquals(ConcentrationSnapshot.of("text"), molecules[2].concentration)
    }

    @Test
    fun `clones get new ids, the molecules of their originals, and the given positions`() = runTest {
        session.request(inspecting(1, 6))
        session.nodes.clone(listOf(NodePositionUpdate(1, persistentListOf(5.0, 6.0))))
        val (original, clone) = listOf(1, 6).map { id -> snapshot.nodes.single { it.id == id } }
        assertEquals(original.copy(id = clone.id, coordinates = listOf(5.0, 6.0)), clone)
    }

    @Test
    fun `deleted nodes take their links with them`() = runTest {
        session.request(SnapshotRequest(region = RegionRequest(node = NodeRequest(links = true))))
        session.nodes.delete(listOf(3))
        assertTrue(snapshot.nodes.none { it.id == 3 })
        assertTrue(checkNotNull(snapshot.links).links.none { it.from == 3 || it.to == 3 })
    }

    @Test
    fun `the inspector shows the molecules of the selected node, as the simulation sends them`() = runTest {
        val controller = syncedDemo()
        controller.edits.selection.select(listOf(1))
        catchUp()
        controller.session.nodes.setConcentration(listOf(1), "extra", "4")
        catchUp()
        val inspector = assertIs<SingleNode>(controller.store.state.inspector)
        assertEquals(Labeled<Any?>("extra", ConcentrationSnapshot.of(4.0)), inspector.concentrations.last())
    }

    private companion object {
        /** Everything about the nodes [ids]. */
        fun inspecting(vararg ids: Int) = SnapshotRequest(
            nodes = NodeIdsRequest(
                ids.toSet(),
                NodeRequest(molecules = MoleculeRequest.All, reactions = true, properties = true),
            ),
        )
    }
}
