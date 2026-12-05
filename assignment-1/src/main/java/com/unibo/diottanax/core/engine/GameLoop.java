package com.unibo.diottanax.core.engine;

import com.unibo.diottanax.core.systems.GameSystem;
import com.unibo.diottanax.model.BoardState;
import com.unibo.diottanax.model.GameStatus;
import com.unibo.diottanax.utils.Logger;
import com.unibo.diottanax.utils.Stopwatch;
import com.unibo.diottanax.view.GameView;

import static java.util.concurrent.TimeUnit.SECONDS;

/**
 * Runnable simulation loop that steps the {@link GameSystem} pipeline and pushes
 * updated immutable {@link BoardState} snapshots to the {@link GameView}.
 */
final class GameLoop implements Runnable {
    private static final int MAX_FPS = 1_000_000;
    private static final long MIN_FRAME_TIME_NANOS = 1_000_000_000L / MAX_FPS;
    private static final double MAX_DELTA_TIME_SECONDS = 0.05; // Prevents tunneling

    private final BoardState initialState;
    private final GameSystem pipeline;
    private final GameView view;
    private final Stopwatch fpsStopwatch = new Stopwatch();
    private long frameCount;
    private volatile boolean stopped;

    public GameLoop(final BoardState initialState, final GameSystem pipeline, final GameView view) {
        this.initialState = initialState;
        this.pipeline = pipeline;
        this.view = view;
    }

    /**
     * Resets the stop flag before starting the loop on a thread.
     */
    void reset() {
        this.stopped = false;
    }

    /**
     * Signals the loop to terminate after the current frame.
     */
    public void stop() {
        this.stopped = true;
    }

    @Override
    public void run() {
        BoardState state = this.initialState;
        this.view.render(state); // Render the initial state before starting the loop
        final var stopwatch = new Stopwatch(); // Creating a stopwatch automatically starts it
        this.fpsStopwatch.reset();
        this.frameCount = 0L;
        while (!this.stopped && state.status() == GameStatus.RUNNING) {
            final double deltaTime = Math.min(
                    stopwatch.elapsedTime(SECONDS),
                    /* If there's a long pause, we don't want to skip too much time in one frame
                     * This prevents the simulation from "tunneling" through fast-moving objects
                     */
                    MAX_DELTA_TIME_SECONDS
            );
            stopwatch.reset();
            state = this.pipeline.update(state, deltaTime);
            this.view.render(state);
            printFps();
            waitRemainingFrameTime(stopwatch);
        }
        this.view.render(state);
    }

    private void printFps() {
        this.frameCount++;
        final double elapsedSeconds = this.fpsStopwatch.elapsedTime(SECONDS);
        if (elapsedSeconds >= 1.0) {
            Logger.info("FPS: " + Math.round(this.frameCount / elapsedSeconds));
            this.frameCount = 0L;
            this.fpsStopwatch.reset();
        }
    }

    private void waitRemainingFrameTime(final Stopwatch stopwatch) {
        final long remainingNanos = MIN_FRAME_TIME_NANOS - stopwatch.elapsedNanos();
        if (remainingNanos <= 0L) {
            return;
        }
        try {
            Thread.sleep(remainingNanos / 1_000_000L, (int) (remainingNanos % 1_000_000L));
        } catch (final InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
