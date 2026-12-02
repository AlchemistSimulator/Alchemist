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
 * Which nodes get [NodeDetails], and which parts of them.
 *
 * @property nodes the ids of the nodes to detail.
 * @property contents whether their molecules are sent, with their values.
 * @property reactions whether their reactions are sent.
 * @property properties whether their properties are sent.
 */
@Serializable
data class NodeDetailsRequest(
    val nodes: Set<Int> = emptySet(),
    val contents: Boolean = true,
    val reactions: Boolean = true,
    val properties: Boolean = true,
) {
    /**
     * The smallest request detailing the nodes of both this and [other], with the parts either asks for.
     * A request with no nodes asks for nothing, so its parts are ignored.
     */
    operator fun plus(other: NodeDetailsRequest): NodeDetailsRequest = when {
        other.nodes.isEmpty() -> this
        nodes.isEmpty() -> other
        else -> NodeDetailsRequest(
            nodes = nodes + other.nodes,
            contents = contents || other.contents,
            reactions = reactions || other.reactions,
            properties = properties || other.properties,
        )
    }
}
