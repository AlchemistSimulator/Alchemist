/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.effects

import kotlinx.io.IOException

/**
 * Where the user saves the effects and loads them from: files, named by their path.
 * Saving and loading fail with an [IOException] if the effects cannot be written or read.
 */
internal interface EffectFiles {
    /** The path to start from. */
    val suggestion: String

    /** A path the user picks, starting from [current], such as in a dialog; `null` if they pick none. */
    suspend fun browse(current: String): String?

    /** The text of the effects at [path]. */
    suspend fun load(path: String): String

    /** Saves [text], the effects as written by the catalog, at [path]. */
    suspend fun save(path: String, text: String)
}
