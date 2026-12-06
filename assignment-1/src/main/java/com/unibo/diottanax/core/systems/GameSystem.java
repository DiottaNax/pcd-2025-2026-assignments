package com.unibo.diottanax.core.systems;

import com.unibo.diottanax.model.BoardState;

import java.util.Arrays;

@FunctionalInterface
public interface GameSystem {
    /**
     * Composes multiple GameSystem instances into a single GameSystem that applies them sequentially.
     *
     * @param systems the GameSystem instances to compose
     * @return a new GameSystem that applies the given systems in order
     */
    static GameSystem composePipeline(final GameSystem... systems) {
        return (state, deltaTime) -> {
            BoardState updatedState = state;
            for (final GameSystem system : systems) {
                updatedState = system.update(updatedState, deltaTime);
            }
            return updatedState;
        };
    }

    /**
     * Composes multiple GameSystem instances into a benchmarked sequential pipeline that logs
     * each system's average and max execution time once per second using its class name.
     * Logs a warning whenever a system's average execution time exceeds {@value BenchmarkedGameSystem#WARNING_THRESHOLD_MS} ms.
     *
     * @param systems the GameSystem instances to compose and benchmark
     * @return a new benchmarked GameSystem pipeline
     */
    static GameSystem composeBenchmarkedPipeline(final GameSystem... systems) {
        return composePipeline(Arrays.stream(systems)
                .map(BenchmarkedGameSystem::new)
                .toArray(GameSystem[]::new)
        );
    }

    /**
     * Updates the game state based on the system's logic.
     *
     * @param state     the current state of the game
     * @param deltaTime the time elapsed since the last update
     * @return the updated state of the game
     */
    BoardState update(BoardState state, double deltaTime);
}
