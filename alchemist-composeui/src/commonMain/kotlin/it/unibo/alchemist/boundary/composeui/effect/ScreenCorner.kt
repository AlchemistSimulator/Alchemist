/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.effect

import kotlinx.serialization.Serializable

/**
 * A corner of the viewport.
 *
 * @property label the name shown to the user.
 * @property top whether it is at the top, rather than at the bottom.
 * @property left whether it is on the left, rather than on the right.
 */
@Serializable
internal enum class ScreenCorner(val label: String, val top: Boolean, val left: Boolean) {
    TOP_LEFT("Top left", top = true, left = true),
    TOP_RIGHT("Top right", top = true, left = false),
    BOTTOM_LEFT("Bottom left", top = false, left = true),
    BOTTOM_RIGHT("Bottom right", top = false, left = false),
}
