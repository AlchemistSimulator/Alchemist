/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.snapshots

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.pointer.PointerButton
import androidx.compose.ui.input.pointer.PointerButtons
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.unit.Density
import it.unibo.alchemist.boundary.LoadAlchemist
import it.unibo.alchemist.boundary.composeui.model.AlchemistUiState
import it.unibo.alchemist.boundary.composeui.session.NoOpSession
import it.unibo.alchemist.boundary.composeui.view.app
import it.unibo.alchemist.boundary.composeui.view.state.ComposeUiController
import it.unibo.alchemist.boundary.modelview.EnvironmentSnapshots.snapshot
import it.unibo.alchemist.boundary.modelview.MoleculeRequest
import it.unibo.alchemist.boundary.modelview.NodeRequest
import it.unibo.alchemist.boundary.modelview.RegionRequest
import it.unibo.alchemist.boundary.modelview.SimulationStatus
import it.unibo.alchemist.boundary.modelview.SnapshotRequest
import it.unibo.alchemist.core.Simulation
import it.unibo.alchemist.model.positions.Euclidean2DPosition
import java.io.File
import kotlin.math.abs
import kotlin.math.sign
import org.jetbrains.skia.EncodedImageFormat

/** Steps each scenario runs before its snapshots. */
private const val STEPS = 2_000L

/**
 * Frames rendered before and after the scripted input, so that layout and animations settle:
 * at least the fewest, so that the state given reaches the UI, and then until nothing changes, up to the most.
 */
private const val FEWEST_SETTLE_FRAMES = 3
private const val MOST_SETTLE_FRAMES = 60
private const val FRAME_NANOS = 16_666_667L

/** The extension of the scenarios, written with the Kotlin DSL. */
private const val SCENARIO_EXTENSION = ".alchemist.kts"

/**
 * Renders the whole UI offscreen for every `.alchemist.kts` scenario in the folder `args[0]`, writing
 * `<scenario>-<snapshot>.png` into the folder `args[1]`: review images for people and agents, not assertions.
 * A scenario gets its snapshots from [SnapshotSpec.BY_SCENARIO], or else [SnapshotSpec.DEFAULTS].
 */
fun main(args: Array<String>) {
    val (scenarios, output) = args.map(::File)
    output.mkdirs()
    scenarios.listFiles { file -> file.name.endsWith(SCENARIO_EXTENSION) }.orEmpty().sorted().forEach { scenario ->
        val name = scenario.name.removeSuffix(SCENARIO_EXTENSION)
        val state = scenario.runToSnapshot()
        (SnapshotSpec.BY_SCENARIO[name] ?: SnapshotSpec.DEFAULTS).forEach { spec ->
            val target = output.resolve("$name-${spec.name}.png")
            target.writeBytes(state.render(spec))
            println("Rendered $target")
        }
    }
}

/**
 * Loads this scenario, runs it for [STEPS] steps, and returns the UI state of the result, shown as paused,
 * links shown and every node detailed, as snapshots may select any of them.
 */
private fun File.runToSnapshot(): AlchemistUiState {
    val simulation: Simulation<Any, Euclidean2DPosition> = LoadAlchemist.from(this).getDefault()
    simulation.environment.addTerminator { simulation.step >= STEPS }
    simulation.play()
    simulation.run()
    val environment = simulation.environment
    val state = AlchemistUiState()
    val everything = NodeRequest(molecules = MoleculeRequest.All, reactions = true, capabilities = true)
    val request = state.snapshotRequest + SnapshotRequest(region = RegionRequest(node = everything))
    return state.withSnapshot(environment.snapshot(request).copy(status = SimulationStatus.PAUSED))
}

/**
 * Renders this state as [spec] asks: input first, on the bare UI, so that panels opened later do not take it;
 * then the selection and the value editor.
 */
private fun AlchemistUiState.render(spec: SnapshotSpec): ByteArray {
    val controller = ComposeUiController(this) { NoOpSession }
    val scene = ImageComposeScene(width = spec.width, height = spec.height, density = Density(1f)) { app(controller) }
    return try {
        val beforeInput = scene.settle(first = 0)
        scene.play(spec)
        controller.store.update(spec::applyTo)
        val image = scene.render(scene.settle(first = beforeInput) * FRAME_NANOS)
        try {
            checkNotNull(image.encodeToData(EncodedImageFormat.PNG)) { "Cannot encode the snapshot as PNG" }.bytes
        } finally {
            image.close()
        }
    } finally {
        scene.close()
    }
}

/**
 * Renders frames from [first] until the UI settles, as [FEWEST_SETTLE_FRAMES] and [MOST_SETTLE_FRAMES] say,
 * and returns the next frame.
 */
private tailrec fun ImageComposeScene.settle(first: Int, frame: Int = first): Int {
    val rendered = frame - first
    return if (rendered >= MOST_SETTLE_FRAMES || rendered >= FEWEST_SETTLE_FRAMES && !hasInvalidations()) {
        frame
    } else {
        render(frame * FRAME_NANOS).close()
        settle(first, frame + 1)
    }
}

/** Sends the input of [spec]: wheel notches and a right-button drag at the centre, then the keys. */
@OptIn(InternalComposeUiApi::class)
private fun ImageComposeScene.play(spec: SnapshotSpec) {
    val center = Offset(spec.width / 2f, spec.height / 2f)
    repeat(abs(spec.zoom)) {
        sendPointerEvent(PointerEventType.Scroll, center, scrollDelta = Offset(0f, -sign(spec.zoom.toFloat())))
    }
    if (spec.pan != Offset.Zero) {
        val secondary = PointerButtons(isSecondaryPressed = true)
        sendPointerEvent(PointerEventType.Press, center, buttons = secondary, button = PointerButton.Secondary)
        sendPointerEvent(PointerEventType.Move, center + spec.pan, buttons = secondary)
        sendPointerEvent(PointerEventType.Release, center + spec.pan, button = PointerButton.Secondary)
    }
    spec.keys.forEach { key ->
        // Compose builds key events only through an internal factory, opted in above: the alternative is AWT events.
        sendKeyEvent(KeyEvent(key, KeyEventType.KeyDown))
        sendKeyEvent(KeyEvent(key, KeyEventType.KeyUp))
    }
}
