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
 * Some nodes by id, wherever they are, and what each carries.
 *
 * @property ids the ids of the nodes.
 * @property node what each of them carries.
 */
@Serializable
data class NodeIdsRequest(val ids: Set<Int> = emptySet(), val node: NodeRequest = NodeRequest()) {
    /**
     * The nodes of both this and [other], each carrying what either asks for.
     * A request with no ids asks for nothing, so its [node] is ignored.
     */
    operator fun plus(other: NodeIdsRequest): NodeIdsRequest = when {
        other.ids.isEmpty() -> this
        ids.isEmpty() -> other
        else -> NodeIdsRequest(ids + other.ids, node + other.node)
    }
}
