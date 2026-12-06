package com.unibo.diottanax.core.systems;

import com.unibo.diottanax.model.BoardState;
import com.unibo.diottanax.utils.Logger;
import com.unibo.diottanax.utils.Stopwatch;

import static java.util.concurrent.TimeUnit.SECONDS;

/**
 * A {@link GameSystem} wrapper that benchmarks the execution time of the underlying system.
 * It logs the average and maximum execution time once per second using the system's class name.
 * Logs a warning whenever the average execution time exceeds {@value BenchmarkedGameSystem#WARNING_THRESHOLD_MS} ms.
 */
public final class BenchmarkedGameSystem implements GameSystem {
    /**
     * The threshold in milliseconds for logging a warning if the average execution time exceeds this value.
     */
    public static final double WARNING_THRESHOLD_MS = 1.0;
    private final GameSystem delegate;
    private final Stopwatch globalStopwatch = new Stopwatch();
    private long totalNanos;
    private long maxNanos;
    private long calls;

    public BenchmarkedGameSystem(GameSystem delegate) {
        this.delegate = delegate;
    }

    @Override
    public BoardState update(final BoardState state, final double deltaTime) {
        final var stepStopwatch = new Stopwatch();
        final var updatedState = delegate.update(state, deltaTime);
        final long elapsedNanos = stepStopwatch.elapsedNanos();
        this.totalNanos += elapsedNanos;
        if (elapsedNanos > this.maxNanos) {
            this.maxNanos = elapsedNanos;
        }
        this.calls++;
        if (this.globalStopwatch.elapsedTime(SECONDS) >= 1.0) {
            this.logWarningIfNeeded();
            this.totalNanos = 0L;
            this.maxNanos = 0L;
            this.calls = 0L;
            this.globalStopwatch.reset();
        }
        return updatedState;
    }

    private void logWarningIfNeeded() {
        final double avgMs = (this.totalNanos / (double) this.calls) / 1_000_000d;
        final double maxMs = this.maxNanos / 1_000_000.0;
        final String name = this.delegate.getClass().getSimpleName();
        final String message = String.format("%s -> avg: %.3f ms | max: %.3f ms", name, avgMs, maxMs);
        if (avgMs > WARNING_THRESHOLD_MS) {
            Logger.warning(message + " - performance improvement required!");
        } else {
            Logger.info(message);
        }
    }

    private void updateMax(final long elapsedNanos) {
        if (elapsedNanos > this.maxNanos) {
            this.maxNanos = elapsedNanos;
        }
    }
}
