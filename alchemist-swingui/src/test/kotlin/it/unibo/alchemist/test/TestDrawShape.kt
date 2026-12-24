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

import it.unibo.alchemist.boundary.swingui.effect.impl.DrawShape
import it.unibo.alchemist.boundary.swingui.effect.impl.EffectSerializationFactory
import it.unibo.alchemist.model.SupportedIncarnations
import it.unibo.alchemist.model.environments.Continuous2DEnvironment
import it.unibo.alchemist.model.positions.Euclidean2DPosition
import java.awt.Color
import java.awt.image.BufferedImage
import java.io.File
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import org.apache.commons.math3.random.MersenneTwister
import org.kaikikm.threadresloader.ResourceLoader

@Deprecated("The entire Swing UI is deprecated and is set to be replaced with a modern UI")
class TestDrawShape {
    private val effect = loadEffect()

    @Test
    fun `a malformed molecule should be ignored`() {
        effect.isMolPropertyFilter = true
        // The first is rejected by the parser, the second by the lexer
        listOf("a, (", "\u00a7").forEach { malformed ->
            effect.molString = "valid"
            // The node does not contain the molecule, hence there is no value to compute the alpha channel from
            assertEquals(TRANSPARENT, drawnColor())
            assertNotNull(effect.molecule)
            effect.molString = malformed
            assertEquals(Color.BLACK.rgb, drawnColor())
            assertNull(effect.molecule)
        }
    }

    @Test
    fun `a SAPERE effect with no molecule should draw nodes without failures`() {
        assertEquals(Color.BLACK.rgb, drawnColor())
        assertNull(effect.molecule)
    }

    @Test
    fun `filtering by a blank molecule should draw nothing`() {
        effect.isMolFilter = true
        assertEquals(TRANSPARENT, drawnColor())
    }

    @Test
    fun `the molecule should be created only when a filter needs it`() {
        effect.molString = "valid"
        assertEquals(Color.BLACK.rgb, drawnColor())
        assertNull(effect.molecule)
        effect.isMolFilter = true
        assertEquals(TRANSPARENT, drawnColor())
        assertNotNull(effect.molecule)
    }

    @Test
    fun `tuning colors by a blank molecule should draw the plain color`() {
        effect.isMolPropertyFilter = true
        assertEquals(Color.BLACK.rgb, drawnColor())
    }

    /**
     * Applies the effect to a SAPERE node with no molecules, failing on exceptions raised in any thread,
     * and returns the color at the position of the node.
     */
    private fun drawnColor(): Int {
        val incarnation = SupportedIncarnations.get<Any, Euclidean2DPosition>("sapere").orElseThrow()
        val environment = Continuous2DEnvironment(incarnation)
        val node = incarnation.createNode(MersenneTwister(0), environment, null)
        val image = BufferedImage(IMAGE_SIZE, IMAGE_SIZE, BufferedImage.TYPE_INT_ARGB)
        val graphics = image.createGraphics()
        val failures = CopyOnWriteArrayList<Throwable>()
        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { _, failure -> failures.add(failure) }
        try {
            effect.apply(graphics, node, IMAGE_SIZE / 2, IMAGE_SIZE / 2)
        } finally {
            Thread.setDefaultUncaughtExceptionHandler(previousHandler)
            graphics.dispose()
        }
        assertEquals(emptyList(), failures.toList())
        return image.getRGB(IMAGE_SIZE / 2, IMAGE_SIZE / 2)
    }

    private fun loadEffect(): DrawShape {
        val resource = assertNotNull(ResourceLoader.getResource("sapere-empty-molecule.json"))
        return assertIs<DrawShape>(EffectSerializationFactory.effectsFromFile(File(resource.file)).single())
    }

    private companion object {
        const val IMAGE_SIZE = 20
        const val TRANSPARENT = 0
    }
}
