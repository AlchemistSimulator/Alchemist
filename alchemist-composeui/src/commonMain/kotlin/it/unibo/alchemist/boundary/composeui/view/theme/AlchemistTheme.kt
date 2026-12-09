/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.theme

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * The look of the Alchemist UI, around [content]: translucent panels in [colors] with glowing borders,
 * like the heads-up display of a game, with numbers in fixed-width digits.
 */
@Composable
internal fun AlchemistTheme(colors: HudColors = HudColors(), content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalHudColors provides colors) {
        MaterialTheme(
            colorScheme = darkColorScheme(
                primary = colors.accent,
                onPrimary = colors.onAccent,
                secondary = colors.highlight,
                onSecondary = colors.onAccent,
                tertiary = colors.positive,
                background = Ink,
                onBackground = colors.text,
                surface = InkRaised,
                onSurface = colors.text,
                surfaceVariant = InkRaised,
                onSurfaceVariant = colors.textSecondary,
                outline = colors.outline,
                outlineVariant = colors.divider,
                error = colors.danger,
            ),
            typography = hudTypography(),
        ) {
            // Text on the panels is light, also where no surface sets its color, such as in popups.
            CompositionLocalProvider(LocalContentColor provides colors.text, content = content)
        }
    }
}

/** Titles in semibold, labels spaced out, and numbers in fixed-width digits. */
private fun hudTypography(): Typography = Typography().run {
    copy(
        headlineSmall = headlineSmall.copy(fontWeight = FontWeight.SemiBold),
        titleLarge = titleLarge.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.4.sp),
        titleMedium = titleMedium.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.3.sp),
        titleSmall = titleSmall.copy(fontWeight = FontWeight.Medium),
        labelLarge = labelLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp),
        labelMedium = labelMedium.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp),
        labelSmall = numeric(labelSmall),
    )
}

/** [style] in a monospaced font, so that changing numbers keep their width. */
private fun numeric(style: TextStyle): TextStyle = style.copy(fontFamily = FontFamily.Monospace, letterSpacing = 0.4.sp)
