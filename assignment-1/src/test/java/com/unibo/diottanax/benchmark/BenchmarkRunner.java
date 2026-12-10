package com.unibo.diottanax.benchmark;

import com.unibo.diottanax.core.concurrency.Delegator;
import com.unibo.diottanax.core.concurrency.ExecutorTaskDelegator;
import com.unibo.diottanax.core.concurrency.ThreadPoolDelegator;
import com.unibo.diottanax.core.systems.PipelineFactory;
import com.unibo.diottanax.model.BoardState;

import java.io.IOException;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Function;
import java.util.function.IntFunction;

/**
 * Entry point for running the full headless benchmark suite across board sizes,
 * concurrency strategies, pipeline modes, and worker thread counts, exporting
 * results to CSV.
 *
 * @author agy
 */
public final class BenchmarkRunner {
    private static final long RANDOM_SEED = 42L;
    private static final double INITIAL_BALL_SPEED = 500.0;
    private static final double FIXED_DELTA_TIME_SECONDS = 1.0 / 60.0;
    private static final Path DEFAULT_OUTPUT_CSV = Path.of("doc", "data", "benchmark.csv");

    private BenchmarkRunner() {
    }

    public static void main(final String[] args) throws IOException {
        final Path outputCsv = args.length > 0 ? Path.of(args[0]) : DEFAULT_OUTPUT_CSV;
        final int logicalCores = Runtime.getRuntime().availableProcessors();
        final List<Integer> threadCounts = buildThreadCounts(logicalCores);
        final List<BenchmarkScenario> scenarios = BenchmarkScenario.defaultScenarios();
        System.out.printf(
                Locale.ROOT,
                "Running headless benchmark (logical cores: %d, thread counts: %s)%n",
                logicalCores, threadCounts
        );
        final var benchmark = new PipelineBenchmark(FIXED_DELTA_TIME_SECONDS);
        final BoardState warmupState = scenarios.getFirst().createMovingInitialState(RANDOM_SEED, INITIAL_BALL_SPEED);
        System.out.println("Warming up JVM (JIT compilation across all pipelines)...");
        benchmark.warmupJvm(warmupState, Math.min(4, logicalCores));
        final List<BenchmarkResult> results = runAllScenarios(benchmark, scenarios, threadCounts);
        CsvBenchmarkExporter.export(outputCsv, results);
        System.out.printf(
                Locale.ROOT,
                "%nSaved %d rows to %s (checksum=%.3f)%n",
                results.size(), outputCsv.toAbsolutePath(), benchmark.blackholeChecksum()
        );
    }

    private static List<BenchmarkResult> runAllScenarios(
            final PipelineBenchmark benchmark,
            final List<BenchmarkScenario> scenarios,
            final List<Integer> threadCounts
    ) {
        final var delegators = List.of(
                new DelegatorSpec("ThreadPool", ThreadPoolDelegator::new),
                new DelegatorSpec("Executor", ExecutorTaskDelegator::new)
        );
        final var pipelineModes = List.of(
                new PipelineMode(
                        "selective",
                        delegator -> PipelineFactory.concurrent(delegator, false)),
                new PipelineMode("full",
                        delegator -> PipelineFactory.fullyConcurrent(delegator, false))
        );
        final List<BenchmarkResult> results = new ArrayList<>();
        for (final BenchmarkScenario scenario : scenarios) {
            final BoardState initialState = scenario.createMovingInitialState(RANDOM_SEED, INITIAL_BALL_SPEED);
            System.out.printf(
                    Locale.ROOT,
                    "%n=== Board: %d small balls (%d warmup, %d measured ticks) ===%n",
                    scenario.smallBalls(), scenario.warmupTicks(), scenario.measuredTicks()
            );
            final BenchmarkResult baseline = benchmark.runSequential(scenario, initialState);
            recordAndPrint(results, baseline);
            for (final int threads : threadCounts) {
                for (final DelegatorSpec delegator : delegators) {
                    for (final PipelineMode mode : pipelineModes) {
                        final BenchmarkResult result = benchmark.runConcurrent(
                                scenario, initialState, baseline.avgMs(),
                                delegator.name(), mode.name(), threads,
                                delegator.factory(), mode.builder()
                        );
                        recordAndPrint(results, result);
                    }
                }
            }
        }
        return results;
    }

    private static void recordAndPrint(final List<BenchmarkResult> results, final BenchmarkResult result) {
        results.add(result);
        System.out.println(result.formatSummary());
    }

    private static List<Integer> buildThreadCounts(final int logicalCores) {
        final Set<Integer> counts = new TreeSet<>();
        for (int t = 1; t <= logicalCores; t *= 2) {
            counts.add(t);
        }
        if (logicalCores > 2) {
            counts.add(logicalCores / 2);
            counts.add(logicalCores - 1); // Useful because some threads are already busy with other tasks (e.g., EDT)
        }
        counts.add(logicalCores);
        counts.add(logicalCores * 2); // Useful for testing context-switching overhead
        return List.copyOf(counts);
    }

    private record DelegatorSpec(String name, IntFunction<Delegator> factory) {
    }

    private record PipelineMode(String name, Function<Delegator, PipelineFactory> builder) {
    }
}
