package com.unibo.diottanax.benchmark;

import com.unibo.diottanax.geometry.Vector2D;
import com.unibo.diottanax.model.BoardState;
import com.unibo.diottanax.model.BoardStateFactory;

import java.util.List;
import java.util.Random;

/**
 * Definition of a deterministic headless benchmark scenario.
 *
 * @param smallBalls    number of small target balls in the preset
 * @param baseState     base initial {@link BoardState} before assigning initial velocities
 * @param warmupTicks   number of unmeasured warmup ticks executed before measurement
 * @param measuredTicks number of measured ticks collected for statistics
 */
public record BenchmarkScenario(
        int smallBalls,
        BoardState baseState,
        int warmupTicks,
        int measuredTicks
) {
    /**
     * Returns the standard suite of board scenarios (500, 2000, and 4500 small balls).
     */
    public static List<BenchmarkScenario> defaultScenarios() {
        return List.of(
                new BenchmarkScenario(
                        500,
                        BoardStateFactory.getMediumBoardInitialState(),
                        20,
                        100
                ),
                new BenchmarkScenario(
                        2000,
                        BoardStateFactory.getLargeBoardInitialState(),
                        20,
                        80
                ),
                new BenchmarkScenario(
                        4500,
                        BoardStateFactory.getMassiveBoardInitialState(),
                        10,
                        40
                )
        );
    }

    /**
     * Builds an initial {@link BoardState} where every ball starts moving at {@code initialSpeed} in a pseudo-random
     * direction derived from {@code seed}.
     */
    public BoardState createMovingInitialState(final long seed, final double initialSpeed) {
        final var random = new Random(seed);
        final var movingBalls = this.baseState.balls().stream()
                .map(ball -> {
                    final double angle = random.nextDouble() * 2.0 * Math.PI;
                    final var velocity = new Vector2D(
                            Math.cos(angle) * initialSpeed,
                            Math.sin(angle) * initialSpeed
                    );
                    return ball.withVelocity(velocity);
                })
                .toList();
        return this.baseState.withBalls(movingBalls);
    }
}
