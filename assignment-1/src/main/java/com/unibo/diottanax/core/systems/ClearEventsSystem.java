package com.unibo.diottanax.core.systems;

import com.unibo.diottanax.model.BoardState;

import java.util.Set;

/**
 * A GameSystem that clears all events from the BoardState.
 */
public class ClearEventsSystem implements GameSystem {
    @Override
    public BoardState update(BoardState state, double deltaTime) {
        return state.withEvents(Set.of());
    }
}
