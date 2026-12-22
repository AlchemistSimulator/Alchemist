/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.effects

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import it.unibo.alchemist.boundary.composeui.canvas.grouping.EffectConfiguration
import it.unibo.alchemist.boundary.composeui.canvas.grouping.EffectPlace
import it.unibo.alchemist.boundary.composeui.canvas.grouping.SimpleEffectGroup
import it.unibo.alchemist.boundary.composeui.view.controls.HudSwitch
import it.unibo.alchemist.boundary.composeui.view.inspector.GlyphButton
import it.unibo.alchemist.boundary.composeui.view.theme.Hud
import it.unibo.alchemist.boundary.composeui.view.viewport.clickableKeepingShortcuts

/** The width of the list of the groups. */
internal val EffectListWidth = 280.dp

/**
 * The groups of [effects], the one drawn last on top, each [chosen] with a click to show its effects,
 * shown or hidden by its switch, moved up or down by ▲ and ▼, or dragged by ⠿ through [groupDrag], and removed by ×;
 * + adds a group on top. Dropped on a group, a group goes over it, and an effect, dragged through [effectDrag],
 * goes on top of its effects.
 */
@Composable
internal fun EffectGroupList(
    effects: EffectConfiguration,
    chosen: Int?,
    onChoose: (Int) -> Unit,
    groupDrag: DragState<Int>,
    effectDrag: DragState<EffectPlace>,
    actions: EffectEditorActions,
) {
    Row(modifier = Modifier.width(EffectListWidth), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "Effect groups",
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleSmall,
            color = Hud.colors.accent,
        )
        GlyphButton(
            glyph = "+",
            description = "Add an effect group",
            onClick = {
                val group = SimpleEffectGroup("Group ${effects.groups.size + 1}", emptyList())
                actions.groups.add(group, effects.groups.size)
            },
        )
    }
    effects.groups.indices.reversed().forEach { index ->
        val group = effects.groups[index]
        val open = index == chosen
        DropTarget(place = index + 1, drag = groupDrag) {
            DropTarget(place = EffectPlace(index, group.effects.size), drag = effectDrag) {
                Row(modifier = Modifier.width(EffectListWidth), verticalAlignment = Alignment.CenterVertically) {
                    DragHandle(name = group.name, place = index, drag = groupDrag, onDrop = actions.groups::move)
                    Text(
                        text = "${group.name} ${if (open) "‹" else "›"}",
                        modifier = Modifier
                            .weight(1f)
                            .clickableKeepingShortcuts(
                                onClickLabel = if (open) "Close ${group.name}" else "Open ${group.name}",
                                onClick = { onChoose(index) },
                            ),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (open) Hud.colors.accent else Hud.colors.text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    GlyphButton(
                        glyph = "▲",
                        description = "Draw ${group.name} later",
                        onClick = { actions.groups.shift(index, up = true) },
                    )
                    GlyphButton(
                        glyph = "▼",
                        description = "Draw ${group.name} earlier",
                        onClick = { actions.groups.shift(index, up = false) },
                    )
                    HudSwitch(
                        description = "Show ${group.name}",
                        checked = group.enabled,
                        onToggle = { actions.groups.toggle(index) },
                    )
                    GlyphButton(
                        glyph = "×",
                        description = "Remove ${group.name}",
                        onClick = { actions.groups.remove(index) },
                    )
                }
            }
        }
    }
}
