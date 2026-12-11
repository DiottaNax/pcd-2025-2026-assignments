package com.unibo.diottanax.utils;

@FunctionalInterface
public interface Stoppable {
    /**
     * Stops the component, releasing any resources or state.
     */
    void stop();
}
