/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.controls

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Whether a text box has the focus: while one has, keys are typed in it rather than taken as shortcuts.
 */
internal class TextFocus {
    private var focused = 0

    /** Whether a text box has the focus. */
    val typing: Boolean get() = focused > 0

    /** A text box got the focus. */
    fun gained() {
        focused++
    }

    /** A text box lost the focus, or left the UI with it. */
    fun lost() {
        focused = (focused - 1).coerceAtLeast(0)
    }
}

/** The text focus of the UI. */
internal val LocalTextFocus = staticCompositionLocalOf { TextFocus() }
