package com.unibo.diottanax.core.systems.concurrent;

import com.unibo.diottanax.core.concurrency.Delegator;
import com.unibo.diottanax.core.concurrency.SplittableTaskFactory;
import com.unibo.diottanax.core.systems.HoleSystem;
import com.unibo.diottanax.geometry.Circle;
import com.unibo.diottanax.model.BoardState;
import com.unibo.diottanax.model.entities.Ball;
import com.unibo.diottanax.model.entities.Hole;
import com.unibo.diottanax.model.events.BallPocketed;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Concurrent variant of {@link HoleSystem} that partitions hole-containment checks
 * across a {@link Delegator} using contiguous slicing.
 */
public class ConcurrentHoleSystem extends HoleSystem {
    private final Delegator delegator;

    public ConcurrentHoleSystem(final Delegator delegator) {
        this.delegator = delegator;
    }

    @Override
    protected Set<BallPocketed> collectBallPocketedEvents(final BoardState state) {
        final var holes = state.config().holes().stream().map(Hole::toCircle).toList();
        final var task = SplittableTaskFactory.contiguous(
                state.balls(),
                batch -> collectPocketedInBatch(batch, holes),
                this::combinePartialResults
        );
        return this.delegator.execute(task);
    }

    private Set<BallPocketed> collectPocketedInBatch(final List<Ball> balls, final List<Circle> holes) {
        return balls.stream()
                .filter(ball -> isBallPocketed(ball, holes))
                .map(BallPocketed::new)
                .collect(Collectors.toSet());
    }

    private Set<BallPocketed> combinePartialResults(final List<Set<BallPocketed>> partialResults) {
        return partialResults.stream()
                .flatMap(Set::stream)
                .collect(Collectors.toSet());
    }
}
