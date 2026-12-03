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
import it.unibo.alchemist.boundary.composeui.util.Snapshots.texts
import it.unibo.alchemist.boundary.composeui.util.Snapshots.x
import it.unibo.alchemist.boundary.composeui.util.Snapshots.y
import it.unibo.alchemist.boundary.modelview.CapabilitySnapshot
import it.unibo.alchemist.boundary.modelview.MoleculeSnapshot
import it.unibo.alchemist.boundary.modelview.NodeSnapshot
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableMap

/**
 * State for the right-side inspector panel.
 */
@Immutable
internal sealed interface InspectorState {

    /**
     * Inspector state for a single node.
     *
     * @property nodeId the node id.
     * @property title the title.
     * @property subtitle the subtitle.
     * @property position the node position.
     * @property concentrations the node contents, by molecule.
     * @property capabilities each capability by type, with its description when it says more than the type.
     * @property reactions the reactions as text; `null` until the simulation sends them,
     * while an empty list means that the node has none.
     */
    @Immutable
    data class SingleNode(
        val nodeId: Int,
        val title: String = "Node $nodeId",
        val subtitle: String,
        val position: ImmutableList<Labeled<Double>>,
        val concentrations: ImmutableList<Labeled<Any?>>,
        val capabilities: ImmutableList<Labeled<String>>,
        val reactions: ImmutableList<String>? = null,
    ) : InspectorState {
        internal companion object {
            /** The inspector for [node], with its details if sent: reactions in the order they run. */
            fun of(node: NodeSnapshot): SingleNode = SingleNode(
                nodeId = node.id,
                subtitle = "Live node snapshot",
                position = persistentListOf(Labeled("X", node.x), Labeled("Y", node.y)),
                concentrations = node.molecules.orEmpty()
                    .map { Labeled<Any?>(it.name, it.concentration) }
                    .toImmutableList(),
                capabilities = node.capabilities.orEmpty()
                    .map { Labeled(it.type, it.text.takeIf { text -> text != it.type }.orEmpty()) }
                    .toImmutableList(),
                reactions = node.reactions?.texts(),
            )
        }
    }

    /**
     * Inspector state for a group of selected nodes.
     *
     * @property nodeIds the selected node ids.
     * @property title the title.
     * @property subtitle the subtitle.
     * @property position the box containing the nodes.
     * @property concentrations each molecule, with its value if all nodes share it.
     * @property valuesByNode for each molecule, its value in every node of the group.
     * @property capabilities each capability type, with how many of the nodes have it.
     * @property reactionsByNode the reactions of each node as text; `null` until the simulation sends them,
     * while an empty list means that the node has none.
     */
    @Immutable
    data class NodeGroup(
        val nodeIds: ImmutableList<Int>,
        val title: String = "Selected Nodes",
        val subtitle: String = "${nodeIds.size} nodes selected",
        val position: ImmutableList<Labeled<Double>>,
        val concentrations: ImmutableList<Labeled<Any?>>,
        val valuesByNode: ImmutableMap<String, ImmutableList<NodeValue>> = persistentMapOf(),
        val capabilities: ImmutableList<Labeled<String>> = persistentListOf(),
        val reactionsByNode: ImmutableMap<Int, ImmutableList<String>?> = persistentMapOf(),
    ) : InspectorState {
        internal companion object {
            /** Shown for a molecule whose value differs across the group. */
            const val MIXED_CONCENTRATION_PLACEHOLDER = "Mixed"

            /** The inspector for [nodes]. */
            fun of(nodes: List<NodeSnapshot>): NodeGroup {
                val xs = nodes.map { it.x }
                val ys = nodes.map { it.y }
                val valuesByNode = nodes
                    .flatMap { node -> node.molecules.orEmpty().map(MoleculeSnapshot::name) }
                    .distinct()
                    .sorted()
                    .associateWith { molecule ->
                        nodes.map { NodeValue.of(it, molecule) }.toImmutableList()
                    }
                val concentrations = valuesByNode.map { (molecule, values) ->
                    val shared = values.map(NodeValue::value).distinct().singleOrNull()
                    Labeled(molecule, shared ?: MIXED_CONCENTRATION_PLACEHOLDER)
                }
                return NodeGroup(
                    nodeIds = nodes.map(NodeSnapshot::id).toImmutableList(),
                    position = persistentListOf(
                        Labeled("Min X", xs.min()),
                        Labeled("Max X", xs.max()),
                        Labeled("Min Y", ys.min()),
                        Labeled("Max Y", ys.max()),
                    ),
                    concentrations = concentrations.toImmutableList(),
                    valuesByNode = valuesByNode.toImmutableMap(),
                    capabilities = nodes
                        .flatMap { node -> node.capabilities.orEmpty().map(CapabilitySnapshot::type).distinct() }
                        .groupingBy { it }
                        .eachCount()
                        .entries
                        .sortedBy { it.key }
                        .map { (type, count) -> Labeled(type, "$count of ${nodes.size}") }
                        .toImmutableList(),
                    reactionsByNode = nodes.associate { it.id to it.reactions?.texts() }.toImmutableMap(),
                )
            }
        }
    }

    /**
     * Inspector state for the environment, shown while no node is selected.
     *
     * @property reactions the reactions of the environment as text; `null` until the simulation sends them,
     * while an empty list means that it has none.
     */
    @Immutable
    data class Environment(val reactions: ImmutableList<String>? = null) : InspectorState
}
