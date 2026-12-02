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
 * What a snapshot holds besides time, status and node positions, so that it costs only what its consumer needs.
 *
 * @property values the molecules whose concentration every node carries in [NodeSnapshot.values].
 * @property details which nodes get [NodeDetails], and which parts of them.
 * @property maxLinks how many links are sent at most, a stable sample if there are more; `null` sends none.
 * @property environmentReactions whether the reactions of the environment itself are sent.
 */
@Serializable
data class SnapshotRequest(
    val values: Set<String> = emptySet(),
    val details: NodeDetailsRequest = NodeDetailsRequest(),
    val maxLinks: Int? = null,
    val environmentReactions: Boolean = false,
) {
    init {
        require(maxLinks == null || maxLinks >= 0) { "The links sent cannot be negative: $maxLinks" }
    }

    /** The smallest request holding what both this and [other] ask for. */
    operator fun plus(other: SnapshotRequest): SnapshotRequest = SnapshotRequest(
        values = values + other.values,
        details = details + other.details,
        maxLinks = listOfNotNull(maxLinks, other.maxLinks).maxOrNull(),
        environmentReactions = environmentReactions || other.environmentReactions,
    )
}
