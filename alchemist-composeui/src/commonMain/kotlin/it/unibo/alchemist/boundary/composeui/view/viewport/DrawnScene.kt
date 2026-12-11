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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.unit.IntSize
import it.unibo.alchemist.boundary.composeui.effect.ScreenCorner
import it.unibo.alchemist.boundary.composeui.effect.ScreenLink
import it.unibo.alchemist.boundary.composeui.effect.ScreenScene
import it.unibo.alchemist.boundary.composeui.effect.TrailPoint

/**
 * The scene of one frame, seen through [camera] and [projection] in a viewport of [viewportSize],
 * of which the other controls leave [free] a part, reaching into it by [clearances] in their corners:
 * the links are worked out only if an effect draws them.
 */
internal class DrawnScene(
    private val camera: ViewportCameraState,
    private val projection: WorldProjection?,
    private val viewportSize: IntSize,
    override val textMeasurer: TextMeasurer,
    override val free: Rect,
    override val time: Double? = null,
    override val trails: Map<Int, List<TrailPoint>> = emptyMap(),
    private val clearances: Map<ScreenCorner, Float> = emptyMap(),
    findLinks: () -> List<ScreenLink>,
) : ScreenScene {
    override val links: List<ScreenLink> by lazy(LazyThreadSafetyMode.NONE, findLinks)

    override val zoom: Float get() = camera.zoom

    override fun clearance(corner: ScreenCorner): Float = clearances[corner] ?: 0f

    override fun distance(from: Offset, to: Offset): Double? = projection?.distance(
        camera.toBase(from, viewportSize),
        camera.toBase(to, viewportSize),
        viewportSize,
    )

    override fun toScreen(coordinates: List<Double>): Offset? =
        projection?.let { camera.toScreen(it.toBase(coordinates, viewportSize), viewportSize) }

    override fun toWorld(position: Offset): List<Double>? =
        projection?.toWorld(camera.toBase(position, viewportSize), viewportSize)
}
