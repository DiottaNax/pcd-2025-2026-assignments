package com.unibo.diottanax.benchmark;

import java.util.Arrays;
import java.util.Locale;

/**
 * Immutable aggregate metrics collected from a single benchmark configuration run.
 *
 * @author agy
 */
public record BenchmarkResult(
        int balls,
        String delegator,
        String pipeline,
        int threads,
        double avgMs,
        double medianMs,
        double minMs,
        double maxMs,
        double fps,
        double speedup
) {
    /**
     * Computes aggregate timing statistics from raw per-tick durations in milliseconds.
     *
     * @param baselineAvgMs sequential baseline average in ms, or non-positive if this result is the baseline
     */
    public static BenchmarkResult fromSamples(
            final int balls,
            final String delegator,
            final String pipeline,
            final int threads,
            final double[] rawSamplesMs,
            final double baselineAvgMs
    ) {
        final double[] sorted = Arrays.copyOf(rawSamplesMs, rawSamplesMs.length);
        Arrays.sort(sorted);
        final double avg = Arrays.stream(sorted).average().orElse(0.0);
        final int mid = sorted.length / 2;
        final double median = sorted.length % 2 == 0
                ? (sorted[mid - 1] + sorted[mid]) / 2.0
                : sorted[mid];
        final double min = sorted[0];
        final double max = sorted[sorted.length - 1];
        final double fps = avg > 0.0 ? 1000.0 / avg : 0.0;
        final double speedup = baselineAvgMs > 0.0 ? baselineAvgMs / avg : 1.0;
        return new BenchmarkResult(balls, delegator, pipeline, threads, avg, median, min, max, fps, speedup);
    }

    /**
     * Formats this result as a human-readable console summary line.
     */
    public String formatSummary() {
        return String.format(
                Locale.ROOT,
                "  %-10s | %-10s | %2d threads | avg: %7.3f ms | median: %7.3f ms | min: %7.3f ms | max: %7.3f ms | %7.1f FPS | speedup: %5.2fx",
                this.delegator, this.pipeline, this.threads,
                this.avgMs, this.medianMs, this.minMs, this.maxMs, this.fps, this.speedup
        );
    }

    /**
     * Formats this result as a single CSV row (using {@link Locale#ROOT} decimal separators).
     */
    public String toCsvRow() {
        return String.format(
                Locale.ROOT,
                "%d,%s,%s,%d,%.4f,%.4f,%.4f,%.4f,%.2f,%.3f",
                this.balls, this.delegator, this.pipeline, this.threads,
                this.avgMs, this.medianMs, this.minMs, this.maxMs, this.fps, this.speedup
        );
    }
}
