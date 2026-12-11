package com.unibo.diottanax.core.concurrency;

/**
 * A single independent unit of computation producing a partial result.
 *
 * @param <R> the type of the partial result produced by this sub-task
 */
@FunctionalInterface
public interface SubTask<R> {

    /**
     * Executes this unit of work and returns its result.
     *
     * @return the computed partial result
     */
    R compute();
}
