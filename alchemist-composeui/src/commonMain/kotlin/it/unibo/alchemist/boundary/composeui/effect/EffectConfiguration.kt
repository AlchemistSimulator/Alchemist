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
import it.unibo.alchemist.boundary.modelview.SnapshotRequest
import kotlinx.serialization.Serializable

/**
 * What the viewport draws: groups of effects, in drawing order, each over the previous ones.
 *
 * @property groups the groups, in drawing order.
 */
@Immutable
@Serializable
internal data class EffectConfiguration(val groups: List<EffectGroup>) {
    /** What the snapshots must carry for the effects drawn. */
    val request: SnapshotRequest
        get() = groups.flatMap(EffectGroup::shown).map(Effect::request).fold(SnapshotRequest(), SnapshotRequest::plus)

    /** This configuration, with the group at [index] shown if hidden, and hidden if shown. */
    fun withGroupToggled(index: Int): EffectConfiguration = copy(
        groups = groups.mapIndexed { current, group ->
            if (current == index) group.withEnabled(!group.enabled) else group
        },
    )

    companion object {
        /** Every node as a plain dot, and the links as plain lines, hidden. */
        val DEFAULT = EffectConfiguration(
            listOf(
                SimpleEffectGroup(name = "Links", effects = listOf(PlainLinks()), enabled = false),
                SimpleEffectGroup(name = "Nodes", effects = listOf(PlainNodes())),
            ),
        )
    }
}
