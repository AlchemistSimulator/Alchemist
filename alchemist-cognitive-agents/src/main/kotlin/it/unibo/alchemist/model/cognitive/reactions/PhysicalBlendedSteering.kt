/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.model.cognitive.reactions

import it.unibo.alchemist.model.Node.Companion.capability
import it.unibo.alchemist.model.TimeDistribution
import it.unibo.alchemist.model.cognitive.SteeringStrategy
import it.unibo.alchemist.model.cognitive.capabilities.PedestrianCapability
import it.unibo.alchemist.model.cognitive.steering.Sum
import it.unibo.alchemist.model.physics.capabilities.PhysicalPedestrian2DCapability
import it.unibo.alchemist.model.physics.environments.Dynamics2DEnvironment
import it.unibo.alchemist.model.positions.Euclidean2DPosition

/**
 * A [BlendedSteering] reaction which also considers physical interactions.
 */
class PhysicalBlendedSteering<T>(
    /**
     * The environment in which the node is moving.
     */
    val environment: Dynamics2DEnvironment<T>,
    pedestrian: PedestrianCapability<T>,
    timeDistribution: TimeDistribution<T>,
) : BlendedSteering<T>(environment, pedestrian, timeDistribution) {
    private var previouslyAppliedForce = Euclidean2DPosition.zero

    private val physics = host.capability<T, PhysicalPedestrian2DCapability<T>>()

    override val steerStrategy: SteeringStrategy<T, Euclidean2DPosition> =
        Sum(environment, host, super.steerStrategy)

    /**
     * Update the node physical state.
     */
    override fun performModelMutation() {
        (actions - steerActions()).forEach { it.execute() }
        val force = steerStrategy.computeNextPosition(steerActions())
        if (!physics.isFallen) {
            previouslyAppliedForce += force
            physics.checkAndPossiblyFall()
            val velocity = computeNewVelocity(force)
            environment.setVelocity(host, velocity)
            if (velocity.magnitude > 0) {
                environment.setHeading(host, velocity.normalized())
            }
        } else {
            environment.setVelocity(host, Euclidean2DPosition.zero)
        }
    }

    private fun computeNewVelocity(force: Euclidean2DPosition): Euclidean2DPosition {
        var normalizedForce = if (force.magnitude > 0) force.normalized() else Euclidean2DPosition.zero
        var fallenAgentAvoidanceForce = physics.fallenAgentAvoidanceForces().total()
        if (fallenAgentAvoidanceForce.magnitude > 0) {
            normalizedForce *= 1.0 - FALLEN_AGENT_AVOIDANCE_FORCE_WEIGHT
            fallenAgentAvoidanceForce = fallenAgentAvoidanceForce.normalized() * FALLEN_AGENT_AVOIDANCE_FORCE_WEIGHT
        }
        val repulsionForce = physics.repulsionForces().total()
        /*
         * Determine whether the agent will move in this step in its desired direction
         * of movement or instead be pushed by a repulsion force.
         * See the work of Pelechano et al https://doi.org/10.2312/SCA/SCA07/099-108
         */
        return if (repulsionForce.magnitude > 0) {
            repulsionForce
        } else {
            (normalizedForce + fallenAgentAvoidanceForce) * pedestrian.speed()
        }
    }

    private fun List<Euclidean2DPosition>.total() = this.fold(Euclidean2DPosition.zero) { acc, f -> acc + f }

    private companion object {
        private const val FALLEN_AGENT_AVOIDANCE_FORCE_WEIGHT = 0.5
    }
}
