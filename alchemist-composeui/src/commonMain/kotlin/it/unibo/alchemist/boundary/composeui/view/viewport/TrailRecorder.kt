/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.viewport

import it.unibo.alchemist.boundary.composeui.effect.TrailPoint
import it.unibo.alchemist.boundary.modelview.Snapshot

/**
 * Records where the nodes of the snapshots were, and what they carried, for the effects that look back in time.
 * Each node keeps at most [limit] moments, so that long looks back do not fill the memory, and the moments kept
 * can be spaced apart, so that long looks back stay cheap to draw.
 */
internal class TrailRecorder(private val limit: Int = DEFAULT_LIMIT) {
    private val recorded = mutableMapOf<Int, ArrayDeque<TrailPoint>>()

    /** The moments recorded, by node id, from the oldest to the latest. */
    val trails: Map<Int, List<TrailPoint>> = recorded

    /**
     * Adds [snapshot], keeping the moments from [lookBack] before it; with no look back, keeps nothing.
     * A snapshot earlier than the latest recorded, as after a restart, starts again; one of the same time
     * replaces it, as the same moment may be sent again with more or less in it.
     * The latest moment is always kept; the others are at least [spacing] apart in time, as the latest is
     * replaced by the next one unless it is that far from the moment before it.
     */
    fun record(snapshot: Snapshot?, lookBack: Double, spacing: Double = 0.0) {
        val latest = recorded.values.mapNotNull { it.lastOrNull()?.time }.maxOrNull()
        if (snapshot == null || lookBack <= 0.0 || (latest != null && snapshot.time < latest)) {
            recorded.clear()
        }
        if (snapshot != null && lookBack > 0.0) {
            snapshot.nodes.forEach { node ->
                val trail = recorded.getOrPut(node.id) { ArrayDeque() }
                val tooClose = trail.size >= 2 && trail.last().time - trail[trail.size - 2].time < spacing
                if (trail.lastOrNull()?.time == snapshot.time || tooClose) {
                    trail.removeLast()
                }
                trail.addLast(TrailPoint(snapshot.time, node))
            }
            val oldest = snapshot.time - lookBack
            recorded.values.forEach { trail ->
                while (trail.isNotEmpty() && (trail.first().time < oldest || trail.size > limit)) {
                    trail.removeFirst()
                }
            }
            recorded.values.removeAll { it.isEmpty() }
        }
    }

    private companion object {
        const val DEFAULT_LIMIT = 1_000
    }
}
