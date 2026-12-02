package com.unibo.diottanax.model.entities;

import com.unibo.diottanax.geometry.Circle;
import com.unibo.diottanax.geometry.Point2D;

public record Hole(Point2D position, double radius) {
    public Circle toCircle() {
        return new Circle(position, radius);
    }
}
