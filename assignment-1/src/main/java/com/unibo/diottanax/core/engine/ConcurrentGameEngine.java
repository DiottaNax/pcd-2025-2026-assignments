package com.unibo.diottanax.core.engine;

import com.unibo.diottanax.core.concurrency.Delegator;
import com.unibo.diottanax.core.concurrency.ThreadPoolDelegator;
import com.unibo.diottanax.core.systems.PipelineFactory;
import com.unibo.diottanax.model.BoardState;
import com.unibo.diottanax.view.GameView;

/**
 * {@link GameEngine} implementation that delegates the execution of compute-intensive pipeline stages to a pluggable
 * concurrent {@link Delegator}.
 */
public class ConcurrentGameEngine extends BaseGameEngine {
    private final Delegator delegator;

    /**
     * Creates a concurrent engine backed by a default {@link ThreadPoolDelegator}.
     */
    public ConcurrentGameEngine(final BoardState initialState, final GameView view) {
        this(initialState, view, new ThreadPoolDelegator());
    }

    /**
     * Creates a concurrent engine backed by the given {@link Delegator}
     * (e.g., platform-thread pool or Executor-based delegator).
     */
    public ConcurrentGameEngine(final BoardState initialState, final GameView view, final Delegator delegator) {
        super(initialState, view, PipelineFactory.concurrent(delegator));
        this.delegator = delegator;
    }

    @Override
    public synchronized void stop() {
        super.stop();
        this.delegator.stop();
    }
}
