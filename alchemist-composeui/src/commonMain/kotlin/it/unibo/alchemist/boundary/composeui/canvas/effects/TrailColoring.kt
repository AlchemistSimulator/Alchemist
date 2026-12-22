/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.canvas.effects

import kotlinx.serialization.Serializable

/**
 * What the colors of a trajectory follow, along its color range.
 *
 * @property label the name shown to the user.
 */
@Serializable
enum class TrailColoring(val label: String) {
    /** How long ago the node was there: the oldest stretches take the start of the range, the latest its end. */
    AGE("Age"),

    /** The value the node had there. */
    VALUE("Value"),
}
