/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */
package it.unibo.alchemist.boundary.composeui.view.state.edits

/**
 * Changes to items [T], each at a place [P]: groups of effects, or effects.
 * An item put at a place goes under the one there now; the size of its list puts it on top.
 */
internal interface StackEdits<P, T> {
    /** Puts [item] at [place]. */
    fun add(item: T, place: P)

    /** Moves the item at [from] to [to], or copies it there if [copy]. */
    fun move(from: P, to: P, copy: Boolean)

    /** Removes the item at [place]. */
    fun remove(place: P)

    /** Names the item at [place] [name]. */
    fun rename(place: P, name: String)

    /** Swaps the item at [place] with the one over it if [up], or with the one under it. */
    fun shift(place: P, up: Boolean)

    /** Shows the item at [place] if hidden, and hides it if shown. */
    fun toggle(place: P)
}
