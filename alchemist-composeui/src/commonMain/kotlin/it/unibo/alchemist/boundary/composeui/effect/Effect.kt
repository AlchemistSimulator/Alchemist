/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.effect

import it.unibo.alchemist.boundary.modelview.SnapshotRequest

/**
 * Something drawn in the viewport from the snapshots of the simulation.
 */
internal interface Effect {
    /** Whether it is drawn. */
    val enabled: Boolean

    /** The name shown to the user. */
    val name: String

    /** What the snapshots must carry for this effect: by default, nothing more than positions. */
    val request: SnapshotRequest
        get() = SnapshotRequest()
}
