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
import it.unibo.alchemist.model.physics.FieldOfView2D
import it.unibo.alchemist.model.physics.InfluenceSphere2D
import it.unibo.alchemist.model.physics.environments.Physics2DEnvironment
import it.unibo.alchemist.util.KClasses.nonNullSimpleName

/**
 * A [PerceptiveCapability] in a 2D space, perceiving through a [fieldOfView] in front of the pedestrian.
 */
class Perceptive2DPedestrian<T>
@JvmOverloads
constructor(
    /**
     * The environment where [node] is moving.
     */
    val environment: Physics2DEnvironment<T>,
    override val node: Node<T>,
    override val fieldOfView: InfluenceSphere2D<T> =
        FieldOfView2D(environment, node, DEFAULT_FIELD_OF_VIEW_DEPTH, DEFAULT_FIELD_OF_VIEW_APERTURE),
) : PerceptiveCapability<T> by Perceptive(node, fieldOfView) {
    override fun cloneOnNewNode(node: Node<T>) = Perceptive2DPedestrian(
        environment,
        node,
        FieldOfView2D(environment, node, DEFAULT_FIELD_OF_VIEW_DEPTH, DEFAULT_FIELD_OF_VIEW_APERTURE),
    )

    override fun toString(): String = "${this::class.nonNullSimpleName}[fieldOfView=$fieldOfView]"

    /**
     * Contains the default values for the field of view.
     */
    companion object {
        /**
         * Default aperture of pedestrian's [fieldOfView].
         */
        const val DEFAULT_FIELD_OF_VIEW_APERTURE = Math.PI / 180 * 80

        /**
         * Default depth of pedestrian's [fieldOfView].
         */
        const val DEFAULT_FIELD_OF_VIEW_DEPTH = 10.0
    }
}
