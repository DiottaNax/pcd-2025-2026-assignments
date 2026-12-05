package com.unibo.diottanax.core.engine;

import com.unibo.diottanax.core.input.CommandListener;
import com.unibo.diottanax.utils.Startable;
import com.unibo.diottanax.utils.Stoppable;

/**
 * Facade controlling the simulation lifecycle and exposing the input entry point.
 */
public interface GameEngine extends Startable, Stoppable {

    /**
     * Returns the listener that input sources use to submit commands.
     */
    CommandListener getCommandListener();
}
