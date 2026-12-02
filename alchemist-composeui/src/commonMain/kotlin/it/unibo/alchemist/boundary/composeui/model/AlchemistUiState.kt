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
import it.unibo.alchemist.boundary.composeui.view.viewport.FULL_EDGE_RENDER_LIMIT
import it.unibo.alchemist.boundary.modelview.NodeDetailsRequest
import it.unibo.alchemist.boundary.modelview.SimulationSnapshot
import it.unibo.alchemist.boundary.modelview.SnapshotRequest
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/**
 * Top-level state consumed by the Compose UI shell.
 *
 * @property scene the viewport.
 * @property controls the control bar.
 * @property selectedNodeIds the selected node ids.
 * @property inspector the inspector; `null` if nothing is selected.
 * @property valueEditor the molecule open in the large value editor; `null` if closed.
 * @property environmentOpen whether the environment inspector is open: it shows while no node is selected.
 */
@Immutable
internal data class AlchemistUiState(
    val scene: ViewportScene = ViewportScene(),
    val controls: SimulationControlsState = SimulationControlsState(),
    val selectedNodeIds: ImmutableList<Int> = persistentListOf(),
    val inspector: InspectorState? = null,
    val valueEditor: ValueEditorState? = null,
    val environmentOpen: Boolean = false,
) {
    /**
     * What the snapshots must hold to show this state:
     * the details of the selected nodes, the links if shown, and the reactions of the environment if shown.
     */
    val snapshotRequest: SnapshotRequest
        get() = SnapshotRequest(
            details = NodeDetailsRequest(nodes = selectedNodeIds.toSet()),
            maxLinks = FULL_EDGE_RENDER_LIMIT.takeIf { scene.showLinks },
            environmentReactions = inspector is InspectorState.Environment,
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
     * The value editor follows the scene, and keeps only the nodes still selected.
     */
    internal fun withSelection(nodeIds: List<Int>): AlchemistUiState {
        val selectedIds = scene.sanitizeSelection(nodeIds)
        val selected = selectedIds.toSet()
        return copy(
            selectedNodeIds = selectedIds,
            inspector = scene.toInspectorState(selectedIds)
                ?: InspectorState.Environment(scene.environmentReactions).takeIf { environmentOpen },
            valueEditor = valueEditor?.let { editor ->
                ValueEditorState.of(scene, editor.nodeIds.filter(selected::contains), editor.molecule)
            },
        )
    }

    /** This state, showing [snapshot]; the selection keeps the nodes still there. */
    internal fun withSnapshot(snapshot: SimulationSnapshot): AlchemistUiState = copy(
        scene = scene.withSnapshot(snapshot),
        controls = controls.copy(time = snapshot.time, step = snapshot.step, status = snapshot.status),
    ).withSelection(selectedNodeIds)

    /**
     * This state, with [molecule] of the nodes [nodeIds] open in the value editor,
     * or with the editor closed if it already shows them.
     */
    internal fun withValueEditorToggled(nodeIds: List<Int>, molecule: String): AlchemistUiState {
        val requested = ValueEditorState.of(scene, nodeIds, molecule)
        val alreadyOpen = valueEditor != null &&
            valueEditor.molecule == molecule &&
            valueEditor.nodeIds.toSet() == requested?.nodeIds?.toSet()
        return copy(valueEditor = requested.takeUnless { alreadyOpen })
    }
}
