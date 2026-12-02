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
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.toImmutableList

class ViewportRenderingPolicyTest {
    @Test
    fun `frame culls off-screen nodes, and the links missing the view`() {
        val centers = listOf(
            Offset(50f, 50f),
            Offset(400f, 400f),
            Offset(80f, 80f),
            Offset(-100f, 60f),
            Offset(300f, 60f),
            Offset(300f, 0f),
            Offset(0f, 300f),
        )
        val crossing = IndexedEdge(fromIndex = 3, toIndex = 4)
        val cache = ViewportSceneCache(
            nodes = centers.indices.map { node(it, 0.0, 0.0) },
            baseCenters = centers.toImmutableList(),
            indexedEdges = listOf(
                IndexedEdge(fromIndex = 0, toIndex = 2),
                IndexedEdge(fromIndex = 0, toIndex = 1),
                crossing,
                IndexedEdge(fromIndex = 5, toIndex = 6),
            ).toImmutableList(),
        )
        val frame = buildViewportFrame(cache, IntSize(120, 120), ViewportCameraState())
        assertEquals(listOf(0, 2), frame.visibleNodeIndices)
        assertEquals(cache.indexedEdges.take(3), frame.visibleEdges)
        assertEquals(listOf(0, 1, 2, 3, 4), frame.screenPositions.indices.filter { frame.screenPositions[it] != null })
    }
}
