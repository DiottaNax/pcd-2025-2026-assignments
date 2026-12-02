package com.unibo.diottanax.model.events;

/**
 * Represents a game event in the game.
 */
public sealed interface GameEvent permits CollisionDetected, BallPocketed {
}
