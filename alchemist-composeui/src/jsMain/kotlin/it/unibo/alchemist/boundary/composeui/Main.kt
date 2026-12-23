/*
 * Copyright (C) 2010-2025, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import it.unibo.alchemist.boundary.composeui.canvas.coloring.Palette
import it.unibo.alchemist.boundary.composeui.canvas.effectcatalog.EffectCatalog
import it.unibo.alchemist.boundary.composeui.discovery.PreloadedResources
import it.unibo.alchemist.boundary.composeui.view.app
import kotlinx.browser.document
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import org.jetbrains.skiko.wasm.onWasmReady

/**
 * Starts the UI in the browser, on the demo scene, once the files of what it discovers are read.
 */
@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    MainScope().launch {
        PreloadedResources.preload(listOf(Palette.KIND, EffectCatalog.KIND))
        onWasmReady {
            ComposeViewport(checkNotNull(document.body)) {
                app()
            }
        }
    }
}
