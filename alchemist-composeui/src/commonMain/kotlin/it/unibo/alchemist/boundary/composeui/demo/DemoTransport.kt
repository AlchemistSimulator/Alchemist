/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.demo

import it.unibo.alchemist.boundary.composeui.model.SimulationProgress
import it.unibo.alchemist.boundary.composeui.session.SimulationSession
import it.unibo.alchemist.boundary.composeui.view.state.ComposeUiStateStore
import it.unibo.alchemist.boundary.modelview.SimulationStatus
import kotlin.math.ceil

/**
 * Fake running and jumping for the demo [world]: jumps move the counters at once.
 * Dialogs and the progress go to [store].
 */
internal class DemoTransport(private val store: ComposeUiStateStore, private val world: DemoWorld) :
    SimulationSession.Transport {
    override suspend fun play() = world.update { it.copy(status = SimulationStatus.RUNNING) }

    override suspend fun pause() = world.update { it.copy(status = SimulationStatus.PAUSED) }

    override suspend fun step() = jumpTo(world.current.step + 1)

    override suspend fun runToTime(target: Double) {
        val time = world.current.time
        when {
            target < time -> store.update {
                it.withDialog("Invalid time", "Target time $target cannot be lower than current time $time.")
            }
            else -> jumpTo(ceil(target * DemoSnapshots.TIME_SCALE).toLong(), time = target)
        }
    }

    override suspend fun runToStep(target: Long) {
        val step = world.current.step
        when {
            target < step -> store.update {
                it.withDialog("Invalid step", "Target step $target cannot be lower than current step $step.")
            }
            else -> jumpTo(target)
        }
    }

    override suspend fun jumpTimeBy(delta: Double) = runToTime(world.current.time + delta)

    override suspend fun jumpStepBy(delta: Long) = runToStep(world.current.step + delta)

    /** Every jump ends paused. */
    private fun jumpTo(step: Long, time: Double = DemoSnapshots.time(step)) {
        world.update { it.copy(status = SimulationStatus.PAUSED, step = step, time = time) }
        store.update {
            it.copy(
                controls = it.controls.copy(
                    progress = SimulationProgress(fraction = (step % 100).toFloat() / 100f, label = PROGRESS_LABEL),
                    dialog = null,
                ),
            )
        }
    }

    internal companion object {
        /** What the demo pretends to do. */
        const val PROGRESS_LABEL = "Scenario exploration"
    }
}
