package com.unibo.diottanax.model.entities;

import com.unibo.diottanax.geometry.Circle;
import com.unibo.diottanax.geometry.Point2D;
import com.unibo.diottanax.geometry.Vector2D;

import java.util.Optional;

import static com.unibo.diottanax.geometry.Precision.isSignificant;

/**
 * Immutable representation of a ball on the board.
 *
 * @param id        unique identifier of the ball
 * @param position  current center position of the ball
 * @param velocity  current velocity vector of the ball
 * @param radius    radius of the ball (must be strictly positive)
 * @param type      role of the ball (human, bot, or small)
 * @param lastHitBy the player ball type that last hit this ball, if any
 */
public record Ball(int id, Point2D position, Vector2D velocity, double radius, BallType type,
                   Optional<BallType> lastHitBy) {

    /**
     * Creates a ball with no prior hit attribution.
     */
    public Ball(final int id, final Point2D position, final Vector2D velocity, final double radius, final BallType type) {
        this(id, position, velocity, radius, type, Optional.empty());
    }

    /**
     * Returns the mass of the ball, which is proportional to its area (radius squared).
     */
    public double mass() {
        return radius * radius; // Area-based mass for 2D simulation
    }

    public Circle toCircle() {
        return new Circle(position, radius);
    }

    /**
     * Checks whether this ball overlaps with another ball.
     */
    public boolean collidesWith(final Ball other) {
        final double dx = position.x() - other.position.x();
        final double dy = position.y() - other.position.y();
        final double radiusSum = radius + other.radius;
        return dx * dx + dy * dy <= radiusSum * radiusSum;
    }

    /**
     * Returns whether this ball is currently moving.
     */
    public boolean isMoving() {
        return isSignificant(velocity.magnitudeSquared());
    }

    /**
     * Returns a copy of this ball with the given position.
     */
    public Ball withPosition(final Point2D newPosition) {
        return new Ball(id, newPosition, velocity, radius, type, lastHitBy);
    }

    /**
     * Returns a copy of this ball with the given velocity.
     */
    public Ball withVelocity(final Vector2D newVelocity) {
        return new Ball(id, position, newVelocity, radius, type, lastHitBy);
    }

    /**
     * Returns a copy of this ball with the given impulse added to its velocity.
     */
    public Ball kick(final Vector2D impulse) {
        return withVelocity(velocity.sum(impulse));
    }

    /**
     * Returns a copy of this ball with the given last-hit attribution.
     */
    public Ball withLastHitBy(final BallType newLastHitBy) {
        return new Ball(id, position, velocity, radius, type, Optional.ofNullable(newLastHitBy));
    }
}
