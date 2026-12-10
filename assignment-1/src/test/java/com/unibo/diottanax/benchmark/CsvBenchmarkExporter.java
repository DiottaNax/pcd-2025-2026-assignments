package com.unibo.diottanax.benchmark;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Exports {@link BenchmarkResult} records to a CSV file suitable for direct inclusion in reports.
 *
 * @author agy
 */
public final class CsvBenchmarkExporter {
    private static final String CSV_HEADER =
            "balls,delegator,pipeline,threads,avg_ms,median_ms,min_ms,max_ms,fps,speedup";

    private CsvBenchmarkExporter() {
    }

    /**
     * Writes all benchmark results to {@code outputPath}, creating parent directories if needed.
     */
    public static void export(final Path outputPath, final List<BenchmarkResult> results) throws IOException {
        if (outputPath.getParent() != null) {
            Files.createDirectories(outputPath.getParent());
        }
        final var content = new StringBuilder();
        content.append(CSV_HEADER).append('\n');
        for (final BenchmarkResult result : results) {
            content.append(result.toCsvRow()).append('\n');
        }
        Files.writeString(outputPath, content.toString());
    }
}
