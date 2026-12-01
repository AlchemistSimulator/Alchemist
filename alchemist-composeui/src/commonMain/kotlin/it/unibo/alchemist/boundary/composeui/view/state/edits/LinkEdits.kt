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

/** Whether [store] shows links: the snapshots carry them only while it does. */
internal class LinkEdits(private val store: ComposeUiStateStore) {
    /** Shows links if hidden, hides them otherwise. */
    fun toggle() = store.update { it.copy(scene = it.scene.copy(showLinks = !it.scene.showLinks)) }
}
