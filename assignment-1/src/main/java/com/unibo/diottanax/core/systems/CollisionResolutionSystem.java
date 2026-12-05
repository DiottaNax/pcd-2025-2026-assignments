package com.unibo.diottanax.core.systems;

import com.unibo.diottanax.geometry.Point2D;
import com.unibo.diottanax.geometry.Precision;
import com.unibo.diottanax.geometry.Vector2D;
import com.unibo.diottanax.model.BoardState;
import com.unibo.diottanax.model.entities.Ball;
import com.unibo.diottanax.model.entities.BallType;
import com.unibo.diottanax.model.events.CollisionDetected;
import com.unibo.diottanax.model.events.GameEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * A system that consumes {@link CollisionDetected} events, resolves 2D elastic collisions
 * (including positional overlap separation), and updates {@code lastHitBy} attribution
 * for scoring rules.
 */
public class CollisionResolutionSystem implements GameSystem {

    private static final double RESTITUTION_COEFFICIENT = 0.95; // Slightly less than 1 for energy loss

    @Override
    public BoardState update(final BoardState state, final double deltaTime) {
        final var collisions = collectCollisionEvents(state.events());
        if (collisions.isEmpty()) {
            return state;
        }
        final var updatedBalls = updateBalls(state.balls(), collisions);
        final var remainingEvents = filterOutCollisionEvents(state.events());
        return state.withBallsAndEvents(updatedBalls, remainingEvents);
    }

    private List<CollisionDetected> collectCollisionEvents(final Set<GameEvent> events) {
        return events.stream()
                .filter(CollisionDetected.class::isInstance)
                .map(CollisionDetected.class::cast)
                .collect(Collectors.toList());
    }

    private Set<GameEvent> filterOutCollisionEvents(final Set<GameEvent> events) {
        return events.stream()
                .filter(event -> !(event instanceof CollisionDetected))
                .collect(Collectors.toSet());
    }

    private List<Ball> updateBalls(final List<Ball> balls, final List<CollisionDetected> collisions) {
        final var updatedBalls = new ArrayList<>(balls);
        collisions.forEach(collision ->
                resolvePair(updatedBalls, collision.idxA(), collision.idxB())
        );
        return updatedBalls;
    }

    private void resolvePair(final List<Ball> balls, final int idxA, final int idxB) {
        final Ball ballA = balls.get(idxA);
        final Ball ballB = balls.get(idxB);
        final Vector2D delta = ballA.position().distance(ballB.position());
        final double distance = delta.magnitude();
        final double minDistance = ballA.radius() + ballB.radius();
        // Unit collision normal pointing from A to B (fallback to (1, 0) if centers coincide)
        final Vector2D normal = normalizeDistance(delta, distance);
        final double inverseMassA = 1.0d / ballA.mass();
        final double inverseMassB = 1.0d / ballB.mass();
        final double inverseMassSum = inverseMassA + inverseMassB;
        /* Positional correction: push overlapping balls apart along the normal
         *    so they no longer penetrate each other (lighter ball is pushed further)
         */
        Point2D posA = ballA.position();
        Point2D posB = ballB.position();
        final double overlap = minDistance - distance;
        if (overlap > 0.0) {
            posA = posA.sum(computeOverlappingDisplacement(normal, overlap, inverseMassA, inverseMassSum));
            posB = posB.sum(computeOverlappingDisplacement(normal, overlap, inverseMassB, inverseMassSum));
        }
        /*
         * Elastic velocity resolution (restitution e = 1):
         *    Project relative velocity (vB - vA) onto the collision normal.
         *    If the projection is >= 0, the balls are already separating -> skip impulse to prevent sticking.
         */
        var velA = ballA.velocity();
        var velB = ballB.velocity();
        final double speedAlongNormal = computeRelativeSpeed(ballA, ballB, normal);
        if (speedAlongNormal < 0.0) {
            // Compute impulse scalar (J) using the coefficient of restitution (e)
            final double impulseScalar = -(1 + RESTITUTION_COEFFICIENT) * speedAlongNormal / inverseMassSum;
            final Vector2D impulse = normal.mul(impulseScalar);
            // Apply equal and opposite impulses: vA' = vA - J/mA * n, vB' = vB + J/mB * n
            velA = velA.sum(impulse.mul(-inverseMassA));
            velB = velB.sum(impulse.mul(inverseMassB));
        }
        final Ball updatedA = updateLastHit(ballA.withPosition(posA).withVelocity(velA), ballB.type());
        final Ball updatedB = updateLastHit(ballB.withPosition(posB).withVelocity(velB), ballA.type());
        balls.set(idxA, updatedA);
        balls.set(idxB, updatedB);
    }

    private double computeRelativeSpeed(final Ball ballA, final Ball ballB, final Vector2D normal) {
        Vector2D velA = ballA.velocity();
        Vector2D velB = ballB.velocity();
        final Vector2D relativeVelocity = velB.sum(velA.mul(-1.0));
        return relativeVelocity.dot(normal);
    }

    private Vector2D computeOverlappingDisplacement(
            final Vector2D normal,
            final double overlap,
            final double inverseMassA,
            final double inverseMassSum
    ) {
        return normal.mul(overlap * (inverseMassA / inverseMassSum));
    }

    private Vector2D normalizeDistance(final Vector2D delta, final double distance) {
        return Precision.isSignificant(distance)
                ? delta.getNormalized()
                : new Vector2D(1.0, 0.0);
    }

    private Ball updateLastHit(final Ball target, final BallType hitterType) {
        if (target.type() != BallType.SMALL) {
            return target;
        }
        return hitterType == BallType.SMALL
                ? target.withLastHitBy(null)
                : target.withLastHitBy(hitterType);
    }
}
