package com.unibo.diottanax.core.systems;

import com.unibo.diottanax.model.BoardState;

@FunctionalInterface
public interface GameSystem {

    /**
     * Composes multiple GameSystem instances into a single GameSystem that applies them sequentially.
     *
     * @param systems the GameSystem instances to compose
     * @return a new GameSystem that applies the given systems in order
     */
    static GameSystem composePipeline(GameSystem... systems) {
        return (state, deltaTime) -> {
            BoardState updatedState = state;
            for (GameSystem system : systems) {
                updatedState = system.update(updatedState, deltaTime);
            }
            return updatedState;
        };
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
