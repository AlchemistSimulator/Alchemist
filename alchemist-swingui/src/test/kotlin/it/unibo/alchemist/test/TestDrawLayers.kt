/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

@file:Suppress("DEPRECATION") // The Swing UI is deprecated as a whole, but still needs to be tested

package it.unibo.alchemist.test

import io.mockk.mockk
import it.unibo.alchemist.boundary.swingui.effect.impl.AbstractDrawLayers
import it.unibo.alchemist.boundary.ui.api.Wormhole2D
import it.unibo.alchemist.model.Environment
import it.unibo.alchemist.model.Layer
import it.unibo.alchemist.model.Position2D
import it.unibo.alchemist.model.SupportedIncarnations
import it.unibo.alchemist.model.environments.Continuous2DEnvironment
import it.unibo.alchemist.model.positions.Euclidean2DPosition
import java.awt.Graphics2D
import java.awt.image.BufferedImage
import kotlin.test.Test
import kotlin.test.assertEquals
import org.apache.commons.math3.random.MersenneTwister

@Deprecated("The entire Swing UI is deprecated and is set to be replaced with a modern UI")
class TestDrawLayers {
    @Test
    fun `filtering layers by a blank SAPERE molecule should draw all layers`() {
        val incarnation = SupportedIncarnations.get<Any, Euclidean2DPosition>("sapere").orElseThrow()
        val environment = Continuous2DEnvironment(incarnation)
        val node = incarnation.createNode(MersenneTwister(0), environment, null)
        listOf("first", "second").forEach { name ->
            environment.addLayer(incarnation.createMolecule(name)) { error("Layer values are not needed") }
        }
        val effect = LayerCounter().apply { isLayerFilter = true }
        val graphics = BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB).createGraphics()
        // The molecule goes back to blank after a valid one, which must not be retained
        listOf("" to 2, "first" to 1, " " to 2).forEach { (molecule, expectedLayers) ->
            effect.molString = molecule
            effect.apply(graphics, node, environment, mockk<Wormhole2D<Euclidean2DPosition>>())
            assertEquals(expectedLayers, effect.drawnLayers, "Unexpected layers drawn for molecule '$molecule'")
        }
    }

    private class LayerCounter : AbstractDrawLayers() {
        var drawnLayers = 0

        override fun <T, P : Position2D<P>> drawLayers(
            toDraw: Collection<Layer<T, P>>,
            environment: Environment<T, P>,
            graphics: Graphics2D,
            wormhole: Wormhole2D<P>,
        ) {
            drawnLayers = toDraw.size
        }
    }
}
