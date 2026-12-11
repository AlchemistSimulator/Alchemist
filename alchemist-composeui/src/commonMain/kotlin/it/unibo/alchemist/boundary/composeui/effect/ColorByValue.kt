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
import androidx.compose.ui.graphics.drawscope.DrawScope
import it.unibo.alchemist.boundary.modelview.NodeSnapshot
import kotlinx.serialization.Serializable

/**
 * A color: a [fixed] one, or, [byValue], the color of a value along the [palette], [reversed] if asked.
 *
 * @property fixed the color, when not by value.
 * @property byValue whether the color follows a value.
 * @property palette how the colors of the values are made: the label of a [ColorMode], going from [start] to [end],
 * or the name of one of the [ColorMaps]. A map not loaded yet, or not known, blends [start] and [end].
 * @property start the color of the lowest values, if the palette uses it.
 * @property end the color of the highest values, if the palette uses it.
 * @property reversed whether the lowest values take the color of the highest, and the other way around.
 * @property value the value the color follows, and its key.
 */
@Serializable
data class ColorByValue(
    @Serializable(with = ColorSerializer::class)
    val fixed: Color,
    override val byValue: Boolean = false,
    val palette: String = DEFAULT_PALETTE,
    @Serializable(with = ColorSerializer::class)
    val start: Color = fixed.copy(alpha = fixed.alpha / 4),
    @Serializable(with = ColorSerializer::class)
    val end: Color = fixed,
    val reversed: Boolean = false,
    override val value: NodeValue = NodeValue(),
) : FollowsValue {
    /** The color of a value at [fraction] of the way from the lowest (0) to the highest (1). */
    fun at(fraction: Float): Color {
        val along = if (reversed) 1 - fraction else fraction
        return when {
            !byValue -> fixed
            else -> ColorMaps.named(palette)?.at(along) ?: modeOf(palette).between(start, end, along)
        }
    }

    /** The color of [node]; `null` if by value, but [node] has no value. */
    fun of(node: NodeSnapshot): Color? = fractionOf(node)?.let(::at)

    /** This color, with the range of its value fit to the values of [nodes]. */
    fun fittedTo(nodes: List<NodeSnapshot>): ColorByValue = copy(value = fittedValue(nodes))

    /**
     * The settings, named after [label], changed through [set]; the palettes are the modes, then the maps.
     * The switch between one color and a range is named [rangeLabel]; the range follows the value, and offers its
     * settings, if [ofValue], else the caller says what it follows, through [follows], offered after the switch.
     */
    fun parameters(
        label: String,
        rangeLabel: String = "$label by value",
        ofValue: Boolean = true,
        follows: List<EffectParameter> = emptyList(),
        set: (ColorByValue) -> Effect,
    ): List<EffectParameter> = buildList {
        add(EffectParameter.Toggle(rangeLabel, byValue) { set(copy(byValue = it)) })
        if (byValue) {
            addAll(follows)
            val palettes = (ColorMode.entries.map { it.label } + ColorMaps.all.map { it.name } + palette).distinct()
            add(
                EffectParameter.Choice("$label map", palettes.indexOf(palette), palettes) {
                    set(copy(palette = palettes[it]))
                },
            )
            if (ColorMaps.named(palette) == null) {
                add(EffectParameter.Paint("$label start", start) { set(copy(start = it)) })
                add(EffectParameter.Paint("$label end", end) { set(copy(end = it)) })
            }
            add(EffectParameter.Toggle("Reverse ${label.lowercase()}", reversed) { set(copy(reversed = it)) })
            if (ofValue) {
                addAll(value.parameters(label) { set(copy(value = it)) })
            }
        } else {
            add(EffectParameter.Paint(label, fixed) { set(copy(fixed = it)) })
        }
    }

    /** The key of the value, named after [label], with [opacity]; `null` if not by value, or hidden. */
    fun DrawScope.keyDrawing(scene: ScreenScene, opacity: Float, label: String): CornerDrawing? =
        takeIf { byValue }?.run { with(value.key) { drawing(scene, opacity, label, value, ::at) { 1f } } }

    // Not private: kotlinx.serialization keeps the serializer of the class in its companion object.

    /** The defaults. */
    companion object {
        /** The palette by default. */
        const val DEFAULT_PALETTE = "Viridis"

        /** The mode labeled [palette], blending if none is. */
        private fun modeOf(palette: String): ColorMode =
            ColorMode.entries.firstOrNull { it.label == palette } ?: ColorMode.BLEND
    }
}
