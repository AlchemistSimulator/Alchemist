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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import it.unibo.alchemist.boundary.composeui.model.Labeled
import it.unibo.alchemist.boundary.modelview.Snapshot

/**
 * The scene message and the summary bar, over the top-left of the viewport:
 * the bar tells when only some of the links of [snapshot] are drawn.
 */
@Composable
internal fun ViewportChrome(snapshot: Snapshot?, summary: List<Labeled<*>>, modifier: Modifier = Modifier) {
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
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        SummaryRail(summary = summary)
    }
}
