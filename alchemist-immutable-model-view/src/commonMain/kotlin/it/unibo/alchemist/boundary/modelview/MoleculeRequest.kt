/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.modelview

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Which molecules a node carries in a snapshot, with their concentrations. */
@Serializable
sealed interface MoleculeRequest {
    /** Whether [molecule] is asked for. */
    operator fun contains(molecule: String): Boolean

    /** The molecules asked for by either this or [other]. */
    operator fun plus(other: MoleculeRequest): MoleculeRequest = when {
        this is Only && other is Only -> Only(names + other.names)
        else -> All
    }

    /** Every molecule the node holds. */
    @Serializable
    @SerialName("all")
    data object All : MoleculeRequest {
        override fun contains(molecule: String): Boolean = true
    }

    /**
     * Only some molecules.
     *
     * @property names the names of the molecules; none if empty.
     */
    @Serializable
    @SerialName("only")
    data class Only(val names: Set<String> = emptySet()) : MoleculeRequest {
        override fun contains(molecule: String): Boolean = molecule in names
    }

    /** Ready-made requests. */
    companion object {
        /** No molecule. */
        val NONE: MoleculeRequest = Only()
    }
}
