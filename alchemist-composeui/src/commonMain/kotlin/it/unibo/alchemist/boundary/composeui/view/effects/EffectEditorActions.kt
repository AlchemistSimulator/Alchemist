/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.effects

import it.unibo.alchemist.boundary.composeui.canvas.Effect
import it.unibo.alchemist.boundary.composeui.canvas.grouping.EffectGroup
import it.unibo.alchemist.boundary.composeui.canvas.grouping.EffectPlace
import it.unibo.alchemist.boundary.composeui.view.state.edits.EffectEdits
import it.unibo.alchemist.boundary.composeui.view.state.edits.StackEdits

/**
 * What the effect editor changes: the [groups] and the [effects], arranged the same way,
 * the opacity of a group, and an effect tuned through its parameters.
 *
 * @property onOpacityChange makes a group as opaque as given.
 * @property onEffectChange replaces an effect with one tuned.
 */
internal data class EffectEditorActions(
    val groups: StackEdits<Int, EffectGroup>,
    val effects: StackEdits<EffectPlace, Effect>,
    val onOpacityChange: (group: Int, opacity: Float) -> Unit,
    val onEffectChange: (place: EffectPlace, changed: Effect) -> Unit,
) {
    /** Ways to make actions. */
    companion object {
        /** The actions applying their changes through [edits]. */
        fun of(edits: EffectEdits) = EffectEditorActions(
            groups = edits.groups,
            effects = edits.effects,
            onOpacityChange = edits::setOpacity,
            onEffectChange = edits::replaceEffect,
        )
    }
}
