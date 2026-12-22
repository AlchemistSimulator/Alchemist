/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.canvas.grouping

/**
 * The groups of a configuration, each at its index.
 */
internal object GroupStacking : Stacking<Int, EffectGroup> {
    override fun indexOf(place: Int): Int = place

    override fun listAt(effects: EffectConfiguration, place: Int): List<EffectGroup> = effects.groups

    override fun together(one: Int, other: Int): Boolean = true

    override fun withList(
        effects: EffectConfiguration,
        place: Int,
        change: (List<EffectGroup>) -> List<EffectGroup>,
    ): EffectConfiguration = effects.copy(groups = change(effects.groups))
}
