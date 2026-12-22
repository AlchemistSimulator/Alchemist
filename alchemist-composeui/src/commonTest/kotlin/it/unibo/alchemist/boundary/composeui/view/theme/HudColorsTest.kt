/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import it.unibo.alchemist.boundary.composeui.canvas.grouping.EffectConfiguration
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HudColorsTest {
    @Test
    fun `over the default canvas the panels are dark glass`() {
        assertEquals(HudColors(), HudColors.over(EffectConfiguration.DEFAULT.canvasOver(Background)))
    }

    @Test
    fun `over a dark canvas the panels are lighter, and what the UI draws on the canvas is brighter`() {
        val light = HudColors.over(Color.White)
        val dark = HudColors.over(Color.Black)
        fun glass(colors: HudColors) = colors.panel.compositeOver(Color.Black).luminance()
        assertTrue(glass(dark) > glass(light))
        assertTrue(dark.canvasAccent.luminance() > light.canvasAccent.luminance())
        assertTrue(dark.onCanvas.luminance() > light.onCanvas.luminance())
    }
}
