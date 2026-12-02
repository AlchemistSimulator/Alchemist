/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.modelview

import kotlinx.serialization.Serializable

/**
 * What a [Snapshot] holds besides time and status, so that it costs only what its consumer needs:
 * the nodes within a region, some nodes by id wherever they are, and parts of the environment.
 * A node in both carries what either asks for.
 *
 * @property region the nodes within a region, and what each carries; `null` for none.
 * @property nodes some nodes by id, and what each carries.
 * @property environment what the environment itself carries.
 */
@Serializable
data class SnapshotRequest(
    val region: RegionRequest? = null,
    val nodes: NodeIdsRequest = NodeIdsRequest(),
    val environment: EnvironmentRequest = EnvironmentRequest(),
) {
    /** Whether links are asked for, for some node. */
    val asksForLinks: Boolean
        get() = region?.node?.links == true || nodes.ids.isNotEmpty() && nodes.node.links

    /** What node [id] at [coordinates] carries, or `null` if neither the region nor the ids include it. */
    fun nodeRequest(id: Int, coordinates: List<Double>): NodeRequest? = listOfNotNull(
        region?.takeIf { coordinates in it }?.node,
        nodes.node.takeIf { id in nodes.ids },
    ).reduceOrNull(NodeRequest::plus)

    /** The smallest request holding what both this and [other] ask for. */
    operator fun plus(other: SnapshotRequest): SnapshotRequest = SnapshotRequest(
        region = listOfNotNull(region, other.region).reduceOrNull(RegionRequest::plus),
        nodes = nodes + other.nodes,
        environment = environment + other.environment,
    )
}
