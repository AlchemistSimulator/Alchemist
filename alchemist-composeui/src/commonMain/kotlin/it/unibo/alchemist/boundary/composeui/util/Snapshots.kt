/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.util

import it.unibo.alchemist.boundary.composeui.model.ViewportWorldBounds
import it.unibo.alchemist.boundary.composeui.model.drag.NodePositionUpdate
import it.unibo.alchemist.boundary.modelview.ContentSnapshot
import it.unibo.alchemist.boundary.modelview.LinksSnapshot
import it.unibo.alchemist.boundary.modelview.NodeSnapshot
import it.unibo.alchemist.boundary.modelview.ReactionSnapshot
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

/**
 * Helpers over the parts of snapshots: nodes, links and reactions.
 */
internal object Snapshots {
    /** The contents of this node; empty if not sent. */
    val NodeSnapshot.contents: List<ContentSnapshot> get() = details?.contents.orEmpty()

    /** Whether only some of the links were sent. */
    val LinksSnapshot.isSampled: Boolean get() = links.size < total

    /** The first coordinate. */
    val NodeSnapshot.x: Double get() = coordinates[0]

    /** The second coordinate. */
    val NodeSnapshot.y: Double get() = coordinates[1]

    /** This node moved by [deltaX] and [deltaY] on the plane, as a position to send to the simulation. */
    fun NodeSnapshot.movedBy(deltaX: Double, deltaY: Double): NodePositionUpdate = NodePositionUpdate(
        nodeId = id,
        coordinates = coordinates.mapIndexed { index, coordinate ->
            coordinate + when (index) {
                0 -> deltaX
                1 -> deltaY
                else -> 0.0
            }
        }.toImmutableList(),
    )

    /** These reactions as text, in the order they run. */
    fun List<ReactionSnapshot>.texts(): ImmutableList<String> =
        sortedBy(ReactionSnapshot::nextOccurrence).map(ReactionSnapshot::text).toImmutableList()

    /** The smallest box containing these nodes on the plane, or `null` if there are none. */
    fun List<NodeSnapshot>.toWorldBounds(): ViewportWorldBounds? = takeIf { isNotEmpty() }?.let { nodes ->
        ViewportWorldBounds(
            minX = nodes.minOf { it.x },
            maxX = nodes.maxOf { it.x },
            minY = nodes.minOf { it.y },
            maxY = nodes.maxOf { it.y },
        )
    }
}
