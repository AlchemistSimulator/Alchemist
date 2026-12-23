/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.effects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import it.unibo.alchemist.boundary.composeui.canvas.effectcatalog.EffectCatalog
import it.unibo.alchemist.boundary.composeui.canvas.grouping.EffectGroup
import it.unibo.alchemist.boundary.composeui.canvas.grouping.EffectPlace
import it.unibo.alchemist.boundary.composeui.view.controls.DockTextField
import it.unibo.alchemist.boundary.composeui.view.controls.HudSwitch
import it.unibo.alchemist.boundary.composeui.view.controls.SettingSwitch
import it.unibo.alchemist.boundary.composeui.view.controls.stripItemSpacing
import it.unibo.alchemist.boundary.composeui.view.inspector.GlyphButton
import it.unibo.alchemist.boundary.composeui.view.theme.Hud
import it.unibo.alchemist.boundary.composeui.view.viewport.clickableKeepingShortcuts

private const val NO_NAME = "A group needs a name"
private const val DRAG_HINT = "The effects on top are drawn last, over the others. " +
    "Drag ⠿ onto a group, or onto an effect to go over it. Hold Ctrl or Alt to copy."

private val OPACITIES = 0f..1f

private val effectsWidth = 340.dp
private val parameterIndent = 16.dp

/**
 * The [group] at [index]: its name, typed and applied with Enter, its switch and opacity, then its effects,
 * the one drawn last on top, each shown or hidden, with its parameters, moved up or down by ▲ and ▼,
 * or dragged by ⠿ through [drag], and removed by ×. Dropped on an effect, an effect goes over it.
 * + adds an effect on top, chosen among those of [catalog].
 */
@Composable
internal fun GroupEffects(
    index: Int,
    group: EffectGroup,
    drag: DragState<EffectPlace>,
    actions: EffectEditorActions,
    catalog: EffectCatalog,
) {
    var name by remember(group.name) { mutableStateOf(group.name) }
    var adding by remember { mutableStateOf(false) }
    Column(modifier = Modifier.width(effectsWidth), verticalArrangement = Arrangement.spacedBy(stripItemSpacing)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(stripItemSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DockTextField(
                label = null,
                value = name,
                error = NO_NAME.takeIf { name.isBlank() },
                onValueChange = { name = it },
                onSubmit = { name.takeIf { it.isNotBlank() }?.let { actions.groups.rename(index, it.trim()) } },
                width = Dp.Unspecified,
                modifier = Modifier.weight(1f),
            )
            GlyphButton(
                glyph = "+",
                description = if (adding) "Close the effects to add" else "Add an effect",
                onClick = { adding = !adding },
            )
            HudSwitch(
                description = "Show ${group.name}",
                checked = group.enabled,
                onToggle = { actions.groups.toggle(index) },
            )
        }
        if (adding) {
            catalog.effects.forEach { effect ->
                Text(
                    text = "+ ${effect.name}",
                    modifier = Modifier.clickableKeepingShortcuts(
                        onClickLabel = "Add ${effect.name}",
                        onClick = {
                            actions.effects.add(effect, EffectPlace(index, group.effects.size))
                            adding = false
                        },
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = Hud.colors.accent,
                )
            }
            HorizontalDivider(color = Hud.colors.divider)
        }
        NumberSetting(label = "Opacity", value = group.opacity, range = OPACITIES, bounds = OPACITIES) {
            actions.onOpacityChange(index, it)
        }
        group.effects.indices.reversed().forEach { effectIndex ->
            val effect = group.effects[effectIndex]
            val place = EffectPlace(index, effectIndex)
            HorizontalDivider(color = Hud.colors.divider)
            DropTarget(place = EffectPlace(index, effectIndex + 1), drag = drag) {
                Column(verticalArrangement = Arrangement.spacedBy(stripItemSpacing)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        DragHandle(name = effect.name, place = place, drag = drag, onDrop = actions.effects::move)
                        SettingSwitch(
                            label = effect.name,
                            checked = effect.enabled,
                            onToggle = { actions.effects.toggle(place) },
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        GlyphButton(
                            glyph = "▲",
                            description = "Draw ${effect.name} later",
                            onClick = { actions.effects.shift(place, up = true) },
                        )
                        GlyphButton(
                            glyph = "▼",
                            description = "Draw ${effect.name} earlier",
                            onClick = { actions.effects.shift(place, up = false) },
                        )
                        GlyphButton(
                            glyph = "×",
                            description = "Remove ${effect.name}",
                            onClick = { actions.effects.remove(place) },
                        )
                    }
                    Column(
                        modifier = Modifier.padding(start = parameterIndent),
                        verticalArrangement = Arrangement.spacedBy(stripItemSpacing),
                    ) {
                        effect.parameters.forEach { parameter ->
                            ParameterSetting(parameter) { actions.onEffectChange(place, it) }
                        }
                    }
                }
            }
        }
        HorizontalDivider(color = Hud.colors.divider)
        Text(text = DRAG_HINT, style = MaterialTheme.typography.labelSmall, color = Hud.colors.textSecondary)
    }
}
