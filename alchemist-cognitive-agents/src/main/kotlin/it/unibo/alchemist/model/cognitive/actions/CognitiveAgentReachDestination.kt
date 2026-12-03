/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.model.cognitive.actions

import it.unibo.alchemist.model.Node.Companion.capability
import it.unibo.alchemist.model.NodeReaction
import it.unibo.alchemist.model.cognitive.NavigationStrategy2D
import it.unibo.alchemist.model.cognitive.capabilities.OrientingCapability
import it.unibo.alchemist.model.cognitive.capabilities.PedestrianCapability
import it.unibo.alchemist.model.cognitive.navigation.ReachDestination
import it.unibo.alchemist.model.environments.Euclidean2DEnvironmentWithGraph
import it.unibo.alchemist.model.geometry.ConvexPolygon
import it.unibo.alchemist.model.geometry.Euclidean2DConvexShape
import it.unibo.alchemist.model.geometry.navigationgraph.Euclidean2DPassage
import it.unibo.alchemist.model.positions.Euclidean2DPosition
import it.unibo.alchemist.util.Arrays.toPositions
import it.unibo.alchemist.util.lazyMutable
import org.jgrapht.Graphs

/**
 * A [CognitiveAgentNavigationAction2D] using [ReachDestination] navigation strategy.
 * Accepts an array of coordinates representing the destinations and uses [inferIsKnown] to partition them into
 * known and unknown ones.
 *
 * @param T the concentration type
 * @param L the type of landmarks of the node's cognitive map
 * @param R the type of edges of the node's cognitive map, representing relations
 * @param environment the environment hosting the node
 * @param reaction the reaction executing this action
 * @param pedestrian the owner pedestrian property
 * @param destinations vararg coordinates representing destinations
 */
class CognitiveAgentReachDestination<T, L : Euclidean2DConvexShape, R>(
    environment: Euclidean2DEnvironmentWithGraph<*, T, ConvexPolygon, Euclidean2DPassage>,
    reaction: NodeReaction<T>,
    pedestrian: PedestrianCapability<T>,
    vararg destinations: Number,
) : CognitiveAgentNavigationAction2D<T, L, R>(environment, reaction, pedestrian) {
    /**
     * Infers if a [destination] is known by the [navigatingNode]. A destination is considered
     * known if the node's cognitive map contains at least one landmark located in the same
     * room (= [environment]'s area) of the destination, or in an adjacent room.
     *
     * @param destination the position to check
     */
    private fun inferIsKnown(destination: Euclidean2DPosition): Boolean =
        environment.graph.nodeContaining(destination)?.let { room ->
            val neighborhood = Graphs.neighborListOf(environment.graph, room) + room
            navigatingNode
                .capability<T, OrientingCapability<T, *, *, L, *, R>>()
                .cognitiveMap
                .vertexSet()
                .any { landmark -> neighborhood.any { it.contains(landmark.centroid) } }
        } ?: false

    override var strategy: NavigationStrategy2D<T, L, R, ConvexPolygon, Euclidean2DPassage> by lazyMutable {
        destinations
            .toPositions(environment)
            .partition { inferIsKnown(it) }
            .let { (known, unknown) -> ReachDestination(this, known, unknown) }
    }
}
