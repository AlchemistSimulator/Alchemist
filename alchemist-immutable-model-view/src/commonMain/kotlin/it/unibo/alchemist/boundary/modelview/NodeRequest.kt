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
 * What a [NodeSnapshot] holds, besides the id and position of the node.
 *
 * @property molecules the molecules sent, with their concentrations.
 * @property properties the numbers the incarnation reads from the node.
 * @property reactions whether its reactions are sent.
 * @property capabilities whether its capabilities are sent.
 * @property links whether its links are sent.
 */
@Serializable
data class NodeRequest(
    val molecules: MoleculeRequest = MoleculeRequest.NONE,
    val properties: Set<PropertyRequest> = emptySet(),
    val reactions: Boolean = false,
    val capabilities: Boolean = false,
    val links: Boolean = false,
) {
    /** What either this or [other] asks a node to carry. */
    operator fun plus(other: NodeRequest): NodeRequest = NodeRequest(
        molecules = molecules + other.molecules,
        properties = properties + other.properties,
        reactions = reactions || other.reactions,
        capabilities = capabilities || other.capabilities,
        links = links || other.links,
    )
}
