/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.effect

import java.io.File
import org.kaikikm.threadresloader.ResourceLoader

/** Reads the effects saved by the UI. */
internal object SavedEffects {
    /**
     * The effects saved at [source], a file path or else a classpath resource, with the effects of [catalog].
     * It fails if there is no such file or resource, or if it does not hold effects of [catalog].
     */
    fun read(source: String, catalog: EffectCatalog): EffectConfiguration {
        val url = fileAt(source)?.toURI()?.toURL() ?: ResourceLoader.getResource(source)
        requireNotNull(url) { "No file ${File(source).absolutePath} or classpath resource $source holds the effects" }
        return catalog.read(url.readText())
    }

    /** The file at [source], if it is a file rather than a classpath resource. */
    fun fileAt(source: String): File? = File(source).takeIf(File::isFile)
}
