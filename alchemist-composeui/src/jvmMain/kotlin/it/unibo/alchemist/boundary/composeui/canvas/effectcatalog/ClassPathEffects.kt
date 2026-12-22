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
import it.unibo.alchemist.util.ClassPathScanner
import java.lang.reflect.Modifier
import kotlinx.serialization.KSerializer
import kotlinx.serialization.serializerOrNull
import org.slf4j.LoggerFactory

/**
 * The effects on the classpath, as those written by the users of the simulator.
 */
internal object ClassPathEffects {
    private val logger = LoggerFactory.getLogger(ClassPathEffects::class.java)

    /**
     * The public effects on the classpath that can be made without arguments and saved, by name;
     * the other public ones are skipped with a warning.
     */
    fun types(): List<EffectType<*>> = ClassPathScanner.subTypesOf<Effect>()
        .filter { Modifier.isPublic(it.modifiers) }
        .mapNotNull { typeOf(it) }
        .sortedBy { it.name }

    private fun <T : Effect> typeOf(type: Class<T>): EffectType<T>? {
        val constructor = type.constructors.find { it.parameterCount == 0 }

        // The serializer of a class reads and writes instances of that class.
        @Suppress("UNCHECKED_CAST")
        val serializer = serializerOrNull(type) as KSerializer<T>?
        return when {
            constructor == null -> skipped(type, "it can't be made without arguments: give each parameter a default")
            serializer == null -> skipped(type, "it is not @Serializable")
            else -> EffectType(type.kotlin, serializer) { type.cast(constructor.newInstance()) }
        }
    }

    private fun skipped(type: Class<*>, reason: String): Nothing? {
        logger.warn("The effect {} is not offered, as {}", type.name, reason)
        return null
    }
}
