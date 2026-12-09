package com.unibo.diottanax.core.systems.concurrent;

import com.unibo.diottanax.core.concurrency.Delegator;
import com.unibo.diottanax.core.concurrency.SplittableTaskFactory;
import com.unibo.diottanax.core.systems.BoundSystem;
import com.unibo.diottanax.model.BoardConfig;
import com.unibo.diottanax.model.BoardState;

import java.util.Objects;

/**
 * Concurrent variant of {@link BoundSystem} that partitions wall boundary clamping
 * and elastic bounce checks across a {@link Delegator} using contiguous slicing.
 */
public class ConcurrentBoundSystem extends BoundSystem {
    private final Delegator delegator;

    public ConcurrentBoundSystem(final BoardConfig config, final Delegator delegator) {
        super(config);
        this.delegator = Objects.requireNonNull(delegator, "delegator must not be null");
    }

    @Override
    public BoardState update(final BoardState state, final double deltaTime) {
        final var task = SplittableTaskFactory.mapList(
                state.balls(),
                this::constrainBall
        );
        return state.withBalls(this.delegator.execute(task));
    }
}
