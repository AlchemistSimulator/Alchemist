/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.effect

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.text.TextMeasurer

/**
 * The scene as it is on screen, for the scene effects.
 */
interface ScreenScene {
    /** The part of the viewport that the other controls leave free, where effects fixed on screen go. */
    val free: Rect

    /** The links between nodes on screen. */
    val links: List<ScreenLink>

    /** Measures text, to draw it with `drawText`. */
    val textMeasurer: TextMeasurer

    /** The time of the simulation drawn; `null` before the first snapshot. */
    val time: Double?

    /**
     * Where each node shown was, by id, with what it carried, from the oldest moment recorded to the latest:
     * moments are kept as far back as the effects shown look ([SceneEffect.lookBack]).
     */
    val trails: Map<Int, List<TrailPoint>>

    /** The zoom of the viewport. */
    val zoom: Float

    /**
     * How far the controls in [corner] reach into the free part of the viewport, in pixels,
     * from its top edge for the top corners and from its bottom edge for the bottom ones; 0 if none is there.
     */
    fun clearance(corner: ScreenCorner): Float

    /** The world distance between the screen points [from] and [to]; `null` until the viewport shows the world. */
    fun distance(from: Offset, to: Offset): Double?

    /** Where the world position [coordinates] is on screen; `null` until the viewport shows the world. */
    fun toScreen(coordinates: List<Double>): Offset?

    /** The world position, the coordinates drawn only, of the screen point [position]; `null` likewise. */
    fun toWorld(position: Offset): List<Double>?
}
