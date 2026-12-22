/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.discovery

import it.unibo.alchemist.boundary.composeui.discovery.ResourceDiscoverer.Companion.file
import it.unibo.alchemist.boundary.composeui.resources.Res
import org.jetbrains.compose.resources.MissingResourceException

/**
 * The files of the kinds to discover, read before the UI shows: the web reads files only while suspending, and
 * discovery does not suspend.
 */
internal object PreloadedResources {
    private val texts = mutableMapOf<String, String?>()

    /** Reads the files of [kinds], to discover them later. */
    suspend fun preload(kinds: List<DiscoverableKind<*>>) {
        kinds.forEach { kind -> texts[kind.file] = textOf(kind) }
    }

    /** The text at [path], as preloaded; `null` if there is none, or it was not preloaded. */
    fun textOf(path: String): String? = texts[path]

    private suspend fun textOf(kind: DiscoverableKind<*>): String? = try {
        Res.readBytes(kind.file).decodeToString()
    } catch (_: MissingResourceException) {
        null
    }
}
