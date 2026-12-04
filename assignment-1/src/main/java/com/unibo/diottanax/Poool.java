package com.unibo.diottanax;

import com.unibo.diottanax.core.engine.BaseGameEngine;
import com.unibo.diottanax.core.engine.GameEngine;
import com.unibo.diottanax.model.BoardStateFactory;
import com.unibo.diottanax.view.KeyboardInput;
import com.unibo.diottanax.view.SwingGameView;

public class Poool {
    private static final double KICK_IMPULSE = 200.0;

    public static void main(final String... args) {
        final var initialState = BoardStateFactory.getSmallBoardInitialState();
        final var boardShape = initialState.config().boardShape();
        final var view = new SwingGameView((int) boardShape.width(), (int) boardShape.height());
        final GameEngine engine = new BaseGameEngine(initialState, view);
        view.setOnClose(engine::stop);
        new KeyboardInput(engine.getCommandListener(), KICK_IMPULSE).attachTo(view.getCanvas());
        view.show();
        engine.start();
    }
}
