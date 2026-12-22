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
import androidx.compose.ui.geometry.center
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import it.unibo.alchemist.boundary.composeui.canvas.Effect
import it.unibo.alchemist.boundary.composeui.canvas.EffectParameter
import it.unibo.alchemist.boundary.composeui.canvas.SceneEffect
import it.unibo.alchemist.boundary.composeui.canvas.ScreenScene
import it.unibo.alchemist.boundary.composeui.canvas.coloring.ColorSerializer
import it.unibo.alchemist.boundary.composeui.util.RoundLengths
import it.unibo.alchemist.boundary.composeui.view.theme.Cyan
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Lines of one [color], [thickness] thick, and the axes, through the origin of the world, in [axisColor].
 * In [worldUnits], the lines are [spacing] apart in the world, and as thick as [thickness] in the world;
 * otherwise, they are at round world coordinates, 1, 2 or 5 times a power of ten, at least [spacing] dp apart,
 * and [thickness] dp thick.
 *
 * @property color the color of the lines.
 * @property axisColor the color of the axes.
 * @property spacing how far apart the lines are, in the world, or how close they may get, in dp.
 * @property thickness how thick the lines are, in the world or in dp; the axes are thicker.
 * @property worldUnits whether [spacing] and [thickness] are in the units of the world, rather than in dp.
 */
@Immutable
@Serializable
@SerialName("Grid")
data class Grid(
    override val name: String = "Grid",
    override val enabled: Boolean = true,
    @Serializable(with = ColorSerializer::class)
    val color: Color = DEFAULT_LINE_COLOR,
    @Serializable(with = ColorSerializer::class)
    val axisColor: Color = DEFAULT_AXIS_COLOR,
    val spacing: Float = WORLD_SPACING,
    val thickness: Float = WORLD_THICKNESS,
    val worldUnits: Boolean = true,
) : SceneEffect {
    init {
        require(spacing > 0f) { "The spacing of the grid must be positive: $spacing" }
        require(thickness >= 0f) { "The thickness of the grid cannot be negative: $thickness" }
    }

    override val parameters: List<EffectParameter>
        get() = listOf(
            EffectParameter.Paint("Lines", color) { copy(color = it) },
            EffectParameter.Paint("Axes", axisColor) { copy(axisColor = it) },
            // The numbers mean something else in the other units: they start again from its defaults.
            EffectParameter.Toggle("World units", worldUnits) { world ->
                when {
                    world -> copy(worldUnits = true, spacing = WORLD_SPACING, thickness = WORLD_THICKNESS)
                    else -> copy(worldUnits = false, spacing = SCREEN_SPACING, thickness = SCREEN_THICKNESS)
                }
            },
            EffectParameter.Number(
                label = "Spacing",
                value = spacing,
                range = if (worldUnits) WORLD_SPACINGS else SPACINGS,
                bounds = EffectParameter.Number.POSITIVE,
            ) { copy(spacing = it) },
            EffectParameter.Number(
                label = "Thickness",
                value = thickness,
                range = if (worldUnits) WORLD_THICKNESSES else THICKNESSES,
            ) { copy(thickness = it) },
        )

    override fun DrawScope.draw(scene: ScreenScene, opacity: Float) {
        val corners = with(size.toRect()) {
            listOf(topLeft, topRight, bottomLeft, bottomRight)
        }.mapNotNull(scene::toWorld)
        // How long one pixel is in the world.
        val pixel = scene.distance(size.center, size.center + Offset(1f, 0f))
        val step = when {
            worldUnits -> spacing.toDouble()
            else -> pixel?.let { RoundLengths.atLeast(it * spacing.dp.toPx()) }
        }
        val width = when {
            worldUnits -> pixel?.let { thickness / it.toFloat() }
            else -> thickness.dp.toPx()
        }
        if (corners.size == CORNERS && step != null && width != null && width > 0f) {
            val xs = corners.map { it[0] }
            val ys = corners.map { it[1] }
            val verticals = RoundLengths.multiples(step, xs.min(), xs.max())
            val horizontals = RoundLengths.multiples(step, ys.min(), ys.max())
            fun line(from: List<Double>, to: List<Double>, axis: Boolean) {
                val start = scene.toScreen(from)
                val end = scene.toScreen(to)
                if (start != null && end != null) {
                    val tint = if (axis) axisColor else color
                    drawLine(
                        color = tint.copy(alpha = tint.alpha * opacity),
                        start = start,
                        end = end,
                        strokeWidth = if (axis) width * AXIS_SCALE else width,
                        cap = StrokeCap.Round,
                    )
                }
            }
            // Lines closer than a pixel would only blur the canvas, and could be too many to draw.
            if (verticals.last - verticals.first + horizontals.last - horizontals.first < MAX_LINES) {
                verticals.forEach { index ->
                    line(listOf(index * step, ys.min()), listOf(index * step, ys.max()), axis = index == 0L)
                }
                horizontals.forEach { index ->
                    line(listOf(xs.min(), index * step), listOf(xs.max(), index * step), axis = index == 0L)
                }
            }
        }
    }

    override fun withEnabled(enabled: Boolean): Effect = copy(enabled = enabled)

    override fun withName(name: String): Effect = copy(name = name)

    /** The defaults. */
    companion object {
        /** The default spacing of the lines, in dp. */
        const val SCREEN_SPACING = 48f

        /** The default thickness of the lines, in dp. */
        const val SCREEN_THICKNESS = 1f

        /** The default spacing of the lines in the units of the world, the units by default. */
        const val WORLD_SPACING = 1f

        /** The default thickness of the lines in the units of the world, the units by default. */
        const val WORLD_THICKNESS = 0.02f

        private const val AXIS_SCALE = 1.5f
        private const val CORNERS = 4
        private const val MAX_LINES = 2_000

        /** The default color of the axes. */
        val DEFAULT_AXIS_COLOR = Cyan.copy(alpha = 0.5f)

        /** The default color of the lines. */
        val DEFAULT_LINE_COLOR = Cyan.copy(alpha = 0.18f)

        private val SPACINGS = 8f..200f
        private val THICKNESSES = 0f..10f
        private val WORLD_SPACINGS = 0.1f..100f
        private val WORLD_THICKNESSES = 0f..1f
    }
}
