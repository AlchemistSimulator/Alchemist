/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.demo

import it.unibo.alchemist.boundary.modelview.EnvironmentSnapshot
import it.unibo.alchemist.boundary.modelview.MoleculeRequest
import it.unibo.alchemist.boundary.modelview.NodeRequest
import it.unibo.alchemist.boundary.modelview.NodeSnapshot
import it.unibo.alchemist.boundary.modelview.PropertySnapshot
import it.unibo.alchemist.boundary.modelview.Snapshot
import it.unibo.alchemist.boundary.modelview.SnapshotRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * The simulation the demo pretends to run, starting from [initial], which holds every detail:
 * each change is published holding only what the request asks for.
 */
internal class DemoWorld(initial: Snapshot) {
    private val full = MutableStateFlow(initial)
    private val request = MutableStateFlow(SnapshotRequest())
    private val published = MutableStateFlow<Snapshot?>(initial.answering(request.value))

    /** The latest snapshot, as the request asks for it. */
    val snapshots: StateFlow<Snapshot?> = published.asStateFlow()

    /** The simulation now, with every detail. */
    val current: Snapshot get() = full.value

    /** Makes the snapshots hold what [request] asks for, starting from a new one. */
    fun ask(request: SnapshotRequest) {
        this.request.value = request
        publish()
    }

    /** Applies [change] to the simulation, and publishes the result. */
    fun update(change: (Snapshot) -> Snapshot) {
        full.update(change)
        publish()
    }

    private fun publish() {
        published.value = full.value.answering(request.value)
    }

    private companion object {
        /** This snapshot holding only what [request] asks for. */
        fun Snapshot.answering(request: SnapshotRequest): Snapshot {
            val requests = nodes
                .mapNotNull { node -> request.nodeRequest(node.id, node.coordinates)?.let { node.id to it } }
                .toMap()
            val linked = requests.filterValues(NodeRequest::links).keys
            val sent = links.orEmpty().filter { it.from in linked || it.to in linked }
            val ends = sent.flatMap { listOf(it.from, it.to) }.toSet()
            return copy(
                nodeCount = nodes.size,
                nodes = nodes
                    .filter { it.id in requests || it.id in ends }
                    .map { node -> node.answering(requests[node.id] ?: NodeRequest()) },
                links = sent.takeIf { request.asksForLinks },
                environment = EnvironmentSnapshot(environment.reactions.takeIf { request.environment.reactions }),
            )
        }

        /** This node carrying only what [request] asks for; with no incarnation, no property can be read. */
        fun NodeSnapshot.answering(request: NodeRequest): NodeSnapshot = copy(
            molecules = molecules
                ?.filter { it.name in request.molecules }
                ?.takeIf { request.molecules != MoleculeRequest.NONE },
            properties = request.properties
                .takeIf { it.isNotEmpty() }
                ?.map { (molecule, property) -> PropertySnapshot(molecule, property, Double.NaN) },
            reactions = reactions.takeIf { request.reactions },
            capabilities = capabilities.takeIf { request.capabilities },
        )
    }
}
