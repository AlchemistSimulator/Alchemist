/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.model.physics.environments

import it.unibo.alchemist.model.Node
import it.unibo.alchemist.model.Node.Companion.capability
import it.unibo.alchemist.model.SupportedIncarnations
import it.unibo.alchemist.model.networks.NoLinks
import it.unibo.alchemist.model.nodes.GenericNode
import it.unibo.alchemist.model.physics.properties.AreaProperty
import it.unibo.alchemist.model.physics.properties.CircularArea
import it.unibo.alchemist.model.positions.Euclidean2DPosition
import it.unibo.alchemist.util.Doubles.fuzzyEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

private fun Double.shouldBeAbout(other: Double) = assertTrue(fuzzyEquals(other))

class TestEuclideanPhysics2DEnvironment {
    private lateinit var environment: Physics2DEnvironment<Any>
    private lateinit var node1: Node<Any>
    private lateinit var node2: Node<Any>
    private lateinit var node3: Node<Any>

    private fun createCircleNode(environment: Physics2DEnvironment<Any>, radius: Double) =
        GenericNode(environment).apply {
            addCapability(CircularArea(environment, this, radius))
        }

    private fun getNodeRadius(node: Node<Any>): Double = node.capability<Any, AreaProperty<Any>>().shape.radius

    @BeforeEach
    fun setUp() {
        val incarnation = SupportedIncarnations.get<Any, Euclidean2DPosition>("protelis").orElseThrow()
        environment = ContinuousPhysics2DEnvironment(incarnation)
        environment.networkModel = NoLinks()
        node1 = createCircleNode(environment, DEFAULT_SHAPE_SIZE / 2)
        node2 = createCircleNode(environment, DEFAULT_SHAPE_SIZE / 2)
        node3 = createCircleNode(environment, DEFAULT_SHAPE_SIZE / 2)
    }

    @Test
    fun `Cannot add overlapping nodes`() {
        environment.addNode(node1, Euclidean2DPosition(0.0, 0.0))
        environment.addNode(node2, Euclidean2DPosition(0.0, 0.0))
        environment.addNode(node3, Euclidean2DPosition(3 * DEFAULT_SHAPE_SIZE, 0.0))
        assertEquals(listOf(node1, node3), environment.nodes.current)
    }

    @Test
    fun `Cannot move into other nodes`() {
        environment.addNode(node1, Euclidean2DPosition(0.0, 0.0))
        environment.addNode(node2, Euclidean2DPosition(3 * DEFAULT_SHAPE_SIZE, 0.0))
        environment.moveNodeTo(node2, environment.currentPositionOf(node1))
        val distance = environment.currentPositionOf(node1).distanceTo(environment.currentPositionOf(node2))
        distance.shouldBeAbout(getNodeRadius(node1) + getNodeRadius(node2))
    }

    @Test
    fun `Get nodes within a small shape`() {
        environment.addNode(node1, Euclidean2DPosition(0.0, 0.0))
        environment.addNode(node2, Euclidean2DPosition(2 * DEFAULT_SHAPE_SIZE, 0.0))
        val shape = environment.shapeFactory.rectangle(DEFAULT_SHAPE_SIZE / 2, DEFAULT_SHAPE_SIZE / 2)
        assertEquals(listOf(node1), environment.getNodesWithin(shape))
    }

    @Test
    fun `Get nodes within a big shape`() {
        environment.addNode(node1, Euclidean2DPosition(0.0, 0.0))
        environment.addNode(node2, Euclidean2DPosition(2 * DEFAULT_SHAPE_SIZE, 0.0))
        environment.addNode(node3, Euclidean2DPosition(30 * DEFAULT_SHAPE_SIZE, 0.0))
        val shape = environment.shapeFactory.rectangle(3.1 * DEFAULT_SHAPE_SIZE, DEFAULT_SHAPE_SIZE)
        assertEquals(setOf(node1, node2), environment.getNodesWithin(shape).toSet())
    }

    @Test
    fun `Node is moved to the farthest position reachable when its path is occupied by others`() {
        environment.addNode(node1, Euclidean2DPosition(2.0, 2.0))
        environment.addNode(node2, Euclidean2DPosition(6.0, 2.0))
        val target = Euclidean2DPosition(8.0, 2.0)
        val node2toTarget = environment.currentPositionOf(node2).distanceTo(target)
        environment.moveNodeTo(node1, target)
        environment
            .currentPositionOf(node1)
            .distanceTo(target)
            .shouldBeAbout(node2toTarget + getNodeRadius(node1) + getNodeRadius(node2))
    }

    @Test
    fun `Node is moved to the farthest position reachable when its path is occupied by others 2`() {
        environment.addNode(node1, Euclidean2DPosition(2.0, 2.0))
        environment.addNode(node2, Euclidean2DPosition(8.0, 1.0))
        environment.addNode(node3, Euclidean2DPosition(8.0, 2.5))
        val target = Euclidean2DPosition(8.0, 2.0)
        environment.moveNodeTo(node1, target)
        assertTrue(environment.currentPositionOf(node1).distanceTo(target) > getNodeRadius(node1))
    }

    companion object {
        private const val DEFAULT_SHAPE_SIZE: Double = 1.0
    }
}
