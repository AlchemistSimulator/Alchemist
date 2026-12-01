/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.demo

import it.unibo.alchemist.boundary.modelview.LinksSnapshot
import it.unibo.alchemist.boundary.modelview.NodeDetails
import it.unibo.alchemist.boundary.modelview.SimulationSnapshot
import it.unibo.alchemist.boundary.modelview.SnapshotRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * The simulation the demo pretends to run, starting from [initial], which holds every detail:
 * each change is published holding only what the request asks for.
 */
internal class DemoWorld(initial: SimulationSnapshot) {
    private val full = MutableStateFlow(initial)
    private val request = MutableStateFlow(SnapshotRequest())
    private val published = MutableStateFlow<SimulationSnapshot?>(initial.answering(request.value))

    /** The latest snapshot, as the request asks for it. */
    val snapshots: StateFlow<SimulationSnapshot?> = published.asStateFlow()

    /** The simulation now, with every detail. */
    val current: SimulationSnapshot get() = full.value

    /** Makes the snapshots hold what [request] asks for, starting from a new one. */
    fun ask(request: SnapshotRequest) {
        this.request.value = request
        publish()
    }

    /** Applies [change] to the simulation, and publishes the result. */
    fun update(change: (SimulationSnapshot) -> SimulationSnapshot) {
        full.update(change)
        publish()
    }

    private fun publish() {
        published.value = full.value.answering(request.value)
    }

    private companion object {
        /** This snapshot holding only what [request] asks for. */
        fun SimulationSnapshot.answering(request: SnapshotRequest): SimulationSnapshot = copy(
            nodes = nodes.map { node ->
                val contents = node.details?.contents.orEmpty()
                node.copy(
                    values = request.values.takeIf { it.isNotEmpty() }?.let { names ->
                        contents.filter { it.molecule in names }.associate { it.molecule to it.value }
                    },
                    details = node.details?.takeIf { node.id in request.details.nodes }?.let { details ->
                        NodeDetails(
                            contents = details.contents.takeIf { request.details.contents },
                            reactions = details.reactions.takeIf { request.details.reactions },
                            properties = details.properties.takeIf { request.details.properties },
                        )
                    },
                )
            },
            links = request.maxLinks?.let { max -> links?.let { LinksSnapshot(it.links.take(max), it.total) } },
            environmentReactions = environmentReactions.takeIf { request.environmentReactions },
        )
    }
}
