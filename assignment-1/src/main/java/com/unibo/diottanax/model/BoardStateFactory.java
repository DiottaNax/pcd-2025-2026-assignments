package com.unibo.diottanax.model;

import com.unibo.diottanax.geometry.Point2D;
import com.unibo.diottanax.geometry.Rectangle;
import com.unibo.diottanax.geometry.Vector2D;
import com.unibo.diottanax.model.entities.Ball;
import com.unibo.diottanax.model.entities.BallType;
import com.unibo.diottanax.model.entities.Hole;

import java.util.ArrayList;
import java.util.List;

/**
 * Factory providing preset initial {@link BoardState} configurations.
 */
public final class BoardStateFactory {
    private static final double DEFAULT_WIDTH = 1200.0;
    private static final double DEFAULT_HEIGHT = 800.0;
    private static final double HOLE_RADIUS = 80.0;
    private static final double FRICTION = 0.8;
    private static final double PLAYER_BALL_RADIUS = 22.0;

    private BoardStateFactory() {
    }

    /**
     * Returns an initial state with a small central grid of target balls (15 small balls),
     * suitable for quick visual testing and debugging.
     */
    public static BoardState getSmallBoardInitialState() {
        return createGridBoardState(3, 5, 8.0);
    }

    /**
     * Returns an initial state with 500 small target balls arranged in a central 10x50 grid.
     */
    public static BoardState getMediumBoardInitialState() {
        return createGridBoardState(10, 50, 6.0);
    }

    /**
     * Returns an initial state with 2000 small target balls arranged in a central 25x80 grid.
     */
    public static BoardState getLargeBoardInitialState() {
        return createGridBoardState(25, 80, 4.0);
    }

    /**
     * Returns an initial state with 4500 small target balls arranged in a central 45x100 grid.
     */
    public static BoardState getMassiveBoardInitialState() {
        return createGridBoardState(45, 100, 3.0);
    }

    private static BoardState createGridBoardState(final int rows, final int cols, final double smallBallRadius) {
        final var config = createDefaultConfig();
        final var balls = new ArrayList<Ball>(rows * cols + 2);
        int nextId = 0;
        balls.add(new Ball(
                nextId++,
                new Point2D(DEFAULT_WIDTH * 0.35, DEFAULT_HEIGHT * 0.85),
                Vector2D.zero(), PLAYER_BALL_RADIUS, BallType.HUMAN)
        );
        balls.add(new Ball(
                nextId++,
                new Point2D(DEFAULT_WIDTH * 0.65, DEFAULT_HEIGHT * 0.85),
                Vector2D.zero(),
                PLAYER_BALL_RADIUS,
                BallType.BOT)
        );
        final double spacing = smallBallRadius * 2.4;
        final double startX = (DEFAULT_WIDTH / 2.0) - ((cols - 1) * spacing / 2.0);
        final double startY = (DEFAULT_HEIGHT / 2.0) - ((rows - 1) * spacing / 2.0) - 40.0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                final var position = new Point2D(startX + c * spacing, startY + r * spacing);
                balls.add(new Ball(nextId++, position, Vector2D.zero(), smallBallRadius, BallType.SMALL));
            }
        }
        return BoardState.initial(config, balls);
    }

    private static BoardConfig createDefaultConfig() {
        final var boardShape = new Rectangle(
                DEFAULT_WIDTH,
                DEFAULT_HEIGHT,
                new Point2D(DEFAULT_WIDTH / 2.0, DEFAULT_HEIGHT / 2.0)
        );
        final var holes = List.of(
                new Hole(boardShape.getTopLeft(), HOLE_RADIUS),
                new Hole(boardShape.getTopRight(), HOLE_RADIUS)
        );
        return new BoardConfig(boardShape, holes, FRICTION);
    }
}
