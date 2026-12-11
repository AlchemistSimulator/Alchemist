/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.inspector

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import it.unibo.alchemist.boundary.composeui.model.InspectorState
import it.unibo.alchemist.boundary.composeui.model.InspectorState.Environment
import it.unibo.alchemist.boundary.composeui.model.InspectorState.NodeGroup
import it.unibo.alchemist.boundary.composeui.model.InspectorState.SingleNode
import it.unibo.alchemist.boundary.composeui.model.Labeled
import it.unibo.alchemist.boundary.composeui.util.DisplayValues.formatIdRanges
import it.unibo.alchemist.boundary.composeui.view.components.TransportButton
import it.unibo.alchemist.boundary.composeui.view.theme.Hud

/** How much smaller the text of the inspector is than in the rest of the UI. */
private const val TEXT_SCALE = 0.85f

@Composable
internal fun NodeInspector(inspector: InspectorState, actions: InspectorActions, modifier: Modifier = Modifier) {
    // The inspector holds many small fields: smaller text fits more of them, boxes and buttons included.
    MaterialTheme(typography = MaterialTheme.typography.scaled(TEXT_SCALE)) {
        InspectorPanel(inspector, actions, modifier)
    }
}

@Composable
private fun InspectorPanel(inspector: InspectorState, actions: InspectorActions, modifier: Modifier) {
    Surface(
        modifier = modifier,
        color = Hud.colors.panel,
        contentColor = Hud.colors.text,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Hud.colors.outline),
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            InspectorHeader(
                title = inspector.title,
                subtitle = inspector.subtitle,
                onDismiss = actions.onDismiss,
            )
            when (inspector) {
                is SingleNode -> SingleNodeInspector(inspector, actions)
                is NodeGroup -> GroupNodeInspector(inspector, actions)
                is Environment -> EnvironmentInspector(inspector)
            }
        }
    }
}

@Composable
private fun InspectorHeader(title: String, subtitle: String?, onDismiss: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
            )
            subtitle?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Hud.colors.textSecondary,
                )
            }
        }
        TransportButton(
            label = "Close",
            enabled = true,
            accent = Hud.colors.outline,
            onClick = onDismiss,
        )
    }
}

@Composable
private fun EnvironmentInspector(inspector: Environment) {
    ReactionsSection(
        title = "Reactions",
        description = "What the environment runs, as the simulation describes it.",
        // The key only tells apart the nodes of a group: here there is one list.
        reactionsByNode = mapOf(0 to inspector.reactions),
    )
}

@Composable
private fun SingleNodeInspector(inspector: SingleNode, actions: InspectorActions) {
    ConcentrationsSection(
        title = "Concentrations",
        description = "Live contents of the node. Enter sets a value, × removes a molecule, the last row adds one.",
        nodeIds = listOf(inspector.nodeId),
        concentrations = inspector.concentrations,
        actions = actions,
    )
    ReactionsSection(
        title = "Reactions",
        description = "What the node runs, as the simulation describes it.",
        reactionsByNode = mapOf(inspector.nodeId to inspector.reactions),
    )
    InspectorSection(
        title = "Capabilities",
        description = "What the node can do, by type, as the simulation describes it.",
        fields = inspector.capabilities.ifEmpty { listOf(Labeled("None", "")) },
    )
    InspectorSection(
        title = "Position",
        description = "Coordinates in simulator space.",
        fields = inspector.position,
    )
}

@Composable
private fun GroupNodeInspector(inspector: NodeGroup, actions: InspectorActions) {
    InspectorSection(
        title = "Selected Nodes",
        description = "IDs of the selected nodes.",
        fields = listOf(Labeled("IDs", inspector.nodeIds.formatIdRanges())),
    )
    ConcentrationsSection(
        title = "Concentrations",
        description = "Values shared by the selected nodes; Mixed means they differ or are missing. " +
            "Edits apply to every selected node; ▸ shows and edits the value in each node.",
        nodeIds = inspector.nodeIds,
        concentrations = inspector.concentrations,
        actions = actions,
        valuesByNode = inspector.valuesByNode,
    )
    ReactionsSection(
        title = "Reactions",
        description = "What each node runs, as the simulation describes it; ▸ shows the reactions of a node.",
        reactionsByNode = inspector.reactionsByNode,
    )
    InspectorSection(
        title = "Capabilities",
        description = "What the selected nodes can do, by type, with how many of them have it.",
        fields = inspector.capabilities.ifEmpty { listOf(Labeled("None", "")) },
    )
    InspectorSection(
        title = "Position",
        description = "Group bounds in simulator space.",
        fields = inspector.position,
    )
}

private val InspectorState.title: String
    get() =
        when (this) {
            is NodeGroup -> title
            is SingleNode -> title
            is Environment -> "Environment"
        }

// The environment needs no subtitle.
private val InspectorState.subtitle: String?
    get() =
        when (this) {
            is NodeGroup -> subtitle
            is SingleNode -> subtitle
            is Environment -> null
        }

private fun Typography.scaled(factor: Float): Typography = copy(
    titleMedium = titleMedium.scaled(factor),
    titleSmall = titleSmall.scaled(factor),
    bodyMedium = bodyMedium.scaled(factor),
    labelSmall = labelSmall.scaled(factor),
    labelLarge = labelLarge.scaled(factor),
)

private fun TextStyle.scaled(factor: Float): TextStyle =
    if (fontSize.isSpecified) copy(fontSize = fontSize * factor) else this
