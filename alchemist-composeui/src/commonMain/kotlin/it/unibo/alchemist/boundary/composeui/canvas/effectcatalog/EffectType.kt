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
import kotlinx.serialization.modules.PolymorphicModuleBuilder
import kotlinx.serialization.serializer

/**
 * A kind of effect that can be added: [create] makes one with its defaults, and [serializer] saves it.
 *
 * @property type the class of the effects.
 * @property serializer saves and reads back the effects.
 * @property create makes an effect with its defaults.
 */
internal class EffectType<T : Effect>(val type: KClass<T>, val serializer: KSerializer<T>, val create: () -> T) {
    /** The name of the effect created. */
    val name: String = create().name

    /** Lets [builder] save and read back these effects. */
    fun registerIn(builder: PolymorphicModuleBuilder<Effect>) = builder.subclass(type, serializer)

    companion object {
        /** The type of the effects of class [T], made by [create]. */
        inline fun <reified T : Effect> of(noinline create: () -> T): EffectType<T> =
            EffectType(T::class, serializer<T>(), create)
    }
}
