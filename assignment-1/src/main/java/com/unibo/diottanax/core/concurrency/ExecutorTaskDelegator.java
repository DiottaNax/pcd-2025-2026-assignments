package com.unibo.diottanax.core.concurrency;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

/**
 * {@link Delegator} implementation backed by the Java Executor Framework
 */
public final class ExecutorTaskDelegator implements Delegator {
    private final int numWorkers;
    private final ExecutorService executor;

    /**
     * Creates a task-based delegator with a fixed thread pool sized to available CPU cores.
     */
    public ExecutorTaskDelegator() {
        this(Runtime.getRuntime().availableProcessors());
    }

    /**
     * Creates a task-based delegator backed by a fixed thread pool of {@code numWorkers} platform threads.
     *
     * @param numWorkers number of worker threads in the executor pool
     */
    public ExecutorTaskDelegator(final int numWorkers) {
        if (numWorkers <= 0) {
            throw new IllegalArgumentException("numWorkers must be strictly positive");
        }
        this.numWorkers = numWorkers;
        this.executor = Executors.newFixedThreadPool(numWorkers, namedThreadFactory());
    }

    private static ThreadFactory namedThreadFactory() {
        final var counter = new AtomicInteger(0);
        return runnable -> new Thread(runnable, "executor-worker-" + counter.getAndIncrement());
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
        final var callables = this.callableSubtasks(task);
        return this.executeCallables(callables, task::combine);
    }

    private <R> List<Callable<R>> callableSubtasks(final SplittableTask<R> task) {
        return task.split(this.numWorkers).stream()
                .<Callable<R>>map(subTask -> subTask::compute)
                .toList();
    }

    private <R> R executeCallables(final List<Callable<R>> callables, final Function<List<R>, R> combiner) {
        try {
            final List<Future<R>> futures = this.executor.invokeAll(callables);
            final List<R> results = new ArrayList<>(futures.size());
            // For some reason you cannot map with a method that throws a checked exception.
            // This would be the declarative line:
            // futures.stream().map(Future::get).forEach(results::add);
            for (final Future<R> future : futures) {
                results.add(future.get());
            }
            return combiner.apply(results);
        } catch (final InterruptedException e) {
            Thread.currentThread().interrupt();
            return combiner.apply(List.of());
        } catch (final RejectedExecutionException | CancellationException e) {
            return combiner.apply(List.of());
        } catch (final ExecutionException e) {
            throw new IllegalStateException("Sub-task execution failed", e.getCause());
        }
    }

    @Override
    public void stop() {
        this.executor.shutdownNow();
    }
}
