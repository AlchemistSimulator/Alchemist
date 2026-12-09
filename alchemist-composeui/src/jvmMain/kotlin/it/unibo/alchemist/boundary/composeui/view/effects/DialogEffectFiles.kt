/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.effects

import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import java.time.Clock
import java.time.LocalDate
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Effects saved to and loaded from any file, browsed in the file dialog of the system.
 * The path suggested is [initial], if any; otherwise, a new file in [folder], named after [scenario],
 * or after the date if there is none, with a number added if the name is taken.
 * Files, and the dialog, which blocks until closed, are handled on [io].
 */
internal class DialogEffectFiles(
    private val scenario: String?,
    private val initial: File? = null,
    private val folder: File = File(System.getProperty("user.home"), ".alchemist"),
    private val clock: Clock = Clock.systemDefaultZone(),
    private val io: CoroutineDispatcher = Dispatchers.IO,
) : EffectFiles {
    override val suggestion: String get() = (initial ?: fresh()).absolutePath

    // Off the UI thread: the dialog would otherwise run a nested event loop inside a Compose frame.
    override suspend fun browse(current: String): String? = withContext(io) {
        val start = File(current).absoluteFile
        val dialog = FileDialog(null as Frame?, "Choose the effects file", FileDialog.LOAD).apply {
            directory = generateSequence(start) { it.parentFile }.firstOrNull(File::isDirectory)?.path
            file = start.takeUnless(File::isDirectory)?.name
            setFilenameFilter { _, name -> name.endsWith(EXTENSION) }
            isVisible = true
        }
        dialog.file?.let { File(dialog.directory, it).absolutePath }
    }

    override suspend fun load(path: String): String = withContext(io) { File(path).readText() }

    override suspend fun save(path: String, text: String) = withContext(io) {
        File(path).absoluteFile.apply { parentFile?.mkdirs() }.writeText(text)
    }

    /** A file in [folder] that does not exist yet. */
    private fun fresh(): File {
        val name = scenario?.replace(UNSAFE, "-")?.takeIf(String::isNotBlank)
            ?: "alchemist-effects-${LocalDate.now(clock)}"
        return generateSequence(0) { it + 1 }
            .map { copy -> File(folder, if (copy == 0) "$name$EXTENSION" else "$name-$copy$EXTENSION") }
            .first { !it.exists() }
    }

    private companion object {
        private const val EXTENSION = ".json"

        /** What file names cannot hold on some systems. */
        private val UNSAFE = Regex("""[/\\:*?"<>|]+""")
    }
}
