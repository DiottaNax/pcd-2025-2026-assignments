package com.unibo.diottanax.core.concurrency;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Simple monitor coordinating a master thread and a pool of persistent threads.
 * It acts as a `barrier` for the master thread, which is blocked until all jobs
 * in the batch complete or the monitor is
 * stopped.
 */
public final class WorkerCoordinator {
    private final Lock lock;
    private final Condition jobsAvailable;
    private final Condition batchCompleted;

    private List<Runnable> currentJobs = List.of();
    private int nextJobIndex;
    private int remaining;
    private boolean stopped;

    public WorkerCoordinator() {
        this.lock = new ReentrantLock();
        this.jobsAvailable = lock.newCondition();
        this.batchCompleted = lock.newCondition();
    }

    /**
     * Dispatches a batch of jobs to the workers and blocks until all jobs in the
     * batch have completed or the monitor
     * is stopped.
     *
     * @param jobs the list of independent jobs to execute
     * @return {@code true} if all jobs completed normally, {@code false} if stopped
     *         before completion
     * @throws InterruptedException if the calling thread is interrupted while
     *                              waiting
     */
    public boolean dispatchAndAwait(final List<Runnable> jobs) throws InterruptedException {
        this.lock.lock();
        try {
            if (this.stopped) {
                return false;
            }
            if (jobs.isEmpty()) {
                return true;
            }
            this.currentJobs = jobs;
            this.nextJobIndex = 0;
            this.remaining = jobs.size();
            this.jobsAvailable.signalAll(); // Wake up any waiting workers to take jobs
            while (this.remaining > 0 && !this.stopped) {
                this.batchCompleted.await();
            }
            return this.remaining == 0;
        } finally {
            // Reset the monitor state to allow for a new batch dispatch
            this.currentJobs = List.of();
            this.nextJobIndex = 0;
            this.lock.unlock();
        }
    }

    /**
     * Blocks until a job is available in the current batch or the monitor is
     * stopped.
     *
     * @return the next unassigned job, or {@link Optional#empty()} if the monitor
     *         was stopped
     * @throws InterruptedException if the worker thread is interrupted while
     *                              waiting
     */
    public Optional<Runnable> takeNextJob() throws InterruptedException {
        this.lock.lock();
        try {
            while (!this.stopped && !this.jobsAvailable()) {
                this.jobsAvailable.await();
            }
            // Check if, after waking up, the monitor was stopped before a job could be
            // taken
            if (this.stopped) {
                return Optional.empty();
            }
            final var job = this.currentJobs.get(this.nextJobIndex++);
            return Optional.of(job);
        } finally {
            this.lock.unlock();
        }
    }

    private boolean jobsAvailable() {
        return this.nextJobIndex < this.currentJobs.size();
    }

    /**
     * Signals that a previously taken job has finished executing.
     * Wakes up the waiting master thread once the last job in the batch completes.
     */
    public void completeJob() {
        this.lock.lock();
        try {
            this.remaining--;
            if (this.remaining == 0) {
                this.batchCompleted.signal(); // Wake up the master thread waiting for all jobs to complete
            }
        } finally {
            this.lock.unlock();
        }
    }

    /**
     * Permanently stops the monitor and wakes up all waiting workers and any
     * waiting master thread.
     */
    public void stop() {
        this.lock.lock();
        try {
            this.stopped = true;
            this.currentJobs = List.of();
            this.jobsAvailable.signalAll();
            this.batchCompleted.signalAll();
        } finally {
            this.lock.unlock();
        }
    }
}
