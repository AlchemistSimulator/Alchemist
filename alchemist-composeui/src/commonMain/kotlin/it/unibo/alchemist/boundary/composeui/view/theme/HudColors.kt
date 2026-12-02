/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * The colors of the panels floating over the canvas.
 * They are provided by [AlchemistTheme], so that they can follow the color of the canvas.
 *
 * @property panel the background of panels.
 * @property panelRaised the background of panels over other panels, such as cards, tooltips and dialogs.
 * @property panelSoft the background of light panels, such as the help.
 * @property outline the thin glowing border of panels.
 * @property divider the lines between parts of a panel.
 * @property accent controls, focus and selection.
 * @property onAccent text and icons over [accent].
 * @property highlight highlights and warnings.
 * @property positive running and success.
 * @property danger errors and destructive actions.
 * @property text the text.
 * @property textSecondary labels and secondary text.
 */
@Immutable
internal data class HudColors(
    val panel: Color = Ink.copy(alpha = 0.86f),
    val panelRaised: Color = InkRaised.copy(alpha = 0.94f),
    val panelSoft: Color = Ink.copy(alpha = 0.72f),
    val outline: Color = Cyan.copy(alpha = 0.32f),
    val divider: Color = Frost.copy(alpha = 0.12f),
    val accent: Color = Cyan,
    val onAccent: Color = Ink,
    val highlight: Color = Amber,
    val positive: Color = Mint,
    val danger: Color = Rose,
    val text: Color = Frost,
    val textSecondary: Color = Haze,
)

/** The [HudColors] in use. */
internal val LocalHudColors = staticCompositionLocalOf { HudColors() }
