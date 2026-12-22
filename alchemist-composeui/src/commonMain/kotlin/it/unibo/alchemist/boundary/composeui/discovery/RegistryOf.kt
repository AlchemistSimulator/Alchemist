/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.discovery

/**
 * Every [Discoverable] of [kind] that the discoverers of this platform find, in their order;
 * of those with the same name, the first. They are discovered once, the first time they are asked for.
 */
fun <T : Discoverable> registryOf(kind: DiscoverableKind<T>): Registry<T> = kind.registry
