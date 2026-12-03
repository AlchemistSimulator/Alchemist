/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.model.cognitive.capabilities

import it.unibo.alchemist.model.Molecule
import it.unibo.alchemist.model.Node
import it.unibo.alchemist.model.Node.Companion.capability
import it.unibo.alchemist.model.Position
import it.unibo.alchemist.model.capabilities.AbstractCapability
import it.unibo.alchemist.model.cognitive.CognitiveModel
import it.unibo.alchemist.model.cognitive.impact.ImpactModel
import it.unibo.alchemist.model.geometry.GeometricShapeFactory
import it.unibo.alchemist.model.geometry.Transformation
import it.unibo.alchemist.model.geometry.Vector
import it.unibo.alchemist.model.physics.PhysicsEnvironment

/**
 * The node's [CognitiveModel].
 */
data class Cognitive<T, P, A, F>
@JvmOverloads
constructor(
    private val environment: PhysicsEnvironment<T, P, A, F>,
    override val node: Node<T>,
    override val danger: Molecule? = null,
) : AbstractCapability<T>(node),
    CognitiveCapability<T>
    where P : Position<P>,
          P : Vector<P>,
          A : Transformation<P>,
          F : GeometricShapeFactory<P, A> {
    override val cognitiveModel: CognitiveModel by lazy {
        ImpactModel(
            node.capability<T, HumanCapability<T, P, A>>().compliance,
            ::influentialPeople,
        ) {
            when (danger) {
                null -> 0.0
                else -> environment.layerFor(danger)?.currentValueAt(environment.currentPositionOf(node)) as? Double
                    ?: 0.0
            }
        }
    }

    override fun cloneOnNewNode(node: Node<T>) = Cognitive(environment, node, danger)

    override fun toString() = "${super.toString()}[dangerMolecule=$danger]"
}
