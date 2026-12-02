/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.viewport

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.toSize
import it.unibo.alchemist.boundary.modelview.BoundingBox
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.log2
import kotlin.math.pow

/**
 * The margin added on each side, as a share of the world span of the view along that axis:
 * room for effects reaching past their nodes, and for panning.
 */
private const val REGION_MARGIN = 0.25

/**
 * The step of the grid the region is rounded to, as a share of the world span of the view along each axis,
 * raised to the next power of two, in world units.
 */
private const val REGION_GRID = 0.25

/**
 * Maps world positions to base positions, on screen with no pan and no zoom.
 * The viewport keeps the first one it gets, so the mapping never changes under the user.
 * Only the first two coordinates are drawn: the others are kept as they are.
 */
@Immutable
internal interface WorldProjection {
    /** The world distance between the base positions [from] and [to], in a viewport of [viewportSize]. */
    fun distance(from: Offset, to: Offset, viewportSize: IntSize): Double

    /** The world position [coordinates] moved by [baseDelta] in base coordinates, in a viewport of [viewportSize]. */
    fun moved(coordinates: List<Double>, baseDelta: Offset, viewportSize: IntSize): List<Double>

    /**
     * The part of the world to ask the simulation for, seen through [camera] in a viewport of [viewportSize];
     * `null` if the viewport has no size, or the view is too small or too large to measure.
     * It is the view widened by [REGION_MARGIN] on each side, rounded outwards to a grid finer than the view,
     * so that small pans and zooms keep asking for the same region.
     * Projections whose view is not a box in the world, such as across the antimeridian, override it.
     */
    fun regionInView(camera: ViewportCameraState, viewportSize: IntSize): BoundingBox? =
        viewportSize.takeIf { it.width > 0 && it.height > 0 }?.let { size ->
            val view = camera.toBase(Rect(Offset.Zero, size.toSize()), size)
            val corners = listOf(view.topLeft, view.topRight, view.bottomLeft, view.bottomRight)
                .map { toWorld(it, size) }
            val dimensions = corners.first().indices
            val low = dimensions.map { dimension -> corners.minOf { it[dimension] } }
            val high = dimensions.map { dimension -> corners.maxOf { it[dimension] } }
            val spans = dimensions.map { dimension -> high[dimension] - low[dimension] }
            spans.takeIf { all -> all.all { span -> span > 0.0 && span.isFinite() } }?.let { measured ->
                val steps = measured.map { span -> 2.0.pow(ceil(log2(span * REGION_GRID))) }
                BoundingBox(
                    min = dimensions.map { floor((low[it] - measured[it] * REGION_MARGIN) / steps[it]) * steps[it] },
                    max = dimensions.map { ceil((high[it] + measured[it] * REGION_MARGIN) / steps[it]) * steps[it] },
                )
            }
        }

    /** The base position of the world position [coordinates], in a viewport of [viewportSize]. */
    fun toBase(coordinates: List<Double>, viewportSize: IntSize): Offset

    /**
     * The world position of the base position [base], in a viewport of [viewportSize]:
     * only the coordinates that are drawn.
     */
    fun toWorld(base: Offset, viewportSize: IntSize): List<Double>
}
