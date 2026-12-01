/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui

import it.unibo.alchemist.boundary.composeui.session.SimulationSession
import it.unibo.alchemist.boundary.composeui.view.state.ComposeUiStateStore
import it.unibo.alchemist.boundary.modelview.SimulationSnapshot
import it.unibo.alchemist.boundary.modelview.SnapshotMonitor
import it.unibo.alchemist.boundary.modelview.SnapshotRequest
import it.unibo.alchemist.core.Simulation
import it.unibo.alchemist.model.Position
import kotlinx.coroutines.flow.StateFlow

/**
 * A session on a [simulation] running in this JVM, shown through the snapshots of [monitor];
 * dialogs and the pace go to [store].
 * By default, [monitor] is added to the [simulation], and publishes every step.
 * Every command wakes up the [throttle] first, so it never waits for the pause between events.
 */
internal class LocalSession<T, P : Position<P>>(
    simulation: Simulation<T, P>,
    store: ComposeUiStateStore,
    throttle: SimulationThrottle = SimulationThrottle(),
    private val monitor: SnapshotMonitor<T, P> = SnapshotMonitor<T, P>().also(simulation::addOutputMonitor),
) : SimulationSession {
    private val bridge = EngineBridge(simulation, monitor, store, throttle)
    override val snapshots: StateFlow<SimulationSnapshot?> = monitor.snapshots
    override val transport: SimulationSession.Transport = EngineTransport(bridge)
    override val pace: SimulationSession.Pace = EnginePace(bridge, throttle)
    override val nodes: SimulationSession.Nodes = EngineNodes(bridge)

    override fun request(request: SnapshotRequest) {
        monitor.request = request
    }
}
