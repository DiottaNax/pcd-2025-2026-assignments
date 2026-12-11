package com.unibo.diottanax.core.concurrency;

import com.unibo.diottanax.utils.Logger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;

/**
 * {@link Delegator} implementation backed by a fixed pool of persistent platform threads.
 */
public final class ThreadPoolDelegator implements Delegator {
    private final int numWorkers;
    private final BatchDispatcherMonitor monitor;
    private final List<PersistentWorker> workers;

    /**
     * Creates a delegator with a number of persistent platform threads equal to available CPU cores.
     */
    public ThreadPoolDelegator() {
        this(Runtime.getRuntime().availableProcessors());
    }

    /**
     * Creates and starts a fixed pool of {@code numWorkers} persistent platform threads.
     *
     * @param numWorkers number of worker threads (must be strictly positive)
     */
    public ThreadPoolDelegator(final int numWorkers) {
        if (numWorkers <= 0) {
            throw new IllegalArgumentException("numWorkers must be strictly positive");
        }
        this.numWorkers = numWorkers;
        this.monitor = new BatchDispatcherMonitor();
        this.workers = IntStream.range(0, numWorkers)
                .mapToObj(i -> "pool-worker-" + i)
                .map(name -> new PersistentWorker(name, this.monitor))
                .toList();
        this.workers.forEach(Thread::start);
    }

    @Override
    public <R> R execute(final SplittableTask<R> task) {
        final List<SubTask<R>> subTasks = task.split(this.numWorkers);
        if (subTasks.isEmpty()) {
            return task.combine(List.of());
        }
        if (subTasks.size() == 1) {
            return subTasks.getFirst().compute();
        }
        final List<R> results = new ArrayList<>(Collections.nCopies(subTasks.size(), null));
        final List<Runnable> jobs = IntStream.range(0, subTasks.size())
                .<Runnable>mapToObj(i ->
                        () -> results.set(i, subTasks.get(i).compute())
                )
                .toList();
        return this.delegateJobs(jobs) ? task.combine(results) : task.combine(List.of());
    }

    /**
     * Delegates the given jobs to the worker threads and blocks until all of them complete or the delegator is stopped.
     *
     * @param jobs the list of jobs to execute
     * @return {@code true} if all jobs completed successfully, {@code false} if the delegator was stopped
     */
    private boolean delegateJobs(final List<Runnable> jobs) {
        try {
            return this.monitor.dispatchAndAwait(jobs);
        } catch (final InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    @Override
    public void stop() {
        this.workers.forEach(Thread::interrupt);
        this.monitor.stop();
        Logger.info("ThreadPoolDelegator stopped gracefully");
    }
}
