/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */
package it.unibo.alchemist.boundary.composeui.canvas.dsl

import it.unibo.alchemist.boundary.composeui.canvas.grouping.EffectGroup
import it.unibo.alchemist.boundary.composeui.canvas.grouping.SimpleEffectGroup

/** Where the groups of [effectGroups] are described, in drawing order. */
@EffectDsl
class EffectGroupsScope internal constructor() {
    internal val groups = mutableListOf<EffectGroup>()

    /** A group named [name], drawing the [effects] described, shown if [enabled], as opaque as [opacity]. */
    fun group(name: String, enabled: Boolean = true, opacity: Float = 1f, effects: EffectGroupScope.() -> Unit) {
        groups += SimpleEffectGroup(name, EffectGroupScope().apply(effects).effects.toList(), enabled, opacity)
    }
}
