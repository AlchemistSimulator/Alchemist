/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.model.cognitive.actions

import it.unibo.alchemist.model.NodeReaction
import it.unibo.alchemist.model.cognitive.capabilities.PedestrianCapability
import it.unibo.alchemist.model.cognitive.reactions.SteeringBehavior
import it.unibo.alchemist.model.environments.Environment2DWithObstacles
import it.unibo.alchemist.model.geometry.Euclidean2DTransformation
import it.unibo.alchemist.model.positions.Euclidean2DPosition
import kotlin.reflect.jvm.jvmName

/**
 * Move the agent avoiding potential obstacles in its path.
 *
 * @param W the obstacle type (2D)
 * @param T the concentration type
 * @property environment the 2D environment with obstacles
 * @property reaction the steering behavior reaction executing this action
 * @param pedestrian the owner pedestrian property
 * @property proximityRange the distance at which an obstacle is perceived by the node
 */
class CognitiveAgentObstacleAvoidance<W : it.unibo.alchemist.model.Obstacle2D<Euclidean2DPosition>, T>(
    override val environment: Environment2DWithObstacles<W, T>,
    reaction: SteeringBehavior<T>,
    pedestrian: PedestrianCapability<T>,
    private val proximityRange: Double,
) : AbstractSteeringAction<T, Euclidean2DPosition, Euclidean2DTransformation>(environment, reaction, pedestrian) {
    private val steeringBehavior: SteeringBehavior<T> = reaction

    override fun cloneOnNodeReaction(newReaction: NodeReaction<T>): CognitiveAgentObstacleAvoidance<W, T> {
        check(newReaction is SteeringBehavior<T>) {
            "steering behavior needed but found ${newReaction::class.run { simpleName ?: jvmName } }"
        }
        return CognitiveAgentObstacleAvoidance(
            environment,
            newReaction,
            newReaction.host.pedestrianProperty,
            proximityRange,
        )
    }

    override fun nextPosition(): Euclidean2DPosition = target().let { target ->
        environment
            .getObstaclesInRange(currentPosition, proximityRange)
            .asSequence()
            .map { obstacle: W ->
                obstacle.nearestIntersection(currentPosition, target) to obstacle.bounds2D
            }.minByOrNull { (intersection, _) -> currentPosition.distanceTo(intersection) }
            ?.let { (intersect, bound) -> intersect to environment.makePosition(bound.centerX, bound.centerY) }
            ?.let { (intersection, center) -> (intersection - center).coerceAtMost(maxWalk) }
            /*
             * Otherwise we just don't apply any repulsion force.
             */
            ?: environment.origin
    }

    /**
     * Computes the target of the node, delegating to the steering strategy of the owning [SteeringBehavior].
     */
    private fun target(): Euclidean2DPosition = with(steeringBehavior) {
        steerStrategy.computeTarget(steerActions().filterNot { it is CognitiveAgentObstacleAvoidance<*, *> })
    }
}
