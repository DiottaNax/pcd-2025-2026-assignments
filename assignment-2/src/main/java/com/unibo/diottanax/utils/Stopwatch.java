package com.unibo.diottanax.utils;

import java.util.concurrent.TimeUnit;

/**
 * A simple stopwatch that measures elapsed time in nanoseconds.
 */
public class Stopwatch {
    private long startTime;

    public Stopwatch() {
        this.startTime = System.nanoTime();
    }

    public void reset() {
        this.startTime = System.nanoTime();
    }


    public long elapsedNanos() {
        return System.nanoTime() - startTime;
    }

    /**
     * Returns the elapsed time since the stopwatch was started or last reset, in the specified time unit.
     *
     * @param unit the time unit to convert the elapsed time to
     * @return the elapsed time in the specified time unit
     * @throws IllegalArgumentException if the specified time unit is not supported
     */
    public double elapsedTime(final TimeUnit unit) {
        final var elapsedNanos = elapsedNanos();
        return switch (unit) {
            case NANOSECONDS -> elapsedNanos;
            case MICROSECONDS -> elapsedNanos / 1_000.0;
            case MILLISECONDS -> elapsedNanos / 1_000_000.0;
            case SECONDS -> elapsedNanos / 1_000_000_000.0;
            default -> throw new IllegalArgumentException("Unsupported time unit: " + unit);
        };
    }
}
