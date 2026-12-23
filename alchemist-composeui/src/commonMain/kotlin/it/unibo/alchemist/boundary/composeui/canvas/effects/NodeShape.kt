/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.canvas.effects

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.sqrt
import kotlinx.serialization.Serializable

/*
 * Outside the enum: kotlinx.serialization keeps the serializer of an enum in its companion object,
 * and fails at runtime if the enum declares a private one.
 */

/** The width of the line of a ring, in radii. */
private const val RING_WIDTH = 0.35f

/** The width of the arms of a cross, in radii. */
private const val CROSS_WIDTH = 0.5f

/**
 * How a node is drawn.
 *
 * @property label the name shown to the user.
 * @property rotationMatters whether turning a node changes how it looks.
 */
@Serializable
enum class NodeShape(val label: String, val rotationMatters: Boolean = true) {
    /** A disc. */
    DISC("Disc", rotationMatters = false) {
        override fun DrawScope.drawUpright(center: Offset, radius: Float, color: Color) {
            drawCircle(color = color, radius = radius, center = center)
        }
    },

    /** The outline of a disc. */
    RING("Ring", rotationMatters = false) {
        override fun DrawScope.drawUpright(center: Offset, radius: Float, color: Color) {
            val width = radius * RING_WIDTH
            drawCircle(color = color, radius = radius - width / 2, center = center, style = Stroke(width = width))
        }
    },

    /** A square, as wide as the disc. */
    SQUARE("Square") {
        override fun DrawScope.drawUpright(center: Offset, radius: Float, color: Color) {
            drawRect(color = color, topLeft = center - Offset(radius, radius), size = Size(2 * radius, 2 * radius))
        }
    },

    /** A square standing on a corner, as tall and wide as the disc. */
    DIAMOND("Diamond") {
        override fun DrawScope.drawUpright(center: Offset, radius: Float, color: Color) {
            drawPolygon(
                color,
                listOf(
                    center + Offset(0f, -radius),
                    center + Offset(radius, 0f),
                    center + Offset(0f, radius),
                    center + Offset(-radius, 0f),
                ),
            )
        }
    },

    /** A triangle pointing up, with its corners on the edge of the disc. */
    TRIANGLE("Triangle") {
        override fun DrawScope.drawUpright(center: Offset, radius: Float, color: Color) {
            val side = radius * sqrt(3f) / 2
            drawPolygon(
                color,
                listOf(
                    center + Offset(0f, -radius),
                    center + Offset(side, radius / 2),
                    center + Offset(-side, radius / 2),
                ),
            )
        }
    },

    /** A plus sign, as tall and wide as the disc. */
    CROSS("Cross") {
        override fun DrawScope.drawUpright(center: Offset, radius: Float, color: Color) {
            val half = radius * CROSS_WIDTH / 2
            drawRect(color = color, topLeft = center - Offset(radius, half), size = Size(2 * radius, 2 * half))
            drawRect(color = color, topLeft = center - Offset(half, radius), size = Size(2 * half, 2 * radius))
        }
    },
    ;

    /**
     * Draws a node of this shape at [center], [radius] pixels from its center to its edge, in [color],
     * turned clockwise by [rotation] degrees; nothing, with no radius.
     */
    internal fun DrawScope.draw(center: Offset, radius: Float, color: Color, rotation: Float = 0f) {
        // With no radius, nothing: a ring or a cross would be drawn with strokes 0 wide, one pixel wide.
        if (radius > 0f) {
            rotate(degrees = rotation, pivot = center) { drawUpright(center, radius, color) }
        }
    }

    /** Draws a node of this shape at [center], [radius] pixels from its center to its edge, in [color], upright. */
    protected abstract fun DrawScope.drawUpright(center: Offset, radius: Float, color: Color)
}

/** Fills the polygon with [corners], in order, with [color]. */
private fun DrawScope.drawPolygon(color: Color, corners: List<Offset>) {
    val path = Path().apply {
        moveTo(corners.first().x, corners.first().y)
        corners.drop(1).forEach { lineTo(it.x, it.y) }
        close()
    }
    drawPath(path = path, color = color)
}
