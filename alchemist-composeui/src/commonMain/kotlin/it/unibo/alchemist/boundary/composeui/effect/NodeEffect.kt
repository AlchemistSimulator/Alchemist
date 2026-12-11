/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.effect

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import it.unibo.alchemist.boundary.modelview.NodeSnapshot

/**
 * An effect drawn on each visible node.
 */
interface NodeEffect : Effect {
    /** What this effect draws in the corners of the [scene], such as keys, with [opacity]; nothing by default. */
    fun DrawScope.cornerDrawings(scene: ScreenScene, opacity: Float): List<CornerDrawing> = emptyList()

    /** Draws [node] at [center], scaled by [zoom], with [opacity] from 0 (invisible) to 1. */
    fun DrawScope.draw(node: NodeSnapshot, center: Offset, zoom: Float, opacity: Float)

    /**
     * This effect as drawn on the visible [nodes], for instance with a range fit to their values; itself by default.
     */
    fun fittedTo(nodes: List<NodeSnapshot>): NodeEffect = this
}
