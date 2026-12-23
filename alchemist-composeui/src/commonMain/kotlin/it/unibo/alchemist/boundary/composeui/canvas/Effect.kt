/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.canvas

import it.unibo.alchemist.boundary.composeui.discovery.Discoverable
import it.unibo.alchemist.boundary.modelview.NodeRequest

/**
 * Something drawn in the viewport from the snapshots of the simulation:
 * a [NodeEffect] draws each node, a [SceneEffect] the whole scene.
 * On the JVM, the UI offers every public, `@Serializable` effect on the classpath
 * that can be made without arguments, as when every parameter has a default.
 */
interface Effect : Stackable<Effect>, Discoverable {
    /** What each node drawn must carry for this effect: by default, its position only. */
    val nodeRequest: NodeRequest
        get() = NodeRequest()

    /** What the user can change, in the order shown: by default, nothing. */
    val parameters: List<EffectParameter>
        get() = emptyList()
}
