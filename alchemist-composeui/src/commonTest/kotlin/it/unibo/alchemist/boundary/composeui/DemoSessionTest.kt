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
import it.unibo.alchemist.boundary.composeui.model.AlchemistUiState
import it.unibo.alchemist.boundary.composeui.model.InspectorState.SingleNode
import it.unibo.alchemist.boundary.composeui.model.Labeled
import it.unibo.alchemist.boundary.composeui.model.drag.NodePositionUpdate
import it.unibo.alchemist.boundary.composeui.util.TestControllers.catchUp
import it.unibo.alchemist.boundary.composeui.util.TestControllers.syncedDemo
import it.unibo.alchemist.boundary.composeui.view.state.ComposeUiStateStore
import it.unibo.alchemist.boundary.modelview.NodeDetailsRequest
import it.unibo.alchemist.boundary.modelview.SimulationSnapshot
import it.unibo.alchemist.boundary.modelview.SnapshotRequest
import it.unibo.alchemist.boundary.modelview.ValueSnapshot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.test.runTest

class DemoSessionTest {
    private val session = DemoSession(ComposeUiStateStore(AlchemistUiState()))

    private val snapshot: SimulationSnapshot get() = checkNotNull(session.snapshots.value)

    @Test
    fun `snapshots hold only what the request asks for`() {
        assertTrue(snapshot.nodes.all { it.details == null })
        assertNull(snapshot.links)
        session.request(SnapshotRequest(details = NodeDetailsRequest(setOf(1), reactions = false), maxLinks = 2))
        assertEquals(listOf(1), snapshot.nodes.filter { it.details != null }.map { it.id })
        assertNull(snapshot.nodes.first().details?.reactions)
        assertEquals(2, snapshot.links?.links?.size)
    }

    @Test
    fun `a set molecule keeps its place if there, and goes last otherwise`() = runTest {
        session.request(SnapshotRequest(details = NodeDetailsRequest(setOf(1))))
        session.nodes.setConcentration(listOf(1), "signal", "5")
        session.nodes.setConcentration(listOf(1), "extra", "text")
        val contents = checkNotNull(snapshot.nodes.first { it.id == 1 }.details?.contents)
        assertEquals(listOf("signal", "gradient", "extra"), contents.map { it.molecule })
        assertEquals(ValueSnapshot.of(5.0), contents[0].value)
        assertEquals(ValueSnapshot.of("text"), contents[2].value)
    }

    @Test
    fun `clones get new ids, the contents of their originals, and the given positions`() = runTest {
        session.request(SnapshotRequest(details = NodeDetailsRequest(setOf(1, 6))))
        session.nodes.clone(listOf(NodePositionUpdate(1, persistentListOf(5.0, 6.0))))
        val (original, clone) = listOf(1, 6).map { id -> snapshot.nodes.single { it.id == id } }
        assertEquals(listOf(5.0, 6.0), clone.coordinates)
        assertEquals(original.details, clone.details)
    }

    @Test
    fun `deleted nodes take their links with them`() = runTest {
        session.request(SnapshotRequest(maxLinks = 10))
        session.nodes.delete(listOf(3))
        assertTrue(snapshot.nodes.none { it.id == 3 })
        assertTrue(checkNotNull(snapshot.links).links.none { it.from == 3 || it.to == 3 })
    }

    @Test
    fun `the inspector shows the contents of the selected node, as the simulation sends them`() = runTest {
        val controller = syncedDemo()
        controller.edits.selection.select(listOf(1))
        catchUp()
        controller.session.nodes.setConcentration(listOf(1), "extra", "4")
        catchUp()
        val inspector = assertIs<SingleNode>(controller.store.state.inspector)
        assertEquals(Labeled<Any?>("extra", ValueSnapshot.of(4.0)), inspector.concentrations.last())
    }
}
