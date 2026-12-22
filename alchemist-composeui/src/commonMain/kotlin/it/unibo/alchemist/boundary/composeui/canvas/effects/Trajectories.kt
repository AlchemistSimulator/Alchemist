/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.canvas.effects

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import it.unibo.alchemist.boundary.composeui.canvas.CornerDrawing
import it.unibo.alchemist.boundary.composeui.canvas.Effect
import it.unibo.alchemist.boundary.composeui.canvas.EffectParameter
import it.unibo.alchemist.boundary.composeui.canvas.SceneEffect
import it.unibo.alchemist.boundary.composeui.canvas.ScreenScene
import it.unibo.alchemist.boundary.composeui.canvas.TrailPoint
import it.unibo.alchemist.boundary.composeui.canvas.values.ColorByValue
import it.unibo.alchemist.boundary.composeui.canvas.values.FollowsValue
import it.unibo.alchemist.boundary.composeui.canvas.values.NumberByValue
import it.unibo.alchemist.boundary.composeui.view.theme.CanvasAccent
import it.unibo.alchemist.boundary.modelview.NodeRequest
import kotlin.math.roundToInt
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Where each node shown has been in the last [duration] of simulation time, as a line through its past positions,
 * with a [color] and a [width]. The color is one, or a range along the age of each stretch or along a value read
 * from the node, as [colorFollows] says; the width and the duration are fixed or follow a value, each its own.
 * Along the line, the color and the width follow the value the node had at each moment; the duration follows the
 * value it has now. The nodes without a value that any of them follows are not drawn; each value has a key.
 * Only the moments the UI saw are drawn: those of nodes out of view, or between two frames, are missed.
 *
 * @property duration how far back the lines go, in simulation time.
 * @property width how thick the lines are, in dp, with no zoom.
 * @property color the color of the lines, or their range of colors.
 * @property colorFollows what the range of colors follows, if the color is a range.
 * @property fade whether the lines fade as they go back in time.
 * @property samples how many moments of each node, at most, the lines go through, evenly spread over the duration:
 * the more, the smoother the lines, and the slower to draw.
 */
@Immutable
@Serializable
@SerialName("Trajectories")
data class Trajectories(
    override val name: String = "Trajectories",
    override val enabled: Boolean = true,
    val duration: NumberByValue = NumberByValue(DEFAULT_DURATION, lowest = 1f, highest = DEFAULT_DURATION),
    val width: NumberByValue = NumberByValue(DEFAULT_WIDTH, lowest = DEFAULT_WIDTH / 2, highest = DEFAULT_WIDTH * 3),
    val color: ColorByValue = ColorByValue(CanvasAccent.copy(alpha = DEFAULT_ALPHA), byValue = true),
    val colorFollows: TrailColoring = TrailColoring.AGE,
    val fade: Boolean = true,
    override val samples: Int = DEFAULT_SAMPLES,
) : SceneEffect {
    init {
        require(minOf(duration.fixed, duration.lowest, duration.highest) >= 0f) {
            "The duration of the trajectories cannot be negative"
        }
        require(minOf(width.fixed, width.lowest, width.highest) >= 0f) {
            "The width of the trajectories cannot be negative"
        }
        require(samples >= MIN_SAMPLES) { "The trajectories need at least $MIN_SAMPLES samples, not $samples" }
    }

    /** Whether the colors follow a value read from the nodes. */
    private val colorByValue: Boolean get() = color.byValue && colorFollows == TrailColoring.VALUE

    override val lookBack: Double get() = duration.largest.toDouble()

    override val nodeRequest: NodeRequest
        get() = listOfNotNull(duration, width, color.takeIf { colorByValue })
            .map(FollowsValue::nodeRequest)
            .fold(NodeRequest(), NodeRequest::plus)

    override val parameters: List<EffectParameter>
        get() = buildList {
            addAll(duration.parameters("Duration", DURATIONS, ZERO_OR_MORE) { copy(duration = it) })
            addAll(width.parameters("Width", WIDTHS, ZERO_OR_MORE) { copy(width = it) })
            val follows = EffectParameter.Choice(
                "Color follows",
                colorFollows.ordinal,
                TrailColoring.entries.map { it.label },
            ) { copy(colorFollows = TrailColoring.entries[it]) }
            val colors = color.parameters(
                label = "Color",
                rangeLabel = "Color range",
                ofValue = colorByValue,
                follows = listOf(follows),
            ) { copy(color = it) }
            addAll(colors)
            add(EffectParameter.Toggle("Fade", fade) { copy(fade = it) })
            add(
                EffectParameter.Number("Samples", samples.toFloat(), SAMPLES, SAMPLES) {
                    copy(samples = it.roundToInt().coerceAtLeast(MIN_SAMPLES))
                },
            )
        }

    override fun DrawScope.cornerDrawings(scene: ScreenScene, opacity: Float): List<CornerDrawing> {
        val fitted = fittedTo(scene)
        return listOfNotNull(
            with(fitted.duration) { keyDrawing(scene, opacity, "Duration") },
            with(fitted.width) { keyDrawing(scene, opacity, "Width") },
            fitted.color.takeIf { colorByValue }?.run { keyDrawing(scene, opacity, "Color") },
        )
    }

    override fun DrawScope.draw(scene: ScreenScene, opacity: Float) {
        scene.time?.let { now ->
            val fitted = fittedTo(scene)
            scene.trails.values.forEach { trail -> with(fitted) { drawTrail(trail, scene, now, opacity) } }
        }
    }

    override fun withEnabled(enabled: Boolean): Effect = copy(enabled = enabled)

    override fun withName(name: String): Effect = copy(name = name)

    /** These trajectories, with the ranges of their values fit to the values the nodes in [scene] have now. */
    internal fun fittedTo(scene: ScreenScene): Trajectories {
        val latest = scene.trails.values.map { it.last().node }
        return copy(
            duration = duration.fittedTo(latest),
            width = width.fittedTo(latest),
            color = if (colorByValue) color.fittedTo(latest) else color,
        )
    }

    /**
     * Draws the stretches of [trail] within the duration before [now], for the value the node has now:
     * each fainter the older it is, if fading, and colored by its age or by the value the node had then.
     */
    private fun DrawScope.drawTrail(trail: List<TrailPoint>, scene: ScreenScene, now: Double, opacity: Float) {
        duration.of(trail.last().node)?.let { current ->
            val span = current.toDouble()
            trail.filter { now - it.time <= span }.zipWithNext().forEach { (from, to) ->
                // From 0 for the latest stretch to 1 for one as old as the duration.
                val age = if (span > 0) ((now - to.time) / span).toFloat().coerceIn(0f, 1f) else 0f
                val tint = if (colorByValue) color.of(to.node) else color.at(1 - age)
                val thickness = width.of(to.node)
                if (tint != null && thickness != null && thickness > 0f) {
                    val faded = tint.alpha * opacity * (if (fade) 1 - age else 1f)
                    drawStretch(from, to, scene, tint.copy(alpha = faded), thickness.dp.toPx() * scene.zoom)
                }
            }
        }
    }

    /** Draws the stretch [from] a moment [to] the next one, in [tint], [thickness] pixels thick. */
    private fun DrawScope.drawStretch(
        from: TrailPoint,
        to: TrailPoint,
        scene: ScreenScene,
        tint: Color,
        thickness: Float,
    ) {
        val start = scene.toScreen(from.node.coordinates)
        val end = scene.toScreen(to.node.coordinates)
        if (start != null && end != null) {
            drawLine(color = tint, start = start, end = end, strokeWidth = thickness, cap = StrokeCap.Round)
        }
    }

    // Not private: kotlinx.serialization keeps the serializer of the class in its companion object.

    /** The defaults. */
    companion object {
        /** The default duration, in simulation time. */
        const val DEFAULT_DURATION = 1000f

        /** How many moments of each node the lines go through, at most, by default. */
        const val DEFAULT_SAMPLES = 100

        /** The fewest moments a line can go through. */
        const val MIN_SAMPLES = 2

        /** The default width, in dp. */
        const val DEFAULT_WIDTH = 1.5f

        private const val DEFAULT_ALPHA = 0.6f
        private val DURATIONS = 0f..10_000f
        private val SAMPLES = MIN_SAMPLES.toFloat()..1_000f
        private val WIDTHS = 0f..10f
        private val ZERO_OR_MORE = 0f..Float.MAX_VALUE
    }
}
