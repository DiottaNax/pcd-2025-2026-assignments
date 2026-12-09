package com.unibo.diottanax.view;

import com.unibo.diottanax.model.BoardState;
import com.unibo.diottanax.model.GameStatus;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Swing-based implementation of {@link GameView} that renders the Poool board asynchronously on the EDT.
 */
public final class SwingGameView implements GameView {
    private static final double SCREEN_FILL_RATIO = 0.80;
    private static final long MIN_REPAINT_INTERVAL_NANOS = 1_000_000_000L / 60;

    private final JFrame frame;
    private final BoardPanel panel;
    private volatile Runnable onClose;
    private long lastRepaintNanos;

    public SwingGameView(final int boardWidth, final int boardHeight) {
        this(boardWidth, boardHeight, () -> {
        });
    }

    public SwingGameView(final int boardWidth, final int boardHeight, final Runnable onClose) {
        this.onClose = onClose;
        final Dimension initialSize = computeResponsiveWindowSize(boardWidth / (double) boardHeight);
        this.panel = new BoardPanel(initialSize.width, initialSize.height);
        this.frame = new JFrame("Poool");
        this.frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        this.frame.setContentPane(this.panel);
        this.frame.pack();
        this.frame.setLocationRelativeTo(null);
        this.frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(final WindowEvent e) {
                SwingGameView.this.onClose.run();
            }
        });
    }

    private static Dimension computeResponsiveWindowSize(final double aspectRatio) {
        final Rectangle usableBounds = GraphicsEnvironment
                .getLocalGraphicsEnvironment()
                .getMaximumWindowBounds();
        final double maxWidth = usableBounds.width * SCREEN_FILL_RATIO;
        final double maxHeight = usableBounds.height * SCREEN_FILL_RATIO;
        int width = (int) Math.round(maxWidth);
        int height = (int) Math.round(width / aspectRatio);
        if (height > maxHeight) {
            height = (int) Math.round(maxHeight);
            width = (int) Math.round(height * aspectRatio);
        }
        return new Dimension(Math.max(320, width), Math.max(240, height));
    }

    /**
     * Registers a callback invoked when the user closes the game window.
     */
    public void setOnClose(final Runnable onClose) {
        this.onClose = onClose;
    }

    /**
     * Makes the game window visible on the Swing EDT.
     */
    public void show() {
        SwingUtilities.invokeLater(() -> this.frame.setVisible(true));
    }

    /**
     * Closes the game window on the Swing EDT.
     */
    public void close() {
        SwingUtilities.invokeLater(this.frame::dispose);
    }

    /**
     * Returns the root Swing component used to attach input bindings.
     */
    public JComponent getCanvas() {
        return this.panel;
    }

    @Override
    public void render(final BoardState state) {
        this.panel.updateState(state);
        final long now = System.nanoTime();
        if (this.lastRepaintNanos == 0L
                || state.status() != GameStatus.RUNNING
                || now - this.lastRepaintNanos >= MIN_REPAINT_INTERVAL_NANOS) {
            this.lastRepaintNanos = now;
            this.panel.repaint();
        }
    }
}
