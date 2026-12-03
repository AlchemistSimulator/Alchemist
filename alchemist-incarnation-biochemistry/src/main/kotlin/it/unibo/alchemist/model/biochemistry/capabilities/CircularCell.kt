/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.model.biochemistry.capabilities

import it.unibo.alchemist.model.Environment
import it.unibo.alchemist.model.Node
import it.unibo.alchemist.model.biochemistry.CellCapability
import it.unibo.alchemist.model.biochemistry.CircularCellCapability
import it.unibo.alchemist.model.biochemistry.molecules.Junction
import it.unibo.alchemist.model.capabilities.AbstractCapability
import it.unibo.alchemist.model.observables.ObservableMutableMap
import it.unibo.alchemist.model.positions.Euclidean2DPosition

/**
 * Base implementation of a [CircularCellCapability].
 */
class CircularCell
@JvmOverloads
constructor(
    environment: Environment<Double, Euclidean2DPosition>,
    override val node: Node<Double>,
    override val diameter: Double = 0.0,
    override val junctions: ObservableMutableMap<Junction, ObservableMutableMap<Node<Double>, Int>> =
        ObservableMutableMap(),
) : AbstractCapability<Double>(node),
    CircularCellCapability,
    CellCapability<Euclidean2DPosition> by Cell(environment, node, junctions) {
    init {
        require(diameter >= 0) { "Diameter must be non-negative: $diameter" }
    }

    override fun toString() = "${super.toString()}[diameter=$diameter]"
}
