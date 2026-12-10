/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package another.location

import it.unibo.alchemist.model.Layer
import it.unibo.alchemist.model.layers.ConstantLayer
import it.unibo.alchemist.model.positions.Euclidean2DPosition

/**
 * A constant [Layer] at [level], which may also be written as text:
 * two constructors with the same parameter names, told apart only by the type of their values.
 */
class ParsedLevelLayer(level: Double) : Layer<Double, Euclidean2DPosition> by ConstantLayer(level) {
    constructor(level: String) : this(level.toDouble() * 2)
}
