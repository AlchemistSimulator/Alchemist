/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.effect

import androidx.compose.ui.geometry.Offset

/**
 * The scene as it is on screen, for the scene effects.
 */
internal interface ScreenScene {
    /** The links between nodes on screen, from the center of one to the center of the other. */
    val links: List<Pair<Offset, Offset>>

    /** The zoom of the viewport. */
    val zoom: Float
}
