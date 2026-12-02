/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui

import androidx.compose.ui.unit.IntSize
import it.unibo.alchemist.boundary.composeui.util.TestSnapshots.node
import it.unibo.alchemist.boundary.composeui.view.viewport.createViewportProjection
import it.unibo.alchemist.boundary.composeui.view.viewport.toViewportPosition
import it.unibo.alchemist.boundary.modelview.NodeSnapshot
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ViewportProjectionTest {
    private val sample = listOf(node(1, 0.0, 0.0), node(2, 10.0, 10.0))

    @Test
    fun `projection is unavailable without nodes or viewport size`() {
        assertNull(emptyList<NodeSnapshot>().createViewportProjection(IntSize(1280, 720)))
        assertNull(sample.createViewportProjection(IntSize.Zero))
    }

    @Test
    fun `projection stays fixed when nodes move beyond initial bounds`() {
        val viewportSize = IntSize(1000, 500)
        val projection = assertNotNull(sample.createViewportProjection(viewportSize))
        val movedPosition = node(3, 20.0, 20.0).toViewportPosition(viewportSize, projection)
        assertTrue(movedPosition.x > viewportSize.width)
        assertTrue(movedPosition.y < 0f)
    }
}
