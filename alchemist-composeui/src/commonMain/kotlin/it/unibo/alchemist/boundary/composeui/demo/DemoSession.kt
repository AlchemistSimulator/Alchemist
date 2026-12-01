/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.demo

import it.unibo.alchemist.boundary.composeui.session.SimulationSession
import it.unibo.alchemist.boundary.composeui.view.state.ComposeUiStateStore
import it.unibo.alchemist.boundary.modelview.SimulationSnapshot
import it.unibo.alchemist.boundary.modelview.SnapshotRequest
import kotlinx.coroutines.flow.StateFlow

/**
 * A fake simulation for the demo scene, used when no simulation is attached; dialogs and the pace go to [store].
 */
internal class DemoSession(store: ComposeUiStateStore) : SimulationSession {
    private val world = DemoWorld(DemoSnapshots.initial)
    override val snapshots: StateFlow<SimulationSnapshot?> = world.snapshots
    override val transport: SimulationSession.Transport = DemoTransport(store, world)
    override val pace: SimulationSession.Pace = DemoPace(store)
    override val nodes: SimulationSession.Nodes = DemoNodes(world)

    override fun request(request: SnapshotRequest) = world.ask(request)
}
