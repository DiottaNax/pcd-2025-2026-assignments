package com.unibo.diottanax.view;

import com.unibo.diottanax.model.BoardState;

/**
 * Abstraction for rendering the current state of the game board.
 */
@FunctionalInterface
public interface GameView {

    /**
     * Requests rendering of the given immutable board snapshot.
     *
     * @param state the board state to display
     */
    void render(BoardState state);
}
