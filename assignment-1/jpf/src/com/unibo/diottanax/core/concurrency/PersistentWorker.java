package com.unibo.diottanax.core.concurrency;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Persistent platform worker thread that repeatedly fetches and executes jobs
 * from a {@link BatchDispatcherMonitor} until stopped.
 */
final class PersistentWorker extends Thread {
    private static final String THREAD_NAME_PREFIX = "PersistentWorker-";
    private static final AtomicInteger threadCounter = new AtomicInteger();
    private final BatchDispatcherMonitor monitor;

    PersistentWorker(final String name, final BatchDispatcherMonitor monitor) {
        super(name);
        this.monitor = monitor;
    }

    PersistentWorker(final BatchDispatcherMonitor monitor) {
        this(THREAD_NAME_PREFIX + threadCounter.incrementAndGet(), monitor);
    }

    @Override
    public void run() {
        try {
            while (!isInterrupted()) {
                final var potentialJob = this.monitor.takeNextJob();
                if (potentialJob.isEmpty()) {
                    break;
                }
                try {
                    potentialJob.get().run();
                } finally {
                    this.monitor.completeJob();
                }
            }
        } catch (final InterruptedException e) {
            interrupt();
        }
    }
}
