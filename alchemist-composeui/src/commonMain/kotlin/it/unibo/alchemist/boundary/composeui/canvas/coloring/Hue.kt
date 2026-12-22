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
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Going around the color wheel from the hue of the start to that of the end. */
@Serializable
@SerialName("Hue")
data object Hue : ColorMode {
    override val name: String = "Hue"

    override fun between(start: Color, end: Color, fraction: Float): Color =
        HsvColor.of(start).towards(HsvColor.of(end), fraction).toColor()
}
