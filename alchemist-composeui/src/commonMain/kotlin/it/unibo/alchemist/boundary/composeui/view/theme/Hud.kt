/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable

/** The look of the panels, as provided by [AlchemistTheme]. */
internal object Hud {
    /** The colors of the panels. */
    val colors: HudColors
        @Composable
        @ReadOnlyComposable
        get() = LocalHudColors.current
}
