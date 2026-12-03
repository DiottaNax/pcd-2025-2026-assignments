package com.unibo.diottanax.core.systems;

import com.unibo.diottanax.model.BoardConfig;
import com.unibo.diottanax.model.BoardState;

/**
 * A system that updates the positions and velocities of balls in the game based on their current velocities and a friction factor.
 */
public class MovementSystem implements GameSystem {
    private final double friction;

    public MovementSystem(final BoardConfig config) {
        this.friction = config.friction();
    }

    @Override
    public BoardState update(BoardState state, double deltaTime) {
        final var balls = state.balls()
                .stream()
                .map(ball -> {
                    if (!ball.isMoving()) {
                        return ball;
                    }
                    final var newVelocity = ball.velocity().mul(1 - friction * deltaTime);
                    final var newPosition = ball.position().sum(newVelocity.mul(deltaTime));
                    return ball
                            .withPosition(newPosition)
                            .withVelocity(newVelocity);
                }).toList();
        return state.withBalls(balls);
    }
}
