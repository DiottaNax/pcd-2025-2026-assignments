package com.unibo.diottanax.view;

import com.unibo.diottanax.geometry.Point2D;
import com.unibo.diottanax.geometry.Rectangle;
import com.unibo.diottanax.model.BoardState;
import com.unibo.diottanax.model.GameStatus;
import com.unibo.diottanax.model.entities.Ball;
import com.unibo.diottanax.model.entities.BallType;
import com.unibo.diottanax.model.entities.Hole;
import com.unibo.diottanax.utils.Stopwatch;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.Ellipse2D;
import java.util.Objects;
import java.util.Optional;

import static java.util.concurrent.TimeUnit.SECONDS;

/**
 * Swing-based implementation of {@link GameView} that renders the Poool board asynchronously on the EDT.
 */
public final class SwingGameView implements GameView {
    private static final Color AXIS_COLOR = new Color(210, 210, 210);
    private static final Color SCORE_COLOR = Color.BLUE;
    private static final double SCREEN_FILL_RATIO = 0.80;
    private static final long MIN_REPAINT_INTERVAL_NANOS = 1_000_000_000L / 60;

    private final JFrame frame;
    private final BoardPanel panel;
    private volatile BoardState currentState;
    private volatile Runnable onClose;
    private long lastRepaintNanos;

    public SwingGameView(final int boardWidth, final int boardHeight) {
        this(boardWidth, boardHeight, () -> {
        });
    }

    public SwingGameView(final int boardWidth, final int boardHeight, final Runnable onClose) {
        this.onClose = Objects.requireNonNull(onClose, "onClose must not be null");
        final Dimension initialSize = computeResponsiveWindowSize(boardWidth / (double) boardHeight);
        this.panel = new BoardPanel(initialSize.width, initialSize.height);
        this.frame = new JFrame("Poool");
        this.frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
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
        final java.awt.Rectangle usableBounds = GraphicsEnvironment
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
        this.currentState = state;
        final long now = System.nanoTime();
        if (this.lastRepaintNanos == 0L
                || state.status() != GameStatus.RUNNING
                || now - this.lastRepaintNanos >= MIN_REPAINT_INTERVAL_NANOS) {
            this.lastRepaintNanos = now;
            this.panel.repaint();
        }
    }

    private final class BoardPanel extends JPanel {
        private static final Color HUD_COLOR = Color.CYAN;
        private final Stopwatch fpsStopwatch = new Stopwatch();
        private long renderedFrames;
        private long currentFps;

        BoardPanel(final int width, final int height) {
            setPreferredSize(new Dimension(width, height));
            setBackground(Color.WHITE);
            setDoubleBuffered(true);
        }

        @Override
        protected void paintComponent(final Graphics g) {
            super.paintComponent(g);
            final var optionalState = Optional.ofNullable(currentState);
            if (optionalState.isEmpty()) {
                return;
            }
            final var state = optionalState.get();
            final Graphics2D g2 = (Graphics2D) g.create();
            try {
                setRenderingHints(g2);
                final Rectangle board = state.config().boardShape();
                final double scale = getScale(board);
                final double boardPixelWidth = board.width() * scale;
                final double boardPixelHeight = board.height() * scale;
                final double offsetX = (getWidth() - boardPixelWidth) / 2.0;
                final double offsetY = (getHeight() - boardPixelHeight) / 2.0;
                final float thinStrokeWidth = Math.max(1.0f, (float) scale);
                final float playerStrokeWidth = Math.max(1.5f, (float) (2.5 * scale));
                final Stroke thinStroke = new BasicStroke(thinStrokeWidth);
                final Stroke playerStroke = new BasicStroke(playerStrokeWidth);
                g2.clipRect((int) Math.floor(offsetX), (int) Math.floor(offsetY),
                        (int) Math.ceil(boardPixelWidth), (int) Math.ceil(boardPixelHeight));
                drawAxes(g2, offsetX, offsetY, boardPixelWidth, boardPixelHeight, thinStroke);
                drawHoles(g2, state, board, scale, offsetX, offsetY);
                drawScores(g2, state, offsetX, offsetY, boardPixelWidth, boardPixelHeight);
                drawBalls(g2, state, board, scale, offsetX, offsetY, thinStroke, playerStroke);
                drawBoardBorder(g2, offsetX, offsetY, boardPixelWidth, boardPixelHeight, playerStroke, playerStrokeWidth);
                if (state.status() != GameStatus.RUNNING) {
                    drawGameOverBanner(g2, state.status(), offsetX, offsetY, boardPixelWidth, boardPixelHeight);
                }
                updateRenderFps();
                displayDeveloperInfo(g2, state, offsetX, offsetY, boardPixelHeight);
            } finally {
                g2.dispose();
            }
        }

        private void drawBoardBorder(
                final Graphics2D g2,
                final double offsetX,
                final double offsetY,
                final double width,
                final double height,
                final Stroke borderStroke,
                final float strokeWidth
        ) {
            g2.setColor(Color.BLACK);
            g2.setStroke(borderStroke);
            final int inset = Math.max(1, (int) Math.ceil(strokeWidth / 2.0f));
            final int x = (int) Math.round(offsetX) + inset;
            final int y = (int) Math.round(offsetY) + inset;
            final int w = (int) Math.round(width) - inset * 2;
            final int h = (int) Math.round(height) - inset * 2;
            g2.drawRect(x, y, w, h);
        }

        private void updateRenderFps() {
            this.renderedFrames++;
            final double elapsedSeconds = this.fpsStopwatch.elapsedTime(SECONDS);
            if (elapsedSeconds >= 1.0) {
                this.currentFps = Math.round(this.renderedFrames / elapsedSeconds);
                this.renderedFrames = 0L;
                this.fpsStopwatch.reset();
            }
        }

        private void displayDeveloperInfo(
                final Graphics2D g2,
                final BoardState state,
                final double offsetX,
                final double offsetY,
                final double height
        ) {
            final int fontSize = Math.max(12, (int) Math.round(height * 0.025));
            final double margin = Math.max(10.0, height * 0.02);
            g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, fontSize));
            g2.setColor(HUD_COLOR);
            final String text = "Render FPS: " + this.currentFps + " | Balls: " + state.balls().size();
            g2.drawString(text, (int) Math.round(offsetX + margin), (int) Math.round(offsetY + height - margin));
        }

        private double getScale(final Rectangle board) {
            return Math.min(getWidth() / board.width(), getHeight() / board.height());
        }

        private void setRenderingHints(final Graphics2D g2) {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        }

        private void drawAxes(
                final Graphics2D g2,
                final double offsetX,
                final double offsetY,
                final double width,
                final double height,
                final Stroke axisStroke
        ) {
            g2.setColor(AXIS_COLOR);
            g2.setStroke(axisStroke);
            final int cx = (int) Math.round(offsetX + width / 2.0);
            final int cy = (int) Math.round(offsetY + height / 2.0);
            g2.drawLine(cx, (int) offsetY, cx, (int) (offsetY + height));
            g2.drawLine((int) offsetX, cy, (int) (offsetX + width), cy);
        }

        private void drawHoles(
                final Graphics2D g2,
                final BoardState state,
                final Rectangle board,
                final double scale,
                final double offsetX,
                final double offsetY
        ) {
            g2.setColor(Color.BLACK);
            for (final Hole hole : state.config().holes()) {
                final double sx = toScreenX(hole.position(), board, scale, offsetX);
                final double sy = toScreenY(hole.position(), board, scale, offsetY);
                final double r = hole.radius() * scale;
                g2.fill(new Ellipse2D.Double(sx - r, sy - r, r * 2.0, r * 2.0));
            }
        }

        private void drawScores(
                final Graphics2D g2,
                final BoardState state,
                final double offsetX,
                final double offsetY,
                final double width,
                final double height
        ) {
            final int fontSize = Math.max(24, (int) Math.round(height * 0.12));
            g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, fontSize));
            g2.setColor(SCORE_COLOR);
            final FontMetrics metrics = g2.getFontMetrics();
            final int scoreY = (int) Math.round(offsetY + height * 0.72);
            final String humanScore = String.valueOf(state.playerScore());
            final String botScore = String.valueOf(state.botScore());
            final int humanX = (int) Math.round(offsetX + width * 0.08);
            final int botX = (int) Math.round(offsetX + width * 0.92) - metrics.stringWidth(botScore);
            g2.drawString(humanScore, humanX, scoreY);
            g2.drawString(botScore, botX, scoreY);
        }

        private void drawBalls(
                final Graphics2D g2,
                final BoardState state,
                final Rectangle board,
                final double scale,
                final double offsetX,
                final double offsetY,
                final Stroke thinStroke,
                final Stroke playerStroke
        ) {
            for (final Ball ball : state.balls()) {
                final double sx = toScreenX(ball.position(), board, scale, offsetX);
                final double sy = toScreenY(ball.position(), board, scale, offsetY);
                final double r = ball.radius() * scale;
                final Stroke stroke = ball.type() == BallType.HUMAN ? playerStroke : thinStroke;
                drawBallShape(g2, sx, sy, r, stroke);
                if (ball.type() != BallType.SMALL) {
                    drawPlayerLabel(g2, ball.type() == BallType.HUMAN ? "H" : "B", sx, sy, r);
                }
            }
        }

        private void drawBallShape(
                final Graphics2D g2,
                final double x,
                final double y,
                final double radius,
                final Stroke stroke
        ) {
            final Ellipse2D shape = new Ellipse2D.
                    Double(x - radius, y - radius, radius * 2.0, radius * 2.0);
            g2.setColor(Color.WHITE);
            g2.fill(shape);
            g2.setColor(Color.BLACK);
            g2.setStroke(stroke);
            g2.draw(shape);
        }

        private void drawPlayerLabel(
                final Graphics2D g2,
                final String label,
                final double cx,
                final double cy,
                final double radius
        ) {
            final int fontSize = Math.max(10, (int) Math.round(radius * 0.9));
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, fontSize));
            final FontMetrics metrics = g2.getFontMetrics();
            final int tx = (int) Math.round(cx - metrics.stringWidth(label) / 2.0);
            final int ty = (int) Math.round(cy + (metrics.getAscent() - metrics.getDescent()) / 2.0);
            g2.drawString(label, tx, ty);
        }

        private void drawGameOverBanner(
                final Graphics2D g2,
                final GameStatus status,
                final double offsetX,
                final double offsetY,
                final double width,
                final double height
        ) {
            final String text = switch (status) {
                case HUMAN_WON -> "HUMAN WINS!";
                case BOT_WON -> "BOT WINS!";
                case DRAW -> "DRAW!";
                case RUNNING -> "";
            };
            final int fontSize = Math.max(28, (int) Math.round(height * 0.08));
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, fontSize));
            final FontMetrics metrics = g2.getFontMetrics();
            final int tx = (int) Math.round(offsetX + (width - metrics.stringWidth(text)) / 2.0);
            final int ty = (int) Math.round(offsetY + height / 2.0);
            g2.setColor(SCORE_COLOR);
            g2.drawString(text, tx, ty);
        }

        private double toScreenX(
                final Point2D point,
                final Rectangle board,
                final double scale,
                final double offsetX
        ) {
            return offsetX + (point.x() - board.minX()) * scale;
        }

        private double toScreenY(
                final Point2D point,
                final Rectangle board,
                final double scale,
                final double offsetY
        ) {
            return offsetY + (point.y() - board.minY()) * scale;
        }
    }
}
