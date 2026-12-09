package com.unibo.diottanax.core.concurrency;

import java.util.List;
import java.util.function.Function;
import java.util.stream.IntStream;

/**
 * Factory providing reusable partitioning strategies to build {@link SplittableTask} instances.
 */
public final class SplittableTaskFactory {

    private SplittableTaskFactory() {
    }

    /**
     * Creates a {@link SplittableTask} using strided index partitioning over {@code [0, size)}.
     * <p>
     * Partition {@code p} out of {@code k} processes indices {@code p, p + k, p + 2k, ... < size},
     * naturally balancing workloads whose cost varies with index (such as triangular pair comparisons).
     * </p>
     *
     * @param size               total number of indices to cover (must be non-negative)
     * @param partitionProcessor function computing a partial result from a partition's index stream
     * @param combiner           function combining all partial results into the final result
     * @param <R>                the result type
     * @return a strided {@link SplittableTask}
     */
    public static <R> SplittableTask<R> strided(
            final int size,
            final Function<IntStream, R> partitionProcessor,
            final Function<List<R>, R> combiner
    ) {
        if (size < 0) {
            throw new IllegalArgumentException("size must be non-negative");
        }
        return new SplittableTask<>() {
            @Override
            public List<SubTask<R>> split(final int partitions) {
                validatePartitions(partitions);
                if (size == 0) {
                    return List.of();
                }
                final int effectivePartitions = Math.min(partitions, size);
                return IntStream.range(0, effectivePartitions)
                        .<SubTask<R>>mapToObj(p ->
                                () -> partitionProcessor.apply(
                                        // Cyclic partitioning: p, p + k, p + 2k, ...
                                        IntStream.iterate(p, i -> i < size, i -> i + effectivePartitions)
                                )
                        )
                        .toList();
            }

            @Override
            public R combine(final List<R> results) {
                return combiner.apply(results);
            }
        };
    }

    /**
     * Creates a {@link SplittableTask} using balanced contiguous slicing ({@link List#subList}) over the given list of
     * elements.
     *
     * @param items              the list of elements to partition
     * @param partitionProcessor function computing a partial result from a chunk
     * @param combiner           function combining all partial results in partition order
     * @param <T>                the element type
     * @param <R>                the result type
     * @return a contiguous-chunk {@link SplittableTask}
     */
    public static <T, R> SplittableTask<R> contiguous(
            final List<T> items,
            final Function<List<T>, R> partitionProcessor,
            final Function<List<R>, R> combiner
    ) {
        return new SplittableTask<>() {
            @Override
            public List<SubTask<R>> split(final int partitions) {
                validatePartitions(partitions);
                final int size = items.size();
                if (size == 0) {
                    return List.of();
                }
                final int effectivePartitions = Math.min(partitions, size);
                return IntStream.range(0, effectivePartitions)
                        .<SubTask<R>>mapToObj(p -> {
                            final int start = (int) (((long) p * size) / effectivePartitions);
                            final int end = (int) (((long) (p + 1) * size) / effectivePartitions);
                            final List<T> slice = items.subList(start, end);
                            return () -> partitionProcessor.apply(slice);
                        })
                        .toList();
            }

            @Override
            public R combine(final List<R> results) {
                return combiner.apply(results);
            }
        };
    }

    /**
     * Creates a {@link SplittableTask} that maps each element of {@code items} using {@code mapper} over contiguous
     * partitions and flattens the results back in original order.
     *
     * @param items  the list of input elements
     * @param mapper element per element transformation
     * @param <T>    the input element type
     * @param <R>    the output element type
     * @return a list-mapping {@link SplittableTask}
     */
    public static <T, R> SplittableTask<List<R>> mapList(
            final List<T> items,
            final Function<T, R> mapper
    ) {
        return contiguous(
                items,
                chunk -> chunk.stream().map(mapper).toList(),
                partialLists -> partialLists.stream().flatMap(List::stream).toList()
        );
    }

    private static void validatePartitions(final int partitions) {
        if (partitions <= 0) {
            throw new IllegalArgumentException("partitions must be strictly positive");
        }
    }
}
