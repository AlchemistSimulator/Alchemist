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
import it.unibo.alchemist.boundary.composeui.util.TestSimulations
import it.unibo.alchemist.boundary.composeui.util.TestSimulations.onFirstStep
import it.unibo.alchemist.boundary.composeui.util.TestSimulations.runningInBackground
import it.unibo.alchemist.boundary.composeui.view.state.ComposeUiStateStore
import it.unibo.alchemist.boundary.modelview.SimulationStatus
import it.unibo.alchemist.core.Simulation
import it.unibo.alchemist.core.SimulationState
import it.unibo.alchemist.model.positions.Euclidean2DPosition
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.future.await
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest

class LocalSessionTest {
    @Test
    fun `to step pauses at the target if the simulation was not running`() = runTest {
        val simulation = TestSimulations.ticking(0.0 to 0.0)
        val store = ComposeUiStateStore(AlchemistUiState())
        val session = LocalSession(simulation, store)
        simulation.runningInBackground {
            session.transport.runToStep(5)
            assertEquals(SimulationState.PAUSED, simulation.state)
            assertEquals(5L, simulation.step)
            assertEquals(SimulationStatus.PAUSED, session.snapshots.value?.status)
            assertEquals(5L, session.snapshots.value?.step)
        }
    }

    @Test
    fun `step advances one step`() = runTest {
        val simulation = TestSimulations.ticking(0.0 to 0.0)
        val store = ComposeUiStateStore(AlchemistUiState())
        val session = LocalSession(simulation, store)
        simulation.runningInBackground {
            session.transport.step()
            assertEquals(1L, simulation.step)
            assertEquals(1L, session.snapshots.value?.step)
        }
    }

    @Test
    fun `step quick jumps run ahead from the current step`() = runTest {
        val simulation = TestSimulations.ticking(0.0 to 0.0)
        val store = ComposeUiStateStore(AlchemistUiState())
        val session = LocalSession(simulation, store)
        simulation.runningInBackground {
            session.transport.jumpStepBy(3)
            session.transport.jumpStepBy(4)
            assertEquals(7L, simulation.step)
            assertEquals(7L, session.snapshots.value?.step)
        }
    }

    @Test
    fun `to step pauses at the target even if the simulation was running`() = runTest {
        val simulation = TestSimulations.ticking(0.0 to 0.0)
        val store = ComposeUiStateStore(AlchemistUiState())
        val session = LocalSession(simulation, store)
        val requested = CompletableDeferred<Long>()
        val commands = simulation.issueOnFirstStep(
            this,
            session,
            { transport.runToStep((simulation.step + 4).also(requested::complete)) },
        )
        simulation.runningInBackground {
            simulation.play()
            commands.awaitAll()
            val target = requested.await()
            assertNull(store.state.controls.dialog)
            assertEquals(SimulationState.PAUSED, simulation.state)
            assertEquals(target, simulation.step)
            assertEquals(SimulationStatus.PAUSED, session.snapshots.value?.status)
            assertEquals(target, session.snapshots.value?.step)
        }
    }

    @Test
    fun `to time pauses at the target even if the simulation was running`() = runTest {
        val simulation = TestSimulations.ticking(0.0 to 0.0)
        val store = ComposeUiStateStore(AlchemistUiState())
        val session = LocalSession(simulation, store)
        val requested = CompletableDeferred<Double>()
        val commands = simulation.issueOnFirstStep(
            this,
            session,
            { transport.runToTime((simulation.currentTime.toDouble() + 3.5).also(requested::complete)) },
        )
        simulation.runningInBackground {
            simulation.play()
            commands.awaitAll()
            val target = requested.await()
            assertEquals(SimulationState.PAUSED, simulation.state)
            assertTrue(simulation.currentTime.toDouble() >= target)
            assertEquals(SimulationStatus.PAUSED, session.snapshots.value?.status)
            assertTrue(checkNotNull(session.snapshots.value).time >= target)
        }
    }

    @Test
    fun `of two jumps the first one reached wins`() = runTest {
        val simulation = TestSimulations.ticking(0.0 to 0.0)
        val store = ComposeUiStateStore(AlchemistUiState())
        val session = LocalSession(simulation, store)
        val start = CompletableDeferred<Long>()
        val commands = simulation.issueOnFirstStep(
            this,
            session,
            {
                start.complete(simulation.step)
                transport.jumpStepBy(1000)
            },
            { transport.jumpStepBy(3) },
        )
        simulation.runningInBackground {
            simulation.play()
            commands.awaitAll()
            assertEquals(SimulationState.PAUSED, simulation.state)
            val target = start.await() + 3
            assertEquals(target, simulation.step)
            assertEquals(target, session.snapshots.value?.step)
        }
    }

    @Test
    fun `pause drops a pending jump`() = runTest {
        val simulation = TestSimulations.ticking(0.0 to 0.0)
        val store = ComposeUiStateStore(AlchemistUiState())
        val session = LocalSession(simulation, store)
        val commands = simulation.issueOnFirstStep(
            this,
            session,
            { transport.jumpStepBy(1000) },
            { transport.pause() },
        )
        simulation.runningInBackground {
            simulation.play()
            commands.awaitAll()
            assertEquals(SimulationState.PAUSED, simulation.state)
            assertTrue(simulation.step < 1000)
            assertEquals(SimulationStatus.PAUSED, session.snapshots.value?.status)
        }
    }

    @Test
    fun `commands after the end show a dialog instead of failing`() = runTest {
        val simulation = TestSimulations.ticking(0.0 to 0.0)
        val store = ComposeUiStateStore(AlchemistUiState())
        val session = LocalSession(simulation, store)
        simulation.runningInBackground {
            simulation.terminate().await()
            session.transport.runToStep(5)
            assertEquals("Simulation ended", store.state.controls.dialog?.title)
        }
    }

    private companion object {
        /**
         * Starts [commands] on [session] in [scope], in order, right after the first step, on the simulation thread.
         * Each command runs synchronously up to its first suspension,
         * so it reads the simulation state and issues its engine commands before the simulation can make progress.
         * The result holds one [Deferred] per command, completing when the command does.
         */
        fun Simulation<Any, Euclidean2DPosition>.issueOnFirstStep(
            scope: CoroutineScope,
            session: LocalSession<Any, Euclidean2DPosition>,
            vararg commands: suspend LocalSession<Any, Euclidean2DPosition>.() -> Unit,
        ): List<Deferred<Unit>> {
            val completions = commands.map { CompletableDeferred<Unit>() }
            onFirstStep {
                commands.zip(completions).forEach { (command, completion) ->
                    scope.launch(start = CoroutineStart.UNDISPATCHED) {
                        session.command()
                        completion.complete(Unit)
                    }
                }
            }
            return completions
        }
    }
}
