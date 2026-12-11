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
import androidx.compose.ui.graphics.lerp
import kotlinx.serialization.Serializable

/**
 * How the colors between a start and an end color are made; the color maps are in [ColorMaps].
 *
 * @property label the name shown to the user, and saved with the effects.
 */
@Serializable
enum class ColorMode(val label: String) {
    /** Mixing the two colors, as the eye sees them. */
    BLEND("Blend") {
        override fun between(start: Color, end: Color, fraction: Float): Color = lerp(start, end, fraction)
    },

    /** Going around the color wheel from the hue of the start to that of the end. */
    HUE("Hue") {
        override fun between(start: Color, end: Color, fraction: Float): Color {
            val from = HsvColor.of(start)
            val to = HsvColor.of(end)
            return HsvColor(
                hue = mix(from.hue, to.hue, fraction),
                saturation = mix(from.saturation, to.saturation, fraction),
                value = mix(from.value, to.value, fraction),
                alpha = mix(from.alpha, to.alpha, fraction),
            ).toColor()
        }
    },

    /** The hue and saturation of the start, from its brightness to that of the end. */
    BRIGHTNESS("Brightness") {
        override fun between(start: Color, end: Color, fraction: Float): Color {
            val from = HsvColor.of(start)
            val to = HsvColor.of(end)
            return from.copy(value = mix(from.value, to.value, fraction), alpha = mix(from.alpha, to.alpha, fraction))
                .toColor()
        }
    },
    ;

    /** The color [fraction] of the way from [start] (0) to [end] (1). */
    abstract fun between(start: Color, end: Color, fraction: Float): Color
}

/** The number [fraction] of the way from [start] (0) to [end] (1). */
private fun mix(start: Float, end: Float, fraction: Float): Float = start + (end - start) * fraction
