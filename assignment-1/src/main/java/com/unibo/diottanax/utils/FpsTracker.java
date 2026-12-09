package com.unibo.diottanax.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;

import static java.util.concurrent.TimeUnit.SECONDS;

/**
 * Tracks frame-per-second (FPS) samples over one-second windows and computes aggregate statistics.
 */
public final class FpsTracker {
    private final Stopwatch stopwatch = new Stopwatch();
    private final List<Long> samples = new ArrayList<>();
    private long frameCount;

    /**
     * Resets the current sampling window and clears all collected FPS samples.
     */
    public void reset() {
        this.stopwatch.reset();
        this.samples.clear();
        this.frameCount = 0L;
    }

    /**
     * Records a completed frame. When at least one second has elapsed since the start of the
     * current window, stores the measured FPS sample and returns it.
     *
     * @return the newly sampled FPS if the one-second window elapsed, or empty otherwise
     */
    public OptionalLong recordFrame() {
        this.frameCount++;
        final double elapsedSeconds = this.stopwatch.elapsedTime(SECONDS);
        if (elapsedSeconds >= 1.0) {
            final long fps = Math.round(this.frameCount / elapsedSeconds);
            this.samples.add(fps);
            this.frameCount = 0L;
            this.stopwatch.reset();
            return OptionalLong.of(fps);
        }
        return OptionalLong.empty();
    }

    /**
     * Computes aggregate FPS statistics across all collected samples.
     *
     * @return an {@link Optional} containing the {@link Summary}, or empty if no samples were collected
     */
    public Optional<Summary> summary() {
        if (this.samples.isEmpty()) {
            return Optional.empty();
        }
        final List<Long> sorted = this.samples.stream().sorted().toList();
        final double average = sorted.stream().mapToLong(Long::longValue).average().orElse(0.0);
        final long min = sorted.getFirst();
        final long max = sorted.getLast();
        final int mid = sorted.size() / 2;
        final double median = sorted.size() % 2 == 0
                ? (sorted.get(mid - 1) + sorted.get(mid)) / 2.0
                : sorted.get(mid);
        return Optional.of(new Summary(average, median, min, max, sorted.size()));
    }

    public record Summary(double average, double median, long min, long max, int sampleCount) {
        @Override
        public String toString() {
            return String.format(
                    "Avg FPS: %.1f | Median FPS: %.1f | Min FPS: %d | Max FPS: %d (%d samples)",
                    this.average, this.median, this.min, this.max, this.sampleCount
            );
        }
    }
}
