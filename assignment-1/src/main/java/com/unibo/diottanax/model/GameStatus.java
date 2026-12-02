package com.unibo.diottanax.model;

/**
 * Represents the current status of the game.
 */
public enum GameStatus {
    /**
     * The game is currently running.
     */
    RUNNING,
    /**
     * The game has ended, and the human player has won.
     */
    HUMAN_WON,
    /**
     * The game has ended, and the bot has won.
     */
    BOT_WON,
    /**
     * The game has ended in a draw.
     */
    DRAW
}
