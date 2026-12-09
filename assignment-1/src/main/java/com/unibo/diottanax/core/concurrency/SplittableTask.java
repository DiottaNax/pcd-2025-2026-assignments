package com.unibo.diottanax.core.concurrency;

import java.util.List;

/**
 * A unit of work that can be split into independent {@link SubTask} partitions
 * and whose partial results can be combined into a single final result.
 *
 * @param <R> the type of both partial and combined results
 */
public interface SplittableTask<R> {

    /**
     * Splits this task into up to {@code partitions} independent sub-tasks.
     *
     * @param partitions the target number of partitions (must be strictly positive)
     * @return the list of independent sub-tasks to execute
     */
    List<SubTask<R>> split(int partitions);

    /**
     * Splits this task using the number of available CPU processors as the target partition count.
     *
     * @return the list of independent sub-tasks to execute
     */
    default List<SubTask<R>> split() {
        return split(Runtime.getRuntime().availableProcessors());
    }

    /**
     * Combines the partial results produced by the sub-tasks into a single final result.
     *
     * @param results the partial results in partition order
     * @return the combined result
     */
    R combine(List<R> results);
}
