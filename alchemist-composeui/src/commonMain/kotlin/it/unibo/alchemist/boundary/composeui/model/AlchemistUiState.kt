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
import it.unibo.alchemist.boundary.composeui.canvas.grouping.EffectConfiguration
import it.unibo.alchemist.boundary.composeui.model.InspectorState.NodeGroup
import it.unibo.alchemist.boundary.composeui.model.InspectorState.SingleNode
import it.unibo.alchemist.boundary.composeui.util.Snapshots.texts
import it.unibo.alchemist.boundary.modelview.BoundingBox
import it.unibo.alchemist.boundary.modelview.EnvironmentRequest
import it.unibo.alchemist.boundary.modelview.MoleculeRequest
import it.unibo.alchemist.boundary.modelview.NodeIdsRequest
import it.unibo.alchemist.boundary.modelview.NodeRequest
import it.unibo.alchemist.boundary.modelview.NodeSnapshot
import it.unibo.alchemist.boundary.modelview.RegionRequest
import it.unibo.alchemist.boundary.modelview.Snapshot
import it.unibo.alchemist.boundary.modelview.SnapshotRequest
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

/**
 * Top-level state consumed by the Compose UI shell.
 *
 * @property snapshot the last snapshot of the simulation; `null` until the first one.
 * @property effects what the viewport draws.
 * @property summary the values shown in the summary bar.
 * @property controls the control bar.
 * @property selectedNodeIds the selected node ids.
 * @property inspector the inspector; `null` if nothing is selected.
 * @property valueEditor the molecule open in the large value editor; `null` if closed.
 * @property environmentOpen whether the environment inspector is open: it shows while no node is selected.
 * @property regionInView the part of the world in view, with a margin; `null` for all of it, until the viewport says.
 */
@Immutable
internal data class AlchemistUiState(
    val snapshot: Snapshot? = null,
    val effects: EffectConfiguration = EffectConfiguration.DEFAULT,
    val summary: ImmutableList<Labeled<Any>> = persistentListOf(),
    val controls: SimulationControlsState = SimulationControlsState(),
    val selectedNodeIds: ImmutableList<Int> = persistentListOf(),
    val inspector: InspectorState? = null,
    val valueEditor: ValueEditorState? = null,
    val environmentOpen: Boolean = false,
    val regionInView: BoundingBox? = null,
) {
    /** How many nodes the simulation holds, in view or not. */
    val nodeCount: Int
        get() = snapshot?.nodeCount ?: 0

    /** The nodes of the last snapshot: those in view, the selected ones, and the other ends of their links. */
    val nodes: List<NodeSnapshot>
        get() = snapshot?.nodes.orEmpty()

    /**
     * What the snapshots must hold to show this state: the nodes in view, carrying what the effects shown need;
     * everything about the selected nodes; and the reactions of the environment if shown.
     */
    val snapshotRequest: SnapshotRequest
        get() = SnapshotRequest(
            region = RegionRequest(bounds = regionInView, node = effects.nodeRequest),
            nodes = NodeIdsRequest(ids = selectedNodeIds.toSet(), node = INSPECTED),
            environment = EnvironmentRequest(reactions = inspector is InspectorState.Environment),
        )

    /** This state, showing a dialog. */
    internal fun withDialog(title: String, message: String): AlchemistUiState = copy(
        controls = controls.copy(dialog = ControlDialogState(title, message)),
    )

    /**
     * This state, with the environment inspector closed if shown,
     * or otherwise open in place of the selected nodes, which are deselected.
     */
    internal fun withEnvironmentToggled(): AlchemistUiState = when (inspector) {
        is InspectorState.Environment -> withInspectorDismissed()
        else -> copy(environmentOpen = true).withSelection(emptyList())
    }

    /** This state, without the inspector: with no node selected, and the environment inspector closed. */
    internal fun withInspectorDismissed(): AlchemistUiState = copy(environmentOpen = false).withSelection(emptyList())

    /**
     * This state, with [nodeIds] selected and the inspector updated.
     * Ids missing from the last snapshot are left out; the value editor keeps only the nodes still selected.
     */
    internal fun withSelection(nodeIds: List<Int>): AlchemistUiState {
        val nodesById = nodes.associateBy(NodeSnapshot::id)
        val selectedNodes = nodeIds.distinct().mapNotNull(nodesById::get)
        val selected = selectedNodes.mapTo(hashSetOf(), NodeSnapshot::id)
        return copy(
            selectedNodeIds = selectedNodes.map(NodeSnapshot::id).toImmutableList(),
            inspector = when (selectedNodes.size) {
                0 -> InspectorState.Environment(snapshot?.environment?.reactions?.texts()).takeIf { environmentOpen }
                1 -> SingleNode.of(selectedNodes.single())
                else -> NodeGroup.of(selectedNodes)
            },
            valueEditor = valueEditor?.let { editor ->
                ValueEditorState.of(nodes, editor.nodeIds.filter(selected::contains), editor.molecule)
            },
        )
    }

    /** This state, showing [snapshot]; the selection keeps the nodes still there. */
    internal fun withSnapshot(snapshot: Snapshot): AlchemistUiState = copy(
        snapshot = snapshot,
        controls = controls.copy(time = snapshot.time, step = snapshot.step, status = snapshot.status),
    ).withSelection(selectedNodeIds)

    /**
     * This state, with [molecule] of the nodes [nodeIds] open in the value editor,
     * or with the editor closed if it already shows them.
     */
    internal fun withValueEditorToggled(nodeIds: List<Int>, molecule: String): AlchemistUiState {
        val requested = ValueEditorState.of(nodes, nodeIds, molecule)
        val alreadyOpen = valueEditor != null &&
            valueEditor.molecule == molecule &&
            valueEditor.nodeIds.toSet() == requested?.nodeIds?.toSet()
        return copy(valueEditor = requested.takeUnless { alreadyOpen })
    }

    private companion object {
        /** What the inspector shows of a node. */
        val INSPECTED = NodeRequest(molecules = MoleculeRequest.All, reactions = true, capabilities = true)
    }
}
