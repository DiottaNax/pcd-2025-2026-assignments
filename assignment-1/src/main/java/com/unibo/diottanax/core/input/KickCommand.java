package com.unibo.diottanax.core.input;

import com.unibo.diottanax.geometry.Vector2D;
import com.unibo.diottanax.model.entities.Ball;
import com.unibo.diottanax.model.entities.BallType;

/**
 * A command that applies a velocity impulse to a player's ball.
 *
 * @param target  the ball type to kick
 * @param impulse the velocity vector added to the ball's current velocity
 */
public record KickCommand(BallType target, Vector2D impulse) implements InputCommand {

    /**
     * Creates a kick command targeting the human player's ball.
     */
    public static KickCommand fromHuman(final Vector2D impulse) {
        return new KickCommand(BallType.HUMAN, impulse);
    }

    /**
     * Creates a kick command targeting the bot's ball.
     */
    public static KickCommand fromBot(final Vector2D impulse) {
        return new KickCommand(BallType.BOT, impulse);
    }

    @Override
    public Ball execute(final Ball ball) {
        return ball.kick(impulse);
    }
}
