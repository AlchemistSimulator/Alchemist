/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.canvas.coloring

import androidx.compose.ui.graphics.Color
import it.unibo.alchemist.boundary.composeui.canvas.effectcatalog.EffectCatalog
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlinx.serialization.SerializationException

class ColorSerializerTest {
    private val json = EffectCatalog.BUILT_IN.json

    @Test
    fun `colors are written as hex, alpha last`() {
        assertEquals("\"#495057FF\"", json.encodeToString(ColorSerializer, Color(0xFF495057)))
        val dim = Color(red = 1, green = 2, blue = 3, alpha = 4)
        assertEquals("\"#01020304\"", json.encodeToString(ColorSerializer, dim))
    }

    @Test
    fun `colors without alpha are read as opaque`() {
        assertEquals(Color(0xFF495057), json.decodeFromString(ColorSerializer, "\"#495057\""))
        assertEquals(Color(0x80ABCDEF), json.decodeFromString(ColorSerializer, "\"#abcdef80\""))
    }

    @Test
    fun `colors are written and parsed as the editor shows them`() {
        assertEquals("#495057FF", ColorSerializer.format(Color(0xFF495057)))
        assertEquals(Color(0xFF495057), ColorSerializer.parse("#495057"))
        assertEquals(null, ColorSerializer.parse("#49505"))
    }

    @Test
    fun `anything else is refused`() {
        listOf("495057", "#49505", "#4950577", "#GG5057").forEach { text ->
            assertFailsWith<SerializationException> { json.decodeFromString(ColorSerializer, "\"$text\"") }
        }
    }
}
