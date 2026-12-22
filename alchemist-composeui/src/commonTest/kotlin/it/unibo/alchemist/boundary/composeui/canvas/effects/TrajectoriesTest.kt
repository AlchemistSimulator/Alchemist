/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.canvas.effects

import it.unibo.alchemist.boundary.composeui.canvas.values.NumberByValue
import it.unibo.alchemist.boundary.composeui.canvas.values.ValueSource
import it.unibo.alchemist.boundary.modelview.MoleculeRequest
import it.unibo.alchemist.boundary.modelview.NodeRequest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TrajectoriesTest {
    @Test
    fun `the trajectories look back as far as their longest duration`() {
        assertEquals(Trajectories.DEFAULT_DURATION.toDouble(), Trajectories().lookBack)
        assertEquals(Trajectories.DEFAULT_SAMPLES, Trajectories().samples)
        assertFailsWith<IllegalArgumentException> { Trajectories(samples = 1) }
        val byValue = Trajectories(duration = NumberByValue(1f, byValue = true, lowest = 2f, highest = 30f))
        assertEquals(30.0, byValue.lookBack)
    }

    @Test
    fun `the nodes carry the value of the color once it follows one`() {
        val speed = ValueSource(molecule = "speed")
        val trajectories = Trajectories(color = Trajectories().color.copy(value = speed))
        assertEquals(NodeRequest(), trajectories.nodeRequest)
        val colored = trajectories.copy(colorFollows = TrailColoring.VALUE)
        assertEquals(NodeRequest(molecules = MoleculeRequest.Only(setOf("speed"))), colored.nodeRequest)
        val labels = colored.parameters.map { it.label }
        assertTrue(listOf("Duration", "Width", "Fade", "Color molecule", "Color key").all { it in labels })
        assertFalse(Trajectories().parameters.any { "molecule" in it.label })
    }

    @Test
    fun `the duration and the width follow values of their own, offered only while they follow them`() {
        val followed = Trajectories(
            duration = Trajectories().duration.copy(byValue = true, value = ValueSource(molecule = "age")),
            width = Trajectories().width.copy(byValue = true, value = ValueSource(molecule = "speed")),
        )
        assertEquals(NodeRequest(molecules = MoleculeRequest.Only(setOf("age", "speed"))), followed.nodeRequest)
        val labels = followed.parameters.map { it.label }
        assertTrue(listOf("Duration molecule", "Width molecule", "Duration key", "Width key").all { it in labels })
        val unfollowed = followed.copy(
            duration = followed.duration.copy(byValue = false),
            width = followed.width.copy(byValue = false),
        )
        assertFalse(unfollowed.parameters.any { "molecule" in it.label || "key" in it.label })
        assertEquals(NodeRequest(), unfollowed.nodeRequest)
    }

    @Test
    fun `the trajectories cannot last a negative time`() {
        assertFailsWith<IllegalArgumentException> { Trajectories(duration = NumberByValue(-1f)) }
    }

    @Test
    fun `by default, the colors go along a range by age, needing no value`() {
        val trajectories = Trajectories(color = Trajectories().color.copy(value = ValueSource(molecule = "speed")))
        assertEquals(NodeRequest(), trajectories.nodeRequest)
        val labels = trajectories.parameters.map { it.label }
        assertTrue(listOf("Color range", "Color follows", "Color map", "Fade").all { it in labels })
        assertEquals(labels.indexOf("Color range") + 1, labels.indexOf("Color follows"))
        assertFalse("Color molecule" in labels)
        val single = trajectories.copy(color = trajectories.color.copy(byValue = false))
        assertFalse("Color follows" in single.parameters.map { it.label })
    }
}
