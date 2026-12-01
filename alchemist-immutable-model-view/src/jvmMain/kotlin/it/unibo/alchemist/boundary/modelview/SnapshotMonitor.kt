/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.modelview

import it.unibo.alchemist.boundary.OutputMonitor
import it.unibo.alchemist.boundary.modelview.EnvironmentSnapshots.snapshot
import it.unibo.alchemist.model.Environment
import it.unibo.alchemist.model.Position
import it.unibo.alchemist.model.Reaction
import it.unibo.alchemist.model.Time
import kotlin.concurrent.Volatile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Publishes snapshots of the simulation it monitors, keeping only the latest one:
 * a slow consumer skips some, but never gets an old one.
 * A snapshot is taken once the simulation is initialized, at the steps [isDue] picks (given time and step),
 * when [request] changes, on [refresh], and at the end.
 */
class SnapshotMonitor<T, P : Position<P>>(
    request: SnapshotRequest = SnapshotRequest(),
    private val isDue: (time: Double, step: Long) -> Boolean = { _, _ -> true },
) : OutputMonitor<T, P> {
    private val latest = MutableStateFlow<SimulationSnapshot?>(null)
    private val lock = Any()

    @Volatile
    private var environment: Environment<T, P>? = null

    /** The latest snapshot, or `null` before the simulation is initialized. */
    val snapshots: StateFlow<SimulationSnapshot?> = latest.asStateFlow()

    /** What the snapshots hold. Changing it takes a new snapshot. */
    @Volatile
    var request: SnapshotRequest = request
        set(value) {
            field = value
            refresh()
        }

    override fun finished(environment: Environment<T, P>, time: Time, step: Long) = publish(environment)

    override fun initialized(environment: Environment<T, P>) {
        this.environment = environment
        publish(environment)
    }

    override fun stepDone(environment: Environment<T, P>, reaction: Reaction<T>?, time: Time, step: Long) {
        if (isDue(time.toDouble(), environment.simulation.step)) {
            publish(environment)
        }
    }

    /**
     * Takes a new snapshot before the next step, or at once if the simulation is paused or over.
     * Call it after pausing the simulation, so that its last step is shown even if it was not due.
     */
    fun refresh() {
        environment?.let { environment ->
            // Only a terminated simulation refuses commands: nothing changes it any more, so read it now.
            runCatching { environment.simulation.schedule { publish(environment) } }
                .onFailure { publish(environment) }
        }
    }

    // Locked, so that of two snapshots taken at the end, the one with the latest request is published last.
    private fun publish(environment: Environment<T, P>) = synchronized(lock) {
        latest.value = environment.snapshot(request)
    }
}
