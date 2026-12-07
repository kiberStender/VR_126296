package org.io.kleber.model.exceptions;

public final class BucketCommandWrongCharException extends BucketCommandException {
    final String message;

    public BucketCommandWrongCharException(String message) {
        this.message = message;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
