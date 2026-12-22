/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.canvas.coloring

import androidx.compose.ui.graphics.Color

/** A way of going from the color of the lowest values to that of the highest. */
interface ColorMode : Palette {
    override val usesEnds: Boolean get() = true

    override fun at(fraction: Float, start: Color, end: Color): Color = between(start, end, fraction)

    /** The color [fraction] of the way from [start] (0) to [end] (1). */
    fun between(start: Color, end: Color, fraction: Float): Color
}
