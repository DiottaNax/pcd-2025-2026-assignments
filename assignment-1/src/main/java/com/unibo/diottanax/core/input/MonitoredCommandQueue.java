package com.unibo.diottanax.core.input;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class MonitoredCommandQueue implements CommandQueue {
    private final InputCommand[] buffer;
    private final int capacity;
    private int size = 0;

    public MonitoredCommandQueue(final int capacity) {
        this.capacity = capacity;
        this.buffer = new InputCommand[capacity];
    }

    @Override
    public synchronized void enqueue(final InputCommand command) {
        Objects.requireNonNull(command, "An input command cannot be null!");
        // Drop new commands exceeding the queue capacity
        if (this.size < this.capacity) {
            this.buffer[this.size] = command;
            this.size++;
        }
    }

    @Override
    public synchronized List<InputCommand> drainAll() {
        final var result = List.of(Arrays.copyOf(this.buffer, this.size));
        clearBuffer();
        return result;
    }

    private synchronized void clearBuffer() {
        // Avoid retaining references to commands that have been drained
        Arrays.fill(this.buffer, 0, this.size, null);
        this.size = 0;
    }
}
