package org.io.kleber.model.exceptions;

public final class OutOfBoundsBucketCommandException extends BucketCommandException {
    private final int width;
    private final int height;

    public OutOfBoundsBucketCommandException(int width, int height) {
        this.width = width;
        this.height = height;
    }

    @Override
    public String getMessage() {
        return "Bucket fill point (%d, %d) out of bounds".formatted(width, height);
    }
}
