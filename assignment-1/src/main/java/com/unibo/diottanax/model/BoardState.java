package com.unibo.diottanax.model;

import com.unibo.diottanax.model.entities.Ball;
import com.unibo.diottanax.model.events.GameEvent;

import java.util.List;
import java.util.Set;

/**
 * Represents the state of the game board at a given moment.
 *
 * @param config      the static configuration of the board
 * @param balls       the list of balls currently on the board
 * @param events      the list of events that have occurred since the last update
 * @param playerScore the current score of the player
 * @param botScore    the current score of the bot
 * @param status      the current status of the game
 */
public record BoardState(
        BoardConfig config,
        List<Ball> balls,
        Set<GameEvent> events,
        int playerScore,
        int botScore,
        GameStatus status
) {
    public BoardState {
        balls = List.copyOf(balls);
        events = Set.copyOf(events);
    }

    /**
     * Creates an initial running board state with zeroed scores and no pending events.
     */
    public static BoardState initial(final BoardConfig config, final List<Ball> initialBalls) {
        return new BoardState(config, initialBalls, Set.of(), 0, 0, GameStatus.RUNNING);
    }

    public BoardState withBalls(final List<Ball> newBalls) {
        return new BoardState(config, newBalls, events, playerScore, botScore, status);
    }

    public BoardState withEvents(final Set<GameEvent> newEvents) {
        return new BoardState(config, balls, newEvents, playerScore, botScore, status);
    }

    public BoardState withBallsAndEvents(final List<Ball> newBalls, final Set<GameEvent> newEvents) {
        return new BoardState(config, newBalls, newEvents, playerScore, botScore, status);
    }

    public BoardState withScoresAndStatus(final int newPlayerScore, final int newBotScore, final GameStatus newStatus) {
        return new BoardState(config, balls, events, newPlayerScore, newBotScore, newStatus);
    }
}
