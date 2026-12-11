/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.effect

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import kotlinx.serialization.Serializable

/**
 * A color map, as those of matplotlib: colors at evenly spaced points, from the lowest values to the highest,
 * mixed in between.
 *
 * @property name the name shown to the user, and saved with the effects.
 * @property stops the colors, from the lowest values to the highest.
 */
@Immutable
@Serializable
data class ColorMap(
    val name: String,
    val stops: List<
        @Serializable(with = ColorSerializer::class)
        Color,
        >,
) {
    init {
        require(stops.size >= 2) { "The color map $name needs at least two colors, not ${stops.size}" }
    }

    /** The color [fraction] of the way from the lowest values (0) to the highest (1). */
    fun at(fraction: Float): Color {
        val position = fraction.coerceIn(0f, 1f) * (stops.size - 1)
        val index = position.toInt().coerceAtMost(stops.size - 2)
        return lerp(stops[index], stops[index + 1], position - index)
    }
}
