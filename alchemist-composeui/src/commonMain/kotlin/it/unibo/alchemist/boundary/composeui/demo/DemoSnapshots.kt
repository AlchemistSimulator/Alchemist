/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.demo

import it.unibo.alchemist.boundary.modelview.ContentSnapshot
import it.unibo.alchemist.boundary.modelview.LinkSnapshot
import it.unibo.alchemist.boundary.modelview.LinksSnapshot
import it.unibo.alchemist.boundary.modelview.NodeDetails
import it.unibo.alchemist.boundary.modelview.NodeSnapshot
import it.unibo.alchemist.boundary.modelview.SimulationSnapshot
import it.unibo.alchemist.boundary.modelview.SimulationStatus
import it.unibo.alchemist.boundary.modelview.ValueSnapshot

/**
 * The simulation of the demo, with every detail: neither its nodes nor its environment run reactions.
 */
internal object DemoSnapshots {
    /** Demo time units per step. */
    const val TIME_SCALE = 10.0

    private const val INITIAL_STEP = 42L

    /** The simulation at startup. */
    val initial: SimulationSnapshot = SimulationSnapshot(
        time = time(INITIAL_STEP),
        step = INITIAL_STEP,
        status = SimulationStatus.PAUSED,
        nodes = listOf(
            node(1, -3.5, 1.7, "signal" to 0.91, "gradient" to 0.42),
            node(2, -1.2, 0.3, "source" to true, "gradient" to 0.68),
            node(3, 0.8, 2.2, "signal" to 0.77, "temperature" to "296 K"),
            node(4, 2.1, -0.8, "gradient" to 0.18, "payload" to "ready"),
            node(5, 3.9, 1.4, "goal" to true, "signal" to 0.12),
        ),
        links = LinksSnapshot(
            listOf(1 to 2, 2 to 3, 3 to 4, 4 to 5, 1 to 3).map { (from, to) ->
                LinkSnapshot(from, to)
            },
        ),
        environmentReactions = emptyList(),
    )

    /** [molecule] holding [value], as the demo parses it: numbers as numbers, anything else as text. */
    fun content(molecule: String, value: Any): ContentSnapshot =
        ContentSnapshot(molecule, ValueSnapshot.of(value), value::class.simpleName.orEmpty())

    /** The time at [step]. */
    fun time(step: Long): Double = step / TIME_SCALE

    /** Demo nodes run no reactions and have no properties. */
    private fun node(id: Int, x: Double, y: Double, vararg contents: Pair<String, Any>) = NodeSnapshot(
        id = id,
        coordinates = listOf(x, y),
        details = NodeDetails(
            contents = contents.map { (molecule, value) -> content(molecule, value) },
            reactions = emptyList(),
            properties = emptyList(),
        ),
    )
}
