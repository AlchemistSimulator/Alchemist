/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.controls

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import it.unibo.alchemist.boundary.composeui.SimulationControlsConfig.MIN_UI_FPS
import it.unibo.alchemist.boundary.composeui.model.SimulationControlsState
import it.unibo.alchemist.boundary.composeui.view.theme.Hud
import it.unibo.alchemist.boundary.composeui.view.viewport.LocalViewportFocus
import kotlin.math.roundToInt

private const val FPS_CAP = "FPS cap"

private val fpsFieldWidth = 56.dp
private val fpsSliderWidth = 160.dp
private val panelPadding = 12.dp
private val panelCornerRadius = 12.dp

/**
 * The display settings: the UI frame rate cap, applied as it changes.
 * It is part of the overlay, not a popup, so the viewport behind it keeps receiving the pointer.
 * Its controls give the focus back to the viewport once used, so the keyboard shortcuts keep working.
 */
@Composable
internal fun SettingsPanel(
    controls: SimulationControlsState,
    onFpsInputChanged: (String) -> Unit,
    onFpsSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewportFocus = LocalViewportFocus.current
    val fpsRange = MIN_UI_FPS.toFloat()..controls.maxUiFps.toFloat()
    val fpsSlider = remember(fpsRange) { SliderState(controls.uiFps.toFloat(), trackRange = fpsRange) }
    // The cap lives in the UI state: the slider follows it, also when typed in the box.
    SideEffect { fpsSlider.value = controls.uiFps.toFloat() }
    Surface(
        modifier = modifier,
        color = Hud.colors.panel,
        shape = RoundedCornerShape(panelCornerRadius),
        border = BorderStroke(1.dp, Hud.colors.outline),
    ) {
        Column(
            modifier = Modifier.padding(panelPadding),
            verticalArrangement = Arrangement.spacedBy(stripItemSpacing),
        ) {
            Text(text = FPS_CAP, style = MaterialTheme.typography.labelSmall, color = Hud.colors.accent)
            Row(
                horizontalArrangement = Arrangement.spacedBy(stripItemSpacing),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Slider(
                    state = fpsSlider,
                    onValueChange = { onFpsInputChanged(it.roundToInt().toString()) },
                    onValueChangeFinished = { viewportFocus.requestFocus() },
                    modifier = Modifier
                        .width(fpsSliderWidth)
                        .semantics { contentDescription = FPS_CAP },
                    colors = SliderDefaults.colors(
                        thumbColor = Hud.colors.accent,
                        activeTrackColor = Hud.colors.accent,
                        inactiveTrackColor = Hud.colors.outline,
                    ),
                )
                DockTextField(
                    label = null,
                    value = controls.fpsInput,
                    error = DockValidationMessages.of(controls).fps,
                    onValueChange = onFpsInputChanged,
                    onSubmit = onFpsSubmit,
                    width = fpsFieldWidth,
                )
            }
        }
    }
}

/** A switch named [label], [checked] or not, giving the focus back to the viewport once [onToggle] runs. */
@Composable
internal fun SettingSwitch(label: String, checked: Boolean, onToggle: () -> Unit) {
    val viewportFocus = LocalViewportFocus.current
    Row(
        modifier = Modifier.toggleable(
            value = checked,
            role = Role.Switch,
            onValueChange = {
                onToggle()
                viewportFocus.requestFocus()
            },
        ),
        horizontalArrangement = Arrangement.spacedBy(stripItemSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = Hud.colors.text)
        Switch(checked = checked, onCheckedChange = null, colors = hudSwitchColors())
    }
}

/** A switch alone, described by [description], [checked] or not, giving the focus back like [SettingSwitch]. */
@Composable
internal fun HudSwitch(description: String, checked: Boolean, onToggle: () -> Unit) {
    val viewportFocus = LocalViewportFocus.current
    Switch(
        checked = checked,
        onCheckedChange = null,
        modifier = Modifier
            .semantics { contentDescription = description }
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = {
                    onToggle()
                    viewportFocus.requestFocus()
                },
            ),
        colors = hudSwitchColors(),
    )
}

@Composable
private fun hudSwitchColors() = SwitchDefaults.colors(
    checkedThumbColor = Hud.colors.onAccent,
    checkedTrackColor = Hud.colors.accent,
    uncheckedThumbColor = Hud.colors.textSecondary,
    uncheckedTrackColor = Hud.colors.panelRaised,
    uncheckedBorderColor = Hud.colors.outline,
)
