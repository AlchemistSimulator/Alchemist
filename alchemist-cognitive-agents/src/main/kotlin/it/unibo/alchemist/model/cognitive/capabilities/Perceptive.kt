/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.model.cognitive.capabilities

import it.unibo.alchemist.model.Node
import it.unibo.alchemist.model.capabilities.AbstractCapability
import it.unibo.alchemist.model.physics.InfluenceSphere

/**
 * A basic [PerceptiveCapability].
 */
data class Perceptive<T>(override val node: Node<T>, override val fieldOfView: InfluenceSphere<T>) :
    AbstractCapability<T>(node),
    PerceptiveCapability<T> {
    override fun cloneOnNewNode(node: Node<T>) = Perceptive(node, fieldOfView)

    override fun toString(): String = "${super.toString()}[fieldOfView=$fieldOfView]"
}
