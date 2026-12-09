package com.unibo.diottanax.core.systems;

import com.unibo.diottanax.geometry.Circle;
import com.unibo.diottanax.model.BoardState;
import com.unibo.diottanax.model.entities.Ball;
import com.unibo.diottanax.model.entities.Hole;
import com.unibo.diottanax.model.events.BallPocketed;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * A system that detects when balls fall into holes and emits {@link BallPocketed} events.
 * Balls that are pocketed are removed from the board state.
 */
public class HoleSystem implements GameSystem {

    @Override
    public BoardState update(final BoardState state, final double deltaTime) {
        final var pocketedEvents = collectBallPocketedEvents(state);
        if (pocketedEvents.isEmpty()) {
            return state;
        }
        final var remainingBalls = filterOutPocketedBalls(state, pocketedEvents);
        final var mergedEvents = Stream.concat(state.events().stream(), pocketedEvents.stream())
                .collect(Collectors.toSet());
        return state.withBallsAndEvents(remainingBalls, mergedEvents);
    }

    private List<Ball> filterOutPocketedBalls(final BoardState state, final Set<BallPocketed> pocketedEvents) {
        final var ballsToRemove = pocketedEvents.stream().map(BallPocketed::ball).map(Ball::id).collect(Collectors.toSet());
        return state.balls().stream().filter(ball -> !ballsToRemove.contains(ball.id())).toList();
    }

    protected Set<BallPocketed> collectBallPocketedEvents(final BoardState state) {
        final var holes = state.config().holes().stream().map(Hole::toCircle).toList();
        return state.balls().stream().filter(ball -> isBallPocketed(ball, holes)).map(BallPocketed::new).collect(Collectors.toSet());
    }

    protected boolean isBallPocketed(final Ball ball, final List<Circle> holes) {
        return holes.stream().anyMatch(hole -> hole.contains(ball.position()));
    }
}
