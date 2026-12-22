/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.discovery

import kotlinx.serialization.PolymorphicSerializer
import kotlinx.serialization.builtins.ListSerializer

/**
 * Discovers the [Discoverable]s written in the resources of the UI, whose text at a path is [read], or `null` if
 * there is none: those of a kind are in its [file], a JSON list, each tagged by its `type`.
 */
internal class ResourceDiscoverer(private val read: (path: String) -> String?) : Discoverer {
    override fun <T : Discoverable> discover(kind: DiscoverableKind<T>): List<T> = read(kind.file)
        ?.let { kind.json.decodeFromString(serializerOf(kind), it) }
        .orEmpty()

    private fun <T : Discoverable> serializerOf(kind: DiscoverableKind<T>) =
        ListSerializer(PolymorphicSerializer(kind.type))

    /** Where the files are. */
    companion object {
        /** The folder of the files, among the resources of the UI. */
        const val FOLDER = "files/discovery"

        /** The file of this kind, named after its type. */
        val DiscoverableKind<*>.file: String get() = "$FOLDER/${checkNotNull(type.simpleName)}.json"
    }
}
