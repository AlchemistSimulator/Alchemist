/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.controls

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import it.unibo.alchemist.boundary.composeui.model.SimulationControlsState
import it.unibo.alchemist.boundary.composeui.view.theme.Hud
import it.unibo.alchemist.boundary.modelview.SimulationStatus

private val readoutSpacing = 4.dp

private val SimulationStatus.color: Color
    @Composable
    get() = when (this) {
        SimulationStatus.RUNNING -> Hud.colors.positive
        SimulationStatus.PAUSED -> Hud.colors.highlight
        SimulationStatus.TERMINATED -> Hud.colors.danger
        else -> Hud.colors.textSecondary
    }

/**
 * The status, the time, and the step, in one line.
 */
@Composable
internal fun MetricsSection(controls: SimulationControlsState) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(stripItemSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = controls.statusLabel,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = controls.status.color,
        )
        Readout(label = "time", value = controls.timeLabel)
        Readout(label = "step", value = controls.step.toString())
    }
}

@Composable
private fun Readout(label: String, value: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(readoutSpacing), verticalAlignment = Alignment.CenterVertically) {
        Text(text = label.uppercase(), style = MaterialTheme.typography.labelSmall, color = Hud.colors.textSecondary)
        Text(text = value, style = MaterialTheme.typography.titleSmall.copy(fontFamily = FontFamily.Monospace))
    }
}
