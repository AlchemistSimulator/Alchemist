/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.discovery

/** A way of discovering [Discoverable]s of any kind, such as looking through the code, or reading files. */
interface Discoverer {
    /** The [Discoverable]s of [kind] that this discoverer finds. */
    fun <T : Discoverable> discover(kind: DiscoverableKind<T>): List<T>
}
