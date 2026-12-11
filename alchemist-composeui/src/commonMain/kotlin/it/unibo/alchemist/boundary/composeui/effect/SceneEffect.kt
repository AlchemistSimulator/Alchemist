/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.effect

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope

/**
 * An effect drawn once over the whole scene.
 */
interface SceneEffect : Effect {
    /**
     * The color this effect covers the whole canvas with, if it does, as a background does.
     * The panels of the UI follow it, so they stand out from the canvas.
     */
    val backdrop: Color? get() = null

    /** How far back in the time of the simulation this effect looks, through [ScreenScene.trails]; 0 by default. */
    val lookBack: Double get() = 0.0

    /** How many moments of each node, at most, this effect needs over its [lookBack]; 0, the default, if no limit. */
    val samples: Int get() = 0

    /** What this effect draws in the corners of the [scene], such as keys, with [opacity]; nothing by default. */
    fun DrawScope.cornerDrawings(scene: ScreenScene, opacity: Float): List<CornerDrawing> = emptyList()

    /** Draws over [scene], with [opacity] from 0 (invisible) to 1. */
    fun DrawScope.draw(scene: ScreenScene, opacity: Float)
}
