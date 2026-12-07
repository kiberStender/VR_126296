package org.io.kleber.model.exceptions;

public final class OutOfBoundsRectCommandException extends RectCommandException {
    private final int width;
    private final int height;

    public OutOfBoundsRectCommandException(int width, int height) {
        this.width = width;
        this.height = height;
    }

    @Override
    public String getMessage() {
        return "Rectangle coordinates out of bounds (%dx%d)".formatted(width, height);
    }
}
