package com.unibo.diottanax.core.systems.concurrent;

import com.unibo.diottanax.core.concurrency.Delegator;
import com.unibo.diottanax.core.concurrency.SplittableTaskFactory;
import com.unibo.diottanax.core.systems.CollisionDetectionSystem;
import com.unibo.diottanax.model.entities.Ball;
import com.unibo.diottanax.model.events.GameEvent;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Concurrent variant of {@link CollisionDetectionSystem} that partitions ball-pair
 * checks across a {@link Delegator} using strided (cyclic) partitioning to balance
 * the triangular pair-comparison workload.
 */
public class ConcurrentCollisionDetectionSystem extends CollisionDetectionSystem {
    private final Delegator delegator;

    public ConcurrentCollisionDetectionSystem(final Delegator delegator) {
        this.delegator = delegator;
    }

    @Override
    protected Set<GameEvent> detectCollisions(final List<Ball> balls) {
        final var task = SplittableTaskFactory.strided(
                balls.size(),
                indices -> collectCollisionEvents(balls, indices),
                this::combinePartialResults
        );
        return this.delegator.execute(task);
    }

    private Set<GameEvent> collectCollisionEvents(final List<Ball> balls, final IntStream indices) {
        return indices
                .mapToObj(i -> detectCollisionsForBall(balls, i))
                .flatMap(s -> s)
                .collect(Collectors.toSet());
    }

    private Set<GameEvent> combinePartialResults(final List<Set<GameEvent>> partialResults) {
        return partialResults.stream()
                .flatMap(Set::stream)
                .collect(Collectors.toSet());
    }
}
