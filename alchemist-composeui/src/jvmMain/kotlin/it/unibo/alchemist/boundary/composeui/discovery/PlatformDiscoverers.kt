/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.discovery

import it.unibo.alchemist.boundary.composeui.resources.Res
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.MissingResourceException

/** On the JVM, the resources first, then the classpath. */
actual object PlatformDiscoverers {
    /** The resources, then the classpath. */
    actual val all: List<Discoverer> = listOf(ResourceDiscoverer(::textOf), ClassPathDiscoverer)

    // Resources are read from the classpath, without suspending, so they can be read right away.
    private fun textOf(path: String): String? = try {
        runBlocking { Res.readBytes(path) }.decodeToString()
    } catch (_: MissingResourceException) {
        null
    }
}
