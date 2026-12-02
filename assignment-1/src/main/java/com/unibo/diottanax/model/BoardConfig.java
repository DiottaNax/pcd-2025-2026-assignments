package com.unibo.diottanax.model;

import com.unibo.diottanax.geometry.Rectangle;
import com.unibo.diottanax.model.entities.Hole;

import java.util.List;

/**
 * Represents the configuration of the game board.
 *
 * @param boardShape the rectangular bounds of the game board
 * @param holes      the holes positioned on the board
 * @param friction   the friction coefficient slowing moving balls down (must be non-negative)
 */
public record BoardConfig(
        Rectangle boardShape,
        List<Hole> holes,
        double friction
) {
    public BoardConfig {
        holes = List.copyOf(holes);
    }
}
