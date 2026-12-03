/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.model.biochemistry.environments;

import com.google.common.base.Optional;
import it.unibo.alchemist.model.Neighborhood;
import it.unibo.alchemist.model.Node;
import it.unibo.alchemist.model.biochemistry.BiochemistryIncarnation;
import it.unibo.alchemist.model.biochemistry.CircularCellCapability;
import it.unibo.alchemist.model.biochemistry.CircularDeformableCellCapability;
import it.unibo.alchemist.model.biochemistry.EnvironmentSupportingDeformableCells;
import it.unibo.alchemist.model.observables.util.MutableObservables;
import it.unibo.alchemist.model.observation.MutableObservable;
import it.unibo.alchemist.model.observation.Observable;
import it.unibo.alchemist.model.positions.Euclidean2DPosition;
import org.apache.commons.math3.util.FastMath;
import org.danilopianini.lang.MathUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Nonnull;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Comparator;
import java.util.stream.Stream;

/**
 * Implements a limited environment supporting cells with a defined shape,
 * avoiding any overlapping among them.
 */
public final class BioRect2DEnvironmentNoOverlap
        extends BioRect2DEnvironment
        implements EnvironmentSupportingDeformableCells<Euclidean2DPosition> {

    private static final Logger L = LoggerFactory.getLogger(BioRect2DEnvironmentNoOverlap.class);
    private Optional<Node<Double>> biggestCellWithCircularArea = Optional.absent();
    private Optional<Node<Double>> biggestCircularDeformableCell = Optional.absent();
    private final MutableObservable<Double> maxDiameterAmongCircularDeformableCells = MutableObservables.observe(0d);

    /**
     * Returns an infinite {@link BioRect2DEnvironment}.
     *
     * @param incarnation the current {@link BiochemistryIncarnation}
     */
    public BioRect2DEnvironmentNoOverlap(final BiochemistryIncarnation incarnation) {
        super(incarnation);
    }

    /**
     * Returns a limited rectangular {@link BioRect2DEnvironment}.
     *
     * @param incarnation the current {@link BiochemistryIncarnation}
     * @param minX rectangle's min x value.
     * @param maxX rectangle's max x value.
     * @param minY rectangle's min y value.
     * @param maxY rectangle's max y value.
     */
    public BioRect2DEnvironmentNoOverlap(
        final BiochemistryIncarnation incarnation,
        final double minX,
        final double maxX,
        final double minY,
        final double maxY
    ) {
        super(incarnation, minX, maxX, minY, maxY);
    }

    @Override
    protected boolean nodeShouldBeAdded(@Nonnull final Node<Double> node, @Nonnull final Euclidean2DPosition position) {
        final boolean isWithinLimits = super.nodeShouldBeAdded(node, position);
        if (isWithinLimits) {
            if (node.capabilityOrNull(CircularCellCapability.class) != null) {
                double range = getMaxDiameterAmongCellWithCircularShape();
                if (node.capability(CircularCellCapability.class).getDiameter() > range) {
                    range = node.capability(CircularCellCapability.class).getDiameter();
                }
                final double nodeRadius = node.capability(CircularCellCapability.class).getRadius();
                return range <= 0
                        || nodesAround(position, range).stream()
                            .filter(n -> n.capabilityOrNull(CircularCellCapability.class) != null)
                            .noneMatch(n -> currentPositionOf(n).distanceTo(position) < nodeRadius
                                    + n.capability(CircularCellCapability.class).getRadius());
            } else {
                return true;
            }
        } else {
            return false;
        }
    }

    /**
     * Circular cells stop before overlapping other circular cells, within the limits of the environment.
     */
    @Nonnull
    @Override
    public Euclidean2DPosition farthestReachablePosition(
            @Nonnull final Node<Double> node,
            @Nonnull final Euclidean2DPosition desired
    ) {
        final Euclidean2DPosition withinLimits = super.farthestReachablePosition(node, desired);
        return node.capabilityOrNull(CircularCellCapability.class) == null
            ? withinLimits
            : findNearestFreePosition(node, currentPositionOf(node), withinLimits);
    }

    /*
     * finds the first position, in the requested direction (requestedPos - originalPos),
     * that can be occupied by the cell.
     */
    private Euclidean2DPosition findNearestFreePosition(
            final Node<Double> nodeToMove,
            final Euclidean2DPosition originalPos,
            final Euclidean2DPosition requestedPos) {
        // get the maximum range depending on cellular shape
        final double maxDiameter = getMaxDiameterAmongCellWithCircularShape();
        final double distanceToReq = originalPos.distanceTo(requestedPos);
        if (maxDiameter == 0d || distanceToReq == 0) {
            return requestedPos;
        }
        final double distanceToScan = distanceToReq + nodeToMove
                .capability(CircularCellCapability.class).getRadius() + (maxDiameter / 2);
        final double halfDistance = distanceToScan / 2;
        // compute the position of the midpoint between originalPos and a point at distance distanceToScan
        final double rx = requestedPos.getX();
        final double ox = originalPos.getX();
        final double xVec = rx - ox;
        final double ry = requestedPos.getY();
        final double oy = originalPos.getY();
        final double yVec = ry - oy;
        final double module = FastMath.sqrt(FastMath.pow(xVec, 2) + FastMath.pow(yVec, 2));
        final double xVer = xVec / module;
        final double yVer = yVec / module;
        final double xVecToMid1 = xVer * halfDistance;
        final double yVecToMid1 = yVer * halfDistance;
        final Euclidean2DPosition vecToMid1 = new Euclidean2DPosition(xVecToMid1, yVecToMid1);
        final Euclidean2DPosition midPoint = originalPos.plus(vecToMid1);
        // compute optimum scanning range
        double range = FastMath.sqrt(FastMath.pow(halfDistance, 2) + FastMath.pow(maxDiameter, 2));
        final double newMaxDiameter = nodesAround(midPoint, range).stream()
                .parallel()
                .filter(n -> n.capabilityOrNull(CircularCellCapability.class) != null)
                .mapToDouble(n -> n.capability(CircularCellCapability.class).getDiameter())
                .max()
                .orElse(0);
        final double newDistanceToScan = distanceToReq
                + nodeToMove.capability(CircularCellCapability.class).getRadius() + newMaxDiameter / 2;
        final double newHalfDistance = newDistanceToScan / 2;
        final Euclidean2DPosition vecToMid2 = new Euclidean2DPosition(xVer * newHalfDistance, yVer * newHalfDistance);
        final Euclidean2DPosition newMidPoint = originalPos.plus(vecToMid2);
        range = FastMath.sqrt(FastMath.pow(newHalfDistance, 2) + FastMath.pow(newMaxDiameter, 2));
        return nodesAround(newMidPoint, range).stream()
                .filter(n -> !n.equals(nodeToMove) && n.capabilityOrNull(CircularCellCapability.class) != null)
                .filter(n -> selectNodes(n, nodeToMove, currentPositionOf(nodeToMove), requestedPos, xVer, yVer))
                .map(n -> getPositionIfNodeIsObstacle(nodeToMove, n, originalPos, oy, ox, ry, rx))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .min(Comparator.comparingDouble(p -> p.distanceTo(originalPos)))
                .orElse(requestedPos);
    }

    private boolean selectNodes(
        final Node<Double> node,
        final Node<Double> nodeToMove,
        final Euclidean2DPosition origin,
        final Euclidean2DPosition requestedPos,
        final double xVer,
        final double yVer
    ) {
        // testing if node is between requested position and original position
        final Euclidean2DPosition nodePos = currentPositionOf(node);
        final Euclidean2DPosition nodeOrientationFromOrigin = new Euclidean2DPosition(nodePos.getX() - origin.getX(),
                nodePos.getY() - origin.getY());
        final double scalarProductResult1 = xVer * nodeOrientationFromOrigin.getX()
                + yVer * nodeOrientationFromOrigin.getY();
        // testing if the node is near enough to the requested position to be an obstacle
        final Euclidean2DPosition oppositeVersor = new Euclidean2DPosition(-xVer, -yVer);
        final Euclidean2DPosition nodeOrientationFromReq = new Euclidean2DPosition(
                nodePos.getX() - requestedPos.getX(),
                nodePos.getY() - requestedPos.getY()
        );
        final double scalarProductResult2 =
                oppositeVersor.getX() * nodeOrientationFromReq.getX()
                + oppositeVersor.getY() * nodeOrientationFromReq.getY();
        if (scalarProductResult2 <= 0) {
            return nodePos.distanceTo(requestedPos) < node.capability(CircularCellCapability.class).getRadius()
                    + nodeToMove.capability(CircularCellCapability.class).getRadius()
                    && scalarProductResult1 >= 0;
        }
        return scalarProductResult1 >= 0;
    }

    // returns the Optional containing the position of the node if it's an obstacle for movement
    private Optional<Euclidean2DPosition> getPositionIfNodeIsObstacle(
        final Node<Double> nodeToMove,
        final Node<Double> node,
        final Euclidean2DPosition originalPos,
        final double yo,
        final double xo,
        final double yr,
        final double xr
    ) {
        // original position
        final Euclidean2DPosition possibleObstaclePosition = currentPositionOf(node);
        // coordinates of original position, requested position and of node's position
        final double yn = possibleObstaclePosition.getY();
        final double xn = possibleObstaclePosition.getX();
        // cellular range
        final double cellRange = node.capability(CircularCellCapability.class).getRadius()
                + nodeToMove.capability(CircularCellCapability.class).getRadius();
        // compute intersection
        final double xIntersect;
        final double yIntersect;
        if (MathUtils.fuzzyEquals(yo, yr)) {
            yIntersect = yo;
            xIntersect = xn;
        } else if (MathUtils.fuzzyEquals(xo, xr)) {
            xIntersect = xo;
            yIntersect = yn;
        } else {
            // computes parameters of the straight line from original position to requested position
            final double m1 = (yo - yr) / (xo - xr);
            final double q1 = yo - m1 * xo;
            // computes parameter of straight line, perpendicular to the previous, passing through the cell
            final double m2 = -1 / m1;
            final double q2 = yn - m2 * xn;
            // compute the intersection between these two straight lines
            xIntersect = (q2 - q1) / (m1 - m2);
            yIntersect = m2 * xIntersect + q2;
        }
        final Euclidean2DPosition intersection = new Euclidean2DPosition(xIntersect, yIntersect);
        // computes distance between the cell and the first straight line
        final double cat = intersection.distanceTo(possibleObstaclePosition);
        // if `cat` is bigger than cellRange, actual cell isn't an obstacle for the cellular movement
        if (cat >= cellRange) {
            // so returns an empty optional
            return Optional.absent();
        }
        // otherwise, compute the maximum possible distance for the cell
        final double module = FastMath.sqrt(FastMath.pow(yIntersect - yo, 2) + FastMath.pow(xIntersect - xo, 2));
        if (module == 0) { // if module == 0, the translation is 0, so return originalPos
            return Optional.of(originalPos);
        }
        // compute the versor relative to the requested direction of cell movement
        final double cat2 = FastMath.sqrt(FastMath.pow(cellRange, 2) - FastMath.pow(cat, 2));
        final double distToSum = originalPos.distanceTo(intersection) - cat2;
        final Euclidean2DPosition versor = new Euclidean2DPosition((xIntersect - xo) / module, (yIntersect - yo) / module);
        // computes a vector representing the possible movement
        final Euclidean2DPosition vectorToSum = new Euclidean2DPosition(distToSum * versor.getX(), distToSum * versor.getY());
        // returns the right position of the cell
        final Euclidean2DPosition result = originalPos.plus(vectorToSum);
        return Optional.of(result);
    }

    @Override
    protected void nodeAdded(
        final @Nonnull Node<Double> node,
        final @Nonnull Euclidean2DPosition position,
        final @Nonnull Neighborhood<Double> neighborhood
    ) {
        super.nodeAdded(node, position, neighborhood);
        final var cell = node.capabilityOrNull(CircularCellCapability.class);
        if (cell != null && cell.getDiameter() > getMaxDiameterAmongCellWithCircularShape()) {
            biggestCellWithCircularArea = Optional.of(node);
        }
        final var deformableCell = node.capabilityOrNull(CircularDeformableCellCapability.class);
        if (deformableCell != null
            && deformableCell.getMaximumDiameter() > maxDiameterAmongCircularDeformableCells.getCurrent()) {
            biggestCircularDeformableCell = Optional.of(node);
        }
        updateMaxDiameterAmongCircularDeformableCells();
    }

    @Override
    protected void nodeRemoved(final @Nonnull Node<Double> node, final @Nonnull Neighborhood<Double> neighborhood) {
        if (node.capabilityOrNull(CircularCellCapability.class) != null) {
            if (biggestCircularDeformableCell.isPresent() && biggestCircularDeformableCell.get().equals(node)) {
                biggestCircularDeformableCell = getBiggest(CircularDeformableCellCapability.class)
                        .transform(CircularDeformableCellCapability::getNode);
            }
            if (biggestCellWithCircularArea.isPresent() && biggestCellWithCircularArea.get().equals(node)) {
                biggestCellWithCircularArea = getBiggest(CircularCellCapability.class)
                        .transform(CircularCellCapability::getNode);
            }
        }
        updateMaxDiameterAmongCircularDeformableCells();
    }

    private <C> Optional<C> getBiggest(final Class<C> cellClass) {
        final boolean isDeformable;
        if (cellClass.equals(CircularDeformableCellCapability.class)) {
            isDeformable = true;
        } else if (cellClass.equals(CircularCellCapability.class)) {
            isDeformable = false;
        } else {
            throw new UnsupportedOperationException(
                "Input type must be a "
                    + CircularCellCapability.class.getSimpleName()
                    + " or a "
                    + CircularDeformableCellCapability.class.getSimpleName()
                    + ", but was "
                    + cellClass.getSimpleName()
                    + "instead"
            );
        }

        return getNodes().getCurrent().stream()
                .parallel()
                .flatMap(n -> cellClass.isInstance(n) ? Stream.of(cellClass.cast(n)) : Stream.empty())
                .max((c1, c2) -> {
                    final Method diameterToCompare;
                    try {
                        if (isDeformable) {
                            diameterToCompare = cellClass.getMethod("getMaxDiameter");
                        } else {
                            diameterToCompare = cellClass.getMethod("getDiameter");
                        }
                        if (diameterToCompare.getReturnType().equals(double.class)) {
                            try {
                                return Double.compare(
                                        (double) diameterToCompare.invoke(c1),
                                        (double) diameterToCompare.invoke(c2)
                                );
                            } catch (final IllegalAccessException e) {
                                L.error("Method not accessible");
                                return 0;
                            } catch (final IllegalArgumentException e) {
                                L.error("Wrong parameter types, or wrong parameters' number");
                                return 0;
                            } catch (final InvocationTargetException e) {
                                L.error("Invoked method throwed an exception");
                                return 0;
                            } catch (final ExceptionInInitializerError e) {
                                L.error("Initialization failed");
                                return 0;
                            }
                        } else {
                            throw new IllegalStateException(
                                "Return type of method " + diameterToCompare.getName() + " should be double"
                            );
                        }
                    } catch (final NoSuchMethodException e) {
                        L.error(
                            "Method {}not foung in class {}",
                            isDeformable ? "getMaxDiameter" : "getDiameter",
                            cellClass.getName()
                        );
                        return 0;
                    }
                })
                .map(Optional::of)
                .orElse(Optional.absent());
    }

    private double getMaxDiameterAmongCellWithCircularShape() {
        return getDiameterFromCell(biggestCellWithCircularArea);
    }

    @Nonnull
    @Override
    public Observable<Double> getMaxDiameterAmongCircularDeformableCells() {
        return maxDiameterAmongCircularDeformableCells;
    }

    private void updateMaxDiameterAmongCircularDeformableCells() {
        maxDiameterAmongCircularDeformableCells.setCurrent(getDiameterFromCell(biggestCircularDeformableCell));
    }

    private double getDiameterFromCell(final Optional<Node<Double>> biggest) {
        return biggest
                .transform(n -> n.capabilityOrNull(CircularDeformableCellCapability.class) != null
                        ? n.capability(CircularDeformableCellCapability.class).getMaximumDiameter()
                        : n.capability(CircularCellCapability.class).getDiameter())
                .or(0d);
    }
        }
