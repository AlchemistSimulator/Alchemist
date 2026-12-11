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
 * The number the incarnation read from a node, given a [molecule] and a [property].
 *
 * @property molecule the name of the molecule.
 * @property property what was read about the molecule.
 * @property value the number read; NaN if the incarnation could not read one.
 */
@Serializable
data class PropertySnapshot(val molecule: String, val property: String, val value: Double)
