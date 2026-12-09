package com.unibo.diottanax.core.systems.concurrent;

import com.unibo.diottanax.core.concurrency.Delegator;
import com.unibo.diottanax.core.concurrency.SplittableTaskFactory;
import com.unibo.diottanax.core.systems.MovementSystem;
import com.unibo.diottanax.model.BoardConfig;
import com.unibo.diottanax.model.BoardState;

/**
 * Concurrent variant of {@link MovementSystem} that partitions ball position and velocity updates.
 */
public class ConcurrentMovementSystem extends MovementSystem {
    private final Delegator delegator;

    public ConcurrentMovementSystem(final BoardConfig config, final Delegator delegator) {
        super(config);
        this.delegator = delegator;
    }

    @Override
    public BoardState update(final BoardState state, final double deltaTime) {
        final var task = SplittableTaskFactory.mapList(
                state.balls(),
                ball -> updateBall(ball, deltaTime)
        );
        return state.withBalls(this.delegator.execute(task));
    }
}
