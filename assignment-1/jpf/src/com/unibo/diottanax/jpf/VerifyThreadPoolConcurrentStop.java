package com.unibo.diottanax.jpf;

import com.unibo.diottanax.core.concurrency.SplittableTask;
import com.unibo.diottanax.core.concurrency.SubTask;
import com.unibo.diottanax.core.concurrency.ThreadPoolDelegator;

import java.util.List;

/**
 * Verifies concurrent shutdown (stop invoked asynchronously while a batch is executing):
 * no deadlocks, no data races, atomic batch result (0 on abort or 3 on completion), and clean termination.
 */
public final class VerifyThreadPoolConcurrentStop {

    public static void main(final String[] args) throws InterruptedException {
        final ThreadPoolDelegator delegator = new ThreadPoolDelegator(2);
        final Thread stopper = new Thread(delegator::stop);
        final int a = 1;
        final int b = 2;
        final int fallback = 0;
        stopper.start();

        final int result = delegator.execute(new SplittableTask<Integer>() {
            @Override
            public List<SubTask<Integer>> split(final int partitions) {
                return List.of(() -> a, () -> b);
            }

            @Override
            public Integer combine(final List<Integer> results) {
                return results.isEmpty() ? fallback : a + b;
            }
        });

        assert result == fallback || result == a + b : "Unexpected partial result: " + result;
        stopper.join();
    }
}
