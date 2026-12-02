/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.model

import androidx.compose.runtime.Immutable
import it.unibo.alchemist.boundary.modelview.ConcentrationSnapshot
import it.unibo.alchemist.boundary.modelview.NodeSnapshot

/**
 * The value of a molecule in one node.
 *
 * @property nodeId the node.
 * @property value the value, `null` if the node does not contain the molecule.
 * @property type the type of the value, `null` if the node does not contain the molecule.
 */
@Immutable
internal data class NodeValue(val nodeId: Int, val value: ConcentrationSnapshot? = null, val type: String? = null) {
    /** Whether the node contains the molecule. */
    val holds: Boolean get() = value != null

    internal companion object {
        /** The value of [molecule] in [node]. */
        fun of(node: NodeSnapshot, molecule: String): NodeValue {
            val held = node.molecules?.firstOrNull { it.name == molecule }
            return NodeValue(nodeId = node.id, value = held?.concentration, type = held?.type)
        }
    }
}
