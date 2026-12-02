/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.modelview

import kotlinx.serialization.Serializable

/**
 * What an [EnvironmentSnapshot] holds.
 *
 * @property reactions whether the reactions of the environment are sent.
 */
@Serializable
data class EnvironmentRequest(val reactions: Boolean = false) {
    /** What either this or [other] asks for. */
    operator fun plus(other: EnvironmentRequest): EnvironmentRequest =
        EnvironmentRequest(reactions = reactions || other.reactions)
}
