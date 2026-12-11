/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.modelview

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SnapshotRequestTest {
    private val box = BoundingBox(min = listOf(0.0, 0.0), max = listOf(1.0, 1.0))

    @Test
    fun `adding requests asks for what either asks for`() {
        val first = SnapshotRequest(
            region = RegionRequest(box, NodeRequest(molecules = MoleculeRequest.Only(setOf("a")))),
            environment = EnvironmentRequest(reactions = true),
        )
        val second = SnapshotRequest(
            region = RegionRequest(BoundingBox(listOf(-1.0, 0.5), listOf(0.5, 2.0)), NodeRequest(links = true)),
        )
        assertEquals(
            SnapshotRequest(
                region = RegionRequest(
                    BoundingBox(listOf(-1.0, 0.0), listOf(1.0, 2.0)),
                    NodeRequest(molecules = MoleculeRequest.Only(setOf("a")), links = true),
                ),
                environment = EnvironmentRequest(reactions = true),
            ),
            first + second,
        )
    }

    @Test
    fun `a region without bounds covers the whole space, also once added`() {
        val whole = RegionRequest()
        assertTrue(listOf(1e9, -1e9) in whole)
        assertNull((whole + RegionRequest(box)).bounds)
        assertNull((RegionRequest(box) + whole).bounds)
    }

    @Test
    fun `every molecule wins over some, and some add up`() {
        assertEquals(MoleculeRequest.All, MoleculeRequest.Only(setOf("a")) + MoleculeRequest.All)
        assertEquals(
            MoleculeRequest.Only(setOf("a", "b")),
            MoleculeRequest.Only(setOf("a")) + MoleculeRequest.Only(setOf("b")),
        )
        assertFalse("a" in MoleculeRequest.NONE)
    }

    @Test
    fun `properties asked for by either are asked for`() {
        val first = NodeRequest(properties = setOf(PropertyRequest("a", "p")))
        val second = NodeRequest(properties = setOf(PropertyRequest("a", "q"), PropertyRequest("a", "p")))
        assertEquals(
            NodeRequest(properties = setOf(PropertyRequest("a", "p"), PropertyRequest("a", "q"))),
            first + second,
        )
    }

    @Test
    fun `the empty request adds nothing`() {
        val request = SnapshotRequest(
            region = RegionRequest(box, NodeRequest(reactions = true)),
            nodes = NodeIdsRequest(setOf(1), NodeRequest(molecules = MoleculeRequest.All)),
        )
        assertEquals(request, request + SnapshotRequest())
        assertEquals(request, SnapshotRequest() + request)
    }

    @Test
    fun `nodes by id are merged with what either asks for, ignoring requests with no nodes`() {
        val merged =
            NodeIdsRequest(setOf(1), NodeRequest(reactions = true)) +
                NodeIdsRequest(setOf(2), NodeRequest(links = true))
        assertEquals(NodeIdsRequest(setOf(1, 2), NodeRequest(reactions = true, links = true)), merged)
        assertEquals(merged, merged + NodeIdsRequest(node = NodeRequest(capabilities = true)))
    }

    @Test
    fun `a node carries what the region and its id ask for`() {
        val request = SnapshotRequest(
            region = RegionRequest(box, NodeRequest(links = true)),
            nodes = NodeIdsRequest(setOf(1, 2), NodeRequest(reactions = true)),
        )
        assertEquals(NodeRequest(reactions = true, links = true), request.nodeRequest(1, listOf(0.5, 0.5)))
        assertEquals(NodeRequest(reactions = true), request.nodeRequest(2, listOf(5.0, 5.0)))
        assertEquals(NodeRequest(links = true), request.nodeRequest(3, listOf(1.0, 0.0)))
        assertNull(request.nodeRequest(3, listOf(5.0, 5.0)))
        assertTrue(request.asksForLinks)
        assertFalse(SnapshotRequest(nodes = NodeIdsRequest(node = NodeRequest(links = true))).asksForLinks)
    }

    @Test
    fun `a box bounds only the dimensions it has`() {
        assertTrue(listOf(0.5, 0.5, 100.0) in box)
        assertFalse(listOf(0.5) in box)
        assertFalse(listOf(2.0, 0.5, 0.0) in box)
    }
}
