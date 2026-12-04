/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.effect

/**
 * A kind of effect that can be added, [create]d with its defaults, and named as they name it.
 */
internal class EffectType(val create: () -> Effect) {
    /** The name of the effect created. */
    val name: String = create().name
}
