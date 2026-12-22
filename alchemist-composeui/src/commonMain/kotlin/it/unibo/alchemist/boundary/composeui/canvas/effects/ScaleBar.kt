/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.canvas.effects

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.unibo.alchemist.boundary.composeui.canvas.CornerDrawing
import it.unibo.alchemist.boundary.composeui.canvas.Effect
import it.unibo.alchemist.boundary.composeui.canvas.EffectParameter
import it.unibo.alchemist.boundary.composeui.canvas.SceneEffect
import it.unibo.alchemist.boundary.composeui.canvas.ScreenCorner
import it.unibo.alchemist.boundary.composeui.canvas.ScreenScene
import it.unibo.alchemist.boundary.composeui.canvas.coloring.ColorSerializer
import it.unibo.alchemist.boundary.composeui.util.DisplayValues.formatSignificant
import it.unibo.alchemist.boundary.composeui.util.RoundLengths
import it.unibo.alchemist.boundary.composeui.view.theme.Ink
import it.unibo.alchemist.boundary.composeui.view.theme.OverlayMargin
import kotlin.math.min
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * A bar with its length in the world, measured where it is drawn: on maps, the scale changes from place to place.
 * It sits in a [corner] of the part of the viewport that the other controls leave free.
 * Its length is a round number, 1, 2 or 5 times a power of ten, as long as fits in [width];
 * ticks mark its start, its half and its end, the last two numbered.
 *
 * @property color the color of the bar and of its label.
 * @property corner the corner the bar is in.
 * @property width the longest the bar gets, in dp, if the free part of the viewport is wide enough.
 */
@Immutable
@Serializable
@SerialName("ScaleBar")
data class ScaleBar(
    override val name: String = "Scale bar",
    override val enabled: Boolean = true,
    @Serializable(with = ColorSerializer::class)
    val color: Color = DEFAULT_SCALE_COLOR,
    val corner: ScreenCorner = ScreenCorner.BOTTOM_LEFT,
    val width: Float = DEFAULT_WIDTH,
) : SceneEffect {
    init {
        require(width > 0f) { "The width of the scale bar must be positive: $width" }
    }

    override val parameters: List<EffectParameter>
        get() = listOf(
            EffectParameter.Paint("Color", color) { copy(color = it) },
            EffectParameter.Choice("Corner", corner.ordinal, ScreenCorner.entries.map { it.label }) {
                copy(corner = ScreenCorner.entries[it])
            },
            EffectParameter.Number("Width", width, WIDTHS, EffectParameter.Number.POSITIVE) { copy(width = it) },
        )

    override fun DrawScope.cornerDrawings(scene: ScreenScene, opacity: Float): List<CornerDrawing> {
        val tint = color.copy(alpha = color.alpha * opacity)
        val free = scene.free
        val longest = maxOf(0f, min(width.dp.toPx(), free.width - 2 * OverlayMargin.toPx()))
        val tick = TICK_HEIGHT.dp.toPx()
        val stroke = STROKE_WIDTH.dp.toPx()
        val gap = LABEL_GAP.dp.toPx()
        val style = TextStyle(color = tint, fontSize = LABEL_SIZE.sp)
        val labelHeight = scene.textMeasurer.measure("0", style).size.height
        val drawing = CornerDrawing(corner, Size(longest, labelHeight + gap + 2 * tick)) { topLeft ->
            val y = topLeft.y + labelHeight + gap + tick
            val left = topLeft.x
            val world = if (longest > 0f) scene.distance(Offset(left, y), Offset(left + longest, y)) else null
            val length = world?.let(RoundLengths::atMost)
            if (world != null && length != null) {
                val pixels = (longest * length / world).toFloat()
                val start = Offset(if (corner.left) left else left + longest - pixels, y)
                val up = Offset(0f, tick)
                fun line(from: Offset, to: Offset) =
                    drawLine(color = tint, start = from, end = to, strokeWidth = stroke, cap = StrokeCap.Round)
                line(start, start + Offset(pixels, 0f))
                line(start - up, start + up)
                // The half and the whole length, each numbered above its tick, within the free part of the viewport.
                listOf(1, 2).forEach { halves ->
                    val mark = start + Offset(pixels * halves / 2, 0f)
                    line(mark - up, mark + up)
                    val label = scene.textMeasurer.measure((length * halves / 2).formatSignificant(), style)
                    val labelLeft = (mark.x - label.size.width / 2f)
                        .coerceAtMost(free.right - label.size.width)
                        .coerceAtLeast(free.left)
                    drawText(label, topLeft = Offset(labelLeft, y - tick - gap - label.size.height))
                }
            }
        }
        return listOf(drawing)
    }

    // Everything is drawn in its corner.
    override fun DrawScope.draw(scene: ScreenScene, opacity: Float) = Unit

    override fun withEnabled(enabled: Boolean): Effect = copy(enabled = enabled)

    override fun withName(name: String): Effect = copy(name = name)

    /** The defaults. */
    companion object {
        /** The default longest length of the bar, in dp. */
        const val DEFAULT_WIDTH = 120f

        private const val LABEL_GAP = 2f
        private const val LABEL_SIZE = 11f
        private const val STROKE_WIDTH = 1.5f
        private const val TICK_HEIGHT = 4f

        /** The default color of the bar and of its label. */
        val DEFAULT_SCALE_COLOR = Ink.copy(alpha = 0.8f)

        private val WIDTHS = 40f..400f
    }
}
