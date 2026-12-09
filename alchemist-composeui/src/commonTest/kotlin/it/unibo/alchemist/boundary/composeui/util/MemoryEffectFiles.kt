/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.util

import it.unibo.alchemist.boundary.composeui.view.effects.EffectFiles
import kotlinx.io.IOException

/**
 * Effects kept in memory by path, as files would keep them: browsing picks [picked],
 * and saving fails with [failure], if any.
 */
internal class MemoryEffectFiles(override val suggestion: String = "effects.json") : EffectFiles {
    /** The text saved, by path. */
    val saved = mutableMapOf<String, String>()

    /** What saving fails with, if anything. */
    var failure: String? = null

    /** The path browsing picks, if any. */
    var picked: String? = null

    override suspend fun browse(current: String): String? = picked

    override suspend fun load(path: String): String = saved[path] ?: throw IOException(path)

    override suspend fun save(path: String, text: String) {
        failure?.let { throw IOException(it) }
        saved[path] = text
    }
}
