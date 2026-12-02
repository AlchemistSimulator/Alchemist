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
import androidx.compose.ui.unit.IntSize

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

    /** The base position of the world position [coordinates], in a viewport of [viewportSize]. */
    fun toBase(coordinates: List<Double>, viewportSize: IntSize): Offset
}
