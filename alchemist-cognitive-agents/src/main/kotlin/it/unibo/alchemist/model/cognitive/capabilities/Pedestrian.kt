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
import it.unibo.alchemist.util.RandomGenerators.nextDouble
import org.apache.commons.math3.random.RandomGenerator

/**
 * A basic [PedestrianCapability], whose speed is a random one between walking and running.
 */
open class Pedestrian<T>
@JvmOverloads
constructor(
    /**
     * The simulation random generator.
     */
    private val randomGenerator: RandomGenerator,
    override val node: Node<T>,
    override val walkingSpeed: Double = Speed.default,
    override val runningSpeed: Double = Speed.default * 3,
) : AbstractCapability<T>(node),
    PedestrianCapability<T>,
    WalkingPedestrianCapability<T> by WalkingPedestrian(node, walkingSpeed),
    RunningPedestrianCapability<T> by RunningPedestrian(node, runningSpeed) {
    override fun speed(): Double = randomGenerator.nextDouble(walkingSpeed, runningSpeed)

    override fun cloneOnNewNode(node: Node<T>) = Pedestrian(randomGenerator, node, walkingSpeed, runningSpeed)

    override fun toString() = "${super.toString()}[walkingSpeed=$walkingSpeed, runningSpeed=$runningSpeed]"
}
