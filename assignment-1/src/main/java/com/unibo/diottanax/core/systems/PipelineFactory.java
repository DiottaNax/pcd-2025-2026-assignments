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
     * Returns a factory for the standard sequential simulation pipeline.
     *
     * @return a sequential {@link PipelineFactory}
     */
    static PipelineFactory sequential() {
        return (config, queue) ->
                GameSystem.composeBenchmarkedPipeline(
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
     * Returns a factory for the selectively concurrent simulation pipeline, parallelizing only
     * the O(N^2) collision detection stage on the given {@link Delegator}.
     *
     * @param delegator the concurrent task delegator used by parallel systems
     * @return a selectively concurrent {@link PipelineFactory}
     */
    static PipelineFactory concurrent(final Delegator delegator) {
        return (config, queue) ->
                GameSystem.composeBenchmarkedPipeline(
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
     * Returns a factory for the fully concurrent simulation pipeline, parallelizing all
     * data-parallel stages (movement, hole detection, collision detection, and bounds)
     * on the given {@link Delegator}.
     *
     * @param delegator the concurrent task delegator used by parallel systems
     * @return a fully concurrent {@link PipelineFactory}
     */
    static PipelineFactory fullyConcurrent(final Delegator delegator) {
        return (config, queue) ->
                GameSystem.composeBenchmarkedPipeline(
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

    /**
     * Creates a custom simulation pipeline.
     *
     * @param config       the board configuration
     * @param commandQueue the queue from which player and bot commands are drained
     * @return the composed {@link GameSystem} pipeline
     */
    GameSystem create(BoardConfig config, CommandQueue commandQueue);
}
