/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.canvas.coloring

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

private const val FULL_TURN = 360f
private const val SECTOR = 60f
private const val SECTORS = 6f
private const val GREEN_SECTOR = 2f
private const val BLUE_SECTOR = 4f

/**
 * A color as a chooser shows it: its [hue], in degrees, its [saturation], its [value], and its [alpha], all from 0 to 1
 * but the hue. Unlike a [Color], it keeps the hue of grays and black, so the chooser does not lose it.
 */
@Immutable
internal data class HsvColor(val hue: Float, val saturation: Float, val value: Float, val alpha: Float) {
    /** This color, to draw. */
    fun toColor(): Color = Color.hsv(
        hue = hue.coerceIn(0f, FULL_TURN),
        saturation = saturation.coerceIn(0f, 1f),
        value = value.coerceIn(0f, 1f),
        alpha = alpha.coerceIn(0f, 1f),
    )

    /** The color [fraction] of the way from this one (0) to [other] (1), in each of hue, saturation and value. */
    fun towards(other: HsvColor, fraction: Float): HsvColor = HsvColor(
        hue = mix(hue, other.hue, fraction),
        saturation = mix(saturation, other.saturation, fraction),
        value = mix(value, other.value, fraction),
        alpha = mix(alpha, other.alpha, fraction),
    )

    private fun mix(start: Float, end: Float, fraction: Float): Float = start + (end - start) * fraction

    companion object {
        /** The hue, saturation and value of [color]. */
        fun of(color: Color): HsvColor {
            val brightest = maxOf(color.red, color.green, color.blue)
            val spread = brightest - minOf(color.red, color.green, color.blue)
            val sector = when {
                spread == 0f -> 0f
                brightest == color.red -> ((color.green - color.blue) / spread).mod(SECTORS)
                brightest == color.green -> (color.blue - color.red) / spread + GREEN_SECTOR
                else -> (color.red - color.green) / spread + BLUE_SECTOR
            }
            return HsvColor(
                hue = sector * SECTOR,
                saturation = if (brightest == 0f) 0f else spread / brightest,
                value = brightest,
                alpha = color.alpha,
            )
        }
    }
}
