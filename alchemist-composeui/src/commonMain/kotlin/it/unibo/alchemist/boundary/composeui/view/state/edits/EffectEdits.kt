/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */
package it.unibo.alchemist.boundary.composeui.view.state.edits

import it.unibo.alchemist.boundary.composeui.canvas.Effect
import it.unibo.alchemist.boundary.composeui.canvas.grouping.EffectConfiguration
import it.unibo.alchemist.boundary.composeui.canvas.grouping.EffectGroup
import it.unibo.alchemist.boundary.composeui.canvas.grouping.EffectPlace
import it.unibo.alchemist.boundary.composeui.canvas.grouping.EffectStacking
import it.unibo.alchemist.boundary.composeui.canvas.grouping.GroupStacking
import it.unibo.alchemist.boundary.composeui.view.state.ComposeUiStateStore

/**
 * Which effects [store] draws, and how: the snapshots carry what the groups drawn need.
 * [groups] and [effects] are arranged the same way; what is left is what each kind of item means.
 */
internal class EffectEdits(private val store: ComposeUiStateStore) {
    /** The groups, by index. */
    val groups: StackEdits<Int, EffectGroup> = StoreStackEdits(store, GroupStacking)

    /** The effects, by group and index. */
    val effects: StackEdits<EffectPlace, Effect> = StoreStackEdits(store, EffectStacking)

    /** The effects drawn now. */
    val configuration: EffectConfiguration get() = store.state.effects

    /** Draws [configuration] in place of the effects drawn. */
    fun replaceAll(configuration: EffectConfiguration) = store.update { it.copy(effects = configuration) }

    /** Replaces the effect at [place] with [effect], as tuned through its parameters. */
    fun replaceEffect(place: EffectPlace, effect: Effect) = store.update {
        it.copy(effects = it.effects.withGroup(place.group) { group -> group.withEffect(place.effect, effect) })
    }

    /** Makes the group at [index] as opaque as [opacity]. */
    fun setOpacity(index: Int, opacity: Float) =
        store.update { it.copy(effects = it.effects.withGroup(index) { group -> group.withOpacity(opacity) }) }
}
