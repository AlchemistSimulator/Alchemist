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
 * A box in the coordinates of the environment, in any number of dimensions.
 * Coordinates beyond its dimensions are not bounded: a box on the plane contains the positions above and below it.
 *
 * @property min the lowest coordinate along each dimension.
 * @property max the highest coordinate along each dimension.
 */
@Serializable
data class BoundingBox(val min: List<Double>, val max: List<Double>) {
    init {
        require(min.size == max.size) { "The corners of a box must have the same dimensions: $min, $max" }
        require(min.zip(max).all { (low, high) -> low <= high }) {
            "The minimum of a box exceeds the maximum: $min, $max"
        }
    }

    /** Whether [coordinates] are within this box, borders included. */
    operator fun contains(coordinates: List<Double>): Boolean =
        coordinates.size >= min.size && min.indices.all { coordinates[it] in min[it]..max[it] }

    /** The smallest box containing both this and [other]. */
    operator fun plus(other: BoundingBox): BoundingBox {
        require(other.min.size == min.size) { "Boxes of different dimensions cannot be added: $this, $other" }
        return BoundingBox(
            min = min.zip(other.min) { mine, theirs -> minOf(mine, theirs) },
            max = max.zip(other.max) { mine, theirs -> maxOf(mine, theirs) },
        )
    }
}
