package com.unibo.diottanax.core.engine;

import com.unibo.diottanax.core.concurrency.ExecutorTaskDelegator;
import com.unibo.diottanax.model.BoardState;
import com.unibo.diottanax.view.GameView;

/**
 * {@link GameEngine} implementation using the task-based approach backed by the
 * Java Executor Framework ({@link ExecutorTaskDelegator}).
 */
public class TaskBasedGameEngine extends ConcurrentGameEngine {

    /**
     * Creates a task-based concurrent engine backed by an {@link ExecutorTaskDelegator}
     * sized to available CPU cores.
     */
    public TaskBasedGameEngine(final BoardState initialState, final GameView view) {
        super(initialState, view, new ExecutorTaskDelegator());
    }

    /**
     * Creates a task-based concurrent engine backed by an {@link ExecutorTaskDelegator}
     * with the specified number of worker threads.
     */
    public TaskBasedGameEngine(final BoardState initialState, final GameView view, final int numWorkers) {
        super(initialState, view, new ExecutorTaskDelegator(numWorkers));
    }
}
