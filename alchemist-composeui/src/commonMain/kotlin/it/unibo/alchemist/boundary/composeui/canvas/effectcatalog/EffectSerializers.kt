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

/** Finds how to save the effects that are not built in. */
internal expect object EffectSerializers {
    /** The serializer of the effects of class [type], if this platform finds one. */
    fun <T : Effect> of(type: KClass<T>): KSerializer<T>?
}
