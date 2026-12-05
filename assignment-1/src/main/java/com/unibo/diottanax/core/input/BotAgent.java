package com.unibo.diottanax.core.input;

import com.unibo.diottanax.utils.Startable;
import com.unibo.diottanax.utils.Stoppable;

/**
 * Autonomous agent that runs on its own thread and asynchronously submits commands for the bot's ball.
 */
public interface BotAgent extends Startable, Stoppable {
}
