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
import kotlinx.serialization.Serializable

/**
 * A group of effects as written in a configuration.
 */
@Immutable
@Serializable
internal data class SimpleEffectGroup(
    override val name: String,
    override val effects: List<Effect>,
    override val enabled: Boolean = true,
    override val opacity: Float = 1f,
) : EffectGroup {
    init {
        require(opacity in 0f..1f) { "The opacity of $name must be between 0 and 1, not $opacity." }
    }

    override fun withEffects(effects: List<Effect>): EffectGroup = copy(effects = effects)

    override fun withEnabled(enabled: Boolean): EffectGroup = copy(enabled = enabled)

    override fun withName(name: String): EffectGroup = copy(name = name)

    override fun withOpacity(opacity: Float): EffectGroup = copy(opacity = opacity)
}
