/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.viewport

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.center
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.toSize
import it.unibo.alchemist.boundary.composeui.util.Snapshots.toWorldBounds
import it.unibo.alchemist.boundary.modelview.NodeSnapshot
import kotlin.math.max
import kotlin.math.min

/**
 * The plane, scaled evenly: [worldCenterX] and [worldCenterY] go to the viewport center,
 * and one world unit spans [pixelsPerUnit] pixels. The y axis points up.
 */
internal data class EuclideanProjection(
    val worldCenterX: Double,
    val worldCenterY: Double,
    val pixelsPerUnit: Float,
) : WorldProjection {
    init {
        require(pixelsPerUnit > 0f) { "The projection needs a positive number of pixels per unit." }
    }

    override fun distance(from: Offset, to: Offset, viewportSize: IntSize): Double =
        ((to - from).getDistance() / pixelsPerUnit).toDouble()

    override fun moved(coordinates: List<Double>, baseDelta: Offset, viewportSize: IntSize): List<Double> {
        val shift = listOf(baseDelta.x / pixelsPerUnit, -baseDelta.y / pixelsPerUnit)
        return coordinates.mapIndexed { index, coordinate -> coordinate + (shift.getOrNull(index)?.toDouble() ?: 0.0) }
    }

    override fun toBase(coordinates: List<Double>, viewportSize: IntSize): Offset {
        val center = viewportSize.toSize().center
        return Offset(
            x = center.x + ((coordinates[0] - worldCenterX) * pixelsPerUnit).toFloat(),
            y = center.y - ((coordinates[1] - worldCenterY) * pixelsPerUnit).toFloat(),
        )
    }

    override fun toWorld(base: Offset, viewportSize: IntSize): List<Double> {
        val center = viewportSize.toSize().center
        return listOf(
            worldCenterX + (base.x - center.x) / pixelsPerUnit,
            worldCenterY - (base.y - center.y) / pixelsPerUnit,
        )
    }

    companion object {
        private const val HORIZONTAL_MARGIN = 0.12f
        private const val VERTICAL_MARGIN = 0.14f
        private const val MIN_WORLD_SPAN = 1.0
        private const val MIN_PIXELS_PER_UNIT = 1f

        /** The projection showing all [nodes] in a viewport of [viewportSize]; `null` if there is nothing to fit. */
        fun fitting(nodes: List<NodeSnapshot>, viewportSize: IntSize): EuclideanProjection? = nodes
            .toWorldBounds()
            ?.takeIf { viewportSize.width > 0 && viewportSize.height > 0 }
            ?.let { bounds ->
                val xSpan = max(MIN_WORLD_SPAN, bounds.maxX - bounds.minX)
                val ySpan = max(MIN_WORLD_SPAN, bounds.maxY - bounds.minY)
                val width = viewportSize.width * (1f - HORIZONTAL_MARGIN * 2)
                val height = viewportSize.height * (1f - VERTICAL_MARGIN * 2)
                EuclideanProjection(
                    worldCenterX = (bounds.minX + bounds.maxX) / 2,
                    worldCenterY = (bounds.minY + bounds.maxY) / 2,
                    pixelsPerUnit = min(width / xSpan.toFloat(), height / ySpan.toFloat())
                        .coerceAtLeast(MIN_PIXELS_PER_UNIT),
                )
            }
    }
}
