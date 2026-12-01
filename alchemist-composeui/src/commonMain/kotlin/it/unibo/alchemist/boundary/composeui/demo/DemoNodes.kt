/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.demo

import it.unibo.alchemist.boundary.composeui.model.drag.NodePositionUpdate
import it.unibo.alchemist.boundary.composeui.session.SimulationSession
import it.unibo.alchemist.boundary.modelview.ContentSnapshot
import it.unibo.alchemist.boundary.modelview.LinksSnapshot
import it.unibo.alchemist.boundary.modelview.NodeSnapshot

/**
 * Changes to the nodes of the demo [world], applied at once.
 * Numeric values are stored as numbers, anything else as text.
 */
internal class DemoNodes(private val world: DemoWorld) : SimulationSession.Nodes {
    override suspend fun move(nodePositions: List<NodePositionUpdate>) = world.update { snapshot ->
        val moved = nodePositions.associate { it.nodeId to it.coordinates.toList() }
        snapshot.copy(
            nodes = snapshot.nodes.map { node -> moved[node.id]?.let { node.copy(coordinates = it) } ?: node },
        )
    }

    override suspend fun clone(copies: List<NodePositionUpdate>) = world.update { snapshot ->
        val nodesById = snapshot.nodes.associateBy(NodeSnapshot::id)
        val firstFreeId = (snapshot.nodes.maxOfOrNull(NodeSnapshot::id) ?: -1) + 1
        val clones = copies
            .mapNotNull { copy -> nodesById[copy.nodeId]?.copy(coordinates = copy.coordinates.toList()) }
            .mapIndexed { index, clone -> clone.copy(id = firstFreeId + index) }
        snapshot.copy(nodes = snapshot.nodes + clones)
    }

    override suspend fun delete(nodeIds: List<Int>) = world.update { snapshot ->
        val removed = nodeIds.toSet()
        snapshot.copy(
            nodes = snapshot.nodes.filterNot { it.id in removed },
            links = snapshot.links?.let { links ->
                LinksSnapshot(links.links.filterNot { it.from in removed || it.to in removed })
            },
        )
    }

    override suspend fun setConcentration(nodeIds: List<Int>, molecule: String, value: String) = runCatching {
        val content = DemoSnapshots.content(molecule, value.toDoubleOrNull() ?: value)
        edit(nodeIds) { contents ->
            // In place if the molecule is there, last otherwise.
            when {
                contents.any { it.molecule == molecule } ->
                    contents.map { if (it.molecule == molecule) content else it }
                else -> contents + content
            }
        }
    }

    override suspend fun removeMolecule(nodeIds: List<Int>, molecule: String) =
        edit(nodeIds) { contents -> contents.filterNot { it.molecule == molecule } }

    private fun edit(nodeIds: List<Int>, change: (List<ContentSnapshot>) -> List<ContentSnapshot>) =
        world.update { snapshot ->
            snapshot.copy(
                nodes = snapshot.nodes.map { node ->
                    node.details
                        ?.takeIf { node.id in nodeIds }
                        ?.let { node.copy(details = it.copy(contents = change(it.contents.orEmpty()))) }
                        ?: node
                },
            )
        }
}
