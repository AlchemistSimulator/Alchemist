/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.custom

import androidx.compose.ui.graphics.drawscope.DrawScope
import it.unibo.alchemist.boundary.composeui.effect.Effect
import it.unibo.alchemist.boundary.composeui.effect.SceneEffect
import it.unibo.alchemist.boundary.composeui.effect.ScreenScene
import kotlinx.serialization.Serializable

/**
 * An effect drawing nothing, with no default [name]: the UI can't make it, so it does not offer it.
 */
@Serializable
data class Unmade(override val name: String, override val enabled: Boolean = true) : SceneEffect {
    override fun DrawScope.draw(scene: ScreenScene, opacity: Float) = Unit

    override fun withEnabled(enabled: Boolean): Effect = copy(enabled = enabled)

    override fun withName(name: String): Effect = copy(name = name)
}
