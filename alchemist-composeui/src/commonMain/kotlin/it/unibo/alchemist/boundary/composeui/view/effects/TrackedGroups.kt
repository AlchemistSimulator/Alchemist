/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.effects

import it.unibo.alchemist.boundary.composeui.canvas.grouping.EffectGroup
import it.unibo.alchemist.boundary.composeui.util.Reorderings.moved
import it.unibo.alchemist.boundary.composeui.util.Reorderings.swapped
import it.unibo.alchemist.boundary.composeui.util.Reorderings.without
import it.unibo.alchemist.boundary.composeui.view.state.edits.StackEdits

/**
 * The [groups], [count] of them, telling where each one ends up as they are rearranged:
 * [onAdded] gets the index of a new group, and [onReordered] the indices the groups had, in their new order.
 */
internal class TrackedGroups(
    private val groups: StackEdits<Int, EffectGroup>,
    private val count: Int,
    private val onAdded: (Int) -> Unit,
    private val onReordered: (List<Int>) -> Unit,
) : StackEdits<Int, EffectGroup> by groups {
    private val order = (0 until count).toList()

    override fun add(item: EffectGroup, place: Int) {
        groups.add(item, place)
        onAdded(place.coerceIn(0, count))
    }

    override fun move(from: Int, to: Int, copy: Boolean) {
        groups.move(from, to, copy)
        onReordered(order.moved(from, to, copy))
    }

    override fun remove(place: Int) {
        groups.remove(place)
        onReordered(order.without(place))
    }

    override fun shift(place: Int, up: Boolean) {
        groups.shift(place, up)
        onReordered(order.swapped(place, if (up) 1 else -1))
    }
}
