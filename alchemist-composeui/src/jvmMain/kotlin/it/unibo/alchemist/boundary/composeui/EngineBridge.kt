/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui

import it.unibo.alchemist.boundary.composeui.model.AlchemistUiState
import it.unibo.alchemist.boundary.composeui.model.ControlDialogState
import it.unibo.alchemist.boundary.composeui.view.state.ComposeUiStateStore
import it.unibo.alchemist.boundary.modelview.SnapshotMonitor
import it.unibo.alchemist.core.Simulation
import it.unibo.alchemist.core.SimulationState
import it.unibo.alchemist.model.Position
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * What the engine commands share: running code on the simulation thread, taking new [snapshots] of the
 * [simulation], showing dialogs in the [store], and refusing commands once the simulation has ended.
 * Every command wakes up the [throttle] first, so it never waits for the pause between events.
 */
internal class EngineBridge<T, P : Position<P>>(
    val simulation: Simulation<T, P>,
    private val snapshots: SnapshotMonitor<T, P>,
    private val store: ComposeUiStateStore,
    private val throttle: SimulationThrottle,
) {
    /**
     * Runs [action] unless the simulation has ended, like [whileActive],
     * but returns a failure instead of showing a dialog.
     */
    suspend fun ifActive(action: suspend () -> Result<Unit>): Result<Unit> {
        throttle.wakeUp()
        return when (simulation.state) {
            SimulationState.TERMINATED -> Result.failure(IllegalStateException(ENDED_MESSAGE))
            else -> action()
        }
    }

    /**
     * Runs [action] on the simulation thread, between two steps, and returns how it went.
     * A failure does not stop the simulation.
     */
    suspend fun onSimulationThread(action: () -> Unit): Result<Unit> {
        val outcome = CompletableDeferred<Result<Unit>>()
        simulation.schedule { outcome.complete(runCatching(action)) }
        return outcome.await()
    }

    /** Takes a new snapshot, and waits for it. */
    suspend fun refresh() {
        snapshots.refresh().await()
    }

    /** Shows an error dialog. */
    suspend fun showDialog(title: String, message: String) = updateState {
        it.copy(controls = it.controls.copy(dialog = ControlDialogState(title, message)))
    }

    /** Takes a new snapshot after a command that went through, and closes the dialog. */
    suspend fun sync() {
        refresh()
        updateState { it.copy(controls = it.controls.copy(dialog = null)) }
    }

    /** Changes the UI state on the UI thread. */
    suspend fun updateState(transform: (AlchemistUiState) -> AlchemistUiState) {
        withContext(Dispatchers.Main.immediate) {
            store.update(transform)
        }
    }

    /**
     * Runs [action] unless the simulation has ended: a terminated engine rejects every command,
     * so the user gets a dialog instead.
     */
    suspend fun whileActive(action: suspend () -> Unit) {
        throttle.wakeUp()
        if (simulation.state == SimulationState.TERMINATED) {
            showDialog("Simulation ended", ENDED_MESSAGE)
        } else {
            action()
        }
    }

    private companion object {
        const val ENDED_MESSAGE = "The simulation has terminated: it can no longer run, jump, or change."
    }
}
