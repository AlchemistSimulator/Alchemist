/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.effects

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import it.unibo.alchemist.boundary.composeui.canvas.Effect
import it.unibo.alchemist.boundary.composeui.canvas.EffectParameter
import it.unibo.alchemist.boundary.composeui.canvas.coloring.ColorSerializer
import it.unibo.alchemist.boundary.composeui.util.DisplayValues.formatSignificant
import it.unibo.alchemist.boundary.composeui.view.components.componentShape
import it.unibo.alchemist.boundary.composeui.view.controls.DockTextField
import it.unibo.alchemist.boundary.composeui.view.controls.HudSwitch
import it.unibo.alchemist.boundary.composeui.view.controls.stripItemSpacing
import it.unibo.alchemist.boundary.composeui.view.theme.Hud
import it.unibo.alchemist.boundary.composeui.view.viewport.LocalViewportFocus
import it.unibo.alchemist.boundary.composeui.view.viewport.clickableKeepingShortcuts

private const val NOT_A_COLOR = "Write a color as #RRGGBB or #RRGGBBAA"

private val labelWidth = 72.dp
private val valueWidth = 56.dp
private val colorFieldWidth = 112.dp
private val swatchSize = 20.dp

/** An editor for [parameter], passing the effect changed to [onChange]. */
@Composable
internal fun ParameterSetting(parameter: EffectParameter, onChange: (Effect) -> Unit) {
    when (parameter) {
        is EffectParameter.Choice -> ChoiceSetting(parameter, onChange)
        is EffectParameter.Number ->
            NumberSetting(parameter.label, parameter.value, parameter.range, parameter.bounds) {
                onChange(parameter.set(it))
            }
        is EffectParameter.Molecule -> TextSetting(parameter.label, parameter.value) { onChange(parameter.set(it)) }
        is EffectParameter.Paint -> PaintSetting(parameter, onChange)
        is EffectParameter.Text -> TextSetting(parameter.label, parameter.value) { onChange(parameter.set(it)) }
        is EffectParameter.Toggle -> SettingRow(parameter.label) {
            HudSwitch(
                description = parameter.label,
                checked = parameter.value,
                onToggle = { onChange(parameter.set(!parameter.value)) },
            )
        }
    }
}

/**
 * A slider named [label], from [value] within [range], applied as it moves, and a box to type the value,
 * applied with Enter. A value typed beyond [range] widens the slider, if within [bounds].
 */
@Composable
internal fun NumberSetting(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    bounds: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
) {
    val viewportFocus = LocalViewportFocus.current
    var limits by remember(range) { mutableStateOf(range.including(value)) }
    // Within the limits while dragging, so the slider is not made again under the pointer.
    val track = limits.including(value)
    val slider = remember(track) { SliderState(value, trackRange = track) }
    // The value lives in the effect: the slider follows it.
    SideEffect { slider.value = value }
    var typed by remember(value) { mutableStateOf(value.toDouble().formatSignificant()) }
    val parsed = typed.trim().toFloatOrNull()?.takeIf { it in bounds }
    SettingRow(label) {
        Slider(
            state = slider,
            onValueChange = onChange,
            onValueChangeFinished = { viewportFocus.requestFocus() },
            modifier = Modifier
                .weight(1f)
                .semantics { contentDescription = label },
            colors = SliderDefaults.colors(
                thumbColor = Hud.colors.accent,
                activeTrackColor = Hud.colors.accent,
                inactiveTrackColor = Hud.colors.outline,
            ),
        )
        DockTextField(
            label = null,
            value = typed,
            error = bounds.hint().takeIf { parsed == null },
            onValueChange = { typed = it },
            onSubmit = {
                parsed?.let {
                    limits = limits.including(it)
                    onChange(it)
                }
            },
            width = valueWidth,
        )
    }
}

/** A text named [label], from [value], passed to [onChange] as it is typed. */
@Composable
private fun TextSetting(label: String, value: String, onChange: (String) -> Unit) {
    SettingRow(label) {
        LiveTextField(value = value, onType = onChange, width = Dp.Unspecified, modifier = Modifier.weight(1f))
    }
}

/**
 * A box showing [value], and passing each text typed to [onType], with the [error] of the text, if any.
 * While focused, it shows what is typed: the value comes back changed only later, and would undo the last keys.
 */
@Composable
private fun LiveTextField(
    value: String,
    onType: (String) -> Unit,
    width: Dp,
    modifier: Modifier = Modifier,
    error: (String) -> String? = { null },
) {
    var focused by remember { mutableStateOf(false) }
    var typed by remember { mutableStateOf(value) }
    val shown = if (focused) typed else value
    DockTextField(
        label = null,
        value = shown,
        error = error(shown),
        onValueChange = {
            typed = it
            onType(it)
        },
        onSubmit = {},
        width = width,
        modifier = modifier.onFocusChanged { focus ->
            if (focus.isFocused && !focused) {
                typed = value
            }
            focused = focus.isFocused
        },
    )
}

/** The selected option, which a click moves to the next one. */
@Composable
private fun ChoiceSetting(parameter: EffectParameter.Choice, onChange: (Effect) -> Unit) {
    val next = (parameter.selected + 1) % parameter.options.size
    SettingRow(parameter.label) {
        Text(
            text = "${parameter.options[parameter.selected]} ▸",
            modifier = Modifier.clickableKeepingShortcuts(
                onClickLabel = "Choose ${parameter.options[next]}",
                onClick = { onChange(parameter.set(next)) },
            ),
            style = MaterialTheme.typography.labelSmall,
            color = Hud.colors.accent,
        )
    }
}

/** A swatch of the color, which opens a [ColorChooser] with a click, and its code, applied with Enter. */
@Composable
private fun PaintSetting(parameter: EffectParameter.Paint, onChange: (Effect) -> Unit) {
    var choosing by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(stripItemSpacing)) {
        SettingRow(parameter.label) {
            Swatch(
                color = parameter.value,
                description = if (choosing) "Close the chooser of ${parameter.label}" else "Choose ${parameter.label}",
                onClick = { choosing = !choosing },
            )
            LiveTextField(
                value = ColorSerializer.format(parameter.value),
                onType = { typed -> ColorSerializer.parse(typed)?.let { onChange(parameter.set(it)) } },
                width = colorFieldWidth,
                error = { typed -> NOT_A_COLOR.takeIf { ColorSerializer.parse(typed) == null } },
            )
        }
        if (choosing) {
            Box(modifier = Modifier.padding(start = labelWidth + stripItemSpacing)) {
                ColorChooser(color = parameter.value, onChange = { onChange(parameter.set(it)) })
            }
        }
    }
}

@Composable
private fun SettingRow(label: String, content: @Composable RowScope.() -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(stripItemSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            modifier = Modifier.width(labelWidth),
            style = MaterialTheme.typography.labelSmall,
            color = Hud.colors.textSecondary,
        )
        content()
    }
}

@Composable
private fun Swatch(color: Color, description: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(swatchSize)
            .background(color, componentShape)
            .border(width = 1.dp, color = Hud.colors.outline, shape = componentShape)
            .semantics { contentDescription = description }
            .clickableKeepingShortcuts(onClickLabel = description, onClick = onClick),
    )
}

private fun ClosedFloatingPointRange<Float>.including(value: Float) = minOf(start, value)..maxOf(endInclusive, value)

/** What to write to stay within these bounds. */
private fun ClosedFloatingPointRange<Float>.hint(): String {
    val above = if (start == Float.MIN_VALUE) "above 0" else "from ${start.toDouble().formatSignificant()}"
    val below = if (endInclusive == Float.MAX_VALUE) "" else " to ${endInclusive.toDouble().formatSignificant()}"
    return "Write a number $above$below"
}
