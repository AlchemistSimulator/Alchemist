/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.model

import androidx.compose.runtime.Immutable
import it.unibo.alchemist.boundary.composeui.model.InspectorState.SingleNode
import it.unibo.alchemist.boundary.composeui.model.drag.NodePositionUpdate
import it.unibo.alchemist.boundary.modelview.ContentSnapshot
import it.unibo.alchemist.boundary.modelview.NodeSnapshot
import it.unibo.alchemist.boundary.modelview.ReactionSnapshot
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

/**
 * A node projected in the central viewport.
 *
 * @property id the node id.
 * @property coordinates the node position; only the first two are drawn.
 * @property metadata extra details about the node, such as its properties.
 * @property concentrations the node contents, by molecule, sent only for detailed nodes.
 * @property reactions the reactions as text, sent only for detailed nodes, as they are costly.
 * `null` means not sent, not that the node has no reactions, which is an empty list.
 */
@Immutable
internal data class ViewportNode(
    val id: Int,
    val coordinates: ImmutableList<Double>,
    val metadata: ImmutableList<Labeled<Any?>> = persistentListOf(),
    val concentrations: ImmutableList<ContentSnapshot> = persistentListOf(),
    val reactions: ImmutableList<String>? = null,
) {
    init {
        require(coordinates.size >= 2) {
            "Viewport nodes require at least two coordinates."
        }
    }

    /** The inspector view of this node. */
    internal fun toInspectorState(): SingleNode = SingleNode(
        nodeId = id,
        subtitle = "Live node snapshot",
        position = persistentListOf(Labeled("X", coordinates[0]), Labeled("Y", coordinates[1])),
        concentrations = concentrations.map { Labeled<Any?>(it.molecule, it.value) }.toImmutableList(),
        metadata = metadata,
        reactions = reactions,
    )

    /** The current position, to send back to the simulation. */
    internal fun toPositionUpdate(): NodePositionUpdate = NodePositionUpdate(id, coordinates)

    /** This node moved by [deltaX] and [deltaY] on the plane. */
    internal fun translate(deltaX: Double, deltaY: Double): ViewportNode = copy(
        coordinates = coordinates.mapIndexed { index, coordinate ->
            coordinate + when (index) {
                0 -> deltaX
                1 -> deltaY
                else -> 0.0
            }
        }.toImmutableList(),
    )

    internal companion object {
        /** The node of [snapshot], with its details if sent: reactions in the order they run. */
        fun of(snapshot: NodeSnapshot): ViewportNode = ViewportNode(
            id = snapshot.id,
            coordinates = snapshot.coordinates.toImmutableList(),
            metadata = snapshot.details?.properties.orEmpty()
                .map { Labeled<Any?>("Property", it) }
                .toImmutableList(),
            concentrations = snapshot.details?.contents.orEmpty().toImmutableList(),
            reactions = snapshot.details?.reactions?.texts(),
        )

        /** These reactions as text, in the order they run. */
        fun List<ReactionSnapshot>.texts(): ImmutableList<String> =
            sortedBy(ReactionSnapshot::nextOccurrence).map(ReactionSnapshot::text).toImmutableList()
    }
}
