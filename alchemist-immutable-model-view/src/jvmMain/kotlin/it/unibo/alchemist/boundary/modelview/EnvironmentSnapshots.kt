/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.modelview

import it.unibo.alchemist.core.SimulationState
import it.unibo.alchemist.model.Environment
import it.unibo.alchemist.model.Incarnation
import it.unibo.alchemist.model.Molecule
import it.unibo.alchemist.model.Node
import it.unibo.alchemist.model.Position
import it.unibo.alchemist.model.Reaction
import it.unibo.alchemist.model.TimeDistributedReaction

/** Builds snapshots of a running simulation. */
object EnvironmentSnapshots {
    /**
     * This environment at [time] and [step], holding what [request] asks for.
     * Call it on the simulation thread, between two steps, so that every part refers to the same moment.
     */
    fun <T, P : Position<P>> Environment<T, P>.snapshot(
        request: SnapshotRequest = SnapshotRequest(),
        time: Double = simulation.currentTime.toDouble(),
        step: Long = simulation.step,
    ): Snapshot {
        val positioned = nodes.current.map { it to currentPositionOf(it).coordinates.toList() }
        val requests = positioned
            .mapNotNull { (node, coordinates) -> request.nodeRequest(node.id, coordinates)?.let { node.id to it } }
            .toMap()
        val links = when {
            request.asksForLinks -> linksOf(nodes.current.filter { requests[it.id]?.links == true })
            else -> null
        }
        val ends = links.orEmpty().flatMap { listOf(it.from, it.to) }.toSet()
        val molecules = HashMap<String, Molecule>()
        return Snapshot(
            time = time,
            step = step,
            status = simulation.state.toStatus(),
            dimensions = dimensions,
            nodes = positioned
                .filter { (node, _) -> node.id in requests || node.id in ends }
                .map { (node, coordinates) ->
                    node.toSnapshot(coordinates, requests[node.id] ?: NodeRequest(), incarnation) { name ->
                        molecules.getOrPut(name) { incarnation.createMolecule(name) }
                    }
                },
            nodeCount = positioned.size,
            links = links,
            environment = EnvironmentSnapshot(
                reactions = reactions.current.takeIf { request.environment.reactions }?.map { it.toSnapshot() },
            ),
        )
    }

    /** This reaction as sent. */
    fun Reaction<*>.toSnapshot(): ReactionSnapshot = ReactionSnapshot(
        type = this::class.simpleName ?: "Reaction",
        nextOccurrence = nextOccurrence.current.toDouble(),
        executable = canExecute.current,
        meanDelay = (this as? TimeDistributedReaction<*>)?.meanDelay,
        timeDistribution = (this as? TimeDistributedReaction<*>)?.timeDistribution?.toString(),
        conditions = conditions.map(Any::toString),
        actions = actions.map(Any::toString),
        text = toString(),
    )

    private fun <T> Node<T>.toSnapshot(
        coordinates: List<Double>,
        request: NodeRequest,
        incarnation: Incarnation<T, *>,
        molecule: (String) -> Molecule,
    ) = NodeSnapshot(
        id = id,
        coordinates = coordinates,
        molecules = when (val molecules = request.molecules) {
            MoleculeRequest.NONE -> null
            MoleculeRequest.All -> contents.current.map { (held, concentration) ->
                moleculeSnapshot(held.toString(), concentration)
            }
            is MoleculeRequest.Only -> molecules.names.mapNotNull { name ->
                contents.current[molecule(name)]?.let { moleculeSnapshot(name, it) }
            }
        },
        properties = request.properties.takeIf { it.isNotEmpty() }?.map { (name, property) ->
            PropertySnapshot(name, property, incarnation.readConcentration(this, molecule(name), property))
        },
        reactions = reactions.current.takeIf { request.reactions }?.map { it.toSnapshot() },
        capabilities = capabilities.takeIf { request.capabilities }?.map {
            CapabilitySnapshot(type = it::class.simpleName ?: "Capability", text = it.toString())
        },
    )

    private fun moleculeSnapshot(name: String, concentration: Any?) = MoleculeSnapshot(
        name = name,
        concentration = ConcentrationSnapshot.of(concentration),
        type = concentration?.let { it::class.simpleName } ?: "null",
    )

    /** Every link of [linked] once, from the lower id to the higher. */
    private fun <T> Environment<T, *>.linksOf(linked: List<Node<T>>): List<LinkSnapshot> = linked
        .flatMap { node -> neighborhoodOf(node).current.neighbors.map { node.id to it.id } }
        .filter { (first, second) -> first != second }
        .map { (first, second) -> LinkSnapshot(minOf(first, second), maxOf(first, second)) }
        .distinct()

    private fun SimulationState.toStatus(): SimulationStatus = when (this) {
        SimulationState.INIT -> SimulationStatus.INIT
        SimulationState.READY -> SimulationStatus.READY
        SimulationState.PAUSED -> SimulationStatus.PAUSED
        SimulationState.RUNNING -> SimulationStatus.RUNNING
        SimulationState.TERMINATED -> SimulationStatus.TERMINATED
    }
}
