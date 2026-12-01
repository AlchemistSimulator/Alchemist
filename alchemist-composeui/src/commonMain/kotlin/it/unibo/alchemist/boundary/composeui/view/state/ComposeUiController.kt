/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.state

import it.unibo.alchemist.boundary.composeui.model.AlchemistUiState
import it.unibo.alchemist.boundary.composeui.session.SimulationSession
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * The UI state and the actions the user can trigger.
 *
 * @property store the UI state.
 * @property session the simulation shown.
 */
internal data class ComposeUiController(val store: ComposeUiStateStore, val session: SimulationSession) {
    /** Changes that only touch the UI state. */
    val edits: UiEdits = UiEdits(store)

    /** Starts a store from [initialState] and builds the [session] on it. */
    constructor(
        initialState: AlchemistUiState,
        session: (ComposeUiStateStore) -> SimulationSession,
    ) : this(ComposeUiStateStore(initialState), session)

    private constructor(store: ComposeUiStateStore, session: (ComposeUiStateStore) -> SimulationSession) :
        this(store, session(store))

    /**
     * Keeps the store in step with the session, until cancelled:
     * the session sends what the UI state asks for, and every snapshot it sends updates the UI state.
     */
    suspend fun sync(): Unit = coroutineScope {
        launch {
            store.stateFlow
                .map { it.snapshotRequest }
                .distinctUntilChanged()
                .collect { session.request(it) }
        }
        session.snapshots.filterNotNull().collect { snapshot -> store.update { it.withSnapshot(snapshot) } }
    }
}
