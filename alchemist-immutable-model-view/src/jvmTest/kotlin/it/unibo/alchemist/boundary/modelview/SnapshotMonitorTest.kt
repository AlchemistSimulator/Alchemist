/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.modelview

import it.unibo.alchemist.boundary.modelview.util.Scenarios
import it.unibo.alchemist.model.positions.Euclidean2DPosition
import it.unibo.alchemist.test.startSimulation
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking

class SnapshotMonitorTest {
    private val simulation = Scenarios.threeNodes().simulation

    @Test
    fun `due steps are published, and the end always is`() {
        val monitor = monitor { _, step -> step % 2 == 0L }
        val published = mutableListOf<Long?>()
        simulation.startSimulation(atEachStep = { _, _, _, _ -> published += monitor.snapshots.value?.step }, steps = 5)
        assertEquals(listOf<Long?>(0L, 2L, 2L, 4L, 4L), published)
        assertEquals(SimulationStatus.TERMINATED, monitor.snapshots.value?.status)
        assertEquals(simulation.step, monitor.snapshots.value?.step)
    }

    @Test
    fun `a new request is answered before the next step, even if it is not due`() {
        val monitor = monitor { _, _ -> false }
        val answered = mutableListOf<Boolean>()
        simulation.startSimulation(
            atEachStep = { _, _, _, _ ->
                if (answered.size == 2) {
                    monitor.request = VALUES
                }
                answered += monitor.hasValues
            },
            steps = 5,
        )
        assertEquals(listOf(false, false, false, true, true), answered)
    }

    @Test
    fun `once the simulation is over, a new request is answered at once`() {
        val monitor = monitor { _, _ -> false }
        simulation.startSimulation(steps = 1)
        monitor.request = VALUES
        assertTrue(monitor.hasValues)
    }

    @Test
    fun `a refresh completes with a snapshot taken after it, or with none before the start`() {
        val monitor = monitor { _, _ -> false }
        val early = monitor.refresh()
        assertTrue(early.isCompleted)
        assertNull(runBlocking { early.await() })
        simulation.startSimulation(steps = 1)
        val refreshed = monitor.refresh()
        assertTrue(refreshed.isCompleted)
        assertEquals(monitor.snapshots.value, runBlocking { refreshed.await() })
    }

    private fun monitor(isDue: (Double, Long) -> Boolean) =
        SnapshotMonitor<Any, Euclidean2DPosition>(isDue = isDue).also(simulation::addOutputMonitor)

    private val SnapshotMonitor<*, *>.hasValues: Boolean
        get() = snapshots.value?.nodes.orEmpty().any { it.molecules != null }

    private companion object {
        val VALUES = SnapshotRequest(
            region = RegionRequest(node = NodeRequest(molecules = MoleculeRequest.Only(setOf("x")))),
        )
    }
}
