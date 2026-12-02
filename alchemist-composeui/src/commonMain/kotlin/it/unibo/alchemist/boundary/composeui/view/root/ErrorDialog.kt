/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.root

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import it.unibo.alchemist.boundary.composeui.model.ControlDialogState
import it.unibo.alchemist.boundary.composeui.view.theme.Hud

/** Shows [dialog], until the user confirms it or dismisses it, calling [onDismiss]. */
@Composable
internal fun ErrorDialog(dialog: ControlDialogState, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(dialog.title) },
        text = { Text(dialog.message) },
        confirmButton = { TextButton(onClick = onDismiss) { Text("OK") } },
        containerColor = Hud.colors.panelRaised,
        titleContentColor = Hud.colors.text,
        textContentColor = Hud.colors.textSecondary,
    )
}
