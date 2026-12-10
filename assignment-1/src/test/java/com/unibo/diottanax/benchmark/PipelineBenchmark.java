package com.unibo.diottanax.benchmark;

import com.unibo.diottanax.core.concurrency.Delegator;
import com.unibo.diottanax.core.concurrency.ExecutorTaskDelegator;
import com.unibo.diottanax.core.concurrency.ThreadPoolDelegator;
import com.unibo.diottanax.core.input.MonitoredCommandQueue;
import com.unibo.diottanax.core.systems.GameSystem;
import com.unibo.diottanax.core.systems.PipelineFactory;
import com.unibo.diottanax.model.BoardState;
import com.unibo.diottanax.utils.Stopwatch;

import java.util.function.Function;
import java.util.function.IntFunction;

import static java.util.concurrent.TimeUnit.MILLISECONDS;

/**
 * Executes headless, fixed-timestep measurements on a {@link GameSystem} pipeline,
 * managing JIT warmup, delegator lifecycle, and a blackhole checksum.
 *
 * @author agy
 */
public final class PipelineBenchmark {
    private final double fixedDeltaTimeSeconds;
    private double blackholeChecksum;

    public PipelineBenchmark(final double fixedDeltaTimeSeconds) {
        this.fixedDeltaTimeSeconds = fixedDeltaTimeSeconds;
    }

    /**
     * Pre-warms the JVM JIT compiler across sequential, thread-pool, and executor code paths
     * before starting timed measurements.
     */
    public void warmupJvm(final BoardState warmupState, final int warmupThreads) {
        final GameSystem sequential = createPipeline(PipelineFactory.sequential(false), warmupState);
        runTicks(sequential, warmupState, 200);

        runWarmupWithDelegator(new ThreadPoolDelegator(warmupThreads), warmupState, 100);
        runWarmupWithDelegator(new ExecutorTaskDelegator(warmupThreads), warmupState, 100);
    }

    /**
     * Benchmarks the sequential simulation pipeline for the given scenario.
     */
    public BenchmarkResult runSequential(final BenchmarkScenario scenario, final BoardState initialState) {
        final GameSystem pipeline = createPipeline(PipelineFactory.sequential(false), initialState);
        final double[] samplesMs = measure(pipeline, initialState, scenario.warmupTicks(), scenario.measuredTicks());
        return BenchmarkResult.fromSamples(
                scenario.smallBalls(), "Sequential", "sequential", 1, samplesMs, -1.0
        );
    }

    /**
     * Benchmarks a concurrent simulation pipeline backed by a freshly created {@link Delegator},
     * shutting down the delegator cleanly after measurement.
     */
    public BenchmarkResult runConcurrent(
            final BenchmarkScenario scenario,
            final BoardState initialState,
            final double baselineAvgMs,
            final String delegatorName,
            final String pipelineMode,
            final int threads,
            final IntFunction<Delegator> delegatorFactory,
            final Function<Delegator, PipelineFactory> pipelineFactoryBuilder
    ) {
        final Delegator delegator = delegatorFactory.apply(threads);
        try {
            final GameSystem pipeline = createPipeline(pipelineFactoryBuilder.apply(delegator), initialState);
            final double[] samplesMs = measure(pipeline, initialState, scenario.warmupTicks(), scenario.measuredTicks());
            return BenchmarkResult.fromSamples(
                    scenario.smallBalls(), delegatorName, pipelineMode, threads, samplesMs, baselineAvgMs
            );
        } finally {
            delegator.stop();
        }
    }

    /**
     * Returns the accumulated blackhole checksum to prevent dead-code elimination.
     */
    public double blackholeChecksum() {
        return this.blackholeChecksum;
    }

    private void runWarmupWithDelegator(final Delegator delegator, final BoardState warmupState, final int ticks) {
        try {
            final GameSystem pipeline = createPipeline(PipelineFactory.fullyConcurrent(delegator, false), warmupState);
            runTicks(pipeline, warmupState, ticks);
        } finally {
            delegator.stop();
        }
    }

    private GameSystem createPipeline(final PipelineFactory factory, final BoardState state) {
        return factory.create(state.config(), new MonitoredCommandQueue(1));
    }

    private double[] measure(
            final GameSystem pipeline,
            final BoardState initialState,
            final int warmupTicks,
            final int measuredTicks
    ) {
        runTicks(pipeline, initialState, warmupTicks);
        // Reset to the exact same initial state after warmup so measured ticks are identical across runs
        BoardState state = initialState;
        final double[] samplesMs = new double[measuredTicks];
        final var stopwatch = new Stopwatch();
        for (int i = 0; i < measuredTicks; i++) {
            stopwatch.reset();
            state = pipeline.update(state, this.fixedDeltaTimeSeconds);
            samplesMs[i] = stopwatch.elapsedTime(MILLISECONDS);
        }
        recordBlackhole(state);
        return samplesMs;
    }

    private void runTicks(final GameSystem pipeline, final BoardState initialState, final int ticks) {
        BoardState state = initialState;
        for (int i = 0; i < ticks; i++) {
            state = pipeline.update(state, this.fixedDeltaTimeSeconds);
        }
        recordBlackhole(state);
    }

    private void recordBlackhole(final BoardState state) {
        if (!state.balls().isEmpty()) {
            this.blackholeChecksum += state.balls().getFirst().position().x();
        }
    }
}
