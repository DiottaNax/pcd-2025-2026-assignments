package com.unibo.diottanax.core.systems;

import com.unibo.diottanax.geometry.Vector2D;
import com.unibo.diottanax.model.BoardConfig;
import com.unibo.diottanax.model.BoardState;
import com.unibo.diottanax.model.entities.Ball;

import static com.unibo.diottanax.geometry.Precision.isSignificant;

/**
 * A system that updates the positions and velocities of balls in the game based on their current velocities and a friction factor.
 */
public class MovementSystem implements GameSystem {
    private final double friction;

    public MovementSystem(final BoardConfig config) {
        this.friction = config.friction();
    }

    @Override
    public BoardState update(final BoardState state, final double deltaTime) {
        final var balls = state.balls()
                .stream()
                .map(ball -> updateBall(ball, deltaTime))
                .toList();
        return state.withBalls(balls);
    }

    protected Ball updateBall(final Ball ball, final double deltaTime) {
        if (!ball.isMoving()) {
            return ball;
        }
        final var newVelocity = applyFriction(ball.velocity(), deltaTime);
        final var newPosition = ball.position().sum(newVelocity.mul(deltaTime));
        return ball
                .withPosition(newPosition)
                .withVelocity(newVelocity);
    }

    private Vector2D applyFriction(final Vector2D velocity, final double deltaTime) {
        final double damping = Math.max(0.0, 1.0 - friction * deltaTime);
        final var newVelocity = velocity.mul(damping);
        return isSignificant(newVelocity.magnitudeSquared())
                ? newVelocity
                : Vector2D.zero();
    }
}
