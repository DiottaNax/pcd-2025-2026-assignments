package com.unibo.diottanax.core.systems;

import com.unibo.diottanax.model.BoardState;
import com.unibo.diottanax.model.GameStatus;
import com.unibo.diottanax.model.entities.Ball;
import com.unibo.diottanax.model.entities.BallType;
import com.unibo.diottanax.model.events.BallPocketed;

import java.util.List;

/**
 * A system that consumes {@link BallPocketed} events to update player/bot scores
 * and determine win/loss/draw end conditions (RF-11, RF-12, RF-14, RF-15).
 */
public class RulesSystem implements GameSystem {

    @Override
    public BoardState update(final BoardState state, final double deltaTime) {
        final var pocketedBalls = collectPocketedBalls(state);
        if (pocketedBalls.isEmpty() && hasRemainingSmallBalls(state)) {
            return state;
        }
        final var newPlayerScore = state.playerScore() + countPointsFor(pocketedBalls, BallType.HUMAN);
        final var newBotScore = state.botScore() + countPointsFor(pocketedBalls, BallType.BOT);
        final var newStatus = resolveGameStatus(state, pocketedBalls, newPlayerScore, newBotScore);
        return state.withScoresAndStatus(newPlayerScore, newBotScore, newStatus);
    }

    private List<Ball> collectPocketedBalls(final BoardState state) {
        return state.events().stream()
                .filter(BallPocketed.class::isInstance)
                .map(BallPocketed.class::cast)
                .map(BallPocketed::ball)
                .toList();
    }

    private int countPointsFor(final List<Ball> pocketedBalls, final BallType scorer) {
        return (int) pocketedBalls.stream()
                .filter(ball -> ball.type().equals(BallType.SMALL))
                .filter(ball -> ball.lastHitBy().map(scorer::equals).orElse(false))
                .count();
    }

    private GameStatus resolveGameStatus(
            final BoardState state,
            final List<Ball> pocketedBalls,
            final int playerScore,
            final int botScore
    ) {
        final boolean humanPocketed = containsType(pocketedBalls, BallType.HUMAN);
        final boolean botPocketed = containsType(pocketedBalls, BallType.BOT);
        if (humanPocketed && botPocketed) {
            return GameStatus.DRAW;
        }
        if (humanPocketed) {
            return GameStatus.BOT_WON;
        }
        if (botPocketed) {
            return GameStatus.HUMAN_WON;
        }
        if (!hasRemainingSmallBalls(state)) {
            return winnerByScore(playerScore, botScore);
        }
        return GameStatus.RUNNING;
    }

    private boolean containsType(final List<Ball> balls, final BallType type) {
        return balls.stream().anyMatch(ball -> ball.type().equals(type));
    }

    private boolean hasRemainingSmallBalls(final BoardState state) {
        return containsType(state.balls(), BallType.SMALL);
    }

    private GameStatus winnerByScore(final int playerScore, final int botScore) {
        if (playerScore > botScore) {
            return GameStatus.HUMAN_WON;
        }
        if (botScore > playerScore) {
            return GameStatus.BOT_WON;
        }
        return GameStatus.DRAW;
    }
}
