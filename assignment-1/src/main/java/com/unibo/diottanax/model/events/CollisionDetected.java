package com.unibo.diottanax.model.events;

/**
 * Represents a collision event between two entities in the game.
 *
 * @param idxA the index of the first entity involved in the collision
 * @param idxB the index of the second entity involved in the collision
 */
public record CollisionDetected(int idxA, int idxB) implements GameEvent {
}
