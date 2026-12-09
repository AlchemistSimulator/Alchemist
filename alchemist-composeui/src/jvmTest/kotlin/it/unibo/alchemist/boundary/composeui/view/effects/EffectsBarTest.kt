/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.effects

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import it.unibo.alchemist.boundary.composeui.effect.Backdrop
import it.unibo.alchemist.boundary.composeui.effect.Effect
import it.unibo.alchemist.boundary.composeui.effect.EffectCatalog
import it.unibo.alchemist.boundary.composeui.effect.EffectConfiguration
import it.unibo.alchemist.boundary.composeui.effect.EffectConfiguration.Companion.DEFAULT_LOOK
import it.unibo.alchemist.boundary.composeui.effect.EffectGroup
import it.unibo.alchemist.boundary.composeui.effect.Grid
import it.unibo.alchemist.boundary.composeui.effect.GroupStacking
import it.unibo.alchemist.boundary.composeui.effect.PlainLinks
import it.unibo.alchemist.boundary.composeui.effect.PlainNodes
import it.unibo.alchemist.boundary.composeui.effect.ScaleBar
import it.unibo.alchemist.boundary.composeui.effect.SimpleEffectGroup
import it.unibo.alchemist.boundary.composeui.model.AlchemistUiState
import it.unibo.alchemist.boundary.composeui.view.state.ComposeUiStateStore
import it.unibo.alchemist.boundary.composeui.view.state.edits.EffectEdits
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class EffectsBarTest {
    @Test
    fun `the thin bar shows the groups, and a group shows its effects`() = runComposeUiTest {
        showBar()
        onNodeWithText("$DEFAULT_LOOK ›").assertDoesNotExist()
        onNodeWithContentDescription("Show the effect groups").performClick()
        onNodeWithText("$DEFAULT_LOOK ›").performClick()
        onNodeWithText("Spacing").assertExists()
        onNodeWithText("$DEFAULT_LOOK ‹").performClick()
        onNodeWithText("Spacing").assertDoesNotExist()
    }

    @Test
    fun `an effect dragged onto a group goes on top of it`() = runComposeUiTest {
        val mine = SimpleEffectGroup("Mine", listOf(PlainNodes()))
        val store = showBar(GroupStacking.added(EffectConfiguration.DEFAULT, mine, 1))
        openDefaultLook()
        drag("Drag Grid to move it, with Ctrl or Alt to copy it", onto = "Mine ›")
        val groups = store.state.effects.groups
        assertEquals(listOf(Backdrop(), PlainLinks(), PlainNodes(), ScaleBar()), groups[0].effects)
        assertEquals(listOf(PlainNodes(), Grid()), groups[1].effects)
    }

    @Test
    fun `groups and effects are added on top`() = runComposeUiTest {
        val store = showBar()
        onNodeWithContentDescription("Show the effect groups").performClick()
        onNodeWithContentDescription("Add an effect group").performClick()
        onNodeWithText("Group 2 ‹").assertExists()
        onNodeWithContentDescription("Add an effect").performClick()
        onNodeWithText("+ Plain nodes").performClick()
        waitForIdle()
        assertEquals(listOf(DEFAULT_LOOK, "Group 2"), store.state.effects.groups.map { it.name })
        assertEquals(listOf<Effect>(PlainNodes()), store.state.effects.groups[1].effects)
    }

    @Test
    fun `effects are drawn later with the up arrow, and removed with the cross`() = runComposeUiTest {
        val store = showBar()
        openDefaultLook()
        onNodeWithContentDescription("Draw Grid later").performScrollTo().performClick()
        onNodeWithContentDescription("Remove Background").performScrollTo().performClick()
        waitForIdle()
        assertEquals(listOf(PlainLinks(), Grid(), PlainNodes(), ScaleBar()), store.state.effects.groups[0].effects)
        onNodeWithContentDescription("Remove $DEFAULT_LOOK").performClick()
        waitForIdle()
        assertEquals(emptyList<EffectGroup>(), store.state.effects.groups)
    }

    @Test
    fun `a color is chosen in the field by its hue and saturation`() = runComposeUiTest {
        var chosen = Color.Blue
        setContent { ColorChooser(color = Color.Blue, onChange = { chosen = it }) }
        onNodeWithContentDescription("Hue and saturation").performMouseInput {
            moveTo(Offset.Zero)
            press()
            release()
        }
        waitForIdle()
        assertEquals(Color.Red, chosen)
    }

    private companion object {
        const val DRAG_STEP = 20f

        /** Shows the bar over [effects], changed through a store, which it returns. */
        fun ComposeUiTest.showBar(effects: EffectConfiguration = EffectConfiguration.DEFAULT): ComposeUiStateStore {
            val store = ComposeUiStateStore(AlchemistUiState(effects = effects))
            val actions = EffectEditorActions.of(EffectEdits(store))
            setContent {
                val state by store.stateFlow.collectAsState()
                var open by remember { mutableStateOf(false) }
                EffectsBar(
                    effects = state.effects,
                    actions = actions,
                    catalog = EffectCatalog.BUILT_IN,
                    open = open,
                    onOpenChange = { open = it },
                )
            }
            return store
        }

        fun ComposeUiTest.openDefaultLook() {
            onNodeWithContentDescription("Show the effect groups").performClick()
            onNodeWithText("$DEFAULT_LOOK ›").performClick()
        }

        /** Drags the handle described as [handle] onto the text [onto]. */
        fun ComposeUiTest.drag(handle: String, onto: String) {
            val source = onNodeWithContentDescription(handle).performScrollTo()
            val target = onNodeWithText(onto).fetchSemanticsNode().boundsInRoot.center -
                source.fetchSemanticsNode().boundsInRoot.topLeft
            source.performMouseInput {
                // A press happens wherever the mouse is, so move it onto the handle first.
                moveTo(center)
                press()
                moveBy(Offset(DRAG_STEP, 0f))
                moveBy(Offset(DRAG_STEP, 0f))
                moveTo(target)
                release()
            }
            waitForIdle()
        }
    }
}
