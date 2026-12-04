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
 * The effects that can be added, each made with its defaults.
 */
internal object EffectCatalog {
    /** Every effect that can be added. */
    val types: List<EffectType> = listOf(
        EffectType { Backdrop() },
        EffectType { Grid() },
        EffectType { PlainLinks() },
        EffectType { PlainNodes() },
        EffectType { ScaleBar() },
    )
}
