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
import kotlin.jvm.JvmInline

/**
 * A link between two nodes on screen, from the center of one to the center of the other.
 */
@JvmInline
internal value class ScreenLink private constructor(private val ends: Pair<Offset, Offset>) {
    /** The center of the first node. */
    val start: Offset get() = ends.first

    /** The center of the second node. */
    val end: Offset get() = ends.second

    /** The link from [start] to [end]. */
    constructor(start: Offset, end: Offset) : this(start to end)
}
