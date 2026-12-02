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

/**
 * Effects shown or hidden together, drawn in order, each over the previous ones.
 */
@Immutable
internal interface EffectGroup {
    /** The effects, in drawing order. */
    val effects: List<Effect>

    /** Whether the effects are drawn. */
    val enabled: Boolean

    /** The name shown to the user. */
    val name: String

    /** How opaque the effects are, from 0 (invisible) to 1. */
    val opacity: Float

    /** The effects drawn: none if the group is disabled. */
    val shown: List<Effect> get() = if (enabled) effects.filter { it.enabled } else emptyList()

    /** This group, [enabled] or not. */
    fun withEnabled(enabled: Boolean): EffectGroup
}
