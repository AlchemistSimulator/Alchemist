/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.model.physics.properties

import it.unibo.alchemist.model.Capability
import it.unibo.alchemist.model.Position
import it.unibo.alchemist.model.geometry.GeometricShapeFactory
import it.unibo.alchemist.model.geometry.Transformation
import it.unibo.alchemist.model.geometry.Vector
import it.unibo.alchemist.model.physics.PhysicsEnvironment

/**
 * A node's capability to experience physical forces.
 */
interface PhysicalProperty<T, P, A, F> :
    Capability<T>
    where P : Position<P>,
          P : Vector<P>,
          A : Transformation<P>,
          F : GeometricShapeFactory<P, A> {
    /**
     * @returns a list of vectors representing the physical forces acting on this node
     */
    fun physicalForces(environment: PhysicsEnvironment<T, P, A, F>): List<P>
}
