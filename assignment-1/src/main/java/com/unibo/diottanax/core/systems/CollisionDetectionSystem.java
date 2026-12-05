package com.unibo.diottanax.core.systems;

import com.unibo.diottanax.model.BoardState;
import com.unibo.diottanax.model.entities.Ball;
import com.unibo.diottanax.model.events.CollisionDetected;
import com.unibo.diottanax.model.events.GameEvent;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * A system that detects geometric overlaps between pairs of balls on the board
 * and emits {@link CollisionDetected} events into the {@link BoardState}.
 */
public class CollisionDetectionSystem implements GameSystem {

    @Override
    public BoardState update(final BoardState state, final double deltaTime) {
        final var collisions = detectCollisions(state.balls());
        if (collisions.isEmpty()) {
            return state;
        }
        final var allEvents = Stream
                .concat(state.events().stream(), collisions.stream())
                .collect(Collectors.toSet());
        return state.withEvents(allEvents);
    }

    /**
     * Detects all colliding ball pairs in the given list.
     *
     * @param balls the list of balls on the board
     * @return the set of detected collision events
     */
    protected Set<GameEvent> detectCollisions(final List<Ball> balls) {
        return IntStream.range(0, balls.size())
                .mapToObj(i -> detectCollisionsForBall(balls, i))
                .flatMap(s -> s)
                .collect(Collectors.toSet());
    }

    /**
     * Checks the moving ball at {@code ballIndex} against all other balls,
     * returning a stream of {@link CollisionDetected} events without checking
     * pairs of mutually moving balls twice.
     *
     * @param balls     the list of balls to inspect
     * @param ballIndex the index of the ball to test
     * @return a stream of detected collision events involving {@code ballIndex}
     */
    protected Stream<GameEvent> detectCollisionsForBall(final List<Ball> balls, final int ballIndex) {
        final Ball ballA = balls.get(ballIndex);
        if (!ballA.isMoving()) {
            return Stream.empty();
        }
        return IntStream.range(0, balls.size())
                .filter(i -> i != ballIndex) // skip self-collision
                .filter(i -> i > ballIndex || !balls.get(i).isMoving()) // avoid duplicating pairs of mutually moving balls
                .filter(i -> ballA.collidesWith(balls.get(i)))
                .mapToObj(i -> new CollisionDetected(ballIndex, i));
    }

}
