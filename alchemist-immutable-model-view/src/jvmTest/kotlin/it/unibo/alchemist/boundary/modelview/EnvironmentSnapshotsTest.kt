/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.modelview

import it.unibo.alchemist.boundary.modelview.EnvironmentSnapshots.snapshot
import it.unibo.alchemist.boundary.modelview.util.Scenarios
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class EnvironmentSnapshotsTest {
    private val environment = Scenarios.threeNodes()

    private val ids = environment.nodes.current.map { it.id }

    @Test
    fun `by default, a snapshot holds no nodes, no links and no reactions`() {
        val snapshot = environment.snapshot()
        assertTrue(snapshot.nodes.isEmpty())
        assertNull(snapshot.links)
        assertNull(snapshot.environment.reactions)
    }

    @Test
    fun `a region holds the nodes within it, positions only unless asked for more, and all are counted`() {
        val all = environment.snapshot(SnapshotRequest(region = RegionRequest()))
        val positions = listOf(listOf(0.0, 0.0), listOf(1.0, 0.0), listOf(5.0, 5.0))
        assertEquals(positions, all.nodes.map { it.coordinates })
        assertTrue(all.nodes.all { it.molecules == null && it.reactions == null && it.capabilities == null })
        val bounded = environment.snapshot(SnapshotRequest(region = RegionRequest(box(4.0, 6.0))))
        assertEquals(listOf(ids[2]), bounded.nodes.map { it.id })
        assertEquals(3, bounded.nodeCount)
    }

    @Test
    fun `requested molecules are carried by the nodes holding them, empty rather than absent otherwise`() {
        val asked = NodeRequest(molecules = MoleculeRequest.Only(setOf("x")))
        val snapshot = environment.snapshot(SnapshotRequest(region = RegionRequest(node = asked)))
        assertEquals(
            listOf(listOf(MoleculeSnapshot("x", ConcentrationSnapshot.of(3.0), "Double")), emptyList(), emptyList()),
            snapshot.nodes.map { it.molecules },
        )
    }

    @Test
    fun `requested properties are read by the incarnation, NaN where it cannot read them`() {
        val asked = NodeRequest(properties = setOf(PropertyRequest("x", "<value> * 2")))
        val snapshot = environment.snapshot(SnapshotRequest(region = RegionRequest(node = asked)))
        val values = snapshot.nodes.map { node -> checkNotNull(node.properties).single() }
        assertTrue(values.all { it.molecule == "x" && it.property == "<value> * 2" })
        assertEquals(6.0, values[0].value)
        assertTrue(values.drop(1).all { it.value.isNaN() })
        assertTrue(environment.snapshot(SnapshotRequest(region = RegionRequest())).nodes.all { it.properties == null })
    }

    @Test
    fun `nodes asked for by id carry what was asked for, wherever they are`() {
        val asked = NodeRequest(molecules = MoleculeRequest.All, reactions = true)
        val request = SnapshotRequest(
            region = RegionRequest(box(4.0, 6.0)),
            nodes = NodeIdsRequest(setOf(ids[0]), asked),
        )
        val snapshot = environment.snapshot(request)
        assertEquals(listOf(ids[0], ids[2]), snapshot.nodes.map { it.id })
        val first = snapshot.nodes[0]
        assertEquals(listOf(MoleculeSnapshot("x", ConcentrationSnapshot.of(3.0), "Double")), first.molecules)
        val reaction = checkNotNull(first.reactions).single()
        assertEquals(1.0, reaction.meanDelay)
        assertTrue(reaction.timeDistribution.orEmpty().startsWith("DiracComb"))
        assertNull(first.capabilities)
        assertNull(snapshot.nodes[1].reactions)
    }

    @Test
    fun `capabilities are sent by type, with their description`() {
        val asked = NodeRequest(capabilities = true)
        val snapshot = environment.snapshot(SnapshotRequest(region = RegionRequest(node = asked)))
        assertEquals(
            ids.map { listOf(CapabilitySnapshot("ProtelisDevice", "PtDevice$it")) },
            snapshot.nodes.map { it.capabilities },
        )
    }

    @Test
    fun `links are sent once each`() {
        val request = SnapshotRequest(region = RegionRequest(node = NodeRequest(links = true)))
        assertEquals(listOf(LinkSnapshot(ids[0], ids[1])), environment.snapshot(request).links)
    }

    @Test
    fun `the other end of a link leaving the region comes with its position only`() {
        val asked = NodeRequest(molecules = MoleculeRequest.All, links = true)
        val snapshot = environment.snapshot(SnapshotRequest(region = RegionRequest(box(-0.5, 0.5), asked)))
        assertEquals(listOf(LinkSnapshot(ids[0], ids[1])), snapshot.links)
        assertEquals(listOf(ids[0], ids[1]), snapshot.nodes.map { it.id })
        assertEquals(listOf(1.0, 0.0), snapshot.nodes[1].coordinates)
        assertNull(snapshot.nodes[1].molecules)
    }

    @Test
    fun `the reactions of the environment are sent only when asked for`() {
        val snapshot = environment.snapshot(SnapshotRequest(environment = EnvironmentRequest(reactions = true)))
        val reaction = checkNotNull(snapshot.environment.reactions).single()
        assertEquals("EnvironmentTestReaction", reaction.type)
        assertEquals(0.5, reaction.meanDelay)
    }

    private companion object {
        /** The square from ([low], [low]) to ([high], [high]). */
        fun box(low: Double, high: Double) = BoundingBox(min = listOf(low, low), max = listOf(high, high))
    }
}
