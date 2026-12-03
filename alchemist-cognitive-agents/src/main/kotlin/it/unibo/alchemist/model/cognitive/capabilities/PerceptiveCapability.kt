/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.model.cognitive.capabilities

import it.unibo.alchemist.model.Capability
import it.unibo.alchemist.model.physics.InfluenceSphere

/**
 * A pedestrian that perceives, and is perceived by, other pedestrians.
 *
 * @param T the concentration type.
 */
interface PerceptiveCapability<T> : Capability<T> {
    /** The main field of view. */
    val fieldOfView: InfluenceSphere<T>

    /** The senses of the pedestrian, by name: by default, only [fieldOfView], as "view". */
    val senses: Map<String, InfluenceSphere<T>> get() = mapOf("view" to fieldOfView)
}
