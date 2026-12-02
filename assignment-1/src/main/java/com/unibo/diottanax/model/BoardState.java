package com.unibo.diottanax.model;

import com.unibo.diottanax.model.entities.Ball;
import com.unibo.diottanax.model.events.GameEvent;

import java.util.List;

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
        List<GameEvent> events,
        int playerScore,
        int botScore,
        GameStatus status
) {
}
