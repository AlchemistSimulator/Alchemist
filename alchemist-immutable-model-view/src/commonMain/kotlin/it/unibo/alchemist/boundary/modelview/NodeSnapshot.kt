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
 * A node in a [Snapshot], carrying what was asked for it ([NodeRequest]).
 *
 * @property id the node id.
 * @property coordinates the node position.
 * @property molecules the molecules asked for that the node holds; `null` if none was asked for.
 * @property properties the numbers the incarnation read for the properties asked for; `null` if none was.
 * @property reactions the reactions, or `null` if not asked for.
 * @property capabilities the capabilities, or `null` if not asked for.
 */
@Serializable
data class NodeSnapshot(
    val id: Int,
    val coordinates: List<Double>,
    val molecules: List<MoleculeSnapshot>? = null,
    val properties: List<PropertySnapshot>? = null,
    val reactions: List<ReactionSnapshot>? = null,
    val capabilities: List<CapabilitySnapshot>? = null,
)
