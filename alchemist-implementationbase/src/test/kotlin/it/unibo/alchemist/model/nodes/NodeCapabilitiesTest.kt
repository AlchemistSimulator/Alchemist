/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.model.nodes

import io.mockk.every
import io.mockk.mockk
import it.unibo.alchemist.model.Capability
import it.unibo.alchemist.model.Node
import it.unibo.alchemist.model.SupportedIncarnations
import it.unibo.alchemist.model.environments.Continuous2DEnvironment
import it.unibo.alchemist.model.positions.Euclidean2DPosition
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NodeCapabilitiesTest {
    private val environment =
        Continuous2DEnvironment(SupportedIncarnations.get<Any, Euclidean2DPosition>("protelis").orElseThrow())

    private fun capabilityOf(node: Node<Any>): Capability<Any> = mockk {
        every { this@mockk.node } returns node
        every { cloneOnNewNode(any()) } answers { capabilityOf(firstArg()) }
    }

    @Test
    fun `capabilities are added during the node setup`() {
        val node = GenericNode(environment)
        val capability = capabilityOf(node)
        node.addCapability(capability)
        environment.addNode(node, environment.makePosition(0, 0))
        assertEquals(listOf<Capability<Any>>(capability), node.capabilities)
    }

    @Test
    fun `capabilities cannot be added once the node is in the environment`() {
        val node = GenericNode(environment)
        environment.addNode(node, environment.makePosition(0, 0))
        assertFailsWith<IllegalStateException> { node.addCapability(capabilityOf(node)) }
        assertTrue(node.capabilities.isEmpty())
    }

    @Test
    fun `cloned nodes receive the capabilities of the original`() {
        val node = GenericNode(environment).apply { addCapability(capabilityOf(this)) }
        environment.addNode(node, environment.makePosition(0, 0))
        val clone = node.cloneNode()
        assertFalse(clone in environment)
        assertEquals(clone, clone.capabilities.single().node)
    }
}
