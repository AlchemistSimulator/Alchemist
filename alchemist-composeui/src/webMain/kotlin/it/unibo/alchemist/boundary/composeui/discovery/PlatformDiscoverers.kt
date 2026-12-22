/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.discovery

/** On the web, the resources only, as preloaded: code can not be looked through at run time. */
actual object PlatformDiscoverers {
    /** The resources, as preloaded. */
    actual val all: List<Discoverer> = listOf(ResourceDiscoverer(PreloadedResources::textOf))
}
