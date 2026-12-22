/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.canvas.values

import kotlin.math.ln
import kotlin.math.min
import kotlin.math.sqrt
import kotlinx.serialization.Serializable

/**
 * How values between a minimum and a maximum are spread over the colors between the two ends.
 *
 * @property label the name shown to the user.
 */
@Serializable
enum class ValueScale(val label: String) {
    /** Evenly. */
    LINEAR("Linear") {
        override fun curve(fraction: Double, min: Double, max: Double): Double = fraction
    },

    /**
     * By the logarithm of the value, so that each power of ten takes the same share of the colors.
     * With a minimum of zero or less, values are first moved up, so that the smallest becomes one.
     */
    LOGARITHMIC("Logarithmic") {
        override fun curve(fraction: Double, min: Double, max: Double): Double {
            val shift = if (min > 0 && max > 0) 0.0 else 1 - min(min, max)
            val low = ln(min + shift)
            return (ln(min + fraction * (max - min) + shift) - low) / (ln(max + shift) - low)
        }
    },

    /** By the square root of the share of the way, giving more colors to the lower values. */
    SQUARE_ROOT("Square root") {
        override fun curve(fraction: Double, min: Double, max: Double): Double = sqrt(fraction)
    },

    /** By the square of the share of the way, giving more colors to the higher values. */
    SQUARE("Square") {
        override fun curve(fraction: Double, min: Double, max: Double): Double = fraction * fraction
    },
    ;

    /**
     * Where [value] falls between [min] (0) and [max] (1), once spread by this scale.
     * Values beyond the two ends stop at them; with the same minimum and maximum, values below are 0, the others 1.
     */
    fun fraction(value: Double, min: Double, max: Double): Double = when {
        min == max -> if (value < min) 0.0 else 1.0
        else -> curve(((value - min) / (max - min)).coerceIn(0.0, 1.0), min, max)
    }

    /** Spreads [fraction], the share of the way from [min] to [max] (two different values), by this scale. */
    protected abstract fun curve(fraction: Double, min: Double, max: Double): Double
}
