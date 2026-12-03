/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.model.cognitive.capabilities

/**
 * A node that moves as a pedestrian: it can walk and run.
 *
 * @param T the concentration type.
 */
interface PedestrianCapability<T> :
    WalkingPedestrianCapability<T>,
    RunningPedestrianCapability<T> {
    /** The current speed of the pedestrian. */
    fun speed(): Double
}
