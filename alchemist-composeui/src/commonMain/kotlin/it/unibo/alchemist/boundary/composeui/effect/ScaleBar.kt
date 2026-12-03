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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.unibo.alchemist.boundary.composeui.view.theme.OverlayMargin
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * A bar with its length in the world, measured where it is drawn: on maps, the scale changes from place to place.
 * It sits in a [corner] of the part of the viewport that the other controls leave free.
 * Its length is a round number, 1, 2 or 5 times a power of ten, as long as fits in [width];
 * ticks mark its start, its half and its end, the last two numbered.
 *
 * @property width the longest the bar gets, in dp, if the free part of the viewport is wide enough.
 */
@Immutable
@Serializable
@SerialName("ScaleBar")
internal data class ScaleBar(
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

    override fun DrawScope.draw(scene: ScreenScene, opacity: Float) {
        val tint = color.copy(alpha = color.alpha * opacity)
        val free = scene.free
        val margin = OverlayMargin.toPx()
        val longest = min(width.dp.toPx(), free.width - 2 * margin)
        val tick = TICK_HEIGHT.dp.toPx()
        val stroke = STROKE_WIDTH.dp.toPx()
        val style = TextStyle(color = tint, fontSize = LABEL_SIZE.sp)
        val labelHeight = scene.textMeasurer.measure("0", style).size.height
        val y = when {
            corner.top -> free.top + margin + labelHeight + LABEL_GAP.dp.toPx() + tick
            else -> free.bottom - margin - tick
        }
        val left = if (corner.left) free.left + margin else free.right - margin - longest
        val world = if (longest > 0f) scene.distance(Offset(left, y), Offset(left + longest, y)) else null
        val length = world?.let(::roundLength)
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
                val label = scene.textMeasurer.measure((length * halves / 2).toLabel(), style)
                val labelLeft = maxOf(free.left, minOf(mark.x - label.size.width / 2f, free.right - label.size.width))
                drawText(label, topLeft = Offset(labelLeft, y - tick - LABEL_GAP.dp.toPx() - label.size.height))
            }
        }
    }

    companion object {
        /** The default longest length of the bar, in dp. */
        const val DEFAULT_WIDTH = 120f

        private const val LABEL_GAP = 2f
        private const val LABEL_SIZE = 11f
        private const val SIGNIFICANT_DIGITS = 3
        private const val STROKE_WIDTH = 1.5f
        private const val TICK_HEIGHT = 4f

        /** The default color of the bar and of its label. */
        val DEFAULT_SCALE_COLOR = Color(0xCC0B1220)

        private val ROUND_STEPS = listOf(1.0, 2.0, 5.0)

        /**
         * The longest round length, 1, 2 or 5 times a power of ten, within [world];
         * `null` if [world] is not a positive length.
         */
        fun roundLength(world: Double): Double? = world
            .takeIf { it > 0.0 && it.isFinite() }
            ?.let { 10.0.pow(floor(log10(it))) }
            ?.let { magnitude -> ROUND_STEPS.map { it * magnitude }.last { it <= world } }

        /** This positive length as text, written out in full, with up to three significant digits: 500, 2.5, 0.02. */
        fun Double.toLabel(): String {
            val exponent = floor(log10(this)).toInt() - SIGNIFICANT_DIGITS + 1
            val digits = (this / 10.0.pow(exponent)).roundToLong().toString()
            return when {
                exponent >= 0 -> digits + "0".repeat(exponent)
                else -> digits.padStart(1 - exponent, '0').let { padded ->
                    "${padded.dropLast(-exponent)}.${padded.takeLast(-exponent)}".trimEnd('0').trimEnd('.')
                }
            }
        }
    }
}
