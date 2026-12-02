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
import kotlin.test.assertTrue
import kotlinx.serialization.decodeFromByteArray
import kotlinx.serialization.encodeToByteArray

class SnapshotTest {
    private val snapshot = Snapshot(
        time = 1.5,
        step = 3,
        status = SimulationStatus.PAUSED,
        nodes = listOf(
            NodeSnapshot(
                id = 0,
                coordinates = listOf(0.0, 1.0),
                molecules = listOf(
                    MoleculeSnapshot("distance", ConcentrationSnapshot.of(Double.POSITIVE_INFINITY), "Double"),
                    MoleculeSnapshot("data", ConcentrationSnapshot.of(mapOf("a" to listOf(1, 2))), "LinkedHashMap"),
                ),
                reactions = listOf(
                    ReactionSnapshot(
                        type = "Event",
                        nextOccurrence = Double.POSITIVE_INFINITY,
                        executable = false,
                        meanDelay = 1.0,
                        timeDistribution = "DiracComb[ΔT=1.0]",
                        conditions = listOf("x > 1"),
                        actions = listOf("send"),
                    ),
                ),
            ),
            NodeSnapshot(
                1,
                listOf(2.0, 3.0),
                listOf(MoleculeSnapshot("on", ConcentrationSnapshot.of(true), "Boolean")),
            ),
        ),
        links = listOf(LinkSnapshot(0, 1)),
    )

    @Test
    fun `a snapshot survives JSON, infinite values and nested collections included`() {
        val json = SnapshotFormats.json
        assertEquals(snapshot, json.decodeFromString<Snapshot>(json.encodeToString(snapshot)))
    }

    @Test
    fun `JSON keeps what was asked for but is empty apart from what was not asked for`() {
        val json = SnapshotFormats.json
        val nodes =
            listOf(NodeSnapshot(0, listOf(0.0, 0.0), molecules = emptyList()), NodeSnapshot(1, listOf(1.0, 1.0)))
        val partial = Snapshot(nodes = nodes, environment = EnvironmentSnapshot(reactions = emptyList()))
        assertEquals(partial, json.decodeFromString<Snapshot>(json.encodeToString(partial)))
    }

    @Test
    fun `a snapshot survives ProtoBuf, in fewer bytes than JSON`() {
        val protoBuf = SnapshotFormats.protoBuf
        val bytes = protoBuf.encodeToByteArray(snapshot)
        assertEquals(snapshot, protoBuf.decodeFromByteArray<Snapshot>(bytes))
        assertTrue(bytes.size < SnapshotFormats.json.encodeToString(snapshot).encodeToByteArray().size)
    }
}
