package com.unibo.diottanax.geometry;

public record Rectangle(double width, double height, Point2D center) {

    private double halfWidth() {
        return width / 2;
    }

    private double halfHeight() {
        return height / 2;
    }

    public Point2D getTopLeft() {
        return new Point2D(center.x() - halfWidth(), center.y() - halfHeight());
    }

    public Point2D getBottomRight() {
        return new Point2D(center.x() + halfWidth(), center.y() + halfHeight());
    }

    public Point2D getBottomLeft() {
        return new Point2D(center.x() - halfWidth(), center.y() + halfHeight());
    }

    public Point2D getTopRight() {
        return new Point2D(center.x() + halfWidth(), center.y() - halfHeight());
    }

    public double minX() {
        return getTopLeft().x();
    }

    public double maxX() {
        return getBottomRight().x();
    }

    public double minY() {
        return getTopLeft().y();
    }

    public double maxY() {
        return getBottomRight().y();
    }

    public boolean contains(final Circle circle) {
        final Point2D circleCenter = circle.center();
        final double radius = circle.radius();
        return Precision.compare(circleCenter.x() - radius, minX()) >= 0
                && Precision.compare(circleCenter.x() + radius, maxX()) <= 0
                && Precision.compare(circleCenter.y() - radius, minY()) >= 0
                && Precision.compare(circleCenter.y() + radius, maxY()) <= 0;
    }
}
