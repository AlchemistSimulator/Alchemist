/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.canvas.grouping

import it.unibo.alchemist.boundary.composeui.canvas.Effect

/**
 * The effects of the groups of a configuration, each at its [EffectPlace].
 */
internal object EffectStacking : Stacking<EffectPlace, Effect> {
    override fun indexOf(place: EffectPlace): Int = place.effect

    override fun listAt(effects: EffectConfiguration, place: EffectPlace): List<Effect> =
        effects.groups[place.group].effects

    override fun together(one: EffectPlace, other: EffectPlace): Boolean = one.group == other.group

    override fun withList(
        effects: EffectConfiguration,
        place: EffectPlace,
        change: (List<Effect>) -> List<Effect>,
    ): EffectConfiguration = effects.withGroup(place.group) { it.withEffects(change(it.effects)) }
}
