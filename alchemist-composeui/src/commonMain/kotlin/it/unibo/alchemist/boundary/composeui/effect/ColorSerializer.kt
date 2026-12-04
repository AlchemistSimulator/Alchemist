/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.effect

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

/**
 * Writes a color as `#RRGGBBAA`, in sRGB, and reads it back; `#RRGGBB` is read as opaque.
 */
internal object ColorSerializer : KSerializer<Color> {
    private const val ALPHA_SHIFT = 24
    private const val HEX = 16
    private const val OPAQUE = 0xFF
    private const val RGB_DIGITS = 6
    private const val RGBA_DIGITS = 8
    private const val RGB_MASK = 0xFFFFFF

    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("it.unibo.alchemist.boundary.composeui.effect.Color", PrimitiveKind.STRING)

    override fun deserialize(decoder: Decoder): Color {
        val text = decoder.decodeString()
        return parse(text) ?: throw SerializationException("A color is written as #RRGGBB or #RRGGBBAA, not $text")
    }

    override fun serialize(encoder: Encoder, value: Color) {
        encoder.encodeString(format(value))
    }

    /** The color [value] as `#RRGGBBAA`. */
    fun format(value: Color): String {
        val argb = value.toArgb()
        val rgb = (argb and RGB_MASK).toString(HEX).padStart(RGB_DIGITS, '0')
        val alpha = (argb ushr ALPHA_SHIFT).toString(HEX).padStart(RGBA_DIGITS - RGB_DIGITS, '0')
        return "#$rgb$alpha".uppercase()
    }

    /** The color written in [text] as `#RRGGBB` or `#RRGGBBAA`; `null` if written otherwise. */
    fun parse(text: String): Color? {
        val digits = text.removePrefix("#")
        val valid = text.startsWith("#") &&
            digits.length in setOf(RGB_DIGITS, RGBA_DIGITS) &&
            digits.all { it.isDigit() || it.lowercaseChar() in 'a'..'f' }
        return digits.takeIf { valid }?.let {
            val rgb = it.take(RGB_DIGITS).toInt(HEX)
            val alpha = it.drop(RGB_DIGITS).ifEmpty { null }?.toInt(HEX) ?: OPAQUE
            Color(alpha shl ALPHA_SHIFT or rgb)
        }
    }
}
