package com.unibo.diottanax.model.events;

import com.unibo.diottanax.model.entities.Ball;

/**
 * Represents a ball pocketed event in the game.
 *
 * @param ball the ball that was pocketed
 */
public record BallPocketed(Ball ball) implements GameEvent {
}
