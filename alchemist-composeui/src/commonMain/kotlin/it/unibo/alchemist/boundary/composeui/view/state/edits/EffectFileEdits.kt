/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.state.edits

import it.unibo.alchemist.boundary.composeui.canvas.effectcatalog.EffectCatalog
import it.unibo.alchemist.boundary.composeui.view.effects.EffectFiles
import kotlinx.io.IOException

/**
 * Saves the effects of [edits] through [files], and loads them back, with the effects of [catalog].
 * What cannot be written or read is told through [dialogs], and the effects drawn stay as they are.
 */
internal class EffectFileEdits(
    private val files: EffectFiles,
    private val catalog: EffectCatalog,
    private val edits: EffectEdits,
    private val dialogs: DialogEdits,
) {
    /** The path to start from. */
    val suggestion: String get() = files.suggestion

    /** A path the user picks, starting from [current]; `null` if they pick none. */
    suspend fun browse(current: String): String? = files.browse(current)

    /** Draws the effects saved at [path]. */
    suspend fun load(path: String) {
        try {
            edits.replaceAll(catalog.read(files.load(path)))
        } catch (failure: IOException) {
            dialogs.show("Effects not loaded", failure.message.orEmpty())
        } catch (failure: IllegalArgumentException) {
            // Also what kotlinx.serialization throws for text that is not a configuration.
            dialogs.show("Effects not loaded", failure.message.orEmpty())
        }
    }

    /** Saves the effects drawn at [path]. */
    suspend fun save(path: String) {
        try {
            files.save(path, catalog.write(edits.configuration))
        } catch (failure: IOException) {
            dialogs.show("Effects not saved", failure.message.orEmpty())
        } catch (failure: IllegalArgumentException) {
            // What kotlinx.serialization throws for effects that cannot be saved, such as those given from Kotlin.
            dialogs.show("Effects not saved", failure.message.orEmpty())
        }
    }
}
