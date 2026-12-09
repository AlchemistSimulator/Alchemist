/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.effect

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import it.unibo.alchemist.boundary.modelview.NodeRequest
import kotlinx.serialization.Serializable

/**
 * What the viewport draws: groups of effects, in drawing order, each over the previous ones.
 * [GroupStacking] and [EffectStacking] add, move, remove, rename, shift and toggle the groups and the effects.
 *
 * @property groups the groups, in drawing order.
 */
@Immutable
@Serializable
internal data class EffectConfiguration(val groups: List<EffectGroup>) {
    /** What each node drawn must carry for the effects shown. */
    val nodeRequest: NodeRequest
        get() = groups.flatMap(EffectGroup::shown).map(Effect::nodeRequest).fold(NodeRequest(), NodeRequest::plus)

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
         * One group, [DEFAULT_LOOK]: a light background with a grid, the links, every node as a dot,
         * and a scale bar over them.
         */
        val DEFAULT = EffectConfiguration(
            listOf(
                SimpleEffectGroup(
                    name = DEFAULT_LOOK,
                    effects = listOf(Backdrop(), Grid(), PlainLinks(), PlainNodes(), ScaleBar()),
                ),
            ),
        )
    }
}
