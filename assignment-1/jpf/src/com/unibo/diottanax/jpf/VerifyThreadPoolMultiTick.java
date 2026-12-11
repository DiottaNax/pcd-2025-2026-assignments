package com.unibo.diottanax.jpf;

import com.unibo.diottanax.core.concurrency.SplittableTask;
import com.unibo.diottanax.core.concurrency.SubTask;
import com.unibo.diottanax.core.concurrency.ThreadPoolDelegator;

import java.util.Arrays;
import java.util.List;

/**
 * Verifies barrier reuse across 2 consecutive batches (2 workers, 3 sub-tasks):
 * no deadlocks, no data races, exact-once execution, full result visibility,
 * and clean stop.
 */
public final class VerifyThreadPoolMultiTick {

    final static int NUM_TICKS = 2;

    public static void main(final String[] args) {
        final ThreadPoolDelegator delegator = new ThreadPoolDelegator(2);

        for (int tick = 1; tick <= NUM_TICKS; tick++) {
            final int base = tick * 10; // differentiate sums based on tick number (first tick has sum 33, second tick
                                        // has sum 63)
            final int[] runCounts = new int[3];
            final int sum = delegator.execute(new SplittableTask<>() {
                @Override
                public List<SubTask<Integer>> split(final int partitions) {
                    return List.of(
                            () -> {
                                runCounts[0]++;
                                return base;
                            },
                            () -> {
                                runCounts[1]++;
                                return base + 1;
                            },
                            () -> {
                                runCounts[2]++;
                                return base + 2;
                            });
                }

                @Override
                public Integer combine(final List<Integer> results) {
                    return results.get(0) + results.get(1) + results.get(2);
                }
            });
            assert Arrays.stream(runCounts).allMatch(count -> count == 1)
                    : "Each sub-task must run exactly once: " + Arrays.toString(runCounts);
            assert sum == base * 3 + 3 : "Unexpected sum: " + sum;
        }
        delegator.stop();
    }
}
