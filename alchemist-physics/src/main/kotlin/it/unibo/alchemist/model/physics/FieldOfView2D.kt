/*
 * Copyright (C) 2010-2023, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.model.physics

import it.unibo.alchemist.model.Node
import it.unibo.alchemist.model.physics.environments.Physics2DEnvironment
import it.unibo.alchemist.util.KClasses.nonNullSimpleName

/**
 * A sphere of influence representing the sight of a node in the Euclidean world.
 *
 * @param T
 *          the concentration type
 * @param environment
 *          the environment where this sphere of influence is defined
 * @param owner
 *          the node that owns this sphere of influence
 * @param distance
 *          the maximum sight distance in meters
 * @param aperture
 *          the amplitude of the field of view in radians
 */
class FieldOfView2D<T>(
    environment: Physics2DEnvironment<T>,
    owner: Node<T>,
    private val distance: Double,
    private val aperture: Double,
) : InfluenceSphere2D<T>(environment, owner, environment.shapeFactory.circleSector(distance, aperture, 0.0)) {
    override fun toString(): String = "${this::class.nonNullSimpleName}[distance=$distance, aperture=$aperture]"
}
