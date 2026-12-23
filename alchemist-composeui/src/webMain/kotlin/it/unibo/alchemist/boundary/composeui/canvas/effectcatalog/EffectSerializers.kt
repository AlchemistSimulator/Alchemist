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

/** None: on the web, every effect comes from the files, as a built-in one. */
internal actual object EffectSerializers {
    /** Never found. */
    actual fun <T : Effect> of(type: KClass<T>): KSerializer<T>? = null
}
