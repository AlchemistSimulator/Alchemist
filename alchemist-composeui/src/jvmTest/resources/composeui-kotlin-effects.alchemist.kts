/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */


/*
 * The effects of the Compose UI, written in Kotlin: a dark background, with links and nodes in cyan.
 */
import androidx.compose.ui.graphics.Color
import it.unibo.alchemist.boundary.composeui.ComposeMonitor
import it.unibo.alchemist.boundary.composeui.canvas.dsl.effectGroups
import it.unibo.alchemist.boundary.composeui.canvas.effects.Backdrop
import it.unibo.alchemist.boundary.composeui.canvas.effects.Nodes
import it.unibo.alchemist.boundary.composeui.canvas.effects.PlainLinks
import it.unibo.alchemist.boundary.composeui.canvas.values.ColorByValue

simulation2D(ProtelisIncarnation()) {
    monitor(
        ComposeMonitor(
            effects = effectGroups {
                group("Night") {
                    +Backdrop(top = Color.Black, bottom = Color(0xFF101820))
                    +PlainLinks(color = Color(0x6622D3EE))
                    +Nodes(color = ColorByValue(Color(0xFF22D3EE)))
                }
            },
        ),
    )
    environment {
        networkModel(connectWithinDistance(0.8))
        deployments {
            deploy(grid(-5.0, -5.0, 5.0, 5.0, 0.5, 0.5, 0.2, 0.2))
        }
    }
}
