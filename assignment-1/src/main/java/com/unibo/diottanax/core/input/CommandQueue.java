package com.unibo.diottanax.core.input;

import java.util.List;

/**
 * Thread-safe queue used to buffer asynchronous input commands before they are consumed by the game loop.
 */
public interface CommandQueue {

    /**
     * Adds a command to the queue.
     * If the queue is full, the command is dropped and not added to the queue.
     *
     * @param command the command to enqueue
     */
    void enqueue(InputCommand command);

    /**
     * Atomically retrieves and removes all currently queued commands in FIFO order.
     *
     * @return an immutable snapshot of all drained commands
     */
    List<InputCommand> drainAll();
}
