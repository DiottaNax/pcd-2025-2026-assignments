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
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static java.util.concurrent.TimeUnit.SECONDS;

/**
 * Swing canvas responsible for rendering immutable {@link BoardState} snapshots scaled proportionally to the panel dimensions.
 */
final class BoardPanel extends JPanel {
    private static final Color AXIS_COLOR = new Color(210, 210, 210);
    private static final Color SCORE_COLOR = Color.BLUE;
    private static final Color HUD_COLOR = new Color(0, 180, 200, 145);

    private final Stopwatch fpsStopwatch = new Stopwatch();
    private volatile BoardState currentState;
    private long renderedFrames;
    private long currentFps;
    private Optional<BufferedImage> smallBallSprite = Optional.empty();
    private double cachedSmallBallRadiusPx = -1.0;
    private float cachedSmallBallStrokeWidth = -1.0f;

    BoardPanel(final int width, final int height) {
        setPreferredSize(new Dimension(width, height));
        setBackground(Color.WHITE);
        setDoubleBuffered(true);
    }

    /**
     * Publishes the latest immutable board snapshot to be drawn on the next repaint.
     */
    void updateState(final BoardState state) {
        this.currentState = state;
    }

    @Override
    protected void paintComponent(final Graphics g) {
        super.paintComponent(g);
        final var optionalState = Optional.ofNullable(this.currentState);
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
            drawBalls(g2, state, board, scale, offsetX, offsetY, thinStrokeWidth, thinStroke, playerStroke);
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
            final float thinStrokeWidth,
            final Stroke thinStroke,
            final Stroke playerStroke
    ) {
        final List<Ball> playerBalls = new ArrayList<>(2);
        Optional<BufferedImage> sprite = Optional.empty();
        double halfSprite = 0.0;
        for (final Ball ball : state.balls()) {
            if (ball.type() != BallType.SMALL) {
                playerBalls.add(ball);
                continue;
            }
            if (sprite.isEmpty()) {
                sprite = Optional.of(
                        getOrCreateSmallBallSprite(ball.radius() * scale, thinStrokeWidth, thinStroke)
                );
                halfSprite = sprite.get().getWidth() / 2.0;
            }
            final int drawX = (int) Math.round(toScreenX(ball.position(), board, scale, offsetX) - halfSprite);
            final int drawY = (int) Math.round(toScreenY(ball.position(), board, scale, offsetY) - halfSprite);
            sprite.ifPresent(s -> g2.drawImage(s, drawX, drawY, null));
        }
        for (final Ball ball : playerBalls) {
            final double sx = toScreenX(ball.position(), board, scale, offsetX);
            final double sy = toScreenY(ball.position(), board, scale, offsetY);
            final double r = ball.radius() * scale;
            final Stroke stroke = ball.type() == BallType.HUMAN ? playerStroke : thinStroke;
            drawBallShape(g2, sx, sy, r, stroke);
            drawPlayerLabel(g2, ball.type() == BallType.HUMAN ? "H" : "B", sx, sy, r);
        }
    }

    private BufferedImage getOrCreateSmallBallSprite(
            final double radiusPx,
            final float strokeWidth,
            final Stroke stroke
    ) {
        if (this.smallBallSprite.isPresent()
                && Math.abs(radiusPx - this.cachedSmallBallRadiusPx) < 0.01
                && Math.abs(strokeWidth - this.cachedSmallBallStrokeWidth) < 0.01f) {
            return this.smallBallSprite.get();
        }
        final int halfSize = Math.max(2, (int) Math.ceil(radiusPx + strokeWidth + 1.0));
        final int size = halfSize * 2;
        final var image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        final Graphics2D spriteG2 = image.createGraphics();
        try {
            setRenderingHints(spriteG2);
            drawBallShape(spriteG2, halfSize, halfSize, radiusPx, stroke);
        } finally {
            spriteG2.dispose();
        }
        this.smallBallSprite = Optional.of(image);
        this.cachedSmallBallRadiusPx = radiusPx;
        this.cachedSmallBallStrokeWidth = strokeWidth;
        return image;
    }

    private void drawBallShape(
            final Graphics2D g2,
            final double x,
            final double y,
            final double radius,
            final Stroke stroke
    ) {
        final Ellipse2D shape = new Ellipse2D.Double(x - radius, y - radius, radius * 2.0, radius * 2.0);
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
