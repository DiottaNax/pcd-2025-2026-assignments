package com.unibo.diottanax.core.input;

import com.unibo.diottanax.model.entities.Ball;
import com.unibo.diottanax.model.entities.BallType;

/**
 * Represents a command issued by a player (human or bot) to alter their ball.
 */
public interface InputCommand {

    /**
     * Returns the ball type targeted by this command.
     */
    BallType target();

    /**
     * Applies this command to the given ball, returning the updated ball.
     *
     * @param ball the target ball
     * @return the resulting ball after applying the command
     */
    Ball execute(Ball ball);

    /**
     * Checks whether this command applies to the given ball.
     */
    default boolean appliesTo(final Ball ball) {
        return ball.type().equals(target());
    }
}
