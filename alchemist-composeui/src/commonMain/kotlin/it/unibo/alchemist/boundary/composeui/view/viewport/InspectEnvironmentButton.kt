/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.viewport

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import it.unibo.alchemist.boundary.composeui.view.theme.Hud

private const val INSPECT_ENVIRONMENT = "Inspect Environment"

/** A small, see-through button opening the environment inspector, or closing it if open. */
@Composable
internal fun InspectEnvironmentButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.clickableKeepingShortcuts(onClickLabel = INSPECT_ENVIRONMENT, onClick = onClick),
        color = Hud.colors.panelRaised.copy(alpha = 0.6f),
        contentColor = Hud.colors.text,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, Hud.colors.outline),
    ) {
        Text(
            text = INSPECT_ENVIRONMENT,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        )
    }
}
