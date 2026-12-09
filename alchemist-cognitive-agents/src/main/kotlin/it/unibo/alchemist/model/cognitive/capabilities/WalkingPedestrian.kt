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
import it.unibo.alchemist.model.cognitive.impact.individual.Speed

/**
 * A basic [WalkingPedestrianCapability].
 */
data class WalkingPedestrian<T>
@JvmOverloads
constructor(
    override val node: Node<T>,
    override val walkingSpeed: Double = Speed.default,
) : AbstractCapability<T>(node),
    WalkingPedestrianCapability<T> {
    override fun cloneOnNewNode(node: Node<T>) = WalkingPedestrian(node, walkingSpeed)

    override fun toString(): String = "${super.toString()}[walkingSpeed=$walkingSpeed]"
}
