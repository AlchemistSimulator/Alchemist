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
)
