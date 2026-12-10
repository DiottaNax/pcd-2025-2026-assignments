package com.unibo.diottanax.core.systems;

import com.unibo.diottanax.core.concurrency.Delegator;
import com.unibo.diottanax.core.input.CommandQueue;
import com.unibo.diottanax.core.systems.concurrent.ConcurrentBoundSystem;
import com.unibo.diottanax.core.systems.concurrent.ConcurrentCollisionDetectionSystem;
import com.unibo.diottanax.core.systems.concurrent.ConcurrentHoleSystem;
import com.unibo.diottanax.core.systems.concurrent.ConcurrentMovementSystem;
import com.unibo.diottanax.model.BoardConfig;

/**
 * Factory responsible for assembling the simulation {@link GameSystem} pipeline given the immutable board configuration
 * and the engine's {@link CommandQueue}.
 */
@FunctionalInterface
public interface PipelineFactory {

    /**
     * Returns a factory for the standard sequential simulation pipeline (benchmarked).
     *
     * @return a sequential {@link PipelineFactory}
     */
    static PipelineFactory sequential() {
        return sequential(true);
    }

    /**
     * Returns a factory for the standard sequential simulation pipeline.
     *
     * @param benchmarked whether to print each stage's execution info
     * @return a sequential {@link PipelineFactory}
     */
    static PipelineFactory sequential(final boolean benchmarked) {
        return (config, queue) -> compose(
                benchmarked,
                new ClearEventsSystem(),
                new InputSystem(queue),
                new MovementSystem(config),
                new HoleSystem(),
                new CollisionDetectionSystem(),
                new CollisionResolutionSystem(),
                new BoundSystem(config),
                new RulesSystem()
        );
    }

    /**
     * Returns a factory for the selectively concurrent simulation pipeline (benchmarked), parallelizing only the
     * O(N^2) collision detection stage on the given {@link Delegator}.
     *
     * @param delegator the concurrent task delegator used by parallel systems
     * @return a selectively concurrent {@link PipelineFactory}
     */
    static PipelineFactory concurrent(final Delegator delegator) {
        return concurrent(delegator, true);
    }

    /**
     * Returns a factory for the selectively concurrent simulation pipeline, parallelizing only the O(N^2) collision
     * detection stage on the given {@link Delegator}.
     *
     * @param delegator   the concurrent task delegator used by parallel systems
     * @param benchmarked whether to print each stage's execution info
     * @return a selectively concurrent {@link PipelineFactory}
     */
    static PipelineFactory concurrent(final Delegator delegator, final boolean benchmarked) {
        return (config, queue) -> compose(
                benchmarked,
                new ClearEventsSystem(),
                new InputSystem(queue),
                new MovementSystem(config),
                new HoleSystem(),
                new ConcurrentCollisionDetectionSystem(delegator),
                new CollisionResolutionSystem(),
                new BoundSystem(config),
                new RulesSystem()
        );
    }

    /**
     * Returns a factory for the fully concurrent simulation pipeline (benchmarked), parallelizing all data-parallel
     * stages (movement, hole detection, collision detection, and bounds) on the given {@link Delegator}.
     *
     * @param delegator the concurrent task delegator used by parallel systems
     * @return a fully concurrent {@link PipelineFactory}
     */
    static PipelineFactory fullyConcurrent(final Delegator delegator) {
        return fullyConcurrent(delegator, true);
    }

    /**
     * Returns a factory for the fully concurrent simulation pipeline, parallelizing all data-parallel stages
     * (movement, hole detection, collision detection, and bounds) on the given {@link Delegator}.
     *
     * @param delegator   the concurrent task delegator used by parallel systems
     * @param benchmarked whether to print each stage's execution info
     * @return a fully concurrent {@link PipelineFactory}
     */
    static PipelineFactory fullyConcurrent(final Delegator delegator, final boolean benchmarked) {
        return (config, queue) -> compose(
                benchmarked,
                new ClearEventsSystem(),
                new InputSystem(queue),
                new ConcurrentMovementSystem(config, delegator),
                new ConcurrentHoleSystem(delegator),
                new ConcurrentCollisionDetectionSystem(delegator),
                new CollisionResolutionSystem(),
                new ConcurrentBoundSystem(config, delegator),
                new RulesSystem()
        );
    }

    private static GameSystem compose(final boolean benchmarked, final GameSystem... systems) {
        return benchmarked
                ? GameSystem.composeBenchmarkedPipeline(systems)
                : GameSystem.composePipeline(systems);
    }

    /**
     * Creates a custom simulation pipeline.
     *
     * @param config       the board configuration
     * @param commandQueue the queue from which player and bot commands are drained
     * @return the composed {@link GameSystem} pipeline
     */
    GameSystem create(BoardConfig config, CommandQueue commandQueue);
}
