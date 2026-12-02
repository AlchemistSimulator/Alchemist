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
import it.unibo.alchemist.boundary.modelview.BoundingBox

/** The part of the world in view in [store]: the snapshots carry only the nodes within it, and the selected ones. */
internal class ViewportEdits(private val store: ComposeUiStateStore) {
    /** Records that the viewport shows [region]. */
    fun show(region: BoundingBox) = store.update { it.copy(regionInView = region) }
}
