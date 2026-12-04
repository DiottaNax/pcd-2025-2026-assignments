package com.unibo.diottanax.core.engine;

import com.unibo.diottanax.core.input.CommandListener;

/**
 * Facade controlling the simulation lifecycle and exposing the input entry point.
 */
public interface GameEngine {

    /**
     * Starts the simulation loop.
     */
    void start();

    /**
     * Stops the simulation loop.
     */
    void stop();

    /**
     * Returns the listener that input sources use to submit commands.
     */
    CommandListener getCommandListener();
}
