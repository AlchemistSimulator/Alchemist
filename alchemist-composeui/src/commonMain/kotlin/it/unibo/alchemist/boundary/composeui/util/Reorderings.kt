/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.util

/**
 * Lists in a new order: elements moved, copied, swapped or removed by index.
 */
internal object Reorderings {
    /**
     * This list, with the element at [from] moved to [to], before the element there now, or copied there if [copy];
     * the size of the list puts it last. Moving an element where it is changes nothing.
     */
    fun <T> List<T>.moved(from: Int, to: Int, copy: Boolean): List<T> {
        val left = if (copy) this else without(from)
        // Removing the element shifts back the ones after it.
        val at = (to - if (!copy && from < to) 1 else 0).coerceIn(0, left.size)
        return left.take(at) + this[from] + left.drop(at)
    }

    /** This list, with the element at [index] swapped with the one [by] places away, if there is one. */
    fun <T> List<T>.swapped(index: Int, by: Int): List<T> {
        val other = index + by
        return when {
            index in indices && other in indices -> mapIndexed { current, element ->
                when (current) {
                    index -> this[other]
                    other -> this[index]
                    else -> element
                }
            }
            else -> this
        }
    }

    /** This list, without the element at [index]. */
    fun <T> List<T>.without(index: Int): List<T> = filterIndexed { current, _ -> current != index }
}
