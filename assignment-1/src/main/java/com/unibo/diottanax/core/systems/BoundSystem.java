package com.unibo.diottanax.core.systems;

import com.unibo.diottanax.geometry.Point2D;
import com.unibo.diottanax.geometry.Rectangle;
import com.unibo.diottanax.geometry.Vector2D;
import com.unibo.diottanax.model.BoardConfig;
import com.unibo.diottanax.model.BoardState;
import com.unibo.diottanax.model.entities.Ball;

import static java.lang.Math.clamp;

/**
 * A system that keeps balls within the board boundaries and handles elastic bounces against the walls.
 */
public class BoundSystem implements GameSystem {
    private final Rectangle bounds;

    public BoundSystem(final BoardConfig config) {
        this.bounds = config.boardShape();
    }

    @Override
    public BoardState update(final BoardState state, final double deltaTime) {
        final var balls = state.balls().stream().map(this::constrainBall).toList();
        return state.withBalls(balls);
    }

    protected Ball constrainBall(final Ball ball) {
        if (this.bounds.contains(ball.toCircle())) {
            return ball;
        }
        final var newPosition = clampPosition(ball);
        final var newVelocity = reflectVelocity(ball);
        return ball
                .withPosition(newPosition)
                .withVelocity(newVelocity);
    }

    private Point2D clampPosition(final Ball ball) {
        final var position = ball.position();
        final double radius = ball.radius();
        final double clampedX = clamp(position.x(), this.bounds.minX() + radius, this.bounds.maxX() - radius);
        final double clampedY = clamp(position.y(), this.bounds.minY() + radius, this.bounds.maxY() - radius);
        return new Point2D(clampedX, clampedY);
    }

    private Vector2D reflectVelocity(final Ball ball) {
        final var shape = ball.toCircle();
        final var velocity = ball.velocity();
        final boolean hitLeft = shape.minX() < bounds.minX() && velocity.x() < 0;
        final boolean hitRight = shape.maxX() > bounds.maxX() && velocity.x() > 0;
        final boolean hitTop = shape.minY() < bounds.minY() && velocity.y() < 0;
        final boolean hitBottom = shape.maxY() > bounds.maxY() && velocity.y() > 0;
        var newVelocity = velocity;
        if (hitLeft || hitRight) {
            newVelocity = newVelocity.getWithSwappedX();
        }
        if (hitTop || hitBottom) {
            newVelocity = newVelocity.getWithSwappedY();
        }
        return newVelocity;
    }
}
