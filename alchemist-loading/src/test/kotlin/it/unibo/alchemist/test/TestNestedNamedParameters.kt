/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.test

import it.unibo.alchemist.model.layers.BidimensionalGaussianLayer
import it.unibo.alchemist.model.positions.Euclidean2DPosition
import it.unibo.alchemist.test.AlchemistTesting.loadAlchemistFromResource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertTrue

class TestNestedNamedParameters {
    @Test
    fun `objects passed as named parameters are built for the parameter with their name`() {
        val environment = loadAlchemistFromResource("regression/nested-named-parameter-with-omitted-optionals.yml")
            .getDefault<Any, Euclidean2DPosition>()
            .environment
        val layer = environment.layers.values.single()
        // level (3) times scale (2), plus the default offset (0)
        assertEquals(6.0, layer.currentValueAt(Euclidean2DPosition(0.0, 0.0)))
    }

    @Test
    fun `named parameters may leave out optional parameters that precede others`() {
        val environment = loadAlchemistFromResource("regression/named-parameters-skipping-an-optional.yml")
            .getDefault<Any, Euclidean2DPosition>()
            .environment
        val layer = environment.layers.values.single()
        // level (3) times the default scale (1), plus offset (1)
        assertEquals(4.0, layer.currentValueAt(Euclidean2DPosition(0.0, 0.0)))
    }

    @Test
    fun `named parameters may leave out the first parameter, if optional`() {
        val environment = loadAlchemistFromResource("regression/named-parameters-omitting-the-first-optional.yml")
            .getDefault<Any, Euclidean2DPosition>()
            .environment
        val layer = environment.layers.values.single()
        // The same layer, with the default baseline that the scenario leaves out
        val expected = BidimensionalGaussianLayer<Euclidean2DPosition>(
            centerX = 30.0,
            centerY = 30.0,
            norm = 30.0,
            sigmaX = 15.0,
            sigmaY = 12.0,
        )
        val position = Euclidean2DPosition(20.0, 25.0)
        assertEquals(expected.currentValueAt(position), layer.currentValueAt(position))
    }

    @Test
    fun `named parameters go to the constructor that takes their values`() {
        val environment = loadAlchemistFromResource("regression/named-parameters-choosing-by-type.yml")
            .getDefault<Any, Euclidean2DPosition>()
            .environment
        val layer = environment.layers.values.single()
        // The text "3" goes to the constructor taking text, which doubles it, not to the one taking a number
        assertEquals(6.0, layer.currentValueAt(Euclidean2DPosition(0.0, 0.0)))
    }

    @Test
    fun `named parameters go to the constructor converting fewer of their values`() {
        val environment = loadAlchemistFromResource("regression/named-parameters-choosing-the-fewest-conversions.yml")
            .getDefault<Any, Euclidean2DPosition>()
            .environment
        val layer = environment.layers.values.single()
        // The number 3.0 could also be turned into text, but it goes to the constructor taking a number as it is
        assertEquals(3.0, layer.currentValueAt(Euclidean2DPosition(0.0, 0.0)))
    }

    @Test
    fun `named parameters matching more than one parameter fail suggesting the Kotlin DSL`() {
        val failure = assertFails {
            loadAlchemistFromResource("regression/ambiguous-named-parameter.yml")
                .getDefault<Any, Euclidean2DPosition>()
        }
        val messages = generateSequence(failure) { it.cause }.mapNotNull { it.message }.toList()
        assertTrue(
            messages.any { "'baseLevel' could be any of [baseLevel, baselevel]" in it && "Kotlin DSL" in it },
            "Unexpected failure messages: $messages",
        )
    }
}
