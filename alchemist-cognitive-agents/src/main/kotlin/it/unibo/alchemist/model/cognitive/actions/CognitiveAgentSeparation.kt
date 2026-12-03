/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.model.cognitive.actions

import it.unibo.alchemist.model.Node
import it.unibo.alchemist.model.Node.Companion.capability
import it.unibo.alchemist.model.NodeReaction
import it.unibo.alchemist.model.cognitive.capabilities.PedestrianCapability
import it.unibo.alchemist.model.cognitive.capabilities.PerceptiveCapability
import it.unibo.alchemist.model.geometry.Euclidean2DTransformation
import it.unibo.alchemist.model.physics.environments.Physics2DEnvironment
import it.unibo.alchemist.model.positions.Euclidean2DPosition

/**
 * Steering action that moves the agent away from nearby pedestrians (separation behavior).
 *
 * @param T the concentration type.
 * @property environment the physics environment in which the node moves.
 * @param reaction the reaction executing this action.
 * @param pedestrian the owner pedestrian property.
 */
class CognitiveAgentSeparation<T>(
    override val environment: Physics2DEnvironment<T>,
    reaction: NodeReaction<T>,
    pedestrian: PedestrianCapability<T>,
) : AbstractGroupSteeringAction<T, Euclidean2DPosition, Euclidean2DTransformation>(environment, reaction, pedestrian) {
    override fun cloneOnNodeReaction(newReaction: NodeReaction<T>): CognitiveAgentSeparation<T> =
        CognitiveAgentSeparation(environment, newReaction, newReaction.host.pedestrianProperty)

    override fun nextPosition(): Euclidean2DPosition = (currentPosition - centroid()).coerceAtMost(maxWalk)

    override fun group(): List<Node<T>> = targetNode
        .capability<T, PerceptiveCapability<T>>()
        .fieldOfView
        .influentialNodes()
        .plusElement(targetNode)
}
