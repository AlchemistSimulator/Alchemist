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

    /** Draws over [scene], with [opacity] from 0 (invisible) to 1. */
    fun DrawScope.draw(scene: ScreenScene, opacity: Float)
}
