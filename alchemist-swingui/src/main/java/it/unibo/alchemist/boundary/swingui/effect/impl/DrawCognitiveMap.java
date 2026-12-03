/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.swingui.effect.impl;

import edu.umd.cs.findbugs.annotations.Nullable;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import it.unibo.alchemist.boundary.ui.api.Wormhole2D;
import it.unibo.alchemist.model.Environment;
import it.unibo.alchemist.model.Node;
import it.unibo.alchemist.model.Position2D;
import it.unibo.alchemist.model.cognitive.capabilities.OrientingCapability;
import it.unibo.alchemist.model.environments.Environment2DWithObstacles;
import it.unibo.alchemist.model.geometry.Ellipse;
import it.unibo.alchemist.model.geometry.navigationgraph.NavigationGraph;
import it.unibo.alchemist.model.positions.Euclidean2DPosition;
import org.danilopianini.lang.RangedInteger;
import org.danilopianini.view.ExportForGUI;
import org.jgrapht.graph.DefaultEdge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;

/**
 * Draws an orienting node's cognitive map.
 *
 * @deprecated The entire Swing UI is deprecated and planned to be replaced with a modern UI.
 */
@SuppressFBWarnings("EI_EXPOSE_REP")
@Deprecated
public class DrawCognitiveMap extends AbstractDrawOnce {

    /**
     * Maximum value of a color channel.
     */
    protected static final int MAX_COLOUR_VALUE = 255;
    /**
     * Divider applied to the maximum color value to compute the initial alpha.
     */
    protected static final int INITIAL_ALPHA_DIVIDER = 5;
    /**
     * Logger of this class.
     */
    protected static final Logger L = LoggerFactory.getLogger(DrawShape.class);
    @ExportForGUI(nameToExport = "A")
    private RangedInteger alpha = new RangedInteger(0, MAX_COLOUR_VALUE, MAX_COLOUR_VALUE / INITIAL_ALPHA_DIVIDER);
    @ExportForGUI(nameToExport = "R")
    private RangedInteger red = new RangedInteger(0, MAX_COLOUR_VALUE, MAX_COLOUR_VALUE);
    @ExportForGUI(nameToExport = "G")
    private RangedInteger green = new RangedInteger(0, MAX_COLOUR_VALUE);
    @ExportForGUI(nameToExport = "B")
    private RangedInteger blue = new RangedInteger(0, MAX_COLOUR_VALUE);
    private Color colorCache = Color.RED;
    @Nullable
    private transient volatile NavigationGraph<? extends Euclidean2DPosition, ?, Ellipse, DefaultEdge> cognitiveMap;

    /**
     * Applies the effect, retrieving the cognitive map of the marker node if not available yet.
     *
     * @param graphics        graphics
     * @param node        node
     * @param environment      environment
     * @param wormhole the wormhole used to map environment's coords to screen coords
     * @param <T>      concentration type
     * @param <P>      position type
     */
    @SuppressWarnings({"PMD.CompareObjectsWithEquals", "unchecked"})
    @Override
    public <T, P extends Position2D<P>> void apply(
            final Graphics2D graphics,
            final Node<T> node,
            final Environment<T, P> environment,
            final Wormhole2D<P> wormhole
    ) {
        super.apply(graphics, node, environment, wormhole);
        final Integer markerNodeID = getMarkerNodeID();
        if (cognitiveMap == null
                && markerNodeID != null
                && environment.nodeWithId(markerNodeID).capabilityOrNull(OrientingCapability.class) != null
                && environment instanceof Environment2DWithObstacles
                && environment.makePosition(0.0, 0.0) instanceof Euclidean2DPosition) {
            cognitiveMap = environment.nodeWithId(markerNodeID).capability(OrientingCapability.class).getCognitiveMap();
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected <T, P extends Position2D<P>> void draw(
            final Graphics2D graphics2D,
            final Node<T> node,
            final Environment<T, P> environment,
            final Wormhole2D<P> wormhole
    ) {
        final var capturedCognitiveMap = cognitiveMap;
        if (capturedCognitiveMap != null) {
            colorCache = new Color(red.getVal(), green.getVal(), blue.getVal(), alpha.getVal());
            graphics2D.setColor(Color.RED);
            capturedCognitiveMap.vertexSet().stream()
                    .map(r -> mapEnvEllipseToAwtShape(r, wormhole, environment))
                    .forEach(r -> {
                        graphics2D.setColor(colorCache);
                        graphics2D.fill(r);
                        graphics2D.setColor(colorCache.brighter().brighter());
                        graphics2D.draw(r);
                    });
            capturedCognitiveMap.vertexSet().forEach(r -> {
                final Point centroidFrom = wormhole.getViewPoint(
                        environment.makePosition(r.getCentroid().getX(), r.getCentroid().getY())
                );
                capturedCognitiveMap.outgoingEdgesOf(r).forEach(e -> {
                    final Euclidean2DPosition head = capturedCognitiveMap.getEdgeTarget(e).getCentroid();
                    final Point centroidTo = wormhole.getViewPoint(
                            environment.makePosition(head.getX(), head.getY())
                        );
                    graphics2D.setColor(colorCache);
                    graphics2D.drawLine(centroidFrom.x, centroidFrom.y, centroidTo.x, centroidTo.y);
                });
            });
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Color getColorSummary() {
        return colorCache;
    }

    private <P extends Position2D<P>> Shape mapEnvEllipseToAwtShape(
            final Ellipse ellipse,
            final Wormhole2D<P> wormhole,
            final Environment<?, P> environment
    ) {
        final Rectangle2D frame = ellipse.asAwtShape().getFrame();
        final P startEnv = environment.makePosition(frame.getMinX(), frame.getMinY());
        final P endEnv = environment.makePosition(frame.getMaxX(), frame.getMaxY());
        final Point startView = wormhole.getViewPoint(startEnv);
        final Point endView = wormhole.getViewPoint(endEnv);
        final Point2D minPoint = new Point2D.Double(
                Math.min(startView.getX(), endView.getX()),
                Math.min(startView.getY(), endView.getY())
        );
        final Point2D maxPoint = new Point2D.Double(
                Math.max(startView.getX(), endView.getX()),
                Math.max(startView.getY(), endView.getY())
        );
        return new Ellipse2D.Double(
                minPoint.getX(),
                minPoint.getY(),
                maxPoint.getX() - minPoint.getX(),
                maxPoint.getY() - minPoint.getY()
        );
    }

    /**
     * Returns the alpha channel.
     *
     * @return alpha channel
     */
    public RangedInteger getAlpha() {
        return alpha;
    }

    /**
     * Sets the alpha channel.
     *
     * @param alpha alpha channel
     */
    public void setAlpha(final RangedInteger alpha) {
        this.alpha = alpha;
    }

    /**
     * Returns the red channel.
     *
     * @return red channel
     */
    public RangedInteger getRed() {
        return red;
    }

    /**
     * Sets the red channel.
     *
     * @param red red channel
     */
    public void setRed(final RangedInteger red) {
        this.red = red;
    }

    /**
     * Returns the green channel.
     *
     * @return green channel
     */
    public RangedInteger getGreen() {
        return green;
    }

    /**
     * Sets the green channel.
     *
     * @param green green channel
     */
    public void setGreen(final RangedInteger green) {
        this.green = green;
    }

    /**
     * Returns the blue channel.
     *
     * @return blue channel
     */
    public RangedInteger getBlue() {
        return blue;
    }

    /**
     * Sets the blue channel.
     *
     * @param blue blue channel
     */
    public void setBlue(final RangedInteger blue) {
        this.blue = blue;
    }
}
