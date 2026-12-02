package com.unibo.diottanax.model;

import com.unibo.diottanax.geometry.Rectangle;
import com.unibo.diottanax.model.entities.Ball;

import java.util.List;

/**
 * Represents the configuration of the game board, including its shape and the balls present on it.
 *
 * @param boardShape the shape of the game board
 * @param playerBall the ball controlled by the player
 * @param botBall    the ball controlled by the bot
 * @param smallBalls a list of smaller balls present on the board
 */
public record BoardConfig(
        Rectangle boardShape,
        Ball playerBall,
        Ball botBall,
        List<Ball> smallBalls
) {
}
