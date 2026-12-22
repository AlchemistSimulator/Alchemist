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

/** The hue and saturation of the start, from its brightness to that of the end. */
@Serializable
@SerialName("Brightness")
data object Brightness : ColorMode {
    override val name: String = "Brightness"

    override fun between(start: Color, end: Color, fraction: Float): Color {
        val from = HsvColor.of(start)
        val mixed = from.towards(HsvColor.of(end), fraction)
        return from.copy(value = mixed.value, alpha = mixed.alpha).toColor()
    }
}
