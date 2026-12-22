/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */
package it.unibo.alchemist.boundary.composeui.canvas.dsl

import it.unibo.alchemist.boundary.composeui.canvas.Effect

/** Where the effects of a group are listed, in drawing order. */
@EffectDsl
class EffectGroupScope internal constructor() {
    internal val effects = mutableListOf<Effect>()

    /** Draws this effect, over those listed before it. */
    operator fun Effect.unaryPlus() {
        effects += this
    }
}
