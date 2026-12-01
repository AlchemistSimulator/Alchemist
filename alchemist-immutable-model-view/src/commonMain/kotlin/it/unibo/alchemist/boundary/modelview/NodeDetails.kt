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
 * Everything a node holds and runs, or the parts of it that were asked for.
 *
 * @property contents every molecule in the node, with its value, or `null` if not asked for.
 * @property reactions the reactions, or `null` if not asked for.
 * @property properties the properties, as text, or `null` if not asked for.
 */
@Serializable
data class NodeDetails(
    val contents: List<ContentSnapshot>? = null,
    val reactions: List<ReactionSnapshot>? = null,
    val properties: List<String>? = null,
)
