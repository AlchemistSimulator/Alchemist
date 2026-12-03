/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.model.cognitive.actions

import it.unibo.alchemist.model.Environment
import it.unibo.alchemist.model.NodeReaction
import it.unibo.alchemist.model.Position
import it.unibo.alchemist.model.cognitive.capabilities.PedestrianCapability
import it.unibo.alchemist.model.geometry.Transformation
import it.unibo.alchemist.model.geometry.Vector

/**
 * Moves the node towards the target position as fast as possible.
 *
 * @param T the concentration type.
 * @param P the position type.
 * @param A the transformation type compatible with [P].
 * @param environment the environment in which the node moves.
 * @param reaction the reaction executing this action.
 * @property pedestrian the owner pedestrian property.
 * @param target the position the node moves towards.
 */
open class CognitiveAgentSeek<T, P, A>(
    environment: Environment<T, P>,
    reaction: NodeReaction<T>,
    pedestrian: PedestrianCapability<T>,
    target: P,
) : CognitiveAgentArrive<T, P, A>(environment, reaction, pedestrian, 0.0, 0.0, target)
    where P : Position<P>, P : Vector<P>,
          A : Transformation<P> {
    constructor(
        environment: Environment<T, P>,
        reaction: NodeReaction<T>,
        pedestrian: PedestrianCapability<T>,
        vararg coordinates: Number,
    ) : this(environment, reaction, pedestrian, environment.makePosition(*coordinates))

    override fun cloneOnNodeReaction(newReaction: NodeReaction<T>): CognitiveAgentSeek<T, P, A> =
        CognitiveAgentSeek(environment, newReaction, newReaction.host.pedestrianProperty, target)
}
