/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */
package it.unibo.alchemist.boundary.composeui.view.state.edits

import it.unibo.alchemist.boundary.composeui.canvas.Stackable
import it.unibo.alchemist.boundary.composeui.canvas.grouping.EffectConfiguration
import it.unibo.alchemist.boundary.composeui.canvas.grouping.Stacking
import it.unibo.alchemist.boundary.composeui.view.state.ComposeUiStateStore

/** The [stacking] of the effects of [store], changed in it. */
internal class StoreStackEdits<P, T : Stackable<T>>(
    private val store: ComposeUiStateStore,
    private val stacking: Stacking<P, T>,
) : StackEdits<P, T> {
    override fun add(item: T, place: P) = change { stacking.added(it, item, place) }

    override fun move(from: P, to: P, copy: Boolean) = change { stacking.moved(it, from, to, copy) }

    override fun remove(place: P) = change { stacking.removed(it, place) }

    override fun rename(place: P, name: String) = change { stacking.renamed(it, place, name) }

    override fun shift(place: P, up: Boolean) = change { stacking.shifted(it, place, up) }

    override fun toggle(place: P) = change { stacking.toggled(it, place) }

    private fun change(edit: (EffectConfiguration) -> EffectConfiguration) =
        store.update { it.copy(effects = edit(it.effects)) }
}
