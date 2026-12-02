/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.viewport

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import it.unibo.alchemist.boundary.composeui.util.TestSnapshots.node
import it.unibo.alchemist.boundary.modelview.NodeSnapshot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class EuclideanProjectionTest {
    private val sample = listOf(node(1, 0.0, 0.0), node(2, 10.0, 10.0))
    private val viewportSize = IntSize(1000, 500)
    private val projection = EuclideanProjection(worldCenterX = 1.0, worldCenterY = 2.0, pixelsPerUnit = 10f)

    @Test
    fun `projection is unavailable without nodes or viewport size`() {
        assertNull(EuclideanProjection.fitting(emptyList<NodeSnapshot>(), IntSize(1280, 720)))
        assertNull(EuclideanProjection.fitting(sample, IntSize.Zero))
    }

    @Test
    fun `projection stays fixed when nodes move beyond initial bounds`() {
        val fitted = assertNotNull(EuclideanProjection.fitting(sample, viewportSize))
        val movedPosition = fitted.toBase(listOf(20.0, 20.0), viewportSize)
        assertTrue(movedPosition.x > viewportSize.width)
        assertTrue(movedPosition.y < 0f)
    }

    @Test
    fun `the world center goes to the viewport center, with the y axis pointing up`() {
        assertEquals(Offset(500f, 250f), projection.toBase(listOf(1.0, 2.0), viewportSize))
        assertEquals(Offset(520f, 240f), projection.toBase(listOf(3.0, 3.0), viewportSize))
    }

    @Test
    fun `moving a position applies the delta on the plane and keeps the other coordinates`() {
        assertEquals(listOf(1.5, 0.5, 7.0), projection.moved(listOf(0.0, 1.0, 7.0), Offset(15f, 5f), viewportSize))
    }

    @Test
    fun `distances are measured in world units`() {
        assertEquals(5.0, projection.distance(Offset(0f, 0f), Offset(30f, 40f), viewportSize))
    }

    @Test
    fun `the legend step is a grid step in world units`() {
        val spacing = GridSpacing(basePixels = 20f, pixels = 40f, multiplier = 2.0)
        assertEquals(4.0, spacing.worldStep(projection, Offset(100f, 100f), viewportSize))
    }

    @Test
    fun `a base position goes back to the world position it came from`() {
        val base = projection.toBase(listOf(3.0, -4.0), viewportSize)
        val world = projection.toWorld(base, viewportSize)
        assertEquals(3.0, world[0], absoluteTolerance = 1e-6)
        assertEquals(-4.0, world[1], absoluteTolerance = 1e-6)
    }
}
