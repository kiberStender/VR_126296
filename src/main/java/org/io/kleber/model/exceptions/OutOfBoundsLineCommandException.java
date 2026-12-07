package org.io.kleber.model.exceptions;

public final class OutOfBoundsLineCommandException extends LineCommandException {
    private final int width;
    private final int height;

    public OutOfBoundsLineCommandException(int width, int height) {
        this.width = width;
        this.height = height;
    }

    @Override
    public String getMessage() {
        return "Line coordinates out of bounds (%dx%d)".formatted(width, height);
    }
}
