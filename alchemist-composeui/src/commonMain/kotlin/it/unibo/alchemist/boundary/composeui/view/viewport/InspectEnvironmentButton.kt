/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.viewport

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import it.unibo.alchemist.boundary.composeui.view.theme.SurfaceStrong
import it.unibo.alchemist.boundary.composeui.view.theme.TextPrimary

private const val INSPECT_ENVIRONMENT = "Inspect Environment"

/** A small, see-through button opening the environment inspector, or closing it if open. */
@Composable
internal fun InspectEnvironmentButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.clickableKeepingShortcuts(onClickLabel = INSPECT_ENVIRONMENT, onClick = onClick),
        color = SurfaceStrong.copy(alpha = 0.6f),
        contentColor = TextPrimary,
        shape = RoundedCornerShape(8.dp),
        elevation = 0.dp,
    ) {
        Text(
            text = INSPECT_ENVIRONMENT,
            style = MaterialTheme.typography.caption,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        )
    }
}
