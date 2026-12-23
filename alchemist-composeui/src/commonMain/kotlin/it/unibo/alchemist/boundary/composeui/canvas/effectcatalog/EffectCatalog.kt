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
import it.unibo.alchemist.boundary.composeui.discovery.DiscoverableKind
import it.unibo.alchemist.boundary.composeui.discovery.registryOf
import kotlin.reflect.KClass
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.modules.PolymorphicModuleBuilder
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

/**
 * The effects that can be added, with their defaults: those of [candidates] that can be saved, each once.
 */
internal class EffectCatalog(candidates: List<Effect>) {
    /** JSON for the configurations of these effects, with each effect tagged by its [EFFECT_TYPE]. */
    val json: Json = Json {
        prettyPrint = true
        classDiscriminator = EFFECT_TYPE
        serializersModule = SerializersModule {
            include(BUILT_IN)
            polymorphic(Effect::class) {
                candidates.filterNot(::isBuiltIn).distinctBy { it::class }.forEach { register(it::class) }
            }
        }
    }

    /** Every effect that can be added, in the order of the candidates. */
    val effects: List<Effect> = candidates
        .distinctBy { it::class }
        .filter { json.serializersModule.getPolymorphic(Effect::class, it) != null }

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

    private fun isBuiltIn(effect: Effect): Boolean = BUILT_IN.getPolymorphic(Effect::class, effect) != null

    private fun <T : Effect> PolymorphicModuleBuilder<Effect>.register(type: KClass<T>) {
        EffectSerializers.of(type)?.let { subclass(type, it) }
    }

    companion object {
        /** The key telling the type of each effect saved; not `type`, which simulation files use to build objects. */
        const val EFFECT_TYPE = "effectType"

        private val BUILT_IN = SerializersModule {
            polymorphic(Effect::class) {
                subclass(Backdrop::class, Backdrop.serializer())
                subclass(Grid::class, Grid.serializer())
                subclass(Nodes::class, Nodes.serializer())
                subclass(PlainLinks::class, PlainLinks.serializer())
                subclass(ScaleBar::class, ScaleBar.serializer())
                subclass(Trajectories::class, Trajectories.serializer())
            }
        }

        /** The effects, written in files as those of this module. */
        val KIND: DiscoverableKind<Effect> = DiscoverableKind(Effect::class, BUILT_IN)

        /** The catalog of the effects discovered on this platform. */
        val DISCOVERED: EffectCatalog by lazy { EffectCatalog(registryOf(KIND).all) }
    }
}
