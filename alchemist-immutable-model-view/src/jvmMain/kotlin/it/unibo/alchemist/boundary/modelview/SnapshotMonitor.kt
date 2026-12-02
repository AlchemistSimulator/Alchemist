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
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Publishes snapshots of the simulation it monitors, keeping only the latest one:
 * a slow consumer skips some, but never gets an old one.
 * A snapshot is taken once the simulation is initialized, at the steps [isDue] picks (given time and step),
 * when [request] changes, on [refresh], and at the end.
 * Values are cut to [limits], so that large ones do not weigh on the snapshots.
 */
class SnapshotMonitor<T, P : Position<P>>(
    request: SnapshotRequest = SnapshotRequest(),
    private val limits: ValueLimits = ValueLimits(),
    private val isDue: (time: Double, step: Long) -> Boolean = { _, _ -> true },
) : OutputMonitor<T, P> {
    private val latest = MutableStateFlow<SimulationSnapshot?>(null)
    private val lock = Any()
    private val waiting = mutableListOf<CompletableDeferred<SimulationSnapshot?>>()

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
     * The result completes with the first snapshot taken after this call, or with `null` before the simulation
     * is initialized.
     */
    fun refresh(): Deferred<SimulationSnapshot?> {
        val next = CompletableDeferred<SimulationSnapshot?>()
        when (val environment = environment) {
            null -> next.complete(null)
            else -> {
                synchronized(lock) { waiting += next }
                // Only a terminated simulation refuses commands: nothing changes it any more, so read it now.
                // A command dropped as the simulation ends is no loss: the end takes a snapshot too.
                runCatching { environment.simulation.schedule { publish(environment) } }
                    .onFailure { publish(environment) }
            }
        }
        return next
    }

    // Locked, so that of two snapshots taken at the end, the one with the latest request is published last,
    // and so that a refresh is answered only by a snapshot taken after it.
    private fun publish(environment: Environment<T, P>) = synchronized(lock) {
        val snapshot = environment.snapshot(request, limits)
        latest.value = snapshot
        waiting.forEach { it.complete(snapshot) }
        waiting.clear()
    }
}
