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
import it.unibo.alchemist.boundary.composeui.model.AlchemistUiState
import it.unibo.alchemist.boundary.modelview.BoundingBox
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RegionInViewTest {
    private val projection = EuclideanProjection(worldCenterX = 0.0, worldCenterY = 0.0, pixelsPerUnit = 10f)
    private val viewportSize = IntSize(100, 100)
    private val camera = ViewportCameraState()

    @Test
    fun `the region covers the view with a margin, rounded outwards to a grid`() {
        // The view spans 10 units; with 2.5 more on each side, rounded to steps of 4.
        val region = assertNotNull(projection.regionInView(camera, viewportSize))
        assertEquals(BoundingBox(min = listOf(-8.0, -8.0), max = listOf(8.0, 8.0)), region)
        assertTrue(listOf(5.0, -5.0) in region)
    }

    @Test
    fun `a small pan keeps the region, a large one moves it`() {
        val region = projection.regionInView(camera, viewportSize)
        assertEquals(region, projection.regionInView(camera.panBy(Offset(5f, 0f)), viewportSize))
        assertNotEquals(region, projection.regionInView(camera.panBy(Offset(50f, 0f)), viewportSize))
    }

    @Test
    fun `an empty viewport has no region`() {
        assertNull(projection.regionInView(camera, IntSize.Zero))
    }

    @Test
    fun `the snapshots carry the nodes in the region in view, or all of them until it is known`() {
        val region = BoundingBox(min = listOf(0.0, 0.0), max = listOf(1.0, 1.0))
        assertNull(AlchemistUiState().snapshotRequest.region?.bounds)
        assertEquals(region, AlchemistUiState(regionInView = region).snapshotRequest.region?.bounds)
    }
}
