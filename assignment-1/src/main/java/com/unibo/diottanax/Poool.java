package com.unibo.diottanax;

import com.unibo.diottanax.core.engine.ConcurrentGameEngine;
import com.unibo.diottanax.core.engine.GameEngine;
import com.unibo.diottanax.core.input.BotAgent;
import com.unibo.diottanax.core.input.RandomBotAgent;
import com.unibo.diottanax.model.BoardStateFactory;
import com.unibo.diottanax.view.KeyboardInput;
import com.unibo.diottanax.view.SwingGameView;

public class Poool {
    private static final double KICK_IMPULSE = 300.0;

    public static void main(final String... args) {
        final var initialState = BoardStateFactory.getMassiveBoardInitialState();
        final var boardShape = initialState.config().boardShape();
        final var view = new SwingGameView((int) boardShape.width(), (int) boardShape.height());
        // final GameEngine engine = new TaskBasedGameEngine(initialState, view);
        final GameEngine engine = new ConcurrentGameEngine(initialState, view);
        //final GameEngine engine = new BaseGameEngine(initialState, view);
        final BotAgent bot = new RandomBotAgent(engine.getCommandListener());
        new KeyboardInput(engine.getCommandListener(), KICK_IMPULSE).attachTo(view.getCanvas());
        view.setOnClose(() -> {
            engine.stop();
            bot.stop();
        });
        view.show();
        engine.start();
        bot.start();
    }
}
