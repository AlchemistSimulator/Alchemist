/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.canvas.grouping

import androidx.compose.runtime.Immutable
import it.unibo.alchemist.boundary.composeui.canvas.Effect
import it.unibo.alchemist.boundary.composeui.canvas.Stackable

/**
 * Effects shown or hidden together, drawn in order, each over the previous ones.
 */
@Immutable
internal interface EffectGroup : Stackable<EffectGroup> {
    /** The effects, in drawing order. */
    val effects: List<Effect>

    /** How opaque the effects are, from 0 (invisible) to 1. */
    val opacity: Float

    /** The effects drawn: none if the group is disabled. */
    val shown: List<Effect> get() = if (enabled) effects.filter { it.enabled } else emptyList()

    /** This group, with the effect at [index] replaced by [effect]. */
    fun withEffect(index: Int, effect: Effect): EffectGroup =
        withEffects(effects.mapIndexed { current, old -> if (current == index) effect else old })

    /** This group, drawing [effects]. */
    fun withEffects(effects: List<Effect>): EffectGroup

    /** This group, as opaque as [opacity]. */
    fun withOpacity(opacity: Float): EffectGroup
}
