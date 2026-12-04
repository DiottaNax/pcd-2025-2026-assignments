package com.unibo.diottanax.core.input;

/**
 * Observer notified whenever an input source produces a new game command.
 */
@FunctionalInterface
public interface CommandListener {

    /**
     * Handles an incoming command from an input source.
     *
     * @param command the command produced by the input source
     */
    void notifyCommand(InputCommand command);
}
