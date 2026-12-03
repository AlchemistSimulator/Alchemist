/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.model.biochemistry.actions

import it.unibo.alchemist.model.Environment
import it.unibo.alchemist.model.Node
import it.unibo.alchemist.model.Node.Companion.capability
import it.unibo.alchemist.model.Node.Companion.capabilityOrNull
import it.unibo.alchemist.model.NodeReaction
import it.unibo.alchemist.model.biochemistry.CellCapability
import it.unibo.alchemist.model.biochemistry.molecules.Junction
import org.apache.commons.math3.random.RandomGenerator

/**
 * Removes [junction] between a neighbor and the node, inside the neighbor only: the node is unaware of it.
 * [RemoveJunctionInCell] performs the other part of the junction removal.
 */
class RemoveJunctionInNeighbor(
    environment: Environment<Double, *>,
    reaction: NodeReaction<Double>,
    private val junction: Junction,
    randomGenerator: RandomGenerator,
) : AbstractNeighborAction<Double>(reaction, environment, randomGenerator) {
    init {
        if (targetNode.capabilityOrNull<Double, CellCapability<*>>() == null) {
            throw UnsupportedOperationException(
                "This Action can be set only in nodes with ${CellCapability::class.simpleName}",
            )
        }
    }

    override fun cloneOnNodeReaction(newReaction: NodeReaction<Double>): RemoveJunctionInNeighbor =
        RemoveJunctionInNeighbor(environment, newReaction, junction, randomGenerator)

    /**
     * Does nothing: a junction cannot be removed without a target node.
     */
    override fun execute() = Unit

    /**
     * Removes the junction from [neighbor] to the node.
     */
    override fun execute(neighbor: Node<Double>) {
        if (neighbor.capabilityOrNull<Double, CellCapability<*>>() == null) {
            throw UnsupportedOperationException(
                "Can't remove Junction in a node with no ${CellCapability::class.simpleName}",
            )
        }
        neighbor.capability<Double, CellCapability<*>>().removeJunction(
            junction,
            targetNode,
        )
    }

    override fun toString(): String = "remove junction $junction in neighbor"
}
