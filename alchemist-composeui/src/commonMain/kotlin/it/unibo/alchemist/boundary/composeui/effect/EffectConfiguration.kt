/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.effect

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

/**
 * What the viewport draws: groups of effects, in drawing order, each over the previous ones.
 *
 * @property groups the groups, in drawing order.
 */
@Immutable
@Serializable
internal data class EffectConfiguration(val groups: List<EffectGroup>) {
    /** The molecules whose value every node must carry for the effects drawn. */
    val values: Set<String>
        get() = groups.flatMap(EffectGroup::shown).flatMapTo(mutableSetOf(), Effect::values)

    companion object {
        /** Every node as a plain dot. */
        val DEFAULT = EffectConfiguration(listOf(SimpleEffectGroup(name = "Nodes", effects = listOf(PlainNodes()))))
    }
}
