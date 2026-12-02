/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import it.unibo.alchemist.boundary.composeui.view.theme.Hud

private const val ACCENT_LUMINANCE_THRESHOLD = 0.35f
private const val DISABLED_ALPHA = 0.28f

private val transportButtonPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)

/** A button filled with [accent], with dark text on bright accents and light text on dark ones. */
@Composable
internal fun TransportButton(label: String, enabled: Boolean, accent: Color, onClick: () -> Unit) {
    val content = if (accent.luminance() > ACCENT_LUMINANCE_THRESHOLD) Hud.colors.onAccent else Hud.colors.text
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = componentShape,
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = accent,
            contentColor = content,
            disabledContainerColor = accent.copy(alpha = DISABLED_ALPHA),
            disabledContentColor = Hud.colors.textSecondary,
        ),
        contentPadding = transportButtonPadding,
    ) {
        Text(text = label)
    }
}
