package com.unibo.diottanax.geometry;

public record Circle(Point2D center, double radius) {

    public boolean contains(final Point2D point) {
        return this.center.distance(point).magnitudeSquared() <= radius * radius;
    }

    public boolean intersects(final Circle other) {
        final var radiusSum = radius + other.radius;
        return this.center.distance(other.center).magnitudeSquared() <= radiusSum * radiusSum;
    }

    public double minY() {
        return center.y() - radius;
    }

    public double maxY() {
        return center.y() + radius;
    }

    public double minX() {
        return center.x() - radius;
    }

    public double maxX() {
        return center.x() + radius;
    }
}
