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
import androidx.compose.ui.geometry.center
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import it.unibo.alchemist.boundary.composeui.util.RoundLengths
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Lines of one [color] at round world coordinates, 1, 2 or 5 times a power of ten,
 * at least [spacing] apart on screen; the axes, through the origin of the world, in [axisColor].
 *
 * @property spacing how close the lines may get, in dp.
 */
@Immutable
@Serializable
@SerialName("Grid")
internal data class Grid(
    override val name: String = "Grid",
    override val enabled: Boolean = true,
    @Serializable(with = ColorSerializer::class)
    val color: Color = DEFAULT_LINE_COLOR,
    @Serializable(with = ColorSerializer::class)
    val axisColor: Color = DEFAULT_AXIS_COLOR,
    val spacing: Float = DEFAULT_SPACING,
) : SceneEffect {
    init {
        require(spacing > 0f) { "The spacing of the grid must be positive: $spacing" }
    }

    override fun DrawScope.draw(scene: ScreenScene, opacity: Float) {
        val corners = with(size.toRect()) {
            listOf(topLeft, topRight, bottomLeft, bottomRight)
        }.mapNotNull(scene::toWorld)
        val step = scene.distance(size.center, size.center + Offset(spacing.dp.toPx(), 0f))?.let(RoundLengths::atLeast)
        if (corners.size == CORNERS && step != null) {
            val xs = corners.map { it[0] }
            val ys = corners.map { it[1] }
            fun line(from: List<Double>, to: List<Double>, axis: Boolean) {
                val start = scene.toScreen(from)
                val end = scene.toScreen(to)
                if (start != null && end != null) {
                    val tint = if (axis) axisColor else color
                    drawLine(
                        color = tint.copy(alpha = tint.alpha * opacity),
                        start = start,
                        end = end,
                        strokeWidth = (if (axis) AXIS_WIDTH else LINE_WIDTH).dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            }
            RoundLengths.multiples(step, xs.min(), xs.max()).forEach { index ->
                line(listOf(index * step, ys.min()), listOf(index * step, ys.max()), axis = index == 0L)
            }
            RoundLengths.multiples(step, ys.min(), ys.max()).forEach { index ->
                line(listOf(xs.min(), index * step), listOf(xs.max(), index * step), axis = index == 0L)
            }
        }
    }

    companion object {
        /** The default spacing of the lines, in dp. */
        const val DEFAULT_SPACING = 48f

        private const val AXIS_WIDTH = 1.5f
        private const val CORNERS = 4
        private const val LINE_WIDTH = 1f

        /** The default color of the axes. */
        val DEFAULT_AXIS_COLOR = Color(0xB3CED4DA)

        /** The default color of the lines. */
        val DEFAULT_LINE_COLOR = Color(0x52CED4DA)
    }
}
