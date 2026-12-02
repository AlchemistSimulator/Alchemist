/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.viewport

import androidx.compose.ui.geometry.Offset
import it.unibo.alchemist.boundary.composeui.effect.ScreenScene

/**
 * The scene of one frame: the links are worked out only if an effect draws them.
 */
internal class DrawnScene(override val zoom: Float, findLinks: () -> List<Pair<Offset, Offset>>) : ScreenScene {
    override val links: List<Pair<Offset, Offset>> by lazy(LazyThreadSafetyMode.NONE, findLinks)
}
