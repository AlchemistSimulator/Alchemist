/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

@file:Suppress(
    "MagicNumber",
    "TopLevelPropertyNaming",
    "ktlint:standard:property-naming",
    "ktlint:standard:function-naming",
)

package it.unibo.alchemist.boundary.composeui.view.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** The canvas, under the effects, while they draw no background. */
internal val Background = Color(0xFFF8F9FA)

// The palette of the panels floating over the canvas, as in the heads-up display of a game.

/** The accent: controls, focus, selection. */
internal val Cyan = Color(0xFF22D3EE)

/** The secondary accent: highlights and warnings. */
internal val Amber = Color(0xFFFBBF24)

/** Errors and destructive actions. */
internal val Rose = Color(0xFFF43F5E)

/** Running and success. */
internal val Mint = Color(0xFF34D399)

/** The base of the panels. */
internal val Ink = Color(0xFF0B1220)

/** Panels raised over other panels. */
internal val InkRaised = Color(0xFF142034)

/** The base of the panels over a dark canvas: a lighter glass, that stands out from it. */
internal val Slate = Color(0xFF334155)

/** Panels raised over other panels, over a dark canvas. */
internal val SlateRaised = Color(0xFF475569)

/** Secondary text on the panels over a dark canvas. */
internal val Mist = Color(0xFFCBD5E1)

/** Text on the panels. */
internal val Frost = Color(0xFFE6EDF7)

/** Secondary text on the panels. */
internal val Haze = Color(0xFF9FB0C8)

/** The accent on a light canvas, a deeper [Cyan] that stands out on it: selection, dragging. */
internal val CanvasAccent = Color(0xFF0891B2)

/** The space between floating panels and the window edges. */
internal val OverlayMargin = 16.dp
internal const val ZOOM_STEP = 1.12f
internal const val NODE_HIT_RADIUS = 22f
internal const val SELECTED_NODE_RADIUS = 18f
internal const val SELECTED_NODE_INNER_RADIUS = 12f
internal const val NODE_RADIUS = 7f
internal const val LINK_STROKE_WIDTH = 1.5f
