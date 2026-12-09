/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.effects

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import it.unibo.alchemist.boundary.composeui.view.components.TransportButtonSize
import it.unibo.alchemist.boundary.composeui.view.components.componentShape
import it.unibo.alchemist.boundary.composeui.view.controls.DockTextField
import it.unibo.alchemist.boundary.composeui.view.state.edits.EffectFileEdits
import it.unibo.alchemist.boundary.composeui.view.theme.Hud
import it.unibo.alchemist.boundary.composeui.view.viewport.clickableKeepingShortcuts
import kotlinx.coroutines.launch

private const val FOLDER_TAB_WIDTH = 0.45f
private const val FOLDER_TAB_HEIGHT = 0.18f
private const val FOLDER_TOP = 0.15f

private val folderSize = 18.dp
private val sectionSpacing = 8.dp

/** Chooses the file the effects are saved to and loaded from, through [files], and saves or loads them. */
@Composable
internal fun EffectFileSection(files: EffectFileEdits) {
    val scope = rememberCoroutineScope()
    var path by remember(files) { mutableStateOf(files.suggestion) }
    Column(modifier = Modifier.width(EffectListWidth), verticalArrangement = Arrangement.spacedBy(sectionSpacing)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(sectionSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DockTextField(
                label = "File",
                value = path,
                error = null,
                onValueChange = { path = it },
                onSubmit = {},
                width = Dp.Unspecified,
                modifier = Modifier.weight(1f),
            )
            FileButton(description = "Choose the effects file", onClick = {
                scope.launch { files.browse(path)?.let { path = it } }
            }) {
                Folder(Hud.colors.accent)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(sectionSpacing)) {
            FileButton("Load the effects from the file", { scope.launch { files.load(path) } }, Modifier.weight(1f)) {
                Label("Load")
            }
            FileButton("Save the effects to the file", { scope.launch { files.save(path) } }, Modifier.weight(1f)) {
                Label("Save")
            }
        }
    }
}

@Composable
private fun FileButton(
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier.width(TransportButtonSize),
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .height(TransportButtonSize)
            .clip(componentShape)
            .border(width = 1.dp, color = Hud.colors.outline, shape = componentShape)
            .semantics { contentDescription = description }
            .clickableKeepingShortcuts(onClickLabel = description, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun Label(text: String) {
    Text(text = text, style = MaterialTheme.typography.labelLarge, color = Hud.colors.accent)
}

/** A folder icon. */
@Composable
private fun Folder(color: Color) {
    Canvas(modifier = Modifier.size(folderSize)) {
        val stroke = Stroke(width = 1.5.dp.toPx())
        val top = size.height * FOLDER_TOP
        val tab = Size(size.width * FOLDER_TAB_WIDTH, size.height * FOLDER_TAB_HEIGHT)
        val corner = CornerRadius(2.dp.toPx())
        drawRoundRect(color, topLeft = Offset(0f, top), size = tab, cornerRadius = corner, style = stroke)
        drawRoundRect(
            color,
            topLeft = Offset(0f, top + tab.height),
            size = Size(size.width, size.height - top * 2 - tab.height),
            cornerRadius = corner,
            style = stroke,
        )
    }
}
