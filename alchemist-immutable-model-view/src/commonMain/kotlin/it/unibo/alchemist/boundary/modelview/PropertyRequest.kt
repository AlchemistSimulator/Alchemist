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
 * A number the incarnation reads from a node, given a [molecule] and a [property].
 *
 * @property molecule the name of the molecule.
 * @property property what to read about the molecule, written as the incarnation expects.
 */
@Serializable
data class PropertyRequest(val molecule: String, val property: String)
