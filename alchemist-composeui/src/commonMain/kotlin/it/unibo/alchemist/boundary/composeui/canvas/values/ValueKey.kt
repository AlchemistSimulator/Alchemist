/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.canvas.values

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.unibo.alchemist.boundary.composeui.canvas.CornerDrawing
import it.unibo.alchemist.boundary.composeui.canvas.Effect
import it.unibo.alchemist.boundary.composeui.canvas.EffectParameter
import it.unibo.alchemist.boundary.composeui.canvas.ScreenCorner
import it.unibo.alchemist.boundary.composeui.canvas.ScreenScene
import it.unibo.alchemist.boundary.composeui.canvas.coloring.ColorSerializer
import it.unibo.alchemist.boundary.composeui.util.DisplayValues.formatSignificant
import it.unibo.alchemist.boundary.composeui.view.theme.Ink
import kotlinx.serialization.Serializable

/**
 * A key of a value, in a [corner] of the viewport: its name, a bar of its colors and sizes from the lowest to the
 * highest value, and three values under the bar.
 *
 * @property shown whether the key is drawn.
 * @property textColor the color of its text.
 * @property corner the corner it is in.
 * @property shiftX how far it is moved from its place, sideways, in dp.
 * @property shiftY how far it is moved from its place, up or down, in dp.
 */
@Serializable
data class ValueKey(
    val shown: Boolean = true,
    @Serializable(with = ColorSerializer::class)
    val textColor: Color = DEFAULT_TEXT_COLOR,
    val corner: ScreenCorner = ScreenCorner.BOTTOM_RIGHT,
    val shiftX: Float = 0f,
    val shiftY: Float = 0f,
) {
    /** The settings, named after [label], changed through [set]. */
    fun parameters(label: String, set: (ValueKey) -> Effect): List<EffectParameter> = buildList {
        add(EffectParameter.Toggle("$label key", shown) { set(copy(shown = it)) })
        if (shown) {
            add(EffectParameter.Paint("$label key text", textColor) { set(copy(textColor = it)) })
            add(
                EffectParameter.Choice("$label key corner", corner.ordinal, ScreenCorner.entries.map { it.label }) {
                    set(copy(corner = ScreenCorner.entries[it]))
                },
            )
            add(EffectParameter.Number("$label key shift X", shiftX, SHIFTS) { set(copy(shiftX = it)) })
            add(EffectParameter.Number("$label key shift Y", shiftY, SHIFTS) { set(copy(shiftY = it)) })
        }
    }

    /**
     * The key of [value], named [name], with [opacity]: a bar with, from the lowest value (0) to the highest (1),
     * the color [colorAt] and the height [heightAt], from 0 to 1, of each; `null` if not shown, or if no molecule
     * is chosen.
     */
    fun Density.drawing(
        scene: ScreenScene,
        opacity: Float,
        name: String,
        value: ValueSource,
        colorAt: (Float) -> Color,
        heightAt: (Float) -> Float,
    ): CornerDrawing? = takeIf { shown && value.molecule.isNotEmpty() }?.run {
        val style = TextStyle(color = textColor.copy(alpha = textColor.alpha * opacity), fontSize = TEXT_SIZE.sp)
        val title = scene.textMeasurer.measure("$name: ${value.label}", style)
        val numbers = listOf(value.min, (value.min + value.max) / 2, value.max).map {
            scene.textMeasurer.measure(it.toDouble().formatSignificant(), style)
        }
        val gap = GAP.dp.toPx()
        val bar = Size(WIDTH.dp.toPx(), BAR_HEIGHT.dp.toPx())
        val width = maxOf(bar.width, title.size.width.toFloat())
        val height = title.size.height + gap + bar.height + gap + numbers.first().size.height
        CornerDrawing(corner, Size(width, height), Offset(shiftX.dp.toPx(), shiftY.dp.toPx())) { topLeft ->
            drawText(title, topLeft = topLeft)
            val barTop = topLeft + Offset(0f, title.size.height + gap)
            val step = bar.width / STEPS
            for (index in 0 until STEPS) {
                val fraction = value.fractionOf(value.min + (value.max - value.min) * (index + 0.5) / STEPS)
                val tint = colorAt(fraction)
                val tall = bar.height * heightAt(fraction).coerceIn(0f, 1f)
                drawRect(
                    color = tint.copy(alpha = tint.alpha * opacity),
                    topLeft = barTop + Offset(index * step, bar.height - tall),
                    // A little wider than a step, so no seam shows between two.
                    size = Size(step + 1f, tall),
                )
            }
            val numbersTop = barTop.y + bar.height + gap
            numbers.forEachIndexed { index, number ->
                val left = barTop.x + (bar.width - number.size.width) * index / (numbers.size - 1)
                drawText(number, topLeft = Offset(left, numbersTop))
            }
        }
    }

    /** The defaults. */
    companion object {
        private const val BAR_HEIGHT = 8f
        private const val GAP = 2f
        private const val STEPS = 48
        private const val TEXT_SIZE = 11f
        private const val WIDTH = 120f

        /** The default color of the text. */
        val DEFAULT_TEXT_COLOR = Ink.copy(alpha = 0.8f)

        private val SHIFTS = 0f..200f
    }
}
