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
import it.unibo.alchemist.model.biochemistry.CircularCellCapability
import it.unibo.alchemist.model.biochemistry.CircularDeformableCellCapability
import it.unibo.alchemist.model.biochemistry.molecules.Junction
import it.unibo.alchemist.model.capabilities.AbstractCapability
import it.unibo.alchemist.model.observables.ObservableMutableMap
import it.unibo.alchemist.model.positions.Euclidean2DPosition

/**
 * Base implementation of a [CircularDeformableCellCapability].
 */
class CircularDeformableCell
@JvmOverloads
constructor(
    environment: Environment<Double, Euclidean2DPosition>,
    override val node: Node<Double>,
    override val maximumDiameter: Double,
    override val rigidity: Double,
    override val junctions: ObservableMutableMap<Junction, ObservableMutableMap<Node<Double>, Int>> =
        ObservableMutableMap(),
) : AbstractCapability<Double>(node),
    CircularDeformableCellCapability,
    CircularCellCapability by CircularCell(
        environment,
        node,
        maximumDiameter * rigidity,
        junctions,
    ) {
    init {
        require(rigidity in 0.0..1.0) {
            "deformability must be between 0 and 1"
        }
    }

    override fun toString() = "${super.toString()}[maximumDiameter=$maximumDiameter, rigidity=$rigidity]"
}
