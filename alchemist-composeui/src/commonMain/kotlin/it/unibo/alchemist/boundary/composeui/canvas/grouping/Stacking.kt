/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.canvas.grouping

import it.unibo.alchemist.boundary.composeui.canvas.Stackable
import it.unibo.alchemist.boundary.composeui.util.Reorderings.moved
import it.unibo.alchemist.boundary.composeui.util.Reorderings.swapped
import it.unibo.alchemist.boundary.composeui.util.Reorderings.without

/**
 * Where the lists of items [T] of a configuration are, each item at a place [P],
 * and what can be done to them, the same for every kind of item.
 * Lists are in drawing order: an item put at a place goes before the one there now, and the size of the list puts
 * it last, over the others.
 */
internal interface Stacking<P, T : Stackable<T>> {
    /** The index of [place] in its list. */
    fun indexOf(place: P): Int

    /** The list holding [place] in [effects]. */
    fun listAt(effects: EffectConfiguration, place: P): List<T>

    /** Whether [one] and [other] are in the same list. */
    fun together(one: P, other: P): Boolean

    /** [effects], with the list holding [place] changed by [change]. */
    fun withList(effects: EffectConfiguration, place: P, change: (List<T>) -> List<T>): EffectConfiguration

    /** [effects], with [item] put at [place]. */
    fun added(effects: EffectConfiguration, item: T, place: P): EffectConfiguration = withList(effects, place) {
        val at = indexOf(place).coerceIn(0, it.size)
        it.take(at) + item + it.drop(at)
    }

    /**
     * [effects], with the item at [from] moved to [to], or copied there if [copy];
     * moving an item where it is changes nothing.
     */
    fun moved(effects: EffectConfiguration, from: P, to: P, copy: Boolean): EffectConfiguration = when {
        together(from, to) -> withList(effects, from) { it.moved(indexOf(from), indexOf(to), copy) }
        else -> added(
            if (copy) effects else removed(effects, from),
            listAt(effects, from)[indexOf(from)],
            to,
        )
    }

    /** [effects], without the item at [place]. */
    fun removed(effects: EffectConfiguration, place: P): EffectConfiguration =
        withList(effects, place) { it.without(indexOf(place)) }

    /** [effects], with the item at [place] named [name]. */
    fun renamed(effects: EffectConfiguration, place: P, name: String): EffectConfiguration =
        changed(effects, place) { it.withName(name) }

    /** [effects], with the item at [place] swapped with the next one if [up], or with the previous one. */
    fun shifted(effects: EffectConfiguration, place: P, up: Boolean): EffectConfiguration =
        withList(effects, place) { it.swapped(indexOf(place), if (up) 1 else -1) }

    /** [effects], with the item at [place] shown if hidden, and hidden if shown. */
    fun toggled(effects: EffectConfiguration, place: P): EffectConfiguration =
        changed(effects, place) { it.withEnabled(!it.enabled) }

    private fun changed(effects: EffectConfiguration, place: P, change: (T) -> T): EffectConfiguration =
        withList(effects, place) { items ->
            items.mapIndexed { index, item -> if (index == indexOf(place)) change(item) else item }
        }
}
