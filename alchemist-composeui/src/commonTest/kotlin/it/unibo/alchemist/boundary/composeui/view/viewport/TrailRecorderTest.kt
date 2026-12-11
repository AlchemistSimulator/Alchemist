/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.viewport

import it.unibo.alchemist.boundary.modelview.NodeSnapshot
import it.unibo.alchemist.boundary.modelview.Snapshot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TrailRecorderTest {
    @Test
    fun `each node keeps the moments within the look back, oldest first`() {
        val recorder = TrailRecorder()
        listOf(0.0, 1.0, 2.0, 3.0).forEach { recorder.record(at(it, 0, 1), lookBack = 1.5) }
        assertEquals(listOf(2.0, 3.0), recorder.trails.getValue(0).map { it.time })
        assertEquals(
            listOf(listOf(2.0, 1.0), listOf(3.0, 1.0)),
            recorder.trails.getValue(1).map { it.node.coordinates },
        )
    }

    @Test
    fun `nodes no longer seen are forgotten once their moments are too old`() {
        val recorder = TrailRecorder()
        recorder.record(at(0.0, 0, 1), lookBack = 1.0)
        recorder.record(at(5.0, 0), lookBack = 1.0)
        assertEquals(setOf(0), recorder.trails.keys)
    }

    @Test
    fun `the same moment sent again replaces the one recorded, and an earlier one starts again`() {
        val recorder = TrailRecorder()
        recorder.record(at(1.0, 0), lookBack = 10.0)
        recorder.record(at(1.0, 0), lookBack = 10.0)
        assertEquals(1, recorder.trails.getValue(0).size)
        recorder.record(at(4.0, 0), lookBack = 10.0)
        recorder.record(at(0.5, 0), lookBack = 10.0)
        assertEquals(listOf(0.5), recorder.trails.getValue(0).map { it.time })
    }

    @Test
    fun `with no look back, or no snapshot, nothing is kept`() {
        val recorder = TrailRecorder()
        recorder.record(at(1.0, 0), lookBack = 10.0)
        recorder.record(at(2.0, 0), lookBack = 0.0)
        assertTrue(recorder.trails.isEmpty())
        recorder.record(at(3.0, 0), lookBack = 10.0)
        recorder.record(null, lookBack = 10.0)
        assertTrue(recorder.trails.isEmpty())
    }

    @Test
    fun `each node keeps at most as many moments as the limit`() {
        val recorder = TrailRecorder(limit = 3)
        (1..10).forEach { recorder.record(at(it.toDouble(), 0), lookBack = 100.0) }
        assertEquals(listOf(8.0, 9.0, 10.0), recorder.trails.getValue(0).map { it.time })
    }

    @Test
    fun `the moments kept are spaced apart, but the latest is always there`() {
        val recorder = TrailRecorder()
        (0..6).forEach { recorder.record(at(it.toDouble(), 0), lookBack = 100.0, spacing = 2.0) }
        assertEquals(listOf(0.0, 2.0, 4.0, 6.0), recorder.trails.getValue(0).map { it.time })
        recorder.record(at(7.0, 0), lookBack = 100.0, spacing = 2.0)
        assertEquals(listOf(0.0, 2.0, 4.0, 6.0, 7.0), recorder.trails.getValue(0).map { it.time })
    }

    /** A snapshot at [time] of the nodes [ids], each at (time, id). */
    private fun at(time: Double, vararg ids: Int) = Snapshot(
        time = time,
        nodes = ids.map { NodeSnapshot(id = it, coordinates = listOf(time, it.toDouble())) },
    )
}
