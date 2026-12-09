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
 * A basic [RunningPedestrianCapability].
 */
data class RunningPedestrian<T>
@JvmOverloads
constructor(
    override val node: Node<T>,
    override val runningSpeed: Double = Speed.default * 3,
) : AbstractCapability<T>(node),
    RunningPedestrianCapability<T> {
    override fun cloneOnNewNode(node: Node<T>) = RunningPedestrian(node, runningSpeed)

    override fun toString(): String = "${super.toString()}[runningSpeed=$runningSpeed]"
}
