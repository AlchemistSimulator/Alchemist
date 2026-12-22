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
import androidx.compose.ui.graphics.lerp
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Mixing the two colors, as the eye sees them. */
@Serializable
@SerialName("Blend")
data object Blend : ColorMode {
    override val name: String = "Blend"

    override fun between(start: Color, end: Color, fraction: Float): Color = lerp(start, end, fraction)
}
