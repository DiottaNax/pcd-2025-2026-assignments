package com.unibo.diottanax.core.concurrency;

import com.unibo.diottanax.utils.Stoppable;

/**
 * Execution strategy that runs a {@link SplittableTask} in a blocking way.
 */
public interface Delegator extends Stoppable {

    /**
     * Splits the given task, executes its sub-tasks, blocks until all of them complete,
     * and returns the combined result.
     *
     * @param task the splittable task to execute
     * @param <R>  the result type
     * @return the combined result of all sub-tasks
     */
    <R> R execute(SplittableTask<R> task);
}
