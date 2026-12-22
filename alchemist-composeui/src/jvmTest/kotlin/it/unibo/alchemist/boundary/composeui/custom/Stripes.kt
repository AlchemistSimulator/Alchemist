/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.custom

import androidx.compose.ui.graphics.Color
import it.unibo.alchemist.boundary.composeui.canvas.coloring.Palette

/** A palette found on the classpath: black for the lower half of the values, white for the upper one. */
data object Stripes : Palette {
    private const val HALF = 0.5f

    override val name: String = "Stripes"

    override val usesEnds: Boolean = false

    override fun at(fraction: Float, start: Color, end: Color): Color =
        if (fraction < HALF) Color.Black else Color.White
}
