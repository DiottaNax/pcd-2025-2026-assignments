package com.unibo.diottanax.view;

import com.unibo.diottanax.core.input.CommandListener;
import com.unibo.diottanax.core.input.KickCommand;
import com.unibo.diottanax.geometry.Vector2D;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.Objects;

/**
 * Swing keyboard adapter that translates arrow key presses into {@link KickCommand}s
 * for the human player and forwards them to a {@link CommandListener}.
 */
public final class KeyboardInput {
    private final CommandListener listener;
    private final double impulseMagnitude;

    public KeyboardInput(final CommandListener listener, final double impulseMagnitude) {
        this.listener = listener;
        if (impulseMagnitude <= 0) {
            throw new IllegalArgumentException("impulseMagnitude must be strictly positive");
        }
        this.impulseMagnitude = impulseMagnitude;
    }

    /**
     * Attaches arrow-key bindings to the given Swing component.
     *
     * @param component the Swing component listening for keyboard input
     */
    public void attachTo(final JComponent component) {
        Objects.requireNonNull(component, "component must not be null");
        final InputMap inputMap = component.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        final ActionMap actionMap = component.getActionMap();
        bind(inputMap, actionMap, "kick-up", KeyEvent.VK_UP, new Vector2D(0.0, -impulseMagnitude));
        bind(inputMap, actionMap, "kick-down", KeyEvent.VK_DOWN, new Vector2D(0.0, impulseMagnitude));
        bind(inputMap, actionMap, "kick-left", KeyEvent.VK_LEFT, new Vector2D(-impulseMagnitude, 0.0));
        bind(inputMap, actionMap, "kick-right", KeyEvent.VK_RIGHT, new Vector2D(impulseMagnitude, 0.0));
    }

    private void bind(
            final InputMap inputMap,
            final ActionMap actionMap,
            final String actionKey,
            final int keyCode,
            final Vector2D impulse
    ) {
        inputMap.put(KeyStroke.getKeyStroke(keyCode, 0), actionKey);
        actionMap.put(actionKey, new AbstractAction() {
            @Override
            public void actionPerformed(final ActionEvent e) {
                listener.notifyCommand(KickCommand.fromHuman(impulse));
            }
        });
    }
}
