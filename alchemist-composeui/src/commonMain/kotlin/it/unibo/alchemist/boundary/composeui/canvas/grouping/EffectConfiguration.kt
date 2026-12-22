/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.canvas.grouping

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import it.unibo.alchemist.boundary.composeui.canvas.Effect
import it.unibo.alchemist.boundary.composeui.canvas.SceneEffect
import it.unibo.alchemist.boundary.composeui.canvas.effects.Backdrop
import it.unibo.alchemist.boundary.composeui.canvas.effects.Grid
import it.unibo.alchemist.boundary.composeui.canvas.effects.Nodes
import it.unibo.alchemist.boundary.composeui.canvas.effects.PlainLinks
import it.unibo.alchemist.boundary.composeui.canvas.effects.ScaleBar
import it.unibo.alchemist.boundary.modelview.NodeRequest

/**
 * What the viewport draws: groups of effects, in drawing order, each over the previous ones.
 * [GroupStacking] and [EffectStacking] add, move, remove, rename, shift and toggle the groups and the effects.
 *
 * @property groups the groups, in drawing order.
 */
@Immutable
internal data class EffectConfiguration(val groups: List<EffectGroup>) {
    /** What each node drawn must carry for the effects shown. */
    val nodeRequest: NodeRequest
        get() = groups.flatMap(EffectGroup::shown).map(Effect::nodeRequest).fold(NodeRequest(), NodeRequest::plus)

    /** How far back in the time of the simulation the effects shown look; 0 if none does. */
    val lookBack: Double
        get() = groups.flatMap(EffectGroup::shown).filterIsInstance<SceneEffect>().maxOfOrNull { it.lookBack } ?: 0.0

    /**
     * How far apart in time the moments recorded for the effects shown can be, as the closest any of them asks;
     * 0 if any can be as close as they come.
     */
    val sampleSpacing: Double
        get() = groups.flatMap(EffectGroup::shown)
            .filterIsInstance<SceneEffect>()
            .filter { it.lookBack > 0.0 }
            .minOfOrNull { if (it.samples > 0) it.lookBack / it.samples else 0.0 }
            ?: 0.0

    /**
     * The color of the canvas, with the backdrops of the scene effects shown, each as opaque as its group,
     * over [base].
     */
    fun canvasOver(base: Color): Color = groups.fold(base) { canvas, group ->
        group.shown.filterIsInstance<SceneEffect>().mapNotNull { it.backdrop }.fold(canvas) { below, backdrop ->
            backdrop.copy(alpha = backdrop.alpha * group.opacity).compositeOver(below)
        }
    }

    /** This configuration, with the group at [index] changed by [change]. */
    fun withGroup(index: Int, change: (EffectGroup) -> EffectGroup): EffectConfiguration =
        copy(groups = groups.mapIndexed { current, group -> if (current == index) change(group) else group })

    companion object {
        /** The name of the group of [DEFAULT]. */
        const val DEFAULT_LOOK = "Default look"

        /**
         * One group, [DEFAULT_LOOK]: a light background with a grid, the links, every node as a disc,
         * and a scale bar over them.
         */
        val DEFAULT = EffectConfiguration(
            listOf(
                SimpleEffectGroup(
                    name = DEFAULT_LOOK,
                    effects = listOf(Backdrop(), Grid(), PlainLinks(), Nodes(), ScaleBar()),
                ),
            ),
        )
    }
}
