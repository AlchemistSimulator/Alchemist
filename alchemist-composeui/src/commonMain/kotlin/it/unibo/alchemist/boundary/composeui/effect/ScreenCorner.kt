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
 * @property top whether it is at the top, rather than at the bottom.
 * @property left whether it is on the left, rather than on the right.
 */
@Serializable
internal enum class ScreenCorner(val top: Boolean, val left: Boolean) {
    TOP_LEFT(top = true, left = true),
    TOP_RIGHT(top = true, left = false),
    BOTTOM_LEFT(top = false, left = true),
    BOTTOM_RIGHT(top = false, left = false),
}
