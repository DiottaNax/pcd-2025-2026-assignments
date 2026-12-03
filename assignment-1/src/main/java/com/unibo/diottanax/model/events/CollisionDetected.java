package com.unibo.diottanax.model.events;

/**
 * Represents a collision event between two entities in the game.
 *
 * @param idxA the smaller index of one of the entities involved in the collision
 * @param idxB the bigger index of one oif the entities involved in the collision
 */
public record CollisionDetected(int idxA, int idxB) implements GameEvent {
    public CollisionDetected {
        // Ordering collision ensures  that two events with the same entities but in different order are considered equal
        if (idxA > idxB) {
            var temp = idxA;
            idxA = idxB;
            idxB = temp;
        }
    }
}
