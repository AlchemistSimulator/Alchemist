/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.effects

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect

/**
 * What is being dragged, if anything, the pointer dragging it, and the drop targets, each with the place it puts
 * what is dropped on it, and its bounds, all in the coordinates of the window. Places are of type [T].
 */
@Stable
internal class DragState<T : Any> {
    private val places = mutableMapOf<Any, T>()
    private val bounds = mutableMapOf<Any, Rect>()

    /** Whether dropping copies, rather than moves. */
    var copying: Boolean by mutableStateOf(false)

    /** Where what is dragged comes from, if anything is. */
    var dragged: T? by mutableStateOf(null)
        private set

    /** Where the pointer is. */
    var pointer: Offset by mutableStateOf(Offset.Zero)
        private set

    /** The drop target under the pointer, while dragging. */
    val hovered: Any?
        get() = dragged?.let { bounds.entries.firstOrNull { (_, area) -> pointer in area }?.key }

    /** Stops dragging, changing nothing. */
    fun cancel() {
        dragged = null
    }

    /** Stops dragging, passing where the dragged comes from and where it goes to [onDrop], if anywhere. */
    fun drop(onDrop: (from: T, to: T, copy: Boolean) -> Unit) {
        val from = dragged
        val to = hovered?.let(places::get)
        dragged = null
        if (from != null && to != null) {
            onDrop(from, to, copying)
        }
    }

    /** Forgets the drop target [key], no longer shown. */
    fun forget(key: Any) {
        places -= key
        bounds -= key
    }

    /** Follows the pointer as it moves by [delta]. */
    fun moveBy(delta: Offset) {
        pointer += delta
    }

    /** Records that dropping on the target [key], within [area], puts what is dropped at [place]. */
    fun place(key: Any, place: T, area: Rect) {
        places[key] = place
        bounds[key] = area
    }

    /** Starts dragging what is at [place], with the pointer [at]. */
    fun start(place: T, at: Offset) {
        dragged = place
        pointer = at
    }
}
