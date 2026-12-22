/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.canvas.effectcatalog

import it.unibo.alchemist.boundary.composeui.canvas.Effect
import it.unibo.alchemist.boundary.composeui.canvas.effects.Backdrop
import it.unibo.alchemist.boundary.composeui.canvas.effects.Grid
import it.unibo.alchemist.boundary.composeui.canvas.effects.Nodes
import it.unibo.alchemist.boundary.composeui.canvas.effects.PlainLinks
import it.unibo.alchemist.boundary.composeui.canvas.effects.ScaleBar
import it.unibo.alchemist.boundary.composeui.canvas.effects.Trajectories
import it.unibo.alchemist.boundary.composeui.canvas.grouping.EffectConfiguration
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

/**
 * The effects that can be added: those of [candidates], each once, in their order.
 */
internal class EffectCatalog(candidates: List<EffectType<*>>) {
    /** Every effect that can be added. */
    val types: List<EffectType<*>> = candidates.distinctBy { it.type }

    /** JSON for the configurations of these effects, with each effect tagged by its [EFFECT_TYPE]. */
    val json: Json = Json {
        prettyPrint = true
        classDiscriminator = EFFECT_TYPE
        serializersModule = SerializersModule {
            polymorphic(Effect::class) {
                types.forEach { it.registerIn(this) }
            }
        }
    }

    /** This catalog, followed by those of [others] not in it. */
    operator fun plus(others: List<EffectType<*>>): EffectCatalog = EffectCatalog(types + others)

    /**
     * The configuration saved in [text] by [write].
     * It fails if [text] is not such a configuration, uses effects not in this catalog, or is in a newer format.
     */
    fun read(text: String): EffectConfiguration = read(json.parseToJsonElement(text))

    /** The configuration in [element], as [read] from text. */
    fun read(element: JsonElement): EffectConfiguration =
        json.decodeFromJsonElement(EffectFile.serializer(), element).toConfiguration()

    /** [configuration] as JSON text, in the current version of the format. */
    fun write(configuration: EffectConfiguration): String =
        json.encodeToString(EffectFile.serializer(), EffectFile.of(configuration))

    companion object {
        /** The key telling the type of each effect saved; not `type`, which simulation files use to build objects. */
        const val EFFECT_TYPE = "effectType"

        /** The effects of this module. */
        val BUILT_IN = EffectCatalog(
            listOf(
                EffectType.of { Backdrop() },
                EffectType.of { Grid() },
                EffectType.of { PlainLinks() },
                EffectType.of { Nodes() },
                EffectType.of { ScaleBar() },
                EffectType.of { Trajectories() },
            ),
        )
    }
}
