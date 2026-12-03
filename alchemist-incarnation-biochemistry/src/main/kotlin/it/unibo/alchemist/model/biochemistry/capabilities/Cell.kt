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
import it.unibo.alchemist.model.biochemistry.molecules.Junction
import it.unibo.alchemist.model.capabilities.AbstractCapability
import it.unibo.alchemist.model.observables.ObservableMutableMap
import it.unibo.alchemist.model.positions.Euclidean2DPosition
import kotlin.math.nextDown
import kotlin.math.nextUp
import org.apache.commons.math3.util.FastMath

/**
 * Base implementation of a [CellCapability].
 */
class Cell
@JvmOverloads
constructor(
    /**
     * The environment in which [node] is moving.
     */
    val environment: Environment<Double, Euclidean2DPosition>,
    override val node: Node<Double>,
    override val junctions: ObservableMutableMap<Junction, ObservableMutableMap<Node<Double>, Int>> =
        ObservableMutableMap(),
) : AbstractCapability<Double>(node),
    CellCapability<Euclidean2DPosition> {
    override var polarizationVersor: Euclidean2DPosition = Euclidean2DPosition.zero

    override fun addPolarizationVersor(versor: Euclidean2DPosition) {
        val tempCor = (polarizationVersor + versor.coordinates).coordinates
        val module = FastMath.hypot(tempCor[0], tempCor[1])
        polarizationVersor =
            when (module) {
                in 0.0.nextDown()..0.0.nextUp() -> Euclidean2DPosition.zero
                else -> Euclidean2DPosition(tempCor[0] / module, tempCor[1] / module)
            }
    }

    override fun cloneOnNewNode(node: Node<Double>) = Cell(environment, node)
}
