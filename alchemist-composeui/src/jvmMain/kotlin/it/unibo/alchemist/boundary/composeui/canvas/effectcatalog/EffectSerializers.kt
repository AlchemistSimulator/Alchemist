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
import kotlin.reflect.KClass
import kotlinx.serialization.KSerializer
import kotlinx.serialization.serializerOrNull
import org.slf4j.LoggerFactory

/** Finds the serializers of the `@Serializable` effects, such as those on the classpath. */
internal actual object EffectSerializers {
    private val logger = LoggerFactory.getLogger(EffectSerializers::class.java)

    /** The serializer of [type], if it is `@Serializable`; if not, its effects are not offered, with a warning. */
    actual fun <T : Effect> of(type: KClass<T>): KSerializer<T>? {
        // The serializer of a class reads and writes instances of that class.
        @Suppress("UNCHECKED_CAST")
        val serializer = serializerOrNull(type.java) as KSerializer<T>?
        if (serializer == null) {
            logger.warn("The effect {} is not offered, as it is not @Serializable", type.java.name)
        }
        return serializer
    }
}
