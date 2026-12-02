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
internal interface NodeEffect : Effect {
    /** Draws [node] at [center], scaled by [zoom], with [opacity] from 0 (invisible) to 1. */
    fun DrawScope.draw(node: NodeSnapshot, center: Offset, zoom: Float, opacity: Float)
}
