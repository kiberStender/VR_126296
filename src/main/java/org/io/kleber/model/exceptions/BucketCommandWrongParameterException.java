package org.io.kleber.model.exceptions;

public final class BucketCommandWrongParameterException extends BucketCommandException {
    private final String[] parts;

    public BucketCommandWrongParameterException(String[] parts) {
        this.parts = parts;
    }

    @Override
    public String getMessage() {
        return "B expects 3 arguments, only: [%d] were supplied. Args: [%s]"
                .formatted(parts.length - 1, String.join(" ", parts));
    }
}
