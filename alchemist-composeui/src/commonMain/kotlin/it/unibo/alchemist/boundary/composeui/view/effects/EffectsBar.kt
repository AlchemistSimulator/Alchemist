/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.effects

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.round
import it.unibo.alchemist.boundary.composeui.canvas.effectcatalog.EffectCatalog
import it.unibo.alchemist.boundary.composeui.canvas.grouping.EffectConfiguration
import it.unibo.alchemist.boundary.composeui.canvas.grouping.EffectPlace
import it.unibo.alchemist.boundary.composeui.view.inspector.INSPECTOR_SLIDE_MILLIS
import it.unibo.alchemist.boundary.composeui.view.state.edits.EffectFileEdits
import it.unibo.alchemist.boundary.composeui.view.theme.Hud
import it.unibo.alchemist.boundary.composeui.view.theme.OverlayMargin

private const val FADE_MILLIS = 200

private val panelPadding = 18.dp
private val panelCornerRadius = 12.dp
private val panelSpacing = 8.dp

/**
 * The effects, in a drawer at the left edge, as tall as the window, like the inspector at the right one.
 * Closed, only a thin bar shows; open, the groups take its place, with a thin bar on their left that closes them.
 * Whether it is [open] is up to the caller, told by [onOpenChange].
 * Choosing a group shows its effects beside them, to tune, and to drag onto a group or before an effect,
 * moving them there, or copying them with Ctrl or Alt. New effects come from [catalog].
 * The effects are saved and loaded through [files], if given.
 * [onWidthChanged] gets the width taken, so the effects fixed on screen keep clear of it.
 */
@Composable
internal fun EffectsBar(
    effects: EffectConfiguration,
    actions: EffectEditorActions,
    catalog: EffectCatalog,
    open: Boolean,
    onOpenChange: (Boolean) -> Unit,
    files: EffectFileEdits? = null,
    modifier: Modifier = Modifier,
    onWidthChanged: (Dp) -> Unit = {},
) {
    var chosen by remember { mutableStateOf<Int?>(null) }
    var origin by remember { mutableStateOf(Offset.Zero) }
    val effectDrag = remember { DragState<EffectPlace>() }
    val groupDrag = remember { DragState<Int>() }
    val density = LocalDensity.current
    val tracking = actions.copy(
        groups = TrackedGroups(
            groups = actions.groups,
            count = effects.groups.size,
            onAdded = { index -> chosen = index },
            // The group shown stays shown as the groups move, and closes if removed.
            onReordered = { order -> chosen = chosen?.let(order::indexOf)?.takeIf { it >= 0 } },
        ),
    )
    Box(
        modifier = modifier
            .fillMaxHeight()
            .onGloballyPositioned { origin = it.positionInRoot() }
            .onSizeChanged { size -> onWidthChanged(with(density) { size.width.toDp() }) },
    ) {
        if (!open) {
            EdgeHandle(
                description = "Show the effect groups",
                onClick = { onOpenChange(true) },
                modifier = Modifier.align(Alignment.CenterStart),
            )
        }
        AnimatedVisibility(
            visible = open,
            enter = expandHorizontally(tween(INSPECTOR_SLIDE_MILLIS), expandFrom = Alignment.Start) +
                fadeIn(tween(FADE_MILLIS)),
            exit = shrinkHorizontally(tween(INSPECTOR_SLIDE_MILLIS), shrinkTowards = Alignment.Start) +
                fadeOut(tween(FADE_MILLIS)),
        ) {
            Row(
                modifier = Modifier.fillMaxHeight().padding(OverlayMargin),
                horizontalArrangement = Arrangement.spacedBy(panelSpacing),
            ) {
                DrawerPanel(
                    onClose = { onOpenChange(false) },
                    footer = files?.let { { EffectFileSection(it) } },
                ) {
                    EffectGroupList(
                        effects = effects,
                        chosen = chosen,
                        onChoose = { index -> chosen = index.takeUnless { it == chosen } },
                        groupDrag = groupDrag,
                        effectDrag = effectDrag,
                        actions = tracking,
                    )
                }
                chosen?.let { index ->
                    effects.groups.getOrNull(index)?.let { group ->
                        DrawerPanel(onClose = null) {
                            GroupEffects(index, group, effectDrag, tracking, catalog)
                        }
                    }
                }
            }
        }
        DraggedName(
            name = effectDrag.dragged?.let { effects.groups.getOrNull(it.group)?.effects?.getOrNull(it.effect)?.name },
            drag = effectDrag,
            origin = origin,
        )
        DraggedName(
            name = groupDrag.dragged?.let { effects.groups.getOrNull(it)?.name },
            drag = groupDrag,
            origin = origin,
        )
    }
}

/** The [name] of what is dragged through [drag], if any, under the pointer; [origin] is where the bar starts. */
@Composable
private fun DraggedName(name: String?, drag: DragState<*>, origin: Offset) {
    name?.let {
        Text(
            text = if (drag.copying) "+ $it" else it,
            modifier = Modifier.offset { (drag.pointer - origin).round() },
            style = MaterialTheme.typography.labelSmall,
            color = Hud.colors.highlight,
        )
    }
}

/** A panel of the drawer, showing [content] and the [footer], if any; [onClose], if any, closes the drawer. */
@Composable
private fun DrawerPanel(
    onClose: (() -> Unit)?,
    footer: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxHeight(),
        color = Hud.colors.panel,
        contentColor = Hud.colors.text,
        shape = RoundedCornerShape(panelCornerRadius),
        border = BorderStroke(1.dp, Hud.colors.outline),
    ) {
        Row {
            onClose?.let {
                EdgeHandle(
                    description = "Hide the effect groups",
                    onClick = it,
                    modifier = Modifier.align(Alignment.CenterVertically),
                )
            }
            Column(
                modifier = Modifier.fillMaxHeight().padding(panelPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(panelSpacing),
                    content = content,
                )
                footer?.let {
                    Spacer(Modifier.height(panelSpacing))
                    it()
                }
            }
        }
    }
}
