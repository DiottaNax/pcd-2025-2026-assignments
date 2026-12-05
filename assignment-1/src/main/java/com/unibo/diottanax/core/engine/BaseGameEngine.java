package com.unibo.diottanax.core.engine;

import com.unibo.diottanax.core.input.CommandListener;
import com.unibo.diottanax.core.input.CommandQueue;
import com.unibo.diottanax.core.input.MonitoredCommandQueue;
import com.unibo.diottanax.core.systems.BoundSystem;
import com.unibo.diottanax.core.systems.CollisionDetectionSystem;
import com.unibo.diottanax.core.systems.CollisionResolutionSystem;
import com.unibo.diottanax.core.systems.GameSystem;
import com.unibo.diottanax.core.systems.InputSystem;
import com.unibo.diottanax.core.systems.MovementSystem;
import com.unibo.diottanax.model.BoardConfig;
import com.unibo.diottanax.model.BoardState;
import com.unibo.diottanax.view.GameView;

import static java.lang.Thread.State.NEW;

/**
 * Default {@link GameEngine} implementation that builds a sequential simulation pipeline
 * and runs a {@link GameLoop} on a dedicated platform thread.
 */
public class BaseGameEngine implements GameEngine {
    private static final int DEFAULT_COMMAND_QUEUE_CAPACITY = 128;

    private final CommandQueue commandQueue;
    private final GameLoop gameLoop;
    private Thread loopThread;

    public BaseGameEngine(final BoardState initialState, final GameView view) {
        this.commandQueue = new MonitoredCommandQueue(DEFAULT_COMMAND_QUEUE_CAPACITY);
        final GameSystem pipeline = createPipeline(initialState.config(), this.commandQueue);
        this.gameLoop = new GameLoop(initialState, pipeline, view);
        this.loopThread = createLoopThread();
    }

    private Thread createLoopThread() {
        return new Thread(this.gameLoop, "game-loop");
    }

    /**
     * Builds the simulation pipeline executed at every tick.
     * Subclasses can override this to plug in concurrent implementations of the systems.
     */
    protected GameSystem createPipeline(final BoardConfig config, final CommandQueue queue) {
        return GameSystem.composePipeline(
                new InputSystem(queue),
                new MovementSystem(config),
                new CollisionDetectionSystem(),
                new CollisionResolutionSystem(),
                new BoundSystem(config)
        );
    }

    @Override
    public CommandListener getCommandListener() {
        return this.commandQueue::enqueue;
    }

    @Override
    public synchronized void start() {
        if (this.loopThread.isAlive()) {
            return;
        }
        if (!this.loopThread.getState().equals(NEW)) {
            this.loopThread = createLoopThread();
        }
        this.gameLoop.reset();
        this.commandQueue.drainAll();
        this.loopThread.start();
    }

    @Override
    public synchronized void stop() {
        this.gameLoop.stop();
        this.loopThread.interrupt();
    }
}
