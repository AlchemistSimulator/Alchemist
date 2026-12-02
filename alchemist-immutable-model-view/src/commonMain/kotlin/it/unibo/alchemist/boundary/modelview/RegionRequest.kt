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
 * The nodes within a part of the space, and what each carries.
 *
 * @property bounds the part of the space; `null` for all of it.
 * @property node what each node within it carries.
 */
@Serializable
data class RegionRequest(val bounds: BoundingBox? = null, val node: NodeRequest = NodeRequest()) {
    /** Whether [coordinates] are within this region. */
    operator fun contains(coordinates: List<Double>): Boolean = bounds?.contains(coordinates) ?: true

    /** The smallest region covering both this and [other], each node carrying what either asks for. */
    operator fun plus(other: RegionRequest): RegionRequest = RegionRequest(
        bounds = bounds?.let { mine -> other.bounds?.let(mine::plus) },
        node = node + other.node,
    )
}
