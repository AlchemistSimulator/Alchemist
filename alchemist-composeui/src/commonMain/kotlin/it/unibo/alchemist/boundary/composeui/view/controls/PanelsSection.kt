/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.controls

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import it.unibo.alchemist.boundary.composeui.view.components.TransportButtonSize
import it.unibo.alchemist.boundary.composeui.view.components.componentShape
import it.unibo.alchemist.boundary.composeui.view.theme.Hud
import it.unibo.alchemist.boundary.composeui.view.viewport.clickableKeepingShortcuts

private const val GEAR_TEETH = 8
private const val GEAR_BODY = 0.7f
private const val GEAR_RING = 0.55f
private const val GEAR_TOOTH_WIDTH = 0.3f
private const val FULL_TURN = 360f

private val gearSize = 20.dp

/**
 * The buttons showing or hiding the panels: ✦ the effect groups, ⚙ the [SettingsPanel], **?** the shortcuts.
 * The border of each is highlighted while its panel is open.
 */
@Composable
internal fun PanelsSection(effectsOpen: Boolean, settingsOpen: Boolean, helpVisible: Boolean, actions: DockActions) {
    Row(horizontalArrangement = Arrangement.spacedBy(stripItemSpacing)) {
        PanelToggle(
            label = if (effectsOpen) "Hide the effects (G)" else "Show the effects (G)",
            open = effectsOpen,
            onClick = actions.onToggleEffects,
        ) {
            Symbol("✦")
        }
        PanelToggle(label = "Display settings", open = settingsOpen, onClick = actions.onToggleSettings) {
            Gear(color = Hud.colors.accent)
        }
        PanelToggle(
            label = if (helpVisible) "Hide shortcuts (H)" else "Show shortcuts (H)",
            open = helpVisible,
            onClick = actions.onToggleHelp,
        ) {
            Symbol("?")
        }
    }
}

@Composable
private fun PanelToggle(label: String, open: Boolean, onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(TransportButtonSize)
            .clip(componentShape)
            .border(width = 1.dp, color = if (open) Hud.colors.accent else Hud.colors.outline, shape = componentShape)
            .semantics { contentDescription = label }
            .clickableKeepingShortcuts(onClickLabel = label, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun Symbol(text: String) {
    Text(text = text, color = Hud.colors.accent, fontWeight = FontWeight.Bold)
}

@Composable
private fun Gear(color: Color) {
    Canvas(modifier = Modifier.size(gearSize)) {
        val outer = size.minDimension / 2
        val body = outer * GEAR_BODY
        val ring = body * GEAR_RING
        val toothWidth = outer * GEAR_TOOTH_WIDTH
        repeat(GEAR_TEETH) { tooth ->
            rotate(FULL_TURN / GEAR_TEETH * tooth) {
                drawRect(
                    color = color,
                    topLeft = Offset(center.x - toothWidth / 2, center.y - outer),
                    size = Size(toothWidth, outer - body + ring / 2),
                )
            }
        }
        drawCircle(color = color, radius = body - ring / 2, style = Stroke(width = ring))
    }
}
