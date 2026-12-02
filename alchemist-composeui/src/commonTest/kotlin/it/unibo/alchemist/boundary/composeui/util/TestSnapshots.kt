/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.util

import it.unibo.alchemist.boundary.composeui.model.AlchemistUiState
import it.unibo.alchemist.boundary.modelview.ContentSnapshot
import it.unibo.alchemist.boundary.modelview.NodeDetails
import it.unibo.alchemist.boundary.modelview.NodeSnapshot
import it.unibo.alchemist.boundary.modelview.ReactionSnapshot
import it.unibo.alchemist.boundary.modelview.SimulationSnapshot

/**
 * Snapshots built by hand, for the tests of the UI state.
 */
internal object TestSnapshots {
    /** Node [id] at [coordinates], with details only if [contents] or [reactions] are given. */
    fun node(
        id: Int,
        vararg coordinates: Double,
        contents: List<ContentSnapshot>? = null,
        reactions: List<String>? = null,
    ): NodeSnapshot = NodeSnapshot(
        id = id,
        coordinates = coordinates.toList(),
        details = NodeDetails(
            contents = contents,
            reactions = reactions?.map { ReactionSnapshot(type = it, nextOccurrence = 0.0, executable = true) },
        ).takeIf { contents != null || reactions != null },
    )

    /** The UI showing [nodes], with nothing selected. */
    fun stateOf(vararg nodes: NodeSnapshot): AlchemistUiState =
        AlchemistUiState(snapshot = SimulationSnapshot(nodes = nodes.toList()))
}
