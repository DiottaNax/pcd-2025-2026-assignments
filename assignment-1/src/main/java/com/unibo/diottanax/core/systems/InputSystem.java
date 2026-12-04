package com.unibo.diottanax.core.systems;

import com.unibo.diottanax.core.input.CommandQueue;
import com.unibo.diottanax.core.input.InputCommand;
import com.unibo.diottanax.model.BoardState;
import com.unibo.diottanax.model.entities.Ball;

import java.util.List;

/**
 * A system that drains pending input commands from a {@link CommandQueue}
 * and applies them to the targeted player balls.
 */
public class InputSystem implements GameSystem {
    private final CommandQueue commandQueue;

    public InputSystem(final CommandQueue commandQueue) {
        this.commandQueue = commandQueue;
    }

    @Override
    public BoardState update(final BoardState state, final double deltaTime) {
        final var commands = this.commandQueue.drainAll();
        if (commands.isEmpty()) {
            return state;
        }
        final var balls = state.balls()
                .stream()
                .map(ball -> applyCommands(ball, commands))
                .toList();
        return state.withBalls(balls);
    }

    private Ball applyCommands(final Ball ball, final List<InputCommand> commands) {
        var updated = ball;
        for (final var command : commands) {
            if (command.appliesTo(updated)) {
                updated = command.execute(updated);
            }
        }
        return updated;
    }
}
