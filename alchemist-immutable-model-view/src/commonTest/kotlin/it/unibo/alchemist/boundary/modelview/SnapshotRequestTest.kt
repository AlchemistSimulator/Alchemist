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

class SnapshotRequestTest {
    @Test
    fun `adding requests asks for what either asks for`() {
        val first = SnapshotRequest(values = setOf("a"), maxLinks = 10)
        val second = SnapshotRequest(values = setOf("b"), environmentReactions = true)
        assertEquals(
            SnapshotRequest(
                values = setOf("a", "b"),
                maxLinks = 10,
                environmentReactions = true,
            ),
            first + second,
        )
    }

    @Test
    fun `adding requests keeps the larger link budget`() {
        assertEquals(20, (SnapshotRequest(maxLinks = 20) + SnapshotRequest(maxLinks = 10)).maxLinks)
    }

    @Test
    fun `the empty request adds nothing`() {
        val request = SnapshotRequest(
            values = setOf("a"),
            details = NodeDetailsRequest(nodes = setOf(1), reactions = false),
            maxLinks = 3,
        )
        assertEquals(request, request + SnapshotRequest())
        assertEquals(request, SnapshotRequest() + request)
    }

    @Test
    fun `detailed nodes are merged with the parts either asks for`() {
        val merged = NodeDetailsRequest(nodes = setOf(1), contents = false, reactions = false) +
            NodeDetailsRequest(nodes = setOf(2), contents = false, properties = false)
        assertEquals(NodeDetailsRequest(nodes = setOf(1, 2), contents = false), merged)
    }
}
