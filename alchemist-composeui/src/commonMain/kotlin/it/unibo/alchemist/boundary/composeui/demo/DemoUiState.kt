/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.demo

import it.unibo.alchemist.boundary.composeui.model.AlchemistUiState
import it.unibo.alchemist.boundary.composeui.model.Labeled
import it.unibo.alchemist.boundary.composeui.model.SimulationControlsState
import it.unibo.alchemist.boundary.composeui.model.SimulationProgress
import it.unibo.alchemist.boundary.composeui.model.ViewportScene
import kotlinx.collections.immutable.persistentListOf

/**
 * The UI of the demo scene shown when no simulation is attached.
 */
internal object DemoUiState {
    /** The UI at startup: what it shows comes from the snapshots of [DemoSession]. */
    val initial: AlchemistUiState = AlchemistUiState(
        scene = ViewportScene(
            summary = persistentListOf(
                Labeled("Nodes", DemoSnapshots.initial.nodes.size),
                Labeled("Dimensions", "2D"),
                Labeled("Demo", "attach a monitor to show a simulation"),
            ),
        ),
        controls = SimulationControlsState(
            progress = SimulationProgress(fraction = 0.42f, label = DemoTransport.PROGRESS_LABEL),
        ),
    )
}
