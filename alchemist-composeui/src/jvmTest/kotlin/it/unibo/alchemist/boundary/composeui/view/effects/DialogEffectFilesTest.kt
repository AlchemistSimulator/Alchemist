/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.effects

import java.io.File
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest

class DialogEffectFilesTest {
    private val folder = createTempDirectory("alchemist").toFile().apply { deleteOnExit() }
    private val clock = Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC)

    private fun files(scenario: String?, initial: File? = null) = DialogEffectFiles(scenario, initial, folder, clock)

    @Test
    fun `saving suggests a file named after the scenario`() {
        assertEquals(File(folder, "Night run.json").absolutePath, files("Night run").suggestion)
    }

    @Test
    fun `saving suggests a file named after the date, if there is no scenario`() {
        assertEquals(File(folder, "alchemist-effects-2026-12-09.json").absolutePath, files(null).suggestion)
    }

    @Test
    fun `saving never suggests a file that exists`() {
        File(folder, "Night run.json").writeText("{}")
        File(folder, "Night run-1.json").writeText("{}")
        assertEquals(File(folder, "Night run-2.json").absolutePath, files("Night run").suggestion)
    }

    @Test
    fun `saving suggests the file the effects come from, if any`() {
        val origin = File(folder, "mine.json")
        assertEquals(origin.absolutePath, files("Night run", origin).suggestion)
    }

    @Test
    fun `saving makes the folders missing, and loading reads back what was saved`() = runTest {
        val path = File(folder, "new/folder/mine.json").path
        files(null).save(path, "{}")
        assertEquals("{}", files(null).load(path))
    }

    @Test
    fun `characters that cannot be in a file name are replaced`() {
        assertEquals(File(folder, "a-b-c.json").absolutePath, files("a/b:c").suggestion)
    }
}
