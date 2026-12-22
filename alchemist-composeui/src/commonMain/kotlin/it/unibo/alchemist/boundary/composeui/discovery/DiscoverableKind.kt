/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.discovery

import kotlin.reflect.KClass
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.EmptySerializersModule
import kotlinx.serialization.modules.SerializersModule

/**
 * The [Discoverable]s of [type], or of its subtypes.
 *
 * @property type the type looked for.
 */
class DiscoverableKind<T : Discoverable>(
    val type: KClass<T>,
    serializers: SerializersModule = EmptySerializersModule(),
) {
    /** The JSON of the files of this kind, with its serializers. */
    internal val json: Json = Json { serializersModule = serializers }

    /** What the discoverers of this platform find, asked the first time it is needed. */
    internal val registry: Registry<T> by lazy { discoverWith(PlatformDiscoverers.all) }

    /** What [discoverers] find, asked in order; of those with the same name, the first. */
    internal fun discoverWith(discoverers: List<Discoverer>): Registry<T> =
        SimpleRegistry(discoverers.flatMap { it.discover(this) }.distinctBy { it.name })
}
