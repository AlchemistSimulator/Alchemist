/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.effect

import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

/**
 * The effects that can be added: those of [candidates], each once, in their order.
 */
internal class EffectCatalog(candidates: List<EffectType<*>>) {
    /** Every effect that can be added. */
    val types: List<EffectType<*>> = candidates.distinctBy { it.type }

    /** JSON for the configurations of these effects, with each effect and group tagged by its `type`. */
    val json: Json = Json {
        prettyPrint = true
        serializersModule = SerializersModule {
            polymorphic(Effect::class) {
                types.forEach { it.registerIn(this) }
            }
            polymorphic(EffectGroup::class) {
                subclass(SimpleEffectGroup::class)
            }
        }
    }

    /** This catalog, followed by those of [others] not in it. */
    operator fun plus(others: List<EffectType<*>>): EffectCatalog = EffectCatalog(types + others)

    /**
     * The configuration saved in [text] by [write].
     * It fails if [text] is not such a configuration, uses effects not in this catalog, or is in a newer format.
     */
    fun read(text: String): EffectConfiguration = json.decodeFromString(EffectFile.serializer(), text).toConfiguration()

    /** [configuration] as JSON text, in the current version of the format. */
    fun write(configuration: EffectConfiguration): String =
        json.encodeToString(EffectFile.serializer(), EffectFile.of(configuration))

    companion object {
        /** The effects of this module. */
        val BUILT_IN = EffectCatalog(
            listOf(
                EffectType.of { Backdrop() },
                EffectType.of { Grid() },
                EffectType.of { PlainLinks() },
                EffectType.of { PlainNodes() },
                EffectType.of { ScaleBar() },
            ),
        )
    }
}
