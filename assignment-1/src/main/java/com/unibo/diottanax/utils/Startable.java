package com.unibo.diottanax.utils;

@FunctionalInterface
public interface Startable {
    /**
     * Starts the component, initializing any necessary resources or state.
     */
    void start();
}
