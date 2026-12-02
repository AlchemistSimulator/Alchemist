/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */
package it.unibo.alchemist.boundary.composeui.view.state.edits

import it.unibo.alchemist.boundary.composeui.view.state.ComposeUiStateStore

/** Which groups of effects [store] draws: the snapshots carry what the groups drawn need. */
internal class EffectEdits(private val store: ComposeUiStateStore) {
    /** Shows the group at [index] if hidden, hides it otherwise. */
    fun toggleGroup(index: Int) = store.update { it.copy(effects = it.effects.withGroupToggled(index)) }
}
