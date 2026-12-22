/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.canvas.effectcatalog

import it.unibo.alchemist.boundary.composeui.canvas.dsl.EffectGroups
import it.unibo.alchemist.boundary.composeui.canvas.grouping.EffectConfiguration
import it.unibo.alchemist.boundary.composeui.util.JsonValues
import java.io.File
import org.kaikikm.threadresloader.ResourceLoader

/** Reads effects given to the UI, with the effects of a catalog. */
internal object SavedEffects {
    /**
     * The effects in [source]: the path of a file or else of a classpath resource, as saved by the UI;
     * the same content as maps and lists, as written in a simulation file; or [EffectGroups], from Kotlin.
     * It fails if there is no such file or resource, or if it does not hold effects of [catalog].
     */
    fun read(source: Any, catalog: EffectCatalog): EffectConfiguration = when (source) {
        is EffectGroups -> source.configuration
        is String -> {
            val url = fileAt(source)?.toURI()?.toURL() ?: ResourceLoader.getResource(source)
            requireNotNull(url) { "No file ${File(source).absolutePath} or classpath resource $source holds effects" }
            catalog.read(url.readText())
        }
        else -> catalog.read(JsonValues.of(source))
    }

    /** The file at [source], if it is the path of a file. */
    fun fileAt(source: Any): File? = (source as? String)?.let(::File)?.takeIf(File::isFile)
}
