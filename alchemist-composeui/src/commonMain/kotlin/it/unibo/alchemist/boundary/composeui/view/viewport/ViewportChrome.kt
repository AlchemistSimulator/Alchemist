/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.viewport

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import it.unibo.alchemist.boundary.composeui.model.Labeled
import it.unibo.alchemist.boundary.composeui.util.DisplayValues.formatCompact
import it.unibo.alchemist.boundary.composeui.util.Snapshots.isSampled
import it.unibo.alchemist.boundary.modelview.SimulationSnapshot

/**
 * The scene message and the summary bar, over the top-left of the viewport:
 * the bar tells when only some of the links of [snapshot] are drawn, if [showLinks].
 */
@Composable
internal fun ViewportChrome(
    snapshot: SimulationSnapshot?,
    showLinks: Boolean,
    summary: List<Labeled<*>>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val message = when {
            snapshot == null -> "Waiting for simulation data"
            snapshot.nodes.isEmpty() -> "The environment has no nodes"
            else -> null
        }
        message?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.body2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        SummaryRail(
            summary = summary,
            linkRenderNotice = snapshot?.links?.takeIf { showLinks && it.isSampled }?.let { links ->
                val drawn = MAX_DRAWN_EDGES_PER_FRAME.toLong().formatCompact()
                "showing $drawn of ${links.total.toLong().formatCompact()} links"
            },
        )
    }
}
